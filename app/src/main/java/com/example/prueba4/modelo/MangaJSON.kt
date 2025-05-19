package com.example.prueba4.modelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MangaJSON(
    @SerialName(value = "id")
    val id: String = "",
    @SerialName(value = "nombre")
    val nombre: String,
    @SerialName(value = "autor")
    val autor: String,
    @SerialName(value = "genero")
    val genero: List<String>,
    @SerialName(value = "precio")
    val precio: Double,
    @SerialName(value = "stock")
    val cantidad: Int,
    @SerialName(value = "agotado")
    val agotado: Boolean,
//    @SerialName(value = "imagen")
//    val imagen: String = ""
)