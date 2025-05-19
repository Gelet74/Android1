package com.example.prueba4.modelo

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import kotlinx.serialization.SerialName

@Entity(tableName = "Mangas")
data class MangaBBDD(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val autor: String,
    val precio: Double,
    val cantidad: Int,
    val agotado: Boolean

)

