package edu.pe.cibertec.libromundo.model

enum class Descuento(val porcentaje: Int) {
    NINGUNO(0),
    DIEZ(10),
    QUINCE(15),
    VEINTE(20);

    companion object {

        fun fromCantidad(cantidad: Int): Descuento {
            return when {
                cantidad in 1..2 -> NINGUNO
                cantidad in 3..5 -> DIEZ
                cantidad in 6..10 -> QUINCE
                cantidad >= 11 -> VEINTE
                else -> NINGUNO
            }
        }
    }
}