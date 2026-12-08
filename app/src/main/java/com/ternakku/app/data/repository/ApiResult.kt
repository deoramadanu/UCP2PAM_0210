package com.ternakku.app.data.repository

import com.google.gson.Gson
import com.ternakku.app.data.model.ApiErrorResponse
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val message: String? = null) : ApiResult<T>()
    data class Error(
        val message: String,
        val statusCode: Int? = null,
        val isUnauthorized: Boolean = false
    ) : ApiResult<Nothing>()
}

object ErrorParser {
    private val gson = Gson()

    fun <T> parseHttpError(response: Response<T>): ApiResult.Error {
        val code = response.code()
        val rawBody = response.errorBody()?.string()
        val parsedMessage = try {
            if (!rawBody.isNullOrBlank()) {
                val err = gson.fromJson(rawBody, ApiErrorResponse::class.java)
                err.message ?: err.errors?.firstOrNull()?.msg
            } else null
        } catch (_: Exception) {
            null
        }

        val fallback = when (code) {
            400 -> "Data yang dikirim tidak valid"
            401 -> "Sesi tidak valid atau telah berakhir. Silakan login kembali"
            403 -> "Akses ditolak. Token tidak terotorisasi"
            404 -> "Data tidak ditemukan"
            409 -> "Data sudah terdaftar"
            in 500..599 -> "Terjadi gangguan pada server backend"
            else -> "Gagal memproses permintaan (HTTP $code)"
        }

        return ApiResult.Error(
            message = parsedMessage ?: fallback,
            statusCode = code,
            isUnauthorized = (code == 401 || code == 403)
        )
    }

    fun parseException(e: Throwable): ApiResult.Error {
        val msg = when (e) {
            is SocketTimeoutException -> "Koneksi timeout. Pastikan backend Express & MySQL sedang berjalan."
            is ConnectException -> "Tidak dapat terhubung ke server. Cek apakah backend berjalan di port 3000 & IP server sudah benar."
            is IOException -> "Gagal terhubung ke jaringan: ${e.localizedMessage ?: "Periksa koneksi Anda"}"
            else -> e.localizedMessage ?: "Terjadi kesalahan tidak terduga"
        }
        return ApiResult.Error(message = msg)
    }
}
