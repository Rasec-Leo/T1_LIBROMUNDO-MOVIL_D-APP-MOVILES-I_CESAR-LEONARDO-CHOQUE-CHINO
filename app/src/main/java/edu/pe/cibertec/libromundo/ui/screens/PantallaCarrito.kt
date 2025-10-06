package edu.pe.cibertec.libromundo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.pe.cibertec.libromundo.model.Libro
import edu.pe.cibertec.libromundo.ui.components.CampoTexto
import edu.pe.cibertec.libromundo.ui.components.DropdownCategoria
import edu.pe.cibertec.libromundo.ui.components.TarjetaLibro
import edu.pe.cibertec.libromundo.utils.Constantes
import edu.pe.cibertec.libromundo.viewmodel.CarritoViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaCarrito(
    viewModel: CarritoViewModel = viewModel()
) {
    var titulo by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }

    var alertMessage by remember { mutableStateOf("") }
    var showAlert by remember { mutableStateOf(false) }

    var mostrarConfirmLimpiar by remember { mutableStateOf(false) }
    var libroAEliminar by remember { mutableStateOf<Libro?>(null) }
    var mostrarConfirmEliminar by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    var lastSnackbarColor by remember { mutableStateOf(Constantes.COLOR_GRIS) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("LibroMundo - Carrito") }) },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) { data ->
            Snackbar(snackbarData = data, containerColor = lastSnackbarColor)
        } },
        floatingActionButton = {
            if (viewModel.resumenHabilitado) {
                FloatingActionButton(onClick = {
                    val subtotal = viewModel.subtotal
                    val descuento = viewModel.descuento
                    val total = viewModel.total
                    val porcentaje = viewModel.porcentajeDescuento

                    val mensaje = buildString {
                        append("📘 Resumen del carrito\n")
                        append("Subtotal: ${Constantes.formatoSoles(subtotal)}\n")
                        append("Descuento: ${Constantes.formatoSoles(descuento)} ($porcentaje%)\n")
                        append("Total a pagar: ${Constantes.formatoSoles(total)}")
                    }
                    scope.launch {
                        lastSnackbarColor = viewModel.badgeColor
                        snackbarHostState.showSnackbar(mensaje, duration = SnackbarDuration.Long)
                    }
                }) {
                    Icon(Icons.Default.Book, contentDescription = "Mostrar resumen")
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Formulario
            CampoTexto(value = titulo, onValueChange = { titulo = it }, label = "Título del Libro")
            Spacer(modifier = Modifier.height(8.dp))
            CampoTexto(value = precio, onValueChange = { precio = it }, label = "Precio unitario")
            Spacer(modifier = Modifier.height(8.dp))
            CampoTexto(value = cantidad, onValueChange = { cantidad = it }, label = "Cantidad")
            Spacer(modifier = Modifier.height(8.dp))
            DropdownCategoria(selected = categoria, onSelectedChange = { categoria = it })

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (titulo.isBlank()) {
                            alertMessage = "Debe ingresar el título del libro"
                            showAlert = true
                            return@Button
                        }
                        val precioNum = precio.toDoubleOrNull()
                        val cantNum = cantidad.toIntOrNull()
                        if (precioNum == null || precioNum <= 0.0) {
                            alertMessage = "El precio debe ser mayor a 0"
                            showAlert = true
                            return@Button
                        }
                        if (cantNum == null || cantNum <= 0) {
                            alertMessage = "La cantidad debe ser mayor a 0"
                            showAlert = true
                            return@Button
                        }
                        if (categoria.isBlank()) {
                            alertMessage = "Debe seleccionar una categoría"
                            showAlert = true
                            return@Button
                        }

                        val libro = Libro(
                            titulo = titulo.trim(),
                            precioUnitario = precioNum,
                            cantidad = cantNum,
                            categoria = categoria
                        )
                        viewModel.agregarLibro(libro)

                        scope.launch {
                            lastSnackbarColor = Constantes.COLOR_VERDE
                            snackbarHostState.showSnackbar("Libro agregado al carrito", duration = SnackbarDuration.Short)
                        }

                        titulo = ""
                        precio = ""
                        cantidad = ""
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Agregar al carrito") }

                Button(
                    onClick = { mostrarConfirmLimpiar = true },
                    modifier = Modifier.weight(1f)
                ) { Text("Limpiar carrito") }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = "Libros en el carrito", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            if (viewModel.libros.isEmpty()) {
                Text("No hay libros en el carrito")
            } else {
                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(viewModel.libros) { libro ->
                        TarjetaLibro(libro = libro, onEliminarClick = {
                            libroAEliminar = libro
                            mostrarConfirmEliminar = true
                        })
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Cantidad de libros: ${viewModel.totalLibros}")
                    Text("Subtotal: ${Constantes.formatoSoles(viewModel.subtotal)}")
                    Text("Tienes un descuento de: ${Constantes.formatoSoles(viewModel.descuento)} (${viewModel.porcentajeDescuento}%)")
                    Text("Total: ${Constantes.formatoSoles(viewModel.total)}")
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(viewModel.badgeColor, shape = MaterialTheme.shapes.small)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (viewModel.libros.isEmpty()) {
                        alertMessage = "Debe agregar al menos un libro al carrito"
                        showAlert = true
                        return@Button
                    }
                    viewModel.calcularTotal()

                    val subtotal = viewModel.subtotal
                    val descuento = viewModel.descuento
                    val porcentaje = if (subtotal > 0.0) {
                        ((descuento * 100) / (subtotal + descuento)).toInt()
                    } else 0

                    val mensaje = when {
                        porcentaje in 1..9 -> "¡Genial! Ahorraste ${Constantes.formatoSoles(descuento)}"
                        porcentaje in 10..14 -> "¡Excelente! Ahorraste ${Constantes.formatoSoles(descuento)}"
                        porcentaje >= 15 -> "¡Increíble! Ahorraste ${Constantes.formatoSoles(descuento)}"
                        else -> "No hay descuento aplicado"
                    }

                    scope.launch {
                        lastSnackbarColor = viewModel.badgeColor
                        snackbarHostState.showSnackbar(mensaje, duration = SnackbarDuration.Short)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Calcular total") }
        }
    }

    if (showAlert) {
        AlertDialog(
            onDismissRequest = { showAlert = false },
            confirmButton = { TextButton(onClick = { showAlert = false }) { Text("Aceptar") } },
            title = { Text("Atención") },
            text = { Text(alertMessage) }
        )
    }

    if (mostrarConfirmLimpiar) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmLimpiar = false },
            title = { Text("Confirmar") },
            text = { Text("¿Está seguro de limpiar el carrito?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.limpiarCarrito()
                    mostrarConfirmLimpiar = false
                    scope.launch {
                        lastSnackbarColor = Constantes.COLOR_GRIS
                        snackbarHostState.showSnackbar("Carrito limpiado", duration = SnackbarDuration.Short)
                    }
                }) { Text("Sí") }
            },
            dismissButton = { TextButton(onClick = { mostrarConfirmLimpiar = false }) { Text("No") } }
        )
    }

    if (mostrarConfirmEliminar && libroAEliminar != null) {
        val tituloEliminar = libroAEliminar!!.titulo
        AlertDialog(
            onDismissRequest = { mostrarConfirmEliminar = false; libroAEliminar = null },
            title = { Text("Eliminar libro") },
            text = { Text("¿Eliminar '$tituloEliminar' del carrito?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarLibro(libroAEliminar!!)
                    mostrarConfirmEliminar = false
                    libroAEliminar = null
                    scope.launch {
                        lastSnackbarColor = Constantes.COLOR_GRIS
                        snackbarHostState.showSnackbar("Libro eliminado del carrito", duration = SnackbarDuration.Short)
                    }
                }) { Text("Sí") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmEliminar = false; libroAEliminar = null }) { Text("No") }
            }
        )
    }
}
