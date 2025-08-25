package com.example.simarropop.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

interface ArticuloApi {

    @GET("listarArticulo")
    suspend fun listarArticulos(): Response<List<Articulo>>

    @GET
    suspend fun listarArticulosUsuario(@Url url: String): Response<List<ArticuloResponseDto>>


    @DELETE
    suspend fun elimarArticulo(@Url url: String): Response<Void>




    @POST("registrarArticulo")
    suspend fun registrarArticulo(
        @Body articuloRequestDto: ArticuloRequestDto
    ): Response<Articulo>




}