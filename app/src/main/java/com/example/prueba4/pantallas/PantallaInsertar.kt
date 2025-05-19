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
import com.example.prueba4.modelo.MangaBBDD

@Composable
fun PantallaInsertar(
    onInsertarPulsado: (MangaBBDD) -> Unit, // 🛠 Ahora inserta en la BBDD
    modifier: Modifier = Modifier
) {
    var nombre by remember { mutableStateOf("") }
    var autor by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var agotado by remember { mutableStateOf(false) } // 🛠 Se define como estado

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.padding(16.dp) // 🛠 Agrega un padding para mejor distribución
    ) {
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
            onValueChange = { genero = it }) // 🛠 Se transformará en lista después

        Spacer(Modifier.height(16.dp))

        TextField(
            value = precio,
            label = { Text(text = "Precio") },
            onValueChange = { precio = it }, // 🛠 También validaremos que sea un número
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            //textStyle = TextStyle(Color.Red, fontWeight = FontWeight.Bold)
        )

        Spacer(Modifier.height(16.dp))

        TextField(
            value = cantidad,
            onValueChange = { cantidad = it }, // 🛠 También validaremos que sea un número
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            //textStyle = TextStyle(Color.Red, fontWeight = FontWeight.Bold)
        )

        Spacer(Modifier.height(16.dp))

        // 🛠 Switch para permitir que el usuario seleccione si el manga está agotado
        Text(text = "¿Está agotado?")
        Switch(
            checked = agotado,
            onCheckedChange = { agotado = it }
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                // 🛠 Validamos que precio y cantidad sean números válidos antes de insertar
                val precioFinal = precio.toDoubleOrNull()
                val cantidadFinal = cantidad.toIntOrNull()

                if (nombre.isBlank() || autor.isBlank() || precioFinal == null || cantidadFinal == null) {
                    println("❌ Error: Todos los campos deben estar completos y el precio/cantidad deben ser números válidos.")
                    return@Button // 🛠 Detenemos la ejecución si hay datos inválidos
                }

                val listaGenero = genero.split(",").map { it.trim() }

                // 🛠 Creamos un objeto `MangaBBDD` en lugar de `MangaJSON`
                val nuevoManga = MangaBBDD(
                    id = 0, // 🛠 La BBDD generará un ID automáticamente
                    nombre = nombre,
                    autor = autor,
                    precio = precioFinal,
                    cantidad = cantidadFinal,
                    agotado = agotado // 🛠 Se usa el valor seleccionado en el Switch
                )

                println("📥 Insertando manga en la BBDD: $nuevoManga")
                onInsertarPulsado(nuevoManga)
            }) {
            Text(text = "Insertar")
        }
    }
}
