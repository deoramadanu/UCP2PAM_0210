package com.ternakku.app.data.repository

import com.ternakku.app.data.model.HewanDto
import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.data.remote.RetrofitClient

class HewanRepository(private val retrofitClient: RetrofitClient) {

    suspend fun getAllHewan(search: String? = null, status: String? = null): ApiResult<List<HewanDto>> {
        return try {
            val cleanSearch = search?.trim()?.ifBlank { null }
            val cleanStatus = status?.takeIf { it == "tersedia" || it == "terjual" }
            val response = retrofitClient.getService().getAllHewan(
                search = cleanSearch,
                status = cleanStatus
            )
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                ApiResult.Success(body.data, body.message)
            } else {
                ErrorParser.parseHttpError(response)
            }
        } catch (e: Exception) {
            ErrorParser.parseException(e)
        }
    }

    suspend fun getHewanById(id: Int): ApiResult<HewanDto> {
        return try {
            val response = retrofitClient.getService().getHewanById(id)
            if (response.isSuccessful && response.body()?.data != null) {
                val body = response.body()!!
                ApiResult.Success(body.data!!, body.message)
            } else {
                ErrorParser.parseHttpError(response)
            }
        } catch (e: Exception) {
            ErrorParser.parseException(e)
        }
    }

    suspend fun createHewan(request: HewanRequest): ApiResult<HewanDto> {
        return try {
            val response = retrofitClient.getService().createHewan(request)
            if (response.isSuccessful && response.body()?.data != null) {
                val body = response.body()!!
                ApiResult.Success(body.data!!, body.message)
            } else {
                ErrorParser.parseHttpError(response)
            }
        } catch (e: Exception) {
            ErrorParser.parseException(e)
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): ApiResult<HewanDto> {
        return try {
            val response = retrofitClient.getService().updateHewan(id, request)
            if (response.isSuccessful && response.body()?.data != null) {
                val body = response.body()!!
                ApiResult.Success(body.data!!, body.message)
            } else {
                ErrorParser.parseHttpError(response)
            }
        } catch (e: Exception) {
            ErrorParser.parseException(e)
        }
    }

    suspend fun deleteHewan(id: Int): ApiResult<String> {
        return try {
            val response = retrofitClient.getService().deleteHewan(id)
            if (response.isSuccessful) {
                val msg = response.body()?.message ?: "Data hewan berhasil dihapus"
                ApiResult.Success(msg, msg)
            } else {
                ErrorParser.parseHttpError(response)
            }
        } catch (e: Exception) {
            ErrorParser.parseException(e)
        }
    }
}
