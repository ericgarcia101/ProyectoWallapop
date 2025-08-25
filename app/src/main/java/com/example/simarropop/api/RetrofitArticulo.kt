package com.example.simarropop.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitArticulo {
    private const val BASE_URL = "http://98.66.180.204:8080/ProyectoABP/articulos/"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: ArticuloApi by lazy {
        retrofit.create(ArticuloApi::class.java)
    }
}