package com.example.prueba4

import android.app.Application
import com.example.prueba4.datos.ContenedorApp
import com.example.prueba4.datos.MangasContenedorApp

class MangaAplicacion : Application() {
    lateinit var contenedor: ContenedorApp
    override fun onCreate() {
        super.onCreate()
        contenedor = MangasContenedorApp(this) // 🛠 Se pasa `this` como `context`    }
    }
}