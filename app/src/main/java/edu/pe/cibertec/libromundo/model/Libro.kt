package edu.pe.cibertec.libromundo.model

data class Libro(
    val titulo: String,
    val precioUnitario: Double,
    val cantidad: Int,
    val categoria: String,
    val subtotal: Double = precioUnitario * cantidad
)