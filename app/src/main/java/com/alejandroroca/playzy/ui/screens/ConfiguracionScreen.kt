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
}