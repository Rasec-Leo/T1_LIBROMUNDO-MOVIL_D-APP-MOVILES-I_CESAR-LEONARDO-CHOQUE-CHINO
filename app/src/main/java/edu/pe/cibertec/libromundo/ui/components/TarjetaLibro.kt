package edu.pe.cibertec.libromundo.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import edu.pe.cibertec.libromundo.model.Libro

@Composable
fun TarjetaLibro(
    libro: Libro,
    onEliminarClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(libro.titulo, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Precio: ${String.format("S/. %.2f", libro.precioUnitario)}")
                Text("Cantidad: ${libro.cantidad}")
                Text("Subtotal: ${String.format("S/. %.2f", libro.subtotal)}")
            }
            IconButton(onClick = onEliminarClick) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar libro")
            }
        }
    }
}