package com.example.miapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.miapp.data.local.Sesion
import com.example.miapp.ui.App
import com.example.miapp.ui.theme.MiAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Recupera el token guardado (si el usuario ya habia iniciado sesion)
        Sesion.iniciar(this)
        enableEdgeToEdge()
        setContent {
            MiAppTheme {
                App()
            }
        }
    }
}
