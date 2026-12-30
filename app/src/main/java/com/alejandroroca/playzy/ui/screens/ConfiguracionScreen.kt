package com.alejandroroca.playzy.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel

@Composable
fun ConfiguracionScreen(
    viewModel: JuegoViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val usuario = viewModel.usuarioActivo

    var showOpcionesExportarDialog by remember { mutableStateOf(false) }
    var showModoImportacionDialog by remember { mutableStateOf(false) }
    var uriZipPendiente by remember { mutableStateOf<Uri?>(null) }
    var procesandoZip by remember { mutableStateOf(false) }

    var campoEditando by remember { mutableStateOf<String?>(null) } // "nombre" o "nick"
    var textoEditando by remember { mutableStateOf("") }
    var guardandoPerfil by remember { mutableStateOf(false) }

    val exportarZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip"),
        onResult = { uri ->
            if (uri != null && !procesandoZip) {
                procesandoZip = true
                Toast.makeText(context, "Exportando copia .zip...", Toast.LENGTH_SHORT).show()
                viewModel.exportarBackupZip(
                    uriDestino = uri,
                    context = context,
                    onExito = {
                        procesandoZip = false
                        Toast.makeText(context, "Copia .zip guardada correctamente 📦", Toast.LENGTH_LONG).show()
                    },
                    onError = { msg ->
                        procesandoZip = false
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                )
            }
        }
    )

    val importarZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null && !procesandoZip) {
                uriZipPendiente = uri
                showModoImportacionDialog = true
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Cabecera con flecha grande a la izquierda y título centrado
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = { if (!procesandoZip) onBack() },
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = NeonPurple,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = "Configuración de Cuenta",
                style = MaterialTheme.typography.titleLarge,
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 44.dp)
            )
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Cuenta activa",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonPurple
                )
                Text(
                    text = usuario?.email ?: "Sin correo",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = "DATOS DEL PERFIL",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Nombre",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonPurple
                        )
                        Text(
                            text = usuario?.name?.ifBlank { "Sin nombre" } ?: "Sin nombre",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        enabled = !guardandoPerfil && !procesandoZip,
                        onClick = {
                            textoEditando = usuario?.name.orEmpty()
                            campoEditando = "nombre"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar nombre",
                            tint = NeonPurple
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = Color.White.copy(alpha = 0.08f)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Nick / Gamer Tag",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonPurple
                        )
                        Text(
                            text = if (!usuario?.username.isNullOrBlank()) "@${usuario.username}" else "Sin nick",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        enabled = !guardandoPerfil && !procesandoZip,
                        onClick = {
                            textoEditando = usuario?.username.orEmpty()
                            campoEditando = "nick"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar nick",
                            tint = NeonPurple
                        )
                    }
                }
            }
        }

        Text(
            text = "COPIA DE SEGURIDAD (.ZIP)",
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )

        Button(
            enabled = !procesandoZip,
            onClick = { showOpcionesExportarDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonPurple,
                contentColor = DeepBlack
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (procesandoZip) "Procesando .zip..." else "Exportar copia (.zip)",
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            enabled = !procesandoZip,
            onClick = {
                importarZipLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            border = BorderStroke(1.dp, NeonPurple),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Importar copia (.zip)",
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Diálogo para elegir Guardar o Compartir al exportar
    if (showOpcionesExportarDialog) {
        Dialog(
            onDismissRequest = {
                if (!procesandoZip) showOpcionesExportarDialog = false
            }
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Exportar copia (.zip)",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "¿Qué quieres hacer con tu copia de seguridad?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray
                    )

                    Button(
                        enabled = !procesandoZip,
                        onClick = {
                            showOpcionesExportarDialog = false
                            exportarZipLauncher.launch("playzy_backup.zip")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonPurple,
                            contentColor = DeepBlack
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar en dispositivo", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        enabled = !procesandoZip,
                        onClick = {
                            showOpcionesExportarDialog = false
                            procesandoZip = true
                            Toast.makeText(context, "Preparando .zip para compartir...", Toast.LENGTH_SHORT).show()
                            viewModel.prepararBackupZipParaCompartir(
                                context = context,
                                onListo = { contentUri ->
                                    procesandoZip = false
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "application/zip"
                                        putExtra(Intent.EXTRA_STREAM, contentUri)
                                        putExtra(Intent.EXTRA_SUBJECT, "Copia de seguridad PlayZy")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Compartir copia de PlayZy")
                                    )
                                },
                                onError = { msg ->
                                    procesandoZip = false
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        border = BorderStroke(1.dp, NeonPurple),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, tint = NeonPurple, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Compartir (WhatsApp, Email...)", color = TextWhite, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        enabled = !procesandoZip,
                        onClick = { showOpcionesExportarDialog = false },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Cancelar", color = Color.Gray)
                    }
                }
            }
        }
    }

    // Diálogo de Importación con Fusionar y Reemplazar todo perfectamente alineados
    if (showModoImportacionDialog && uriZipPendiente != null) {
        Dialog(
            onDismissRequest = {
                if (!procesandoZip) {
                    showModoImportacionDialog = false
                    uriZipPendiente = null
                }
            }
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Importar copia de seguridad",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "¿Cómo quieres aplicar los datos del archivo .zip?\n\n" +
                                "• Fusionar: deja intactos los juegos que ya tienes y añade solo los que no existan.\n" +
                                "• Reemplazar todo: borra tus juegos actuales de esta cuenta y carga los del .zip.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            enabled = !procesandoZip,
                            onClick = {
                                val uri = uriZipPendiente ?: return@OutlinedButton
                                showModoImportacionDialog = false
                                procesandoZip = true
                                viewModel.importarBackupZip(
                                    uriOrigen = uri,
                                    modo = JuegoViewModel.ModoImportacion.REEMPLAZAR_TODO,
                                    context = context,
                                    onExito = { total ->
                                        procesandoZip = false
                                        uriZipPendiente = null
                                        Toast.makeText(context, "Reemplazados con $total juegos del .zip 🔄", Toast.LENGTH_LONG).show()
                                    },
                                    onError = { msg ->
                                        procesandoZip = false
                                        uriZipPendiente = null
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            border = BorderStroke(1.dp, Color(0xFFFF4D4D)),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Reemplazar todo",
                                color = Color(0xFFFF4D4D),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        Button(
                            enabled = !procesandoZip,
                            onClick = {
                                val uri = uriZipPendiente ?: return@Button
                                showModoImportacionDialog = false
                                procesandoZip = true
                                viewModel.importarBackupZip(
                                    uriOrigen = uri,
                                    modo = JuegoViewModel.ModoImportacion.FUSIONAR,
                                    context = context,
                                    onExito = { total ->
                                        procesandoZip = false
                                        uriZipPendiente = null
                                        Toast.makeText(context, "Añadidos $total juegos nuevos desde .zip ✅", Toast.LENGTH_LONG).show()
                                    },
                                    onError = { msg ->
                                        procesandoZip = false
                                        uriZipPendiente = null
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonPurple,
                                contentColor = DeepBlack
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Fusionar",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    TextButton(
                        enabled = !procesandoZip,
                        onClick = {
                            showModoImportacionDialog = false
                            uriZipPendiente = null
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Cancelar", color = Color.Gray)
                    }
                }
            }
        }
    }

    // Diálogo para editar nombre o nick con las mismas validaciones que el registro
    campoEditando?.let { campo ->
        val esNombre = campo == "nombre"
        val titulo = if (esNombre) "Editar nombre" else "Editar nick"
        val etiqueta = if (esNombre) "Nombre (máx. 17)" else "Nick / Gamer Tag (máx. 17)"
        val valorActual = if (esNombre) usuario?.name.orEmpty() else usuario?.username.orEmpty()
        val hayCambio = textoEditando.trim() != valorActual

        Dialog(
            onDismissRequest = {
                if (!guardandoPerfil) campoEditando = null
            }
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = textoEditando,
                        onValueChange = {
                            if (it.length <= 17 || it.length < textoEditando.length) {
                                textoEditando = it
                            }
                        },
                        label = { Text(etiqueta) },
                        supportingText = { Text("${textoEditando.length}/17", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !guardandoPerfil
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            enabled = !guardandoPerfil,
                            onClick = { campoEditando = null },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Cancelar", color = Color.Gray)
                        }

                        Button(
                            enabled = hayCambio && !guardandoPerfil,
                            onClick = {
                                val limpio = textoEditando.trim()
                                val errorValidacion = when {
                                    limpio.isEmpty() ->
                                        if (esNombre) "El nombre no puede estar vacío" else "El nick no puede estar vacío"
                                    limpio.length > 17 ->
                                        "Máximo 17 caracteres"
                                    esNombre && !esNombreValido(limpio) ->
                                        "El nombre solo puede llevar letras, números y espacios (sin símbolos ni paréntesis)"
                                    !esNombre && !esNickValido(limpio) ->
                                        "El nick solo puede llevar letras, números y guion bajo (_)"
                                    else -> null
                                }

                                if (errorValidacion != null) {
                                    Toast.makeText(context, errorValidacion, Toast.LENGTH_LONG).show()
                                } else {
                                    val nuevoNombre = if (esNombre) limpio else usuario?.name.orEmpty()
                                    val nuevoNick = if (esNombre) usuario?.username.orEmpty() else limpio
                                    guardandoPerfil = true
                                    viewModel.actualizarPerfilUsuario(
                                        nuevoNombre = nuevoNombre,
                                        nuevoUsername = nuevoNick,
                                        onSuccess = {
                                            guardandoPerfil = false
                                            campoEditando = null
                                            Toast.makeText(
                                                context,
                                                if (esNombre) "Nombre actualizado" else "Nick actualizado",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onError = { msg ->
                                            guardandoPerfil = false
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonPurple,
                                contentColor = DeepBlack
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = if (guardandoPerfil) "Guardando..." else "Guardar",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}