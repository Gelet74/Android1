package com.example.prueba4.datos

import com.example.prueba4.conexion.ServicioApi
import com.example.prueba4.dao.InventarioDao
import com.example.prueba4.modelo.MangaBBDD
import com.example.prueba4.modelo.MangaJSON

interface RepositorioJSON {
    suspend fun obtenerMangas(): List<MangaJSON>
    suspend fun insertarManga(mangaJSON: MangaJSON): MangaJSON
    suspend fun actualizarManga(id: String, mangaJSON: MangaJSON): MangaJSON
    suspend fun eliminarManga(id: String): MangaJSON
}

class ConexionRepositorioJSON(
    private val servicioApi: ServicioApi
) : RepositorioJSON {
    override suspend fun obtenerMangas(): List<MangaJSON> = servicioApi.obtenerMangas()
    override suspend fun insertarManga(mangaJSON: MangaJSON): MangaJSON = servicioApi.insertarManga(mangaJSON)
    override suspend fun actualizarManga(id: String, mangaJSON: MangaJSON): MangaJSON =
        servicioApi.actualizarManga(id, mangaJSON)

    override suspend fun eliminarManga(id: String): MangaJSON = servicioApi.eliminarManga(id)
}

interface RepositorioBBDD {
    suspend fun  obtenerManga(id: Int):MangaBBDD
    suspend fun obtenerTodosMangas(): List<MangaBBDD>
    suspend fun insertar(mangaBBDD: MangaBBDD)
    suspend fun actualizar(mangaBBDD: MangaBBDD)
    suspend fun eliminar(mangaBBDD: MangaBBDD)

}

class ConexionRepositorioBBDD(
    private val inventarioDao: InventarioDao
) : RepositorioBBDD {
    override suspend fun obtenerManga(id: Int): MangaBBDD = inventarioDao.obtenerManga(id)
    override suspend fun obtenerTodosMangas(): List<MangaBBDD> = inventarioDao.obtenerTodosMangas()
    override suspend fun insertar(mangaBBDD: MangaBBDD) = inventarioDao.insertar(mangaBBDD)
    override suspend fun actualizar(mangaBBDD: MangaBBDD) = inventarioDao.actualizar(mangaBBDD)
    override suspend fun eliminar(mangaBBDD: MangaBBDD) = inventarioDao.eliminar(mangaBBDD)

}