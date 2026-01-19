package com.example.prueba4.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.network.HttpException
import com.example.prueba4.MangaAplicacion
import com.example.prueba4.datos.RepositorioBBDD
import com.example.prueba4.datos.RepositorioJSON
import com.example.prueba4.modelo.MangaBBDD
import com.example.prueba4.modelo.MangaJSON
import kotlinx.coroutines.launch
import java.io.IOException
//Para actualizar JSON
//Para insertar BBDD
sealed interface MangasUIState {
    //JSON
    data class ObtenerExitoJSON(val mangases: List<MangaJSON>) : MangasUIState
    data class CrearExitoJSON(val mangaJSON: MangaJSON) : MangasUIState
    data class ActualizarExitoJSON(val mangaJSON: MangaJSON) : MangasUIState
    data class EliminarExitoJSON(val id: String) : MangasUIState
    //BBDD
    data class ObtenerExitoTodosBBDD(val mangaBBDD: List<MangaBBDD>) : MangasUIState
    data class  ObtenerExitoBBDD(val mangaBBDD: MangaBBDD):MangasUIState

    object CrearExitoBBDD: MangasUIState
    object ActualizarExito: MangasUIState
    object Error : MangasUIState
    object Cargando : MangasUIState
}

class MangaViewModel(
    private val repositorioJSON: RepositorioJSON,
    private val repositorioBBDD: RepositorioBBDD) : ViewModel() {

    var mangasUIState: MangasUIState by mutableStateOf(MangasUIState.Cargando)
        private set
    //JSON
    var mangaJSONPulsado: MangaJSON by mutableStateOf(MangaJSON("", "", "", listOf(), 0.0, 0, false))
        private set
    //BBDD
    var mangaBBDDPulsado: MangaBBDD by mutableStateOf(MangaBBDD(0, "", "", 0.0, 0, false))
        private set
    //JSON
    fun actualizarMangaPulsado(mangaJSON: MangaJSON) {
        mangaJSONPulsado = mangaJSON
    }
    //BBDD
    fun actualizarMangaPulsado(mangaBBDD: MangaBBDD) {
        mangaBBDDPulsado = mangaBBDD
    }

    init {
        obtenerMangasJSON()
        //obtenerMangasBBDD()
    }

    fun obtenerMangasJSON() {
        viewModelScope.launch {
            mangasUIState = MangasUIState.Cargando
            try {
                val listaMangas = repositorioJSON.obtenerMangas()
                println("📚 Mangas recibidos: ${listaMangas.size}")

                if (listaMangas.isEmpty()) {
                    println("⚠️ La lista de mangas está vacía, verifica la API.")
                    mangasUIState = MangasUIState.Error
                } else {
                    println("✅ Mangas obtenidos correctamente.")
                    mangasUIState = MangasUIState.ObtenerExitoJSON(listaMangas)
                }
            } catch (e: Exception) {
                println("❌ Error al obtener mangas: ${e.message}")
                mangasUIState = MangasUIState.Error
            }
        }
    }
//    fun insertarMangaJSON(mangaJSON: MangaJSON) {
//        viewModelScope.launch {
//            mangasUIState = MangasUIState.Cargando
//            mangasUIState = try {
//                val mangaInsertado = repositorioJSON.insertarManga(mangaJSON)
//                MangasUIState.CrearExitoJSON(mangaInsertado)
//            } catch (e: IOException) {
//                MangasUIState.Error
//            } catch (e: HttpException) {
//                MangasUIState.Error
//            }
//        }
//    }
    fun actualizarMangaJSON(id: String, mangaJSON: MangaJSON) {
        viewModelScope.launch {
            mangasUIState = MangasUIState.Cargando
            mangasUIState = try {
                val mangaActualizado = repositorioJSON.actualizarManga(id = id, mangaJSON = mangaJSON)
                MangasUIState.ActualizarExitoJSON(mangaActualizado) // 🛠 Se actualiza solo en JSON            } catch (e: IOException) {
            } catch (e: IOException) {
                MangasUIState.Error
            } catch (e: HttpException) {
                MangasUIState.Error
            }
        }
    }
    fun eliminarMangaJSON(id: String) {
        viewModelScope.launch {
            mangasUIState = MangasUIState.Cargando
            mangasUIState = try {
                repositorioJSON.eliminarManga(id)
                MangasUIState.EliminarExitoJSON(id)
            } catch (e: IOException) {
                MangasUIState.Error
            } catch (e: HttpException) {
                MangasUIState.Error
            }
        }
    }

    fun obtenerMangasBBDD() {
        viewModelScope.launch {
            mangasUIState = MangasUIState.Cargando
            try {
                val lista = repositorioBBDD.obtenerTodosMangas()
                mangasUIState = MangasUIState.ObtenerExitoTodosBBDD(lista)
            } catch (e: Exception) {
                mangasUIState = MangasUIState.Error
            }
        }
    }

    fun obtenerMangaBBDD(id:Int) {
        viewModelScope.launch {
            mangasUIState = MangasUIState.Cargando
            try {
                val lista = repositorioBBDD.obtenerManga(id)
                mangaBBDDPulsado = lista
                mangasUIState = MangasUIState.ObtenerExitoBBDD(lista)
            } catch (e: Exception) {
                mangasUIState = MangasUIState.Error
            }
        }
    }


    fun insertarMangaBBDD(mangaBBDD: MangaBBDD) {
        viewModelScope.launch {
            mangasUIState = MangasUIState.Cargando
            try {
                repositorioBBDD.insertar(mangaBBDD) // 🛠 Usando Room en lugar de API
                mangasUIState = MangasUIState.CrearExitoBBDD
            } catch (e: Exception) {
                MangasUIState.Error
            }
        }
    }
//    fun actualizarMangaBBDD(mangaBBDD: MangaBBDD) {
//        viewModelScope.launch {
//            mangasUIState = MangasUIState.Cargando
//            try {
//                repositorioBBDD.actualizar(mangaBBDD) // 🛠 Usando Room en lugar de API
//                MangasUIState.ActualizarExito
//            } catch (e: Exception) {
//                MangasUIState.Error
//            }
//        }
//    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacion = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MangaAplicacion)
                val repositorioJSON = aplicacion.contenedor.repositorioJSON
                val repositorioBBDD = aplicacion.contenedor.repositorioBBDD // 🛠 Agregado
                MangaViewModel(repositorioJSON, repositorioBBDD) // 🛠 Se pasan ambos repositorios
            }
        }
    }
}