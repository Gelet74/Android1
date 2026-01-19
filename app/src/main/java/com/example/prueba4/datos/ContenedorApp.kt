package com.example.prueba4.datos

import android.content.Context
import com.example.prueba4.conexion.InventarioBaseDatos
import com.example.prueba4.conexion.ServicioApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit

interface ContenedorApp {
    val repositorioJSON : RepositorioJSON
    val repositorioBBDD: RepositorioBBDD // 🛠 Agregado
}

class MangasContenedorApp (private val context: Context): ContenedorApp{
    private val baseUrl = "http://192.168.0.28:3000/"

    private val json = Json { ignoreUnknownKeys = true }

    private val retrofit = Retrofit.Builder()
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(baseUrl)
        .build()

    private val servicioRetrofit: ServicioApi by lazy {
        retrofit.create(ServicioApi::class.java)
    }

    override val repositorioJSON : RepositorioJSON by lazy {
        ConexionRepositorioJSON(servicioRetrofit)
    }

    override val repositorioBBDD: RepositorioBBDD by lazy {
        ConexionRepositorioBBDD(InventarioBaseDatos.obtenerBaseDatos(context).inventarioDao())
    }
}