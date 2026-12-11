package com.isengard.archivos_minas_tirith

import com.google.gson.annotations.SerializedName

// Datos de un explorador (viene de /users/{id})
data class ExploradorDto(
    val id: Int,
    @SerializedName("name") val nombre: String,
    @SerializedName("username") val alias: String,
    @SerializedName("email") val correo: String,
    @SerializedName("address") val direccion: DireccionDto,
    @SerializedName("company") val fortaleza: FortalezaDto
)

// Objeto anidado "address" (solo necesito la ciudad)
data class DireccionDto(
    @SerializedName("city") val ciudad: String
)

// Objeto anidado "company" (solo necesito el nombre)
data class FortalezaDto(
    @SerializedName("name") val nombre: String
)