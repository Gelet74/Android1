package com.example.prueba4.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.prueba4.R
import com.example.prueba4.datos.DrawerMenu
import com.example.prueba4.modelo.MangaBBDD
import com.example.prueba4.pantallas.PantallaActualizar
import com.example.prueba4.pantallas.PantallaInicio
import com.example.prueba4.pantallas.PantallaInsertar
import kotlinx.coroutines.launch
import androidx.compose.material3.DrawerState
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale


// 🛠 Enum para gestionar las pantallas
enum class Pantallas(@StringRes val titulo: Int) {
    Inicio(titulo = R.string.inicio),
    Insertar(titulo = R.string.Insertar),
    Actualizar(titulo = R.string.Actualizar)
}

val menu = arrayOf(
    DrawerMenu(Icons.Filled.Face, Pantallas.Inicio.titulo, Pantallas.Inicio.name),
    DrawerMenu(Icons.Filled.Settings, Pantallas.Insertar.titulo, Pantallas.Insertar.name),
    DrawerMenu(Icons.Filled.Info, Pantallas.Actualizar.titulo, Pantallas.Actualizar.name)
    )

@Composable
fun MangaApp(
    viewModel: MangaViewModel = viewModel(factory = MangaViewModel.Factory),
    navController: NavHostController = rememberNavController(),
) {
    // 🔹 Detecta la pantalla actual
    val pilaRetroceso by navController.currentBackStackEntryAsState()
    val pantallaActual = Pantallas.valueOf(
        pilaRetroceso?.destination?.route ?: Pantallas.Inicio.name
    )

    // 🔹 Manejo del menú lateral
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier
                    .width(280.dp) // ✅ Ajusta el ancho del menú para que no sobrepase
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                DrawerContent(
                    menu = menu,
                    pantallaActual = pantallaActual
                ) { ruta ->
                    coroutineScope.launch { drawerState.close() }
                    navController.navigate(ruta)
                }
            }
        },
        modifier = Modifier.fillMaxSize() // ✅ Para que cubra toda la pantalla correctamente
    ) {

        //Contenido de la pantalla principal
        Scaffold(
            topBar = {
                AppTopBar(
                    pantallaActual = pantallaActual,
                    drawerState = drawerState,
                    puedeNavegarAtras = navController.previousBackStackEntry != null,
                    onNavegarAtras = { navController.navigateUp() }
                )
            },
            content = { innerPadding ->
                val uiState = viewModel.mangasUIState

                NavHost(
                    navController = navController,
                    startDestination = Pantallas.Inicio.name,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    // 🔹 Pantalla de inicio
                    composable(route = Pantallas.Inicio.name) {
                        PantallaInicio(
                            appUIState = uiState,
                            onMangasObtenidos = { viewModel.obtenerMangasJSON() },
                            onMangaEliminado = { viewModel.eliminarMangaJSON(it) },
                            onMangaPulsado = {
                                viewModel.actualizarMangaPulsado(it)
                                navController.navigate(Pantallas.Actualizar.name)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // 🔹 Pantalla de inserción
                    composable(route = Pantallas.Insertar.name) {
                        PantallaInsertar(
                            onInsertarPulsado = {
                                val nuevoManga = MangaBBDD(
                                    id = 0,
                                    nombre = it.nombre,
                                    autor = it.autor,
                                    precio = it.precio,
                                    cantidad = it.cantidad,
                                    agotado = it.agotado
                                )
                                viewModel.insertarMangaBBDD(nuevoManga)
                                navController.popBackStack(Pantallas.Inicio.name, inclusive = false)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    // 🔹 Pantalla de actualización
                    composable(route = Pantallas.Actualizar.name) {
                        PantallaActualizar(
                            mangaJSON = viewModel.mangaJSONPulsado,
                            onMangaActualizado = {
                                viewModel.actualizarMangaJSON(it.id, it)
                                navController.popBackStack(Pantallas.Inicio.name, inclusive = false)
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        )
    }
}
@Composable
private fun DrawerContent(
    menu: Array<DrawerMenu>,
    pantallaActual: Pantallas,
    onMenuClick: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ){
            Image(
                modifier = Modifier.size(150.dp),
                imageVector = Icons.Filled.AccountCircle,
                contentScale = ContentScale.Crop,
                contentDescription = null)
        }
        Spacer(modifier = Modifier.height(12.dp))
        menu.forEach {
            NavigationDrawerItem(
                label = { Text(text = stringResource(id = it.titulo)) },
                icon = { Icon(imageVector = it.icono, contentDescription = null) },
                selected = it.titulo == pantallaActual.titulo,
                onClick = { onMenuClick(it.ruta) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    pantallaActual: Pantallas,
    drawerState: DrawerState?,  // ✅ Sin definir como tipo genérico
    puedeNavegarAtras: Boolean,
    onNavegarAtras: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    TopAppBar(
        title = { Text(text = stringResource(id = pantallaActual.titulo)) },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        navigationIcon = {
            if (drawerState != null) {
                IconButton(
                    onClick = {
                        coroutineScope.launch {
                            drawerState.open()
                        }
                    }) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = stringResource(R.string.atras))
                }
            }
        },
        modifier = modifier
    )
}
