package com.cinemania.data.database

import com.cinemania.data.model.CreateUserRequest
import com.cinemania.data.model.Movie
import com.cinemania.data.model.User
import com.cinemania.data.model.UpdateUserRequest
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import retrofit2.http.Path
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

interface ApiService {
    @GET("api/users")
    suspend fun getUsers(): List<User>

    @POST("api/users")
    suspend fun createUser(@Body body: CreateUserRequest): User

    // Usar query parameter ?id=... en lugar de path
    @PUT("api/users")
    suspend fun updateUser(@Query("id") id: String, @Body body: UpdateUserRequest): User

    @GET("api/movies")
    suspend fun getMovies(): List<Movie>

    @GET("api/movies/{id}")
    suspend fun getMovie(@Path("id") id: String): Movie
}

object ApiClient {
    private const val BASE_URL = "https://project-7iuso.vercel.app/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttp = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    // Crear instancia de Moshi con soporte para clases de datos de Kotlin
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ApiService::class.java)
}