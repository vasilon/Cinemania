package com.cinemania

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cinemania.navigation.AppNavHost
import com.cinemania.ui.theme.CinemaniaTheme
import com.cinemania.util.LocalDbProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inicializar proveedor de contexto para la DB local
        LocalDbProvider.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            CinemaniaTheme {
                AppNavHost()
            }
        }
    }
}
