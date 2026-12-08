const { body } = require('express-validator');

exports.createHewan = [
  body('nama')
    .trim()
    .notEmpty().withMessage('Nama hewan wajib diisi'),
  body('jenis')
    .trim()
    .notEmpty().withMessage('Jenis hewan wajib diisi'),
  body('harga')
    .notEmpty().withMessage('Harga wajib diisi')
    .isInt({ gt: 0 }).withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD' }).withMessage('Format tanggal lahir harus YYYY-MM-DD'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];

exports.updateHewan = [
  body('nama')
    .optional()
    .trim()
    .notEmpty().withMessage('Nama hewan tidak boleh kosong'),
  body('jenis')
    .optional()
    .trim()
    .notEmpty().withMessage('Jenis hewan tidak boleh kosong'),
  body('harga')
    .optional()
    .isInt({ gt: 0 }).withMessage('Harga harus berupa angka lebih dari 0'),
  body('tanggal_lahir')
    .optional({ values: 'falsy' })
    .isDate({ format: 'YYYY-MM-DD' }).withMessage('Format tanggal lahir harus YYYY-MM-DD'),
  body('status')
    .optional()
    .isIn(['tersedia', 'terjual']).withMessage('Status harus tersedia atau terjual'),
];