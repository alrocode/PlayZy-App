package com.alejandroroca.playzy.ui.screens


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.PlayZyTheme
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel


@Composable
fun LoginScreen(viewModel: JuegoViewModel,
                onLoginSuccess: (Int) -> Unit,
                onNavigateToRegister: () -> Unit) {
    // lo que el usuario escribe
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var mostrarReenviarCorreo by remember { mutableStateOf(false) }
    var mostrarDialogoRecuperar by remember { mutableStateOf(false) }
    var emailRecuperacion by remember { mutableStateOf("") }
    var enviandoRecuperacion by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_playzy),
            contentDescription = "Logo PlayZy",
            modifier = Modifier.size(150.dp).clip(RoundedCornerShape(37.dp))
        )
        Spacer(modifier = Modifier.height(32.dp))

        // Título
        Text(
            text = "Iniciar Sesión ",
            color = TextWhite,
            style = MaterialTheme.typography.displayLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        //  Email
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        //  Contraseña
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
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

        // Boton de entrar
        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Por favor, rellena todos los campos", Toast.LENGTH_SHORT).show()
                } else if (!cargando) {
                    cargando = true
                    mostrarReenviarCorreo = false
                    viewModel.loginUsuario(
                        email = email,
                        passRaw = password,
                        onSuccess = { userId ->
                            cargando = false
                            onLoginSuccess(userId)
                        },
                        onError = { msg ->
                            cargando = false
                            if (msg.contains("verificar", ignoreCase = true)) {
                                mostrarReenviarCorreo = true
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = if (cargando) "COMPROBANDO..." else "ENTRAR",
                style = MaterialTheme.typography.labelLarge
            )
        }
        TextButton(
            onClick = {
                emailRecuperacion = email.trim()
                mostrarDialogoRecuperar = true
            }
        ) {
            Text(
                text = "¿Has olvidado tu contraseña?",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
        }
        if (mostrarReenviarCorreo) {
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = {
                    if (email.isNotBlank() && password.isNotBlank()) {
                        viewModel.reenviarCorreoVerificacion(
                            email = email,
                            passRaw = password,
                            onEnviado = {
                                Toast.makeText(
                                    context,
                                    "Correo de verificación reenviado 📧",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            onError = { err ->
                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            ) {
                Text(
                    text = "¿No te llegó el correo? Reenviar verificación",
                    color = NeonGreen,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // aun no tienes cuenta?
        TextButton(onClick = onNavigateToRegister) {
            Text(
                text = "¿Aún no tienes cuenta? Regístrate aquí",
                color = NeonGreen, // Un toque de estilo
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(32.dp)) // Le metemos aire para separarlo

        // Botón de datos de prueba
        Button(
            onClick = {
                viewModel.generarDatosDePrueba(
                    onSuccess = {
                        onLoginSuccess(viewModel.currentUserId)
                    }
                )
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen)
        ) {
            Text(
                text = "ENTRAR CON DATOS DE PRUEBA",
                color = DeepBlack,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

 // campo de ifs

    if (mostrarDialogoRecuperar) {
        AlertDialog(
            onDismissRequest = {
                if (!enviandoRecuperacion) mostrarDialogoRecuperar = false
            },
            title = { Text("Recuperar contraseña") },
            text = {
                Column {
                    Text(
                        text = "Te enviaremos un enlace para restablecer tu contraseña (revisa también spam).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = emailRecuperacion,
                        onValueChange = { emailRecuperacion = it },
                        label = { Text("Correo electrónico") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !enviandoRecuperacion,
                    onClick = {
                        enviandoRecuperacion = true
                        viewModel.enviarCorreoRecuperacion(
                            email = emailRecuperacion,
                            onEnviado = {
                                enviandoRecuperacion = false
                                mostrarDialogoRecuperar = false
                                Toast.makeText(
                                    context,
                                    "Si existe una cuenta con ese correo, te hemos enviado un enlace para restablecer la contraseña",
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            onError = { errorMsg ->
                                enviandoRecuperacion = false
                                Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                ) {
                    Text(if (enviandoRecuperacion) "ENVIANDO..." else "Enviar")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !enviandoRecuperacion,
                    onClick = { mostrarDialogoRecuperar = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun LoginPreview() {
//    PlayZyTheme { // Usa el tema de tu app
//        LoginScreen(
//            onLoginSuccess = {},
//            viewModel = TODO(),
//            onNavigateToRegister = TODO()
//        )
//    }
//}