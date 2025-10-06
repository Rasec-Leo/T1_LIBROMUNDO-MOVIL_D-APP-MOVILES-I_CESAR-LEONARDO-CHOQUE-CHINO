package edu.pe.cibertec.libromundo.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import edu.pe.cibertec.libromundo.model.Libro
import edu.pe.cibertec.libromundo.utils.Constantes
import edu.pe.cibertec.libromundo.model.Descuento
import androidx.compose.runtime.mutableDoubleStateOf

class CarritoViewModel : ViewModel() {

    // Lista de libros (estado observable)
    val libros = mutableStateListOf<Libro>()

    // Totales y color del badge / snackbar
    var subtotal by mutableDoubleStateOf(0.0)
        private set

    var descuento by mutableDoubleStateOf(0.0)
        private set

    var porcentajeDescuento by mutableStateOf(0)
        private set

    var total by mutableDoubleStateOf(0.0)
        private set

    var badgeColor by mutableStateOf(Constantes.COLOR_GRIS)
        private set

    // Estado para permitir FAB (Mostrar Resumen). Se habilita al presionar CALCULAR.
    var resumenHabilitado by mutableStateOf(false)
        private set

    var totalLibros by mutableStateOf(0)
        private set

    fun agregarLibro(libro: Libro) {
        libros.add(libro)

    }

    fun eliminarLibro(libro: Libro) {
        libros.remove(libro)
        recalcularTotales()
    }

    fun limpiarCarrito() {
        libros.clear()
        subtotal = 0.0
        descuento = 0.0
        total = 0.0
        badgeColor = Constantes.COLOR_GRIS
        resumenHabilitado = false
    }

    /**
     * Calcula totales y aplica descuento según la tabla (usa model.Descuento).
     * También habilita/deshabilita el FAB de resumen.
     */
    fun calcularTotal() {
        subtotal = libros.sumOf { it.subtotal }
        totalLibros = libros.sumOf { it.cantidad }

        val nivel = Descuento.fromCantidad(totalLibros)
        porcentajeDescuento = nivel.porcentaje

        descuento = subtotal * (porcentajeDescuento / 100.0)
        total = subtotal - descuento

        // Color del badge lo mantiene Constantes (UI)
        badgeColor = when (nivel) {
            Descuento.NINGUNO -> Constantes.COLOR_GRIS
            Descuento.DIEZ -> Constantes.COLOR_VERDE
            Descuento.QUINCE -> Constantes.COLOR_AZUL
            Descuento.VEINTE -> Constantes.COLOR_DORADO
        }

        // Habilitar el FAB solo después de que el usuario presione CALCULAR
        resumenHabilitado = libros.isNotEmpty()
    }

    /**
     * Recalcula subtotal y descuento en base a la cantidad actual.
     * Nota: no habilita el FAB — el FAB solo se activa en calcularTotal()
     */
    private fun recalcularTotales() {
        subtotal = libros.sumOf { it.subtotal }
        val totalLibros = libros.sumOf { it.cantidad }

        val nivel = Descuento.fromCantidad(totalLibros)
        porcentajeDescuento = nivel.porcentaje

        descuento = subtotal * (porcentajeDescuento / 100.0)
        total = subtotal - descuento

        badgeColor = when (nivel) {
            Descuento.NINGUNO -> Constantes.COLOR_GRIS
            Descuento.DIEZ -> Constantes.COLOR_VERDE
            Descuento.QUINCE -> Constantes.COLOR_AZUL
            Descuento.VEINTE -> Constantes.COLOR_DORADO
        }

        // resumenHabilitado se mantiene como estaba (requiere calcularTotal para activarlo)
        resumenHabilitado = resumenHabilitado && libros.isNotEmpty()
    }
}