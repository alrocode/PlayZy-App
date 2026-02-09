package com.alejandroroca.playzy.ui.screens


// Importa TODO lo de diseño (Column, Row, Spacer, padding...)
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
// Importa TODO lo de Material 3 (Button, Text, Checkbox, TextField...)
import androidx.compose.material3.*
// Importa TODO lo de la lógica (remember, mutableStateOf, getValue...)
import androidx.compose.runtime.*
// Importa TODO lo de UI básico (Alignment, Modifier...)
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.* // Para las contraseñas
import androidx.compose.ui.tooling.preview.Preview
import com.alejandroroca.playzy.R
import com.alejandroroca.playzy.ui.theme.PlayZyTheme

// Esto es lo que dibujará la pantalla de verdad
@Composable
fun RegistroScreen() {
    // 1. Estados: Aquí guardamos lo que el usuario escribe
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp), // Un poco de aire en los bordes, colegón
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_playzy),
            contentDescription = "Logo PlayZy",
            modifier = Modifier.size(150.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Título usando la Orbitron que configuramos en Type.kt
        Text(
            text = "Registrarse",
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Campo de Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo de Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo de Contraseña
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(), // Para que no se vea la clave
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Repite la Contraseña") },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(), // Para que no se vea la clave
            singleLine = true
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Checkbox(
                checked = isPasswordVisible,
                onCheckedChange = { isPasswordVisible = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary
                )

            )
            Text(
                text = "Mostrar Contraseña",
                style = MaterialTheme.typography.bodyLarge
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        // Botón de entrar
        Button(
            onClick = { /* Aquí irá la lógica de entrar */ },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(text = "REGISTRARSE", style = MaterialTheme.typography.labelLarge)
        }
    }
}

// ESTO es lo que hace que veas algo en el "Preview" de Android Studio
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistroPreview() {
    PlayZyTheme { // Usa el tema de tu app
        RegistroScreen()
    }
}