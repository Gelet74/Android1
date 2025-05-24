package com.example.prueba4.pantallas

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.prueba4.R
import com.example.prueba4.modelo.MangaJSON
import com.example.prueba4.ui.MangasUIState

@Composable
fun PantallaInicio(
    appUIState: MangasUIState,
    onMangasObtenidos: () -> Unit,
    onMangaPulsado: (MangaJSON) -> Unit,
    onMangaEliminado: (String) -> Unit,
    modifier: Modifier = Modifier
) {

    when (appUIState) {
        is MangasUIState.Cargando -> PantallaCargando(modifier = modifier)
        is MangasUIState.Error -> PantallaError(modifier = modifier)
        is MangasUIState.ObtenerExitoJSON -> {
            println("🎉 Mostrando lista con ${appUIState.mangases.size} mangas")
            PantallaListaMangas(
                lista = appUIState.mangases,
                onMangaPulsado = onMangaPulsado,
                onMangaEliminado = onMangaEliminado,
                modifier = modifier.fillMaxWidth()
            )
        }
        is MangasUIState.CrearExitoBBDD -> onMangasObtenidos()
        is MangasUIState.ActualizarExitoJSON -> onMangasObtenidos()
        is MangasUIState.EliminarExitoJSON -> onMangasObtenidos()

        // 🛠 Agrega cualquier otro estado faltante de `MangasUIState`
        is MangasUIState.ObtenerExitoBBDD -> {
            println("🎉 Mostrando lista de mangas desde BBDD")
            PantallaListaMangas(
                lista = listOf(), // 🛠 Debes pasar la lista correcta desde BBDD
                onMangaPulsado = onMangaPulsado,
                onMangaEliminado = onMangaEliminado,
                modifier = modifier.fillMaxWidth()
            )
        }

        else -> println("⚠️ Estado inesperado: $appUIState") // 🛠 Captura cualquier otro estado no manejado
    }

}

@Composable
fun PantallaCargando(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(200.dp),
        painter = painterResource(R.drawable.cargando),
        contentDescription = stringResource(R.string.cargando)
    )
}

@Composable
fun PantallaError(modifier: Modifier = Modifier) {
    Image(
        modifier = modifier.size(200.dp),
        painter = painterResource(R.drawable.error),
        contentDescription = stringResource(R.string.error)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PantallaListaMangas(
    lista: List<MangaJSON>,
    onMangaPulsado: (MangaJSON) -> Unit,
    onMangaEliminado: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    //Para poner el alert al eliminar
    var mangaAEliminar by remember { mutableStateOf<MangaJSON?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize() // 🛠 Esto evita espacios innecesarios y mejora la distribución
            .padding(8.dp)
    ) {
        items(lista) { manga ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .combinedClickable(
                        onClick = { onMangaPulsado(manga) },
                        //modificamos esta linea
                        onLongClick = { mangaAEliminar = manga }
                    ), // 📌 Al hacer long click, mostramos el diálogo
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                ) {
                    // IMAGEN IMAGINARIA PARA UN FUTURO
                    Column(
                        modifier = Modifier
                            .size(80.dp)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = manga.nombre,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        //String nombre
                        Text(
                            text = "Nombre: ${manga.nombre}",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        //String autor
                        Text(
                            //text = manga.autor,
                            text = "Autor: ${manga.autor}",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                        //Lista genero

                        Text(
                            text = "Géneros:",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        // 📌 Mostrar lista completa de géneros
                        //esta lista saldría en vertical
//                        manga.genero.forEach { genero ->
//                            Text(
//                                text = genero,
//                                fontSize = 14.sp,
//                                fontStyle = FontStyle.Italic,
//                                color = Color.Gray
//                            )
//                        }
                        // 📌 Mostrar géneros en horizontal con `Row`
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            manga.genero.forEach { genero ->
                                Text(
                                    text = genero,
                                    fontSize = 14.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(end = 8.dp) // Espacio entre géneros
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "${manga.precio}€")

                            Text(
                                text = "Stock: ${manga.stock}",
                                fontSize = 16.sp
                            )

                            Text(
                                text = if (manga.agotado) "AGOTADO" else "DISPONIBLE",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (manga.agotado) Color.Red else Color.Green
                            )
                        }
                    }
                }
            }
        }
    }

    // 🔹 Muestra el AlertDialog si hay un manga seleccionado para eliminar
    if (mangaAEliminar != null) {
        AlertDialog(
            onDismissRequest = { mangaAEliminar = null },
            title = { Text("Confirmación") },
            text = { Text("¿Estás seguro de que quieres eliminar ${mangaAEliminar!!.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    onMangaEliminado(mangaAEliminar!!.id)
                    mangaAEliminar = null
                }) {
                    Text("Sí")
                }
            },
            dismissButton = {
                TextButton(onClick = { mangaAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

