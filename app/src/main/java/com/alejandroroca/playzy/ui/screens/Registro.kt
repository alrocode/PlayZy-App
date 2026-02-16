package com.alejandroroca.playzy.ui.screens


// Importa TODO lo de diseño (Column, Row, Spacer, padding...)
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
// Importa TODO lo de Material 3 (Button, Text, Checkbox, TextField...)
import androidx.compose.material3.*
// Importa TODO lo de la lógica (remember, mutableStateOf, getValue...)
import androidx.compose.runtime.*
// Importa TODO lo de UI básico (Alignment, Modifier...)
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.* // Para las contraseñas
import androidx.compose.ui.tooling.preview.Preview
import com.alejandroroca.playzy.R
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.PlayZyTheme
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel

// Esto es lo que dibujará la pantalla de verdad
@Composable
fun RegistroScreen(viewModel: JuegoViewModel,
                   onNavigateToLogin: () -> Unit) {
    // 1. Estados: Aquí guardamos lo que el usuario escribe
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordRepeat by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)

            .verticalScroll(rememberScrollState()),// Un poco de aire en los bordes, colegón
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_playzy),
            contentDescription = "Logo PlayZy",
            modifier = Modifier.size(150.dp).clip(RoundedCornerShape(37.dp))

        )
        Spacer(modifier = Modifier.height(32.dp))

        // Título usando la Orbitron que configuramos en Type.kt
        Text(
            text = "Registrarse",
            color = TextWhite,
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Campo de nombre
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        // 2. CAMPO USERNAME (Corregido: Faltaba este campo en tu UI pero lo tienes en la BBDD)
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Nick (Gamer Tag)") },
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
            value = passwordRepeat,
            onValueChange = { passwordRepeat = it },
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
                color = TextWhite,
                style = MaterialTheme.typography.bodyLarge
            )
        }


        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN REGISTRARSE
        Button(
            onClick = {
                // Validaciones anti-cafres
                if (name.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(context, "Rellena todo, que es gratis 🐀", Toast.LENGTH_SHORT).show()
                } else if (password != passwordRepeat) {
                    Toast.makeText(context, "Las contraseñas no coinciden 🤡", Toast.LENGTH_SHORT).show()
                } else {
                    // LLAMADA AL VIEWMODEL
                    viewModel.registrarUsuario(
                        name = name,
                        username = username,
                        email = email,
                        passRaw = password,
                        onSuccess = {
                            Toast.makeText(context, "¡Registrado! Ahora inicia sesión", Toast.LENGTH_LONG).show()
                            // 👇 AL TERMINAR, TE MANDA AL LOGIN AUTOMÁTICAMENTE
                            onNavigateToLogin()
                        },
                        onError = { errorMsg ->
                            Toast.makeText(context, errorMsg, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("REGISTRARSE", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 👇 EL BOTÓN DE "YA TENGO CUENTA"
        TextButton(onClick = onNavigateToLogin) {
            Text(
                text = "¿Ya tienes una cuenta? Inicia sesión",
                color = NeonGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ESTO es lo que hace que veas algo en el "Preview" de Android Studio
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegistroPreview() {
    PlayZyTheme { // Usa el tema de tu app
        RegistroScreen(
            viewModel = TODO(),
            onNavigateToLogin = TODO()
        )
    }
}