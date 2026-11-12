const jwt = require('jsonwebtoken');
const db = require('../db');

const authenticateToken = async (req, res, next) => {
  const authHeader = req.headers['authorization'];
  const token = authHeader && authHeader.split(' ')[1];

  if (!token) {
    return res.status(401).json({
      success: false,
      message: 'Access token tidak ditemukan',
      data: null,
      meta: null
    });
  }

  try {
    const decoded = jwt.verify(token, process.env.JWT_SECRET || 'stokku_super_secret_jwt_key_2026');

    // Backend verifies role & is_active directly from database on every protected endpoint (SRS requirement)
    const [rows] = await db.execute('SELECT id, name, email, role, is_active FROM users WHERE id = ?', [decoded.id]);
    if (rows.length === 0) {
      return res.status(401).json({
        success: false,
        message: 'Pengguna tidak ditemukan',
        data: null,
        meta: null
      });
    }

    const user = rows[0];
    if (!user.is_active) {
      return res.status(401).json({
        success: false,
        message: 'Akun nonaktif',
        data: null,
        meta: null
      });
    }

    req.user = user;
    next();
  } catch (err) {
    return res.status(401).json({
      success: false,
      message: 'Access token tidak valid atau kedaluwarsa',
      data: null,
      meta: null
    });
  }
};

const requireAdmin = (req, res, next) => {
  if (req.user && req.user.role === 'admin') {
    next();
  } else {
    return res.status(403).json({
      success: false,
      message: 'Anda tidak memiliki akses',
      data: null,
      meta: null
    });
  }
};

module.exports = { authenticateToken, requireAdmin };
