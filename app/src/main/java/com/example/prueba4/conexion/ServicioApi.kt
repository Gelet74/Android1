package com.example.prueba4.conexion

import com.example.prueba4.modelo.MangaJSON
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ServicioApi {
    @GET("mangas")
    suspend fun obtenerMangas(): List<MangaJSON>

    @POST("mangas")
    suspend fun insertarManga(
        @Body mangaJSON: MangaJSON
    ): MangaJSON

    @PUT("mangas/{id}")
    suspend fun actualizarManga(
        @Path("id") id:String,
        @Body mangaJSON: MangaJSON
    ): MangaJSON

    @DELETE("mangas/{id}")
    suspend fun eliminarManga(
        @Path("id") id:String
    ): MangaJSON
}