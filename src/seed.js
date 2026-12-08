require('dotenv').config();
const bcrypt = require('bcrypt');
const { db } = require('./models');

async function seed() {
  try {
    await db.sequelize.authenticate();
    await db.sequelize.sync();

    const existingDemo = await db.Account.findOne({ where: { email: 'admin@ternakku.com' } });
    if (!existingDemo) {
      const hashedPassword = await bcrypt.hash('password123', 10);
      await db.Account.create({
        username: 'admin_ternak',
        email: 'admin@ternakku.com',
        password: hashedPassword
      });
      console.log('Seeded demo user: admin@ternakku.com / password123');
    } else {
      console.log('Demo user already exists: admin@ternakku.com');
    }

    const hewanCount = await db.Hewan.count();
    if (hewanCount === 0) {
      await db.Hewan.bulkCreate([
        {
          nama: 'Sapi Limousin Super',
          jenis: 'Sapi',
          tanggal_lahir: '2024-03-15',
          harga: 24500000,
          status: 'tersedia'
        },
        {
          nama: 'Kambing Etawa Unggul',
          jenis: 'Kambing',
          tanggal_lahir: '2025-01-10',
          harga: 3750000,
          status: 'tersedia'
        },
        {
          nama: 'Domba Garut Jantan',
          jenis: 'Domba',
          tanggal_lahir: '2024-11-20',
          harga: 4200000,
          status: 'terjual'
        },
        {
          nama: 'Sapi Brahman Cross',
          jenis: 'Sapi',
          tanggal_lahir: '2024-07-02',
          harga: 21000000,
          status: 'tersedia'
        },
        {
          nama: 'Ayam Kampung Organik (Paket 10 Ekor)',
          jenis: 'Unggas',
          tanggal_lahir: '2026-06-05',
          harga: 850000,
          status: 'tersedia'
        }
      ]);
      console.log('Seeded 5 sample hewan records.');
    } else {
      console.log(`Hewan table already has ${hewanCount} records.`);
    }

    process.exit(0);
  } catch (err) {
    console.error('Seed error:', err);
    process.exit(1);
  }
}

seed();
