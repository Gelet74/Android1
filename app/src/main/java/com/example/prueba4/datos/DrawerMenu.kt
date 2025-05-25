package com.example.prueba4.datos

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
//Desplegable lateral
data class DrawerMenu(
    val icono: ImageVector,
    @StringRes val titulo: Int,
    val ruta: String
)