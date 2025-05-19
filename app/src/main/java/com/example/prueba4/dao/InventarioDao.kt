package com.example.prueba4.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.prueba4.modelo.MangaBBDD
@Dao
interface InventarioDao {
    @Query("SELECT * from Mangas WHERE id = :id")
    suspend fun  obtenerManga(id: Int): MangaBBDD

    @Query("SELECT * from Mangas ORDER BY nombre ASC")
    suspend fun obtenerTodosMangas(): List<MangaBBDD>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertar(mangaBBDD: MangaBBDD)

    @Update
    suspend fun actualizar(mangaBBDD: MangaBBDD)

    @Delete
    suspend fun eliminar(mangaBBDD: MangaBBDD)

}