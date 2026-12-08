const { db } = require('../models');
const { Op } = require('sequelize');
const bcrypt = require('bcrypt');
const jwt = require('jsonwebtoken');
const AppError = require('../utils/AppError');

class AuthService {
  static async register(data) {
    const t = await db.sequelize.transaction();

    try {
      const normalizedEmail = data.email.trim().toLowerCase();
      const trimmedUsername = data.username.trim();

      const existingUser = await db.Account.findOne({
        where: {
          [Op.or]: [
            { email: normalizedEmail },
            { username: trimmedUsername }
          ]
        },
        transaction: t,
        lock: true
      });

      if (existingUser) {
        if (existingUser.email === normalizedEmail) {
          throw new AppError('Email sudah digunakan', 409);
        }
        if (existingUser.username === trimmedUsername) {
          throw new AppError('Username sudah digunakan', 409);
        }
      }

      const hashedPassword = await bcrypt.hash(data.password, 10);

      const user = await db.Account.create({
        username: trimmedUsername,
        email: normalizedEmail,
        password: hashedPassword
      }, { transaction: t });

      await t.commit();

      const userJson = user.toJSON();
      delete userJson.password;
      return userJson;

    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async login(email, password) {
    const normalizedEmail = email.trim().toLowerCase();
    const user = await db.Account.findOne({ where: { email: normalizedEmail } });
    if (!user) throw new AppError('User tidak ditemukan', 401);

    const isMatch = await bcrypt.compare(password, user.password);
    if (!isMatch) throw new AppError('Password salah', 401);

    const token = jwt.sign(
      { id: user.id, username: user.username, email: user.email },
      process.env.JWT_SECRET,
      { expiresIn: '1d' }
    );

    return { token, user: { id: user.id, username: user.username, email: user.email } };
  }

  static async getProfile(userId) {
    const user = await db.Account.findByPk(userId, {
      attributes: ['id', 'username', 'email', 'createdAt']
    });
    if (!user) throw new AppError('User tidak ditemukan', 404);
    return user;
  }
}

module.exports = AuthService;