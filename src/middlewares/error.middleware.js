const errorHandler = (err, req, res, next) => {
  if (err instanceof SyntaxError && err.status === 400 && 'body' in err) {
    return res.status(400).json({
      success: false,
      message: 'Format JSON pada request body tidak valid'
    });
  }

  if (err.name === 'SequelizeValidationError') {
    const errors = err.errors.map((e) => ({ field: e.path, msg: e.message }));
    return res.status(400).json({
      success: false,
      message: errors[0]?.msg || 'Validasi data gagal',
      errors
    });
  }

  if (err.name === 'SequelizeUniqueConstraintError') {
    const field = err.errors?.[0]?.path || 'data';
    return res.status(409).json({
      success: false,
      message: `${field} sudah terdaftar`
    });
  }

  if (err.name === 'SequelizeDatabaseError') {
    return res.status(400).json({
      success: false,
      message: 'Kesalahan format data pada database'
    });
  }

  const statusCode = err.statusCode || 500;
  const response = {
    success: false,
    message: err.message || 'Terjadi kesalahan pada server'
  };

  if (err.errors) {
    response.errors = err.errors;
  }

  return res.status(statusCode).json(response);
};

module.exports = errorHandler;
