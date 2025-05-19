package com.example.prueba4.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.prueba4.R
import com.example.prueba4.modelo.MangaBBDD
import com.example.prueba4.modelo.MangaJSON
import com.example.prueba4.pantallas.PantallaActualizar
import com.example.prueba4.pantallas.PantallaInicio
import com.example.prueba4.pantallas.PantallaInsertar
import kotlinx.coroutines.CoroutineScope

// 🛠 Enum para gestionar las pantallas
enum class Pantallas(@StringRes val titulo: Int) {
    Inicio(titulo = R.string.inicio),
    Insertar(titulo = R.string.Insertar),
    Actualizar(titulo = R.string.Actualizar)
}

//val menu = arrayOf(
//    DrawerMenu(Icons.Filled.Face, Pantallas.Inicio.titulo, Pantallas.Inicio.name),
//    DrawerMenu(Icons.Filled.Settings, Pantallas.Insertar.titulo, Pantallas.Insertar.name),
//    DrawerMenu(Icons.Filled.Info, Pantallas.Actualizar.titulo, Pantallas.Actualizar.name)
//    )

@Composable
fun MangaApp(
    viewModel: MangaViewModel = viewModel(factory = MangaViewModel.Factory),
    navController: NavHostController = rememberNavController(),
//    //Para crear la corutina y así poder abrir y cerrar el NavigationDrawer
//    coroutineScope: CoroutineScope = rememberCoroutineScope(),
//    //Para pasarle el estado actual(abierto o cerrado)al navigation drawer
//    drawableState: DrawerState = rememberDrawerState(initialValue = DrawerValue.Closed),
) {
    val pilaRetroceso by navController.currentBackStackEntryAsState()

    val pantallaActual = Pantallas.valueOf(
        pilaRetroceso?.destination?.route ?: Pantallas.Inicio.name
    )

    Scaffold(
        topBar = {
            AppTopBar(
                pantallaActual = pantallaActual,
                puedeNavegarAtras = navController.previousBackStackEntry != null,
                onNavegarAtras = { navController.navigateUp() }
            )
        },

        floatingActionButton = {
            if (pantallaActual == Pantallas.Inicio) {
                FloatingActionButton(onClick = { navController.navigate(route = Pantallas.Insertar.name) }) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.Insertar)
                    )
                }
            }
        },

        content = { innerPadding ->
            val uiState = viewModel.mangasUIState

            NavHost(
                navController = navController,
                startDestination = Pantallas.Inicio.name,
                modifier = Modifier.padding(innerPadding)
            ) {
                // 📌 Pantalla de inicio: Muestra la lista de mangas desde JSON
                composable(route = Pantallas.Inicio.name) {
                    PantallaInicio(
                        appUIState = uiState,
                        onMangasObtenidos = { viewModel.obtenerMangasJSON() }, // ✅ Mantiene la carga desde la API
                        onMangaEliminado = { viewModel.eliminarMangaJSON(it) }, // ✅ Eliminación solo en JSON
                        onMangaPulsado = {
                            viewModel.actualizarMangaPulsado(it) // ✅ Guarda el manga antes de actualizar
                            navController.navigate(Pantallas.Actualizar.name)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 📌 Pantalla de inserción: Ahora usa `MangaBBDD` en lugar de `MangaJSON`
                composable(route = Pantallas.Insertar.name) {
                    PantallaInsertar(
                        onInsertarPulsado = {
                            val nuevoManga = MangaBBDD(
                                id = 0, // ✅ La base de datos generará el ID automáticamente
                                nombre = it.nombre,
                                autor = it.autor,
                                precio = it.precio,
                                cantidad = it.cantidad,
                                agotado = it.agotado
                            )
                            viewModel.insertarMangaBBDD(nuevoManga) // ✅ Inserción en Room Database
                            navController.popBackStack(Pantallas.Inicio.name, inclusive = false)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 📌 Pantalla de actualización: Modifica los datos en JSON
                composable(route = Pantallas.Actualizar.name) {
                    PantallaActualizar(
                        mangaJSON = viewModel.mangaJSONPulsado,
                        onMangaActualizado = {
                            viewModel.actualizarMangaJSON(it.id, it) // ✅ La actualización solo ocurre en la API
                            navController.popBackStack(Pantallas.Inicio.name, inclusive = false)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    )
}

// 📌 Barra superior de navegación
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    pantallaActual: Pantallas,
    puedeNavegarAtras: Boolean,
    onNavegarAtras: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(text = stringResource(id = pantallaActual.titulo)) },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        navigationIcon = {
            if (puedeNavegarAtras) {
                IconButton(onClick = onNavegarAtras) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.atras)
                    )
                }
            }
        },
        modifier = modifier
    )
}
