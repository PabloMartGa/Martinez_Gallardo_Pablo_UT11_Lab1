package com.isengard.archivos_minas_tirith

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton: Retrofit se crea una sola vez
object RetrofitClient {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val api: MinasTirithApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Gson pasa el JSON a data class
            .build()
            .create(MinasTirithApi::class.java)
    }
}