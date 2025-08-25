package com.example.simarropop.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query
import retrofit2.http.Url

interface UsuarioApi {

    @GET("inicioSession")
    suspend fun login(
        @Query("correo") correo: String,
        @Query("contrasenya") contrasenya: String
    ): Response<User>

    @GET("inicioSession")
    suspend fun login2(
        @Query("correo") correo: String,
        @Query("contrasenya") contrasenya: String
    ): Response<UsuarioResponseDto>


    @POST("registrar")
    suspend fun register(
        @Body usuarioRequest: User
    ): Response<User>

    @GET
    suspend fun listarUsuarioID(@Url url: String): Response<User>


    @POST("hacerPremium")
    suspend fun hacerPremium(
        @Query("correo") correo: String,
    ): Response<String>

    @PUT("modificarUsuario")
    suspend fun updateUser(
        @Body usuarioRequest: User
    ): Response<User>





}