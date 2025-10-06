package edu.pe.cibertec.libromundo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import edu.pe.cibertec.libromundo.ui.screens.PantallaCarrito
import edu.pe.cibertec.libromundo.viewmodel.CarritoViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.pe.cibertec.libromundo.ui.theme.LibromundomovillTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LibromundomovillTheme  {
                val vm: CarritoViewModel = viewModel()
                PantallaCarrito(viewModel = vm)
            }
        }
    }
}
