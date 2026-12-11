package com.isengard.archivos_minas_tirith

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface MinasTirithApi {

    // GET https://jsonplaceholder.typicode.com/users/{id}
    @GET("users/{id}")
    suspend fun obtenerExplorador(@Path("id") id: Int): Response<ExploradorDto>
}