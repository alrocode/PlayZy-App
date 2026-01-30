package com.alejandroroca.playzy.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.alejandroroca.playzy.ui.theme.PlayZyTheme

// Esto es lo que dibujará la pantalla de verdad
@Composable
fun LoginScreen() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "PlayZy Login", style = MaterialTheme.typography.headlineLarge)
        // Aquí irán tus campos de texto y botones
    }
}

// ESTO es lo que hace que veas algo en el "Preview" de Android Studio
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginPreview() {
    PlayZyTheme { // Usa el tema de tu app
        LoginScreen()
    }
}