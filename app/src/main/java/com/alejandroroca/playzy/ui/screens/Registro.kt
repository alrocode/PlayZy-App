package com.alejandroroca.playzy.ui.screens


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
import androidx.compose.runtime.saveable.rememberSaveable
// Importa TODO lo de UI básico (Alignment, Modifier...)
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.* // Para las contraseñas
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.DialogProperties
import com.alejandroroca.playzy.R
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.PlayZyTheme
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel

internal fun esNombreValido(texto: String): Boolean {
    // Letras (incluye tildes y ñ), números y espacios; sin paréntesis ni símbolos raros
    return texto.matches(Regex("^[\\p{L}\\p{N} ]+$"))
}

internal fun esNickValido(texto: String): Boolean {
    // Solo letras, números y guion bajo '_' (sin espacios, paréntesis ni símbolos)
    return texto.matches(Regex("^[a-zA-Z0-9_]+$"))
}

@Composable
fun RegistroScreen(viewModel: JuegoViewModel,
                   onNavigateToLogin: () -> Unit) {
    //  lo que el usuario escribe
    var name by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordRepeat by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var mostrarDialogoVerificacion by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)

            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_playzy),
            contentDescription = "Logo PlayZy",
            modifier = Modifier.size(150.dp).clip(RoundedCornerShape(37.dp))

        )
        Spacer(modifier = Modifier.height(32.dp))


        Text(
            text = "Registrarse",
            color = TextWhite,
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Campo nombre
        OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 17) name = it },
            label = { Text("Nombre (máx. 17)") },
            supportingText = { Text("${name.length}/17", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))

        // username
        OutlinedTextField(
            value = username,
            onValueChange = { if (it.length <= 17) username = it },
            label = { Text("Nick / Gamer Tag (máx. 17)") },
            supportingText = { Text("${username.length}/17", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // campo Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Campo de contraseña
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

        // boton registrarse
        Button(
            onClick = {
                val nombreLimpio = name.trim()
                val nickLimpio = username.trim()

                val errorValidacion = when {
                    nombreLimpio.isEmpty() || nickLimpio.isEmpty() || email.isBlank() || password.isBlank() ->
                        "Completa todos los campos para continuar"
                    nombreLimpio.length > 17 || nickLimpio.length > 17 ->
                        "Nombre y nick máximo 17 caracteres"
                    !esNombreValido(nombreLimpio) ->
                        "El nombre solo puede llevar letras, números y espacios (sin símbolos ni paréntesis)"
                    !esNickValido(nickLimpio) ->
                        "El nick solo puede llevar letras, números y guion bajo (_)"
                    password != passwordRepeat ->
                        "Las contraseñas no coinciden"
                    else -> null
                }

                if (errorValidacion != null) {
                    Toast.makeText(context, errorValidacion, Toast.LENGTH_LONG).show()
                } else if (!cargando) {
                    cargando = true
                    viewModel.registrarUsuario(
                        name = nombreLimpio,
                        username = nickLimpio,
                        email = email,
                        passRaw = password,
                        onSuccess = {
                            cargando = false
                            mostrarDialogoVerificacion = true
                        },
                        onError = { errorMsg ->
                            cargando = false
                            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = if (cargando) "ENVIANDO CORREO..." else "REGISTRARSE",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ya tienes cuenta?
        TextButton(onClick = onNavigateToLogin) {
            Text(
                text = "¿Ya tienes una cuenta? Inicia sesión",
                color = NeonGreen,
                fontWeight = FontWeight.Bold
            )
        }
    }

    if (mostrarDialogoVerificacion) {
        AlertDialog(
            onDismissRequest = { },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            title = { Text("Verifica tu correo") },
            text = {
                Text(
                    "Te hemos enviado un correo de verificación a $email. " +
                            "Ábrelo (revisa también spam si no lo ves) y confirma tu cuenta antes de iniciar sesión."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoVerificacion = false
                        onNavigateToLogin()
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}



//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun RegistroPreview() {
//    PlayZyTheme {
//        RegistroScreen(
//            viewModel = TODO(),
//            onNavigateToLogin = TODO()
//        )
//    }
//}