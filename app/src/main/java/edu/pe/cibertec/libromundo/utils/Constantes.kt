package edu.pe.cibertec.libromundo.utils

import androidx.compose.ui.graphics.Color
import java.math.BigDecimal

object Constantes {
    val COLOR_GRIS = Color(0xFF9E9E9E)
    val COLOR_VERDE = Color(0xFF4CAF50)
    val COLOR_AZUL = Color(0xFF2196F3)
    val COLOR_DORADO = Color(0xFFFFC107)

    fun obtenerDescuentoPorCantidad(cantidad: Int): Pair<Int, Color> {
        return when {
            cantidad in 1..2 -> 0 to COLOR_GRIS
            cantidad in 3..5 -> 10 to COLOR_VERDE
            cantidad in 6..10 -> 15 to COLOR_AZUL
            cantidad >= 11 -> 20 to COLOR_DORADO
            else -> 0 to COLOR_GRIS
        }
    }

    fun formatoSoles(value: Double): String {
        return String.format("S/. %.2f", value)
    }
}