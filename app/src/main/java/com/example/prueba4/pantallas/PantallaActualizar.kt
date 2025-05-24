package com.example.prueba4.pantallas

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.prueba4.modelo.MangaJSON

@Composable
fun PantallaActualizar(
    mangaJSON: MangaJSON,
    onMangaActualizado: (MangaJSON) -> Unit,
    modifier: Modifier = Modifier
) {
    // 🛠 Inicializamos los valores con los datos actuales del manga para que no estén vacíos
    var nombre by remember { mutableStateOf(mangaJSON.nombre) }
    var autor by remember { mutableStateOf(mangaJSON.autor) }
    var genero by remember { mutableStateOf(mangaJSON.genero.joinToString(",")) } // Convertimos la lista a String
    var precio by remember { mutableStateOf(mangaJSON.precio.toString()) }
    var cantidad by remember { mutableStateOf(mangaJSON.stock.toString()) }
    var agotado by remember { mutableStateOf(mangaJSON.agotado) } // Estado de disponibilidad

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(16.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // 🛠 ID es un campo no editable, solo mostramos su valor
        TextField(
            value = mangaJSON.id,
            label = { Text(text = "ID") },
            onValueChange = {},
            enabled = false
        )

        Spacer(Modifier.height(16.dp))

        TextField(
            value = nombre,
            label = { Text(text = "Nombre") },
            onValueChange = { nombre = it })

        Spacer(Modifier.height(16.dp))

        TextField(
            value = autor,
            label = { Text(text = "Autor") },
            onValueChange = { autor = it })

        Spacer(Modifier.height(16.dp))

        TextField(
            value = genero,
            label = { Text(text = "Género (separado por comas)") },
            onValueChange = { genero = it }) // 🛠 Aquí el usuario introduce el género como String

        Spacer(Modifier.height(16.dp))

        TextField(
            value = precio,
            label = { Text(text = "Precio") },
            onValueChange = { precio = it },// 🛠 Validaremos después que sea un número válido
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            //textStyle = TextStyle(Color.Red, fontWeight = FontWeight.Bold)
            )

        Spacer(Modifier.height(16.dp))

        TextField(
            value = cantidad,
            label = { Text(text = "Cantidad") },
            onValueChange = { cantidad = it }, // 🛠 También validaremos que sea un número
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            //textStyle = TextStyle(Color.Red, fontWeight = FontWeight.Bold)
            )

        Spacer(Modifier.height(16.dp))

        // 🛠 Agregamos un Switch para permitir al usuario cambiar el estado de "agotado"
        Text(text = "¿Está agotado?")
        Switch(
            checked = agotado,
            onCheckedChange = { agotado = it }
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                // Validar que los campos no estén vacíos
                if (nombre.isEmpty() || autor.isEmpty() || genero.isEmpty() || precio.isEmpty() || cantidad.isEmpty()) {
                    println("❌ Error: Todos los campos deben estar llenos.")
                    return@Button // Si falta algún dato, no actualizamos
                }

                // Validamos que `precio` y `cantidad` sean números válidos
                val precioFinal = precio.toDoubleOrNull()
                val cantidadFinal = cantidad.toIntOrNull()

                if (precioFinal == null || cantidadFinal == null) {
                    println("❌ Error: Precio y cantidad deben ser números válidos.")
                    return@Button
                }

                // Convertimos `género` de String a Lista de Strings
                val listaGenero = genero.split(",").map { it.trim() }

                // Creamos el nuevo objeto actualizado
                val mangaJSONActualizado = MangaJSON(
                    id = mangaJSON.id,
                    nombre = nombre,
                    autor = autor,
                    genero = listaGenero,
                    precio = precioFinal,
                    stock = cantidadFinal,
                    agotado = agotado
                )

                // Se envía el manga actualizado
                onMangaActualizado(mangaJSONActualizado)
            }
        ) {
            Text(text = "Actualizar")
        }

    }
}
