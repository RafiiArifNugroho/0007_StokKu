require('dotenv').config();
const mysql = require('mysql2/promise');
const bcrypt = require('bcrypt');

const dbConfig = {
  host: process.env.DB_HOST || 'localhost',
  port: process.env.DB_PORT || 3306,
  user: process.env.DB_USER || 'root',
  password: process.env.DB_PASSWORD || '',
  database: process.env.DB_NAME || 'stokku_db',
  multipleStatements: true
};

async function seed() {
  let connection;
  try {
    connection = await mysql.createConnection(dbConfig);
    console.log('Connected to MySQL database.');

    await connection.query('SET FOREIGN_KEY_CHECKS = 0;');
    await connection.query('TRUNCATE TABLE refresh_tokens;');
    await connection.query('TRUNCATE TABLE stock_outs;');
    await connection.query('TRUNCATE TABLE stock_ins;');
    await connection.query('TRUNCATE TABLE items;');
    await connection.query('TRUNCATE TABLE suppliers;');
    await connection.query('TRUNCATE TABLE categories;');
    await connection.query('TRUNCATE TABLE users;');
    await connection.query('SET FOREIGN_KEY_CHECKS = 1;');
    console.log('Tables truncated successfully.');

    const saltRounds = 10;
    const adminPasswordHash = await bcrypt.hash('admin123', saltRounds);
    const stafPasswordHash = await bcrypt.hash('staf123', saltRounds);

    await connection.execute(
      `INSERT INTO users (name, email, password_hash, role, is_active) VALUES
       (?, ?, ?, 'admin', true),
       (?, ?, ?, 'staf', true)`,
      [
        'Administrator StokKu', 'admin@stokku.com', adminPasswordHash,
        'Staf Toko', 'staf@stokku.com', stafPasswordHash
      ]
    );
    console.log('Seeded users (Admin & Staf).');

    await connection.execute(
      `INSERT INTO categories (name, description) VALUES
       ('Beras & Biji-bijian', 'Berbagai jenis beras dan biji-bijian pokok'),
       ('Minyak & Lemak', 'Minyak goreng curah dan kemasan'),
       ('Gula & Pemanis', 'Gula pasir dan pemanis lainnya'),
       ('Tepung', 'Tepung terigu, tapioka, dan beras'),
       ('Telur & Protein', 'Telur ayam dan produk protein harian'),
       ('Rokok', 'Produk tembakau dan rokok')`
    );
    console.log('Seeded categories.');

    await connection.execute(
      `INSERT INTO suppliers (name, phone, email, address) VALUES
       ('UD Sumber Makmur', '081234567890', 'sumbermakmur@gmail.com', 'Jl. Raya Sembako No. 10, Yogyakarta'),
       ('Toko Grosir Berkah', '089876543210', 'grosirberkah@yahoo.com', 'Pasar Beringharjo Kios 45, Yogyakarta')`
    );
    console.log('Seeded suppliers.');

    await connection.execute(
      `INSERT INTO items (category_id, supplier_id, sku, name, unit, price, stock, min_stock) VALUES
       (1, 1, 'BRS-ROJ-01', 'Beras Rojolele Premium', 'kg', 14500.00, 50.00, 10.00),
       (1, 2, 'BRS-SET-02', 'Beras Setra Ramos', 'kg', 13000.00, 5.00, 15.00),
       (2, 1, 'MNK-CRH-01', 'Minyak Goreng Curah', 'liter', 15500.00, 25.50, 5.00),
       (3, 1, 'GLA-PSR-01', 'Gula Pasir Kristal', 'sak', 16000.00, 20.00, 5.00),
       (4, 2, 'TPG-SGT-01', 'Tepung Terigu Segitiga Biru', 'dus', 11000.00, 10.00, 3.00),
       (5, 2, 'TLR-AYM-01', 'Telur Ayam Ras', 'butir', 2000.00, 120.00, 30.00),
       (6, 1, 'ROK-MLB-01', 'Rokok Marlboro Merah', 'pack', 35000.00, 15.00, 3.00)`
    );
    console.log('Seeded items (curah, kemasan & rokok).');

    const [users] = await connection.execute('SELECT id FROM users WHERE role = "admin" LIMIT 1');
    const adminId = users[0].id;

    const today = new Date().toISOString().split('T')[0];
    const stockInsData = [
      [1, adminId, 50.00, today, 'Kulakan awal Beras Rojolele'],
      [2, adminId, 20.00, today, 'Kulakan awal Beras Setra Ramos'],
      [3, adminId, 30.00, today, 'Kulakan Minyak Goreng Curah'],
      [4, adminId, 20.00, today, 'Kulakan Gula Pasir'],
      [5, adminId, 10.00, today, 'Kulakan Tepung Terigu'],
      [6, adminId, 150.00, today, 'Kulakan Telur Ayam Ras'],
      [7, adminId, 15.00, today, 'Kulakan Rokok Marlboro']
    ];

    for (const si of stockInsData) {
      await connection.execute(
        `INSERT INTO stock_ins (item_id, user_id, quantity, date, note) VALUES (?, ?, ?, ?, ?)`,
        si
      );
    }
    console.log('Seeded stock_ins transactions.');

    const stockOutsData = [
      [2, adminId, 15.00, 'penjualan', today, 'Penjualan grosir ke warung tetangga'],
      [3, adminId, 4.50, 'penjualan', today, 'Penjualan eceran minyak curah'],
      [6, adminId, 30.00, 'rusak_kedaluwarsa', today, 'Telur pecah saat bongkar muatan']
    ];

    for (const so of stockOutsData) {
      await connection.execute(
        `INSERT INTO stock_outs (item_id, user_id, quantity, purpose, date, note) VALUES (?, ?, ?, ?, ?, ?)`,
        so
      );
    }
    console.log('Seeded stock_outs transactions.');

    console.log('Database seeding completed successfully!');
  } catch (error) {
    console.error('Error seeding database:', error);
    process.exit(1);
  } finally {
    if (connection) await connection.end();
  }
}

seed();