const express = require('express');
const cors = require('cors');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const crypto = require('crypto');
require('dotenv').config();

const db = require('./db');
const { authenticateToken, requireAdmin } = require('./middleware/auth');

const app = express();
app.use((req, res, next) => {
  console.log(new Date().toLocaleTimeString(), req.method, req.url, 'dari', req.ip);
  next();
});
app.use(cors());
app.use(express.json());

const PORT = process.env.PORT || 3000;
const JWT_SECRET = process.env.JWT_SECRET || 'stokku_super_secret_jwt_key_2026';
const JWT_REFRESH_SECRET = process.env.JWT_REFRESH_SECRET || 'stokku_super_secret_refresh_key_2026';

// Helper for JSON response format: {"success", "message", "data", "meta"}
const sendResponse = (res, statusCode, success, message, data = null, meta = null) => {
  res.status(statusCode).json({ success, message, data, meta });
};

// Local date string YYYY-MM-DD helper (WIB / local time, avoiding UTC offset bug)
const getTodayDateString = () => {
  const now = new Date();
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, '0');
  const day = String(now.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

// Unit validation helper (SRS v1.1)
const BULK_UNITS = ['kg', 'liter'];
const PACKED_UNITS = ['karung', 'sak', 'dus', 'pack', 'pcs', 'butir'];

const validateUnitQuantity = (unit, quantity) => {
  const qty = parseFloat(quantity);
  if (isNaN(qty) || qty < 0) return false;
  if (PACKED_UNITS.includes(unit)) {
    return Number.isInteger(qty);
  }
  if (BULK_UNITS.includes(unit)) {
    return Math.round(qty * 100) / 100 === qty;
  }
  return true;
};

// ==================== AUTH ROUTES ====================
app.post('/api/auth/register', async (req, res) => {
  try {
    const { name, email, password } = req.body;
    if (!name || !email || !password) {
      return sendResponse(res, 400, false, 'Nama, email, dan password wajib diisi');
    }

    const [existing] = await db.execute('SELECT id FROM users WHERE email = ?', [email]);
    if (existing.length > 0) {
      return sendResponse(res, 409, false, 'Email sudah digunakan');
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const [result] = await db.execute(
      'INSERT INTO users (name, email, password_hash, role, is_active) VALUES (?, ?, ?, "staf", true)',
      [name, email, passwordHash]
    );

    sendResponse(res, 201, true, 'Registrasi berhasil', { id: result.insertId, name, email, role: 'staf' });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/auth/login', async (req, res) => {
  try {
    const { email, password } = req.body;
    if (!email || !password) {
      return sendResponse(res, 400, false, 'Email dan password wajib diisi');
    }

    const [rows] = await db.execute('SELECT * FROM users WHERE email = ?', [email]);
    if (rows.length === 0) {
      return sendResponse(res, 401, false, 'Email atau password salah');
    }

    const user = rows[0];
    if (!user.is_active) {
      return sendResponse(res, 401, false, 'Akun nonaktif');
    }

    const isMatch = await bcrypt.compare(password, user.password_hash);
    if (!isMatch) {
      return sendResponse(res, 401, false, 'Email atau password salah');
    }

    const accessToken = jwt.sign({ id: user.id, role: user.role }, JWT_SECRET, { expiresIn: '15m' });
    const refreshTokenPlain = crypto.randomBytes(64).toString('hex');
    const refreshTokenHash = crypto.createHash('sha256').update(refreshTokenPlain).digest('hex');

    const expiresAt = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000);
    await db.execute(
      'INSERT INTO refresh_tokens (user_id, token_hash, expires_at) VALUES (?, ?, ?)',
      [user.id, refreshTokenHash, expiresAt]
    );

    sendResponse(res, 200, true, 'Login berhasil', {
      access_token: accessToken,
      refresh_token: refreshTokenPlain,
      user: { id: user.id, name: user.name, email: user.email, role: user.role }
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/auth/refresh', async (req, res) => {
  try {
    const { refresh_token } = req.body;
    if (!refresh_token) {
      return sendResponse(res, 400, false, 'Refresh token wajib disertakan');
    }

    const tokenHash = crypto.createHash('sha256').update(refresh_token).digest('hex');
    const [rows] = await db.execute(
      'SELECT * FROM refresh_tokens WHERE token_hash = ? AND revoked_at IS NULL AND expires_at > NOW()',
      [tokenHash]
    );

    if (rows.length === 0) {
      return sendResponse(res, 401, false, 'Refresh token tidak valid atau sudah kedaluwarsa');
    }

    const rtRecord = rows[0];
    const [userRows] = await db.execute('SELECT id, role, is_active FROM users WHERE id = ?', [rtRecord.user_id]);
    if (userRows.length === 0 || !userRows[0].is_active) {
      return sendResponse(res, 401, false, 'Pengguna tidak aktif atau tidak ditemukan');
    }

    const user = userRows[0];
    const accessToken = jwt.sign({ id: user.id, role: user.role }, JWT_SECRET, { expiresIn: '15m' });

    sendResponse(res, 200, true, 'Token berhasil diperbarui', { access_token: accessToken });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/auth/logout', authenticateToken, async (req, res) => {
  try {
    const { refresh_token } = req.body;
    if (refresh_token) {
      const tokenHash = crypto.createHash('sha256').update(refresh_token).digest('hex');
      await db.execute('UPDATE refresh_tokens SET revoked_at = NOW() WHERE token_hash = ?', [tokenHash]);
    }
    sendResponse(res, 200, true, 'Logout berhasil');
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

// ==================== DASHBOARD ROUTE ====================
app.get('/api/dashboard', authenticateToken, async (req, res) => {
  try {
    const [totalItems] = await db.execute('SELECT COUNT(*) as count FROM items');
    const [totalCategories] = await db.execute('SELECT COUNT(*) as count FROM categories');
    const [totalSuppliers] = await db.execute('SELECT COUNT(*) as count FROM suppliers');

    const [habisRows] = await db.execute('SELECT COUNT(*) as count FROM items WHERE stock = 0');
    const [menipisRows] = await db.execute('SELECT COUNT(*) as count FROM items WHERE stock > 0 AND stock <= min_stock');
    const [amanRows] = await db.execute('SELECT COUNT(*) as count FROM items WHERE stock > min_stock');

    const [lowOrOutItems] = await db.execute(`
      SELECT i.*, c.name as category_name,
      CASE
        WHEN i.stock = 0 THEN 'habis'
        ELSE 'menipis'
      END as stock_status
      FROM items i
      JOIN categories c ON i.category_id = c.id
      WHERE i.stock <= i.min_stock
      ORDER BY i.stock ASC
      LIMIT 10
    `);

    const [recentStockIns] = await db.execute(`
      SELECT si.*, i.name as item_name, u.name as user_name
      FROM stock_ins si
      JOIN items i ON si.item_id = i.id
      JOIN users u ON si.user_id = u.id
      ORDER BY si.date DESC, si.id DESC LIMIT 5
    `);

    const [recentStockOuts] = await db.execute(`
      SELECT so.*, i.name as item_name, u.name as user_name
      FROM stock_outs so
      JOIN items i ON so.item_id = i.id
      JOIN users u ON so.user_id = u.id
      ORDER BY so.date DESC, so.id DESC LIMIT 5
    `);

    sendResponse(res, 200, true, 'Data dashboard berhasil dimuat', {
      summary: {
        total_items: totalItems[0].count,
        total_categories: totalCategories[0].count,
        total_suppliers: totalSuppliers[0].count,
        stock_out_of_stock: habisRows[0].count,
        stock_low: menipisRows[0].count,
        stock_safe: amanRows[0].count
      },
      low_stock_items: lowOrOutItems,
      recent_stock_ins: recentStockIns,
      recent_stock_outs: recentStockOuts
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

// ==================== CATEGORIES ROUTES ====================
app.get('/api/categories', authenticateToken, async (req, res) => {
  try {
    const { search = '', page = 1, limit = 20 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = Math.min(parseInt(limit), 100);
    const offset = (pageNum - 1) * limitNum;

    let query = 'SELECT * FROM categories';
    let countQuery = 'SELECT COUNT(*) as total FROM categories';
    let queryParams = [];
    let countParams = [];

    if (search) {
      query += ' WHERE name LIKE ? OR description LIKE ?';
      countQuery += ' WHERE name LIKE ? OR description LIKE ?';
      const term = `%${search}%`;
      queryParams.push(term, term);
      countParams.push(term, term);
    }

    query += ' ORDER BY id DESC LIMIT ? OFFSET ?';
    queryParams.push(limitNum, offset);

    const [rows] = await db.execute(query, queryParams);
    const [countRows] = await db.execute(countQuery, countParams);

    sendResponse(res, 200, true, 'Daftar kategori berhasil dimuat', rows, {
      page: pageNum,
      limit: limitNum,
      total: countRows[0].total
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.get('/api/categories/:id', authenticateToken, async (req, res) => {
  try {
    const [rows] = await db.execute('SELECT * FROM categories WHERE id = ?', [req.params.id]);
    if (rows.length === 0) {
      return sendResponse(res, 404, false, 'Kategori tidak ditemukan');
    }
    sendResponse(res, 200, true, 'Detail kategori berhasil dimuat', rows[0]);
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/categories', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { name, description } = req.body;
    if (!name) {
      return sendResponse(res, 400, false, 'Nama kategori wajib diisi');
    }

    const [result] = await db.execute('INSERT INTO categories (name, description) VALUES (?, ?)', [name, description || null]);
    sendResponse(res, 201, true, 'Kategori berhasil ditambahkan', { id: result.insertId, name, description });
  } catch (err) {
    if (err.code === 'ER_DUP_ENTRY') {
      return sendResponse(res, 409, false, 'Nama kategori sudah ada');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.put('/api/categories/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { name, description } = req.body;
    if (!name) {
      return sendResponse(res, 400, false, 'Nama kategori wajib diisi');
    }

    const [result] = await db.execute('UPDATE categories SET name = ?, description = ? WHERE id = ?', [name, description || null, req.params.id]);
    if (result.affectedRows === 0) {
      return sendResponse(res, 404, false, 'Kategori tidak ditemukan');
    }

    sendResponse(res, 200, true, 'Kategori berhasil diubah', { id: req.params.id, name, description });
  } catch (err) {
    if (err.code === 'ER_DUP_ENTRY') {
      return sendResponse(res, 409, false, 'Nama kategori sudah ada');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.delete('/api/categories/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const [result] = await db.execute('DELETE FROM categories WHERE id = ?', [req.params.id]);
    if (result.affectedRows === 0) {
      return sendResponse(res, 404, false, 'Kategori tidak ditemukan');
    }
    sendResponse(res, 200, true, 'Kategori berhasil dihapus');
  } catch (err) {
    if (err.code === 'ER_ROW_IS_REFERENCED_2' || err.errno === 1451) {
      return sendResponse(res, 400, false, 'Kategori masih digunakan oleh barang');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

// ==================== SUPPLIERS ROUTES ====================
app.get('/api/suppliers', authenticateToken, async (req, res) => {
  try {
    const { search = '', page = 1, limit = 20 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = Math.min(parseInt(limit), 100);
    const offset = (pageNum - 1) * limitNum;

    let query = 'SELECT * FROM suppliers';
    let countQuery = 'SELECT COUNT(*) as total FROM suppliers';
    let queryParams = [];
    let countParams = [];

    if (search) {
      query += ' WHERE name LIKE ? OR phone LIKE ? OR email LIKE ?';
      countQuery += ' WHERE name LIKE ? OR phone LIKE ? OR email LIKE ?';
      const term = `%${search}%`;
      queryParams.push(term, term, term);
      countParams.push(term, term, term);
    }

    query += ' ORDER BY id DESC LIMIT ? OFFSET ?';
    queryParams.push(limitNum, offset);

    const [rows] = await db.execute(query, queryParams);
    const [countRows] = await db.execute(countQuery, countParams);

    sendResponse(res, 200, true, 'Daftar supplier berhasil dimuat', rows, {
      page: pageNum,
      limit: limitNum,
      total: countRows[0].total
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.get('/api/suppliers/:id', authenticateToken, async (req, res) => {
  try {
    const [rows] = await db.execute('SELECT * FROM suppliers WHERE id = ?', [req.params.id]);
    if (rows.length === 0) {
      return sendResponse(res, 404, false, 'Supplier tidak ditemukan');
    }
    const [items] = await db.execute('SELECT * FROM items WHERE supplier_id = ?', [req.params.id]);
    sendResponse(res, 200, true, 'Detail supplier berhasil dimuat', { ...rows[0], items });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/suppliers', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { name, phone, email, address } = req.body;
    if (!name || !phone) {
      return sendResponse(res, 400, false, 'Nama dan nomor telepon supplier wajib diisi');
    }

    const [result] = await db.execute(
      'INSERT INTO suppliers (name, phone, email, address) VALUES (?, ?, ?, ?)',
      [name, phone, email || null, address || null]
    );
    sendResponse(res, 201, true, 'Supplier berhasil ditambahkan', { id: result.insertId, name, phone, email, address });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.put('/api/suppliers/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { name, phone, email, address } = req.body;
    if (!name || !phone) {
      return sendResponse(res, 400, false, 'Nama dan nomor telepon supplier wajib diisi');
    }

    const [result] = await db.execute(
      'UPDATE suppliers SET name = ?, phone = ?, email = ?, address = ? WHERE id = ?',
      [name, phone, email || null, address || null, req.params.id]
    );
    if (result.affectedRows === 0) {
      return sendResponse(res, 404, false, 'Supplier tidak ditemukan');
    }
    sendResponse(res, 200, true, 'Supplier berhasil diubah');
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.delete('/api/suppliers/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const [result] = await db.execute('DELETE FROM suppliers WHERE id = ?', [req.params.id]);
    if (result.affectedRows === 0) {
      return sendResponse(res, 404, false, 'Supplier tidak ditemukan');
    }
    sendResponse(res, 200, true, 'Supplier berhasil dihapus');
  } catch (err) {
    if (err.code === 'ER_ROW_IS_REFERENCED_2' || err.errno === 1451) {
      return sendResponse(res, 400, false, 'Supplier masih digunakan oleh barang');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

// ==================== ITEMS ROUTES ====================
app.get('/api/items', authenticateToken, async (req, res) => {
  try {
    const { search = '', category_id = '', status = '', page = 1, limit = 20 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = Math.min(parseInt(limit), 100);
    const offset = (pageNum - 1) * limitNum;

    let query = `
      SELECT i.*, c.name as category_name, s.name as supplier_name,
      CASE
        WHEN i.stock = 0 THEN 'habis'
        WHEN i.stock <= i.min_stock THEN 'menipis'
        ELSE 'aman'
      END as stock_status
      FROM items i
      JOIN categories c ON i.category_id = c.id
      JOIN suppliers s ON i.supplier_id = s.id
      WHERE 1=1
    `;
    let countQuery = 'SELECT COUNT(*) as total FROM items i WHERE 1=1';
    let queryParams = [];
    let countParams = [];

    if (search) {
      query += ' AND (i.name LIKE ? OR i.sku LIKE ?)';
      countQuery += ' AND (i.name LIKE ? OR i.sku LIKE ?)';
      const term = `%${search}%`;
      queryParams.push(term, term);
      countParams.push(term, term);
    }

    if (category_id) {
      query += ' AND i.category_id = ?';
      countQuery += ' AND i.category_id = ?';
      queryParams.push(category_id);
      countParams.push(category_id);
    }

    if (status) {
      if (status === 'habis') {
        query += ' AND i.stock = 0';
        countQuery += ' AND i.stock = 0';
      } else if (status === 'menipis') {
        query += ' AND i.stock > 0 AND i.stock <= i.min_stock';
        countQuery += ' AND i.stock > 0 AND i.stock <= i.min_stock';
      } else if (status === 'aman') {
        query += ' AND i.stock > i.min_stock';
        countQuery += ' AND i.stock > i.min_stock';
      }
    }

    query += ' ORDER BY i.id DESC LIMIT ? OFFSET ?';
    queryParams.push(limitNum, offset);

    const [rows] = await db.execute(query, queryParams);
    const [countRows] = await db.execute(countQuery, countParams);

    sendResponse(res, 200, true, 'Daftar barang berhasil dimuat', rows, {
      page: pageNum,
      limit: limitNum,
      total: countRows[0].total
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.get('/api/items/:id', authenticateToken, async (req, res) => {
  try {
    const [rows] = await db.execute(`
      SELECT i.*, c.name as category_name, s.name as supplier_name,
      CASE
        WHEN i.stock = 0 THEN 'habis'
        WHEN i.stock <= i.min_stock THEN 'menipis'
        ELSE 'aman'
      END as stock_status
      FROM items i
      JOIN categories c ON i.category_id = c.id
      JOIN suppliers s ON i.supplier_id = s.id
      WHERE i.id = ?
    `, [req.params.id]);

    if (rows.length === 0) {
      return sendResponse(res, 404, false, 'Barang tidak ditemukan');
    }

    const [stockIns] = await db.execute('SELECT si.*, u.name as user_name FROM stock_ins si JOIN users u ON si.user_id = u.id WHERE si.item_id = ? ORDER BY si.date DESC', [req.params.id]);
    const [stockOuts] = await db.execute('SELECT so.*, u.name as user_name FROM stock_outs so JOIN users u ON so.user_id = u.id WHERE so.item_id = ? ORDER BY so.date DESC', [req.params.id]);

    sendResponse(res, 200, true, 'Detail barang berhasil dimuat', {
      ...rows[0],
      stock_ins: stockIns,
      stock_outs: stockOuts
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/items', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { category_id, supplier_id, sku, name, unit, price, min_stock } = req.body;
    if (!category_id || !supplier_id || !sku || !name || !unit || price === undefined || min_stock === undefined) {
      return sendResponse(res, 400, false, 'Semua field wajib diisi');
    }

    if (!validateUnitQuantity(unit, min_stock)) {
      return sendResponse(res, 400, false, 'Format stok minimum tidak valid untuk satuan tersebut');
    }

    const initialStock = 0.00;

    const [result] = await db.execute(
      'INSERT INTO items (category_id, supplier_id, sku, name, unit, price, stock, min_stock) VALUES (?, ?, ?, ?, ?, ?, ?, ?)',
      [category_id, supplier_id, sku, name, unit, price, initialStock, min_stock]
    );

    sendResponse(res, 201, true, 'Barang berhasil ditambahkan', { id: result.insertId, sku, name, stock: initialStock });
  } catch (err) {
    if (err.code === 'ER_DUP_ENTRY') {
      return sendResponse(res, 409, false, 'SKU barang sudah ada');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.put('/api/items/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { category_id, supplier_id, sku, name, unit, price, min_stock } = req.body;
    if (!category_id || !supplier_id || !sku || !name || !unit || price === undefined || min_stock === undefined) {
      return sendResponse(res, 400, false, 'Semua field wajib diisi');
    }

    if (!validateUnitQuantity(unit, min_stock)) {
      return sendResponse(res, 400, false, 'Format stok minimum tidak valid untuk satuan tersebut');
    }

    const [itemRows] = await db.execute('SELECT unit FROM items WHERE id = ?', [req.params.id]);
    if (itemRows.length === 0) {
      return sendResponse(res, 404, false, 'Barang tidak ditemukan');
    }

    if (itemRows[0].unit !== unit) {
      const [insCheck] = await db.execute('SELECT id FROM stock_ins WHERE item_id = ? LIMIT 1', [req.params.id]);
      const [outsCheck] = await db.execute('SELECT id FROM stock_outs WHERE item_id = ? LIMIT 1', [req.params.id]);
      if (insCheck.length > 0 || outsCheck.length > 0) {
        return sendResponse(res, 400, false, 'Satuan tidak boleh diubah jika barang sudah punya riwayat transaksi');
      }
    }

    const [result] = await db.execute(
      'UPDATE items SET category_id = ?, supplier_id = ?, sku = ?, name = ?, unit = ?, price = ?, min_stock = ? WHERE id = ?',
      [category_id, supplier_id, sku, name, unit, price, min_stock, req.params.id]
    );

    sendResponse(res, 200, true, 'Barang berhasil diubah');
  } catch (err) {
    if (err.code === 'ER_DUP_ENTRY') {
      return sendResponse(res, 409, false, 'SKU barang sudah ada');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.delete('/api/items/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const [result] = await db.execute('DELETE FROM items WHERE id = ?', [req.params.id]);
    if (result.affectedRows === 0) {
      return sendResponse(res, 404, false, 'Barang tidak ditemukan');
    }
    sendResponse(res, 200, true, 'Barang berhasil dihapus');
  } catch (err) {
    if (err.code === 'ER_ROW_IS_REFERENCED_2' || err.errno === 1451) {
      return sendResponse(res, 400, false, 'Barang masih memiliki riwayat transaksi');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

// ==================== STOCK-INS ROUTES ====================
app.get('/api/stock-ins', authenticateToken, async (req, res) => {
  try {
    const search = req.query.search || '';
    const from = req.query.from || req.query.start_date || '';
    const to = req.query.to || req.query.end_date || '';
    const pageNum = parseInt(req.query.page || 1);
    const limitNum = Math.min(parseInt(req.query.limit || 20), 100);
    const offset = (pageNum - 1) * limitNum;

    let query = `
      SELECT si.*, i.name as item_name, i.sku, i.unit, u.name as user_name
      FROM stock_ins si
      JOIN items i ON si.item_id = i.id
      JOIN users u ON si.user_id = u.id
      WHERE 1=1
    `;
    let countQuery = 'SELECT COUNT(*) as total FROM stock_ins si JOIN items i ON si.item_id = i.id WHERE 1=1';
    let queryParams = [];
    let countParams = [];

    if (search) {
      query += ' AND (i.name LIKE ? OR i.sku LIKE ? OR si.note LIKE ?)';
      countQuery += ' AND (i.name LIKE ? OR i.sku LIKE ? OR si.note LIKE ?)';
      const term = `%${search}%`;
      queryParams.push(term, term, term);
      countParams.push(term, term, term);
    }

    if (from) {
      query += ' AND si.date >= ?';
      countQuery += ' AND si.date >= ?';
      queryParams.push(from);
      countParams.push(from);
    }

    if (to) {
      query += ' AND si.date <= ?';
      countQuery += ' AND si.date <= ?';
      queryParams.push(to);
      countParams.push(to);
    }

    query += ' ORDER BY si.date DESC, si.id DESC LIMIT ? OFFSET ?';
    queryParams.push(limitNum, offset);

    const [rows] = await db.execute(query, queryParams);
    const [countRows] = await db.execute(countQuery, countParams);

    sendResponse(res, 200, true, 'Daftar stok masuk berhasil dimuat', rows, {
      page: pageNum,
      limit: limitNum,
      total: countRows[0].total
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/stock-ins', authenticateToken, async (req, res) => {
  const connection = await db.getConnection();
  try {
    const { item_id, quantity, date, note } = req.body;
    if (!item_id || quantity === undefined || !date) {
      return sendResponse(res, 400, false, 'Item ID, quantity, dan date wajib diisi');
    }

    const todayStr = getTodayDateString();
    if (date > todayStr) {
      return sendResponse(res, 400, false, 'Tanggal transaksi tidak boleh di masa depan');
    }

    const qty = parseFloat(quantity);
    if (qty <= 0) {
      return sendResponse(res, 400, false, 'Quantity harus lebih dari 0');
    }

    const [itemRows] = await connection.execute('SELECT unit FROM items WHERE id = ?', [item_id]);
    if (itemRows.length === 0) {
      return sendResponse(res, 404, false, 'Barang tidak ditemukan');
    }

    if (!validateUnitQuantity(itemRows[0].unit, qty)) {
      return sendResponse(res, 400, false, 'Format quantity tidak valid untuk satuan barang tersebut');
    }

    await connection.beginTransaction();

    const [result] = await connection.execute(
      'INSERT INTO stock_ins (item_id, user_id, quantity, date, note) VALUES (?, ?, ?, ?, ?)',
      [item_id, req.user.id, qty, date, note || null]
    );

    await connection.execute(
      'UPDATE items SET stock = stock + ? WHERE id = ?',
      [qty, item_id]
    );

    await connection.commit();
    sendResponse(res, 201, true, 'Transaksi stok masuk berhasil ditambahkan', { id: result.insertId });
  } catch (err) {
    await connection.rollback();
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  } finally {
    connection.release();
  }
});

// ==================== STOCK-OUTS ROUTES ====================
app.get('/api/stock-outs', authenticateToken, async (req, res) => {
  try {
    const search = req.query.search || '';
    const purpose = req.query.purpose || '';
    const from = req.query.from || req.query.start_date || '';
    const to = req.query.to || req.query.end_date || '';
    const pageNum = parseInt(req.query.page || 1);
    const limitNum = Math.min(parseInt(req.query.limit || 20), 100);
    const offset = (pageNum - 1) * limitNum;

    let query = `
      SELECT so.*, i.name as item_name, i.sku, i.unit, u.name as user_name
      FROM stock_outs so
      JOIN items i ON so.item_id = i.id
      JOIN users u ON so.user_id = u.id
      WHERE 1=1
    `;
    let countQuery = 'SELECT COUNT(*) as total FROM stock_outs so JOIN items i ON so.item_id = i.id WHERE 1=1';
    let queryParams = [];
    let countParams = [];

    if (search) {
      query += ' AND (i.name LIKE ? OR i.sku LIKE ? OR so.note LIKE ?)';
      countQuery += ' AND (i.name LIKE ? OR i.sku LIKE ? OR so.note LIKE ?)';
      const term = `%${search}%`;
      queryParams.push(term, term, term);
      countParams.push(term, term, term);
    }

    if (purpose) {
      query += ' AND so.purpose = ?';
      countQuery += ' AND so.purpose = ?';
      queryParams.push(purpose);
      countParams.push(purpose);
    }

    if (from) {
      query += ' AND so.date >= ?';
      countQuery += ' AND so.date >= ?';
      queryParams.push(from);
      countParams.push(from);
    }

    if (to) {
      query += ' AND so.date <= ?';
      countQuery += ' AND so.date <= ?';
      queryParams.push(to);
      countParams.push(to);
    }

    query += ' ORDER BY so.date DESC, so.id DESC LIMIT ? OFFSET ?';
    queryParams.push(limitNum, offset);

    const [rows] = await db.execute(query, queryParams);
    const [countRows] = await db.execute(countQuery, countParams);

    sendResponse(res, 200, true, 'Daftar stok keluar berhasil dimuat', rows, {
      page: pageNum,
      limit: limitNum,
      total: countRows[0].total
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/stock-outs', authenticateToken, async (req, res) => {
  const connection = await db.getConnection();
  try {
    const { item_id, quantity, purpose, date, note } = req.body;
    if (!item_id || quantity === undefined || !purpose || !date) {
      return sentResponse(res, 400, false, 'Semua field wajib diisi');
    }

    const todayStr = getTodayDateString();
    if (date > todayStr) {
      return sendResponse(res, 400, false, 'Tanggal transaksi tidak boleh di masa depan');
    }

    const qty = parseFloat(quantity);
    if (qty <= 0) {
      return sendResponse(res, 400, false, 'Quantity harus lebih dari 0');
    }

    const [itemRows] = await connection.execute('SELECT unit FROM items WHERE id = ?', [item_id]);
    if (itemRows.length === 0) {
      return sendResponse(res, 404, false, 'Barang tidak ditemukan');
    }

    if (!validateUnitQuantity(itemRows[0].unit, qty)) {
      return sendResponse(res, 400, false, 'Format quantity tidak valid untuk satuan barang tersebut');
    }

    await connection.beginTransaction();

    const [updateResult] = await connection.execute(
      'UPDATE items SET stock = stock - ? WHERE id = ? AND stock >= ?',
      [qty, item_id, qty]
    );

    if (updateResult.affectedRows === 0) {
      await connection.rollback();
      return sendResponse(res, 400, false, 'Stok tidak mencukupi');
    }

    const [result] = await connection.execute(
      'INSERT INTO stock_outs (item_id, user_id, quantity, purpose, date, note) VALUES (?, ?, ?, ?, ?, ?)',
      [item_id, req.user.id, qty, purpose, date, note || null]
    );

    await connection.commit();
    sendResponse(res, 201, true, 'Transaksi stok masuk berhasil ditambahkan', { id: result.insertId });
  } catch (err) {
    await connection.rollback();
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  } finally {
    connection.release();
  }
});

// ==================== USERS ROUTES (ADMIN ONLY) ====================
app.get('/api/users', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { search = '', role = '', page = 1, limit = 20 } = req.query;
    const pageNum = parseInt(page);
    const limitNum = Math.min(parseInt(limit), 100);
    const offset = (pageNum - 1) * limitNum;

    let query = 'SELECT id, name, email, role, is_active, created_at FROM users WHERE 1=1';
    let countQuery = 'SELECT COUNT(*) as total FROM users WHERE 1=1';
    let queryParams = [];
    let countParams = [];

    if (search) {
      query += ' AND (name LIKE ? OR email LIKE ?)';
      countQuery += ' AND (name LIKE ? OR email LIKE ?)';
      const term = `%${search}%`;
      queryParams.push(term, term);
      countParams.push(term, term);
    }

    if (role) {
      query += ' AND role = ?';
      countQuery += ' AND role = ?';
      queryParams.push(role);
      countParams.push(role);
    }

    query += ' ORDER BY id DESC LIMIT ? OFFSET ?';
    queryParams.push(limitNum, offset);

    const [rows] = await db.execute(query, queryParams);
    const [countRows] = await db.execute(countQuery, countParams);

    sendResponse(res, 200, true, 'Daftar pengguna berhasil dimuat', rows, {
      page: pageNum,
      limit: limitNum,
      total: countRows[0].total
    });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.post('/api/users', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { name, email, password, role } = req.body;
    if (!name || !email || !password || !role) {
      return sendResponse(res, 400, false, 'Semua field wajib diisi');
    }

    const [existing] = await db.execute('SELECT id FROM users WHERE email = ?', [email]);
    if (existing.length > 0) {
      return sendResponse(res, 409, false, 'Email sudah digunakan');
    }

    const passwordHash = await bcrypt.hash(password, 10);
    const [result] = await db.execute(
      'INSERT INTO users (name, email, password_hash, role, is_active) VALUES (?, ?, ?, ?, true)',
      [name, email, passwordHash, role]
    );

    sendResponse(res, 201, true, 'Pengguna berhasil ditambahkan', { id: result.insertId, name, email, role });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.put('/api/users/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const { role, is_active } = req.body;
    const targetId = parseInt(req.params.id);

    if (targetId === req.user.id && (role && role !== 'admin' || is_active === false)) {
      return sendResponse(res, 400, false, 'Admin tidak boleh menurunkan peran atau menonaktifkan akunnya sendiri');
    }

    let fields = [];
    let params = [];
    if (role !== undefined) {
      fields.push('role = ?');
      params.push(role);
    }
    if (is_active !== undefined) {
      fields.push('is_active = ?');
      params.push(is_active);
    }

    if (fields.length === 0) {
      return sendResponse(res, 400, false, 'Tidak ada data yang diubah');
    }

    params.push(targetId);
    const [result] = await db.execute(`UPDATE users SET ${fields.join(', ')} WHERE id = ?`, params);

    if (result.affectedRows === 0) {
      return sendResponse(res, 404, false, 'Pengguna tidak ditemukan');
    }

    sendResponse(res, 200, true, 'Pengguna berhasil diperbarui');
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.delete('/api/users/:id', authenticateToken, requireAdmin, async (req, res) => {
  try {
    const targetId = parseInt(req.params.id);
    if (targetId === req.user.id) {
      return sendResponse(res, 400, false, 'Admin tidak boleh menghapus akunnya sendiri');
    }

    const [result] = await db.execute('DELETE FROM users WHERE id = ?', [targetId]);
    if (result.affectedRows === 0) {
      return sendResponse(res, 404, false, 'Pengguna tidak ditemukan');
    }
    sendResponse(res, 200, true, 'Pengguna berhasil dihapus');
  } catch (err) {
    if (err.code === 'ER_ROW_IS_REFERENCED_2' || err.errno === 1451) {
      return sendResponse(res, 400, false, 'Pengguna masih memiliki riwayat transaksi');
    }
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

// ==================== REPORTS ROUTES ====================
const handleReportRequest = async (type, queryParams, res) => {
  const from = queryParams.from || queryParams.start_date || '';
  const to = queryParams.to || queryParams.end_date || '';

  let data = [];
  if (type === 'stock' || type === 'valuation') {
    let query = 'SELECT i.*, c.name as category_name, s.name as supplier_name FROM items i JOIN categories c ON i.category_id = c.id LEFT JOIN suppliers s ON i.supplier_id = s.id';
    const [rows] = await db.execute(query);
    data = rows;
  } else if (type === 'stock-in') {
    let query = `
      SELECT si.*, i.name as name, i.name as item_name, i.sku, i.unit, u.name as user_name
      FROM stock_ins si
      JOIN items i ON si.item_id = i.id
      JOIN users u ON si.user_id = u.id
      WHERE 1=1
    `;
    let params = [];
    if (from) {
      query += ' AND si.date >= ?';
      params.push(from);
    }
    if (to) {
      query += ' AND si.date <= ?';
      params.push(to);
    }
    query += ' ORDER BY si.date DESC';
    const [rows] = await db.execute(query, params);
    data = rows;
  } else if (type === 'stock-out') {
    let query = `
      SELECT so.*, i.name as name, i.name as item_name, i.sku, i.unit, u.name as user_name
      FROM stock_outs so
      JOIN items i ON so.item_id = i.id
      JOIN users u ON so.user_id = u.id
      WHERE 1=1
    `;
    let params = [];
    if (from) {
      query += ' AND so.date >= ?';
      params.push(from);
    }
    if (to) {
      query += ' AND so.date <= ?';
      params.push(to);
    }
    query += ' ORDER BY so.date DESC';
    const [rows] = await db.execute(query, params);
    data = rows;
  } else {
    return sendResponse(res, 400, false, 'Jenis laporan tidak valid');
  }

  sendResponse(res, 200, true, `Laporan ${type} berhasil dimuat`, {
    report_type: type,
    start_date: from || null,
    end_date: to || null,
    items: data
  });
};

app.get('/api/reports', authenticateToken, async (req, res) => {
  try {
    const type = req.query.type || 'stock';
    await handleReportRequest(type, req.query, res);
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.get('/api/reports/:type', authenticateToken, async (req, res) => {
  try {
    const { type } = req.params;
    await handleReportRequest(type, req.query, res);
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server', err);
  }
});

// ==================== PROFILE ROUTES ====================
app.get('/api/profile', authenticateToken, async (req, res) => {
  sendResponse(res, 200, true, 'Profil berhasil dimuat', req.user);
});

app.put('/api/profile', authenticateToken, async (req, res) => {
  try {
    const { name } = req.body;
    if (!name) {
      return sendResponse(res, 400, false, 'Nama wajib diisi');
    }

    await db.execute('UPDATE users SET name = ? WHERE id = ?', [name, req.user.id]);
    sendResponse(res, 200, true, 'Profil berhasil diubah', { id: req.user.id, name, email: req.user.email, role: req.user.role });
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

app.put('/api/profile/password', authenticateToken, async (req, res) => {
  try {
    let { old_password, new_password } = req.body;
    if (!old_password || !new_password) {
      return sendResponse(res, 400, false, 'Password lama dan password baru wajib diisi');
    }

    const [rows] = await db.execute('SELECT password_hash FROM users WHERE id = ?', [req.user.id]);
    const isMatch = await bcrypt.compare(old_password, rows[0].password_hash);
    if (!isMatch) {
      return sendResponse(res, 400, false, 'Password lama salah');
    }

    const newHash = await bcrypt.hash(new_password, 10);
    await db.execute('UPDATE users SET password_hash = ? WHERE id = ?', [newHash, req.user.id]);

    sendResponse(res, 200, true, 'Password berhasil diubah');
  } catch (err) {
    console.error(err);
    sendResponse(res, 500, false, 'Terjadi kesalahan pada server');
  }
});

// Start server
app.listen(PORT, () => {
  console.log(`UMKM StokKu Backend running on port ${PORT}`);
});
