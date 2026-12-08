package com.ternakku.app.data.remote

import com.ternakku.app.data.model.DeleteResponse
import com.ternakku.app.data.model.HewanListResponse
import com.ternakku.app.data.model.HewanRequest
import com.ternakku.app.data.model.HewanSingleResponse
import com.ternakku.app.data.model.LoginRequest
import com.ternakku.app.data.model.LoginResponse
import com.ternakku.app.data.model.ProfileResponse
import com.ternakku.app.data.model.RegisterRequest
import com.ternakku.app.data.model.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TernakApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @GET("api/v1/auth/me")
    suspend fun getProfile(): Response<ProfileResponse>

    @GET("api/v1/hewan")
    suspend fun getAllHewan(
        @Query("search") search: String? = null,
        @Query("status") status: String? = null
    ): Response<HewanListResponse>

    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<HewanSingleResponse>

    @POST("api/v1/hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<HewanSingleResponse>

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<HewanSingleResponse>

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<DeleteResponse>
}
