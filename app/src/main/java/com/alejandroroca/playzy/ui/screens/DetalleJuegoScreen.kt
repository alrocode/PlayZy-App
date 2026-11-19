package com.alejandroroca.playzy.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.StatusYellow
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel
import kotlin.math.roundToInt
import com.alejandroroca.playzy.ui.theme.NeonPurple
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
@Composable
fun DetalleJuegoScreen(
    navController: NavController,
    viewModel: JuegoViewModel,
    juegoId: Int
) {
    val listaJuegos by viewModel.juegosActivos.collectAsState()
    val listaCompletados by viewModel.juegosCompletados.collectAsState()

    // Buscamos en ambas listas por si acaso
    val juego = listaJuegos.find { it.id == juegoId }
        ?: listaCompletados.find { it.id == juegoId }

    if (juego == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Cargando o no encontrado...", color = TextWhite)
            Button(onClick = { navController.popBackStack() }) { Text("Volver") }
        }
        return
    }

    // logica
    val minutosTotalesDelJuego = (juego.horasJugadas * 60).roundToInt()
    val horasEnteras = minutosTotalesDelJuego / 60
    val minutosRestantes = minutosTotalesDelJuego % 60

    var estaEditando by remember { mutableStateOf(false) }
    var editHoras by remember { mutableStateOf(horasEnteras.toString()) }
    var editMin by remember { mutableStateOf(minutosRestantes.toString()) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {

        // boton atras
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(top = 40.dp, start = 16.dp)
                .zIndex(10f)
                .background(DeepBlack.copy(alpha = 0.7f), CircleShape)
                .border(1.dp, Color.Gray, CircleShape)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = TextWhite)
        }

        // contenido con scroll
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            //imahen
            Box(modifier = Modifier.height(350.dp).fillMaxWidth()) {
                if (juego.imageUrl != null) {
                    AsyncImage(
                        model = juego.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // degradado para leer el texto
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, DeepBlack),
                                    startY = 200f
                                )
                            )
                    )
                }

                //titulo y fecha
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(24.dp)
                ) {
                    Text(
                        text = juego.titulo,
                        style = MaterialTheme.typography.displaySmall,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarMonth, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = juego.fechaSalida ?: "Fecha desconocida",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }


                }
            }

            // ficha
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {

                Spacer(modifier = Modifier.height(12.dp))

                // genero del juego
                Surface(
                    color = StatusYellow.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NeonGreen)
                ) {
                    Text(
                        text = juego.genero ?: "Género desconocido",
                        color = NeonGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                // sinopsis
                Text(
                    text = "Sinopsis",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = juego.descripcion ?: "No hay descripción disponible para este juego.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    lineHeight = 22.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                //tarjeta editando
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Timer, null, tint = NeonGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Tiempo jugado",
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!estaEditando) {
                                IconButton(onClick = { estaEditando = true }) {
                                    Icon(Icons.Default.Edit, null, tint = Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!estaEditando) {
                            // MODO VER
                            Text(
                                text = String.format("%02d:%02d", horasEnteras, minutosRestantes),
                                color = NeonGreen,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                            Text(
                                text = "$horasEnteras h $minutosRestantes min",
                                color = Color.Gray,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        } else {
                            // MODO EDITAR
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = editHoras,
                                    onValueChange = {
                                        if (it.all { c -> c.isDigit() }) editHoras = it
                                    },
                                    label = { Text("H") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite,
                                        focusedBorderColor = NeonGreen,
                                        unfocusedBorderColor = Color.Gray
                                    )
                                )
                                Text(":", color = TextWhite, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = editMin,
                                    onValueChange = {
                                        if (it.all { c -> c.isDigit() }) editMin = it
                                    },
                                    label = { Text("M") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = TextWhite,
                                        unfocusedTextColor = TextWhite,
                                        focusedBorderColor = NeonGreen,
                                        unfocusedBorderColor = Color.Gray
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { estaEditando = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cancelar", color = TextWhite) }

                                Button(
                                    onClick = {
                                        val h = editHoras.toIntOrNull() ?: 0
                                        val m = editMin.toIntOrNull() ?: 0

                                        val nuevoTotal = h + (m / 60f)

                                        viewModel.actualizarHorasJuego(juego.id, nuevoTotal)
                                        estaEditando = false
                                        Toast.makeText(context, "Guardado ✅", Toast.LENGTH_SHORT)
                                            .show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Guardar", color = DeepBlack) }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                //estado tarjeta completado o como este
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estado actual", color = Color.Gray)
                        Box {
                            // Este Row es tu nuevo "botón gigante"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp)) // Hace que el brillito al pulsar sea redondeado
                                    .clickable {
                                        showStatusMenu = true
                                    } // El gatillo ahora es enorme
                                    .padding(
                                        horizontal = 12.dp,
                                        vertical = 8.dp
                                    ) // Inflamos el rectángulo
                            ) {
                                Text(
                                    text = juego.estado,
                                    color = if (juego.estado == "Completed") StatusYellow else TextWhite,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                // La flechita mirando para abajo
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Desplegar estados",
                                    tint = if (juego.estado == "Completed") StatusYellow else TextWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // El menú oculto (se queda igual)
                            DropdownMenu(
                                expanded = showStatusMenu,
                                onDismissRequest = { showStatusMenu = false },
                                modifier = Modifier
                                    .background(DeepBlack)
                                    .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                            ) {
                                val opciones = listOf("Completed", "Playing", "Backlog")

                                opciones.forEach { opcion ->
                                    DropdownMenuItem(
                                        text = { Text(opcion, color = TextWhite) },
                                        onClick = {
                                            showStatusMenu = false
                                            if (juego.estado != opcion) {
                                                if (opcion == "Completed") {
                                                    showRatingDialog = true
                                                } else {
                                                    viewModel.cambiarEstadoJuego(juego.id, opcion)
                                                    Toast.makeText(context, "Estado cambiado a $opcion", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }



                // Tarjeta interactiva de la NOTA (Solo si está Completed)
                if (juego.estado == "Completed") {
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Nota personal", color = Color.Gray)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showRatingDialog = true }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = juego.nota?.let { "${it.formatearNota()}/10" } ?: "- / 10",
                                    color = NeonGreen,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar nota",
                                    tint = NeonGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                //  EL DIALOGO VA FUERA PARA QUE PUEDA ABRIRSE DESDE BACKLOG O PLAYING
                if (showRatingDialog) {
                    DialogoPuntuarJuego(
                        tituloDialogo = "Nota de ${juego.titulo}",
                        notaInicial = juego.nota ?: 5f,
                        onDismiss = { showRatingDialog = false },
                        onConfirm = { notaElegida ->
                            viewModel.completarJuegoConNota(juego.id, notaElegida)
                            Toast.makeText(context, "Nota guardada: ${notaElegida.formatearNota()}", Toast.LENGTH_SHORT).show()
                        }
                    )
                }

                Spacer(modifier = Modifier.height(50.dp))
            }
        }
    }
}

@Composable
fun DialogoPuntuarJuego(
    tituloDialogo: String = "Puntuar Juego",
    notaInicial: Float = 5f,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit
) {
    // Formateador para que 5.0 salga como "5" y 9.3 como "9.3"
    fun formatear(valor: Float): String =
        if (valor % 1f == 0f) valor.toInt().toString() else valor.toString()

    var nota by remember { mutableFloatStateOf(notaInicial) }
    var textoNota by remember { mutableStateOf(formatear(notaInicial)) }

    // Regex estricta: acepta vacío, 0-9 con opcional . o , y 1 decimal, o 10 con opcional .0 / ,0
    val regexNota = remember { Regex("^((10([.,]0?)?)|([0-9]([.,][0-9]?)?))?$") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tituloDialogo, color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Nota grande, centrada y editable
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = textoNota,
                        onValueChange = { nuevoTexto ->
                            if (regexNota.matches(nuevoTexto)) {
                                textoNota = nuevoTexto
                                val valor = nuevoTexto.replace(',', '.').toFloatOrNull()
                                if (valor != null) {
                                    nota = valor
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.width(110.dp),
                        textStyle = TextStyle(
                            color = NeonPurple,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = Color.DarkGray,
                            cursorColor = NeonPurple,
                            focusedContainerColor = Color(0xFF1A1A1A),
                            unfocusedContainerColor = Color(0xFF1A1A1A)
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "/ 10",
                        color = Color.Gray,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Slider(
                    value = nota,
                    onValueChange = { raw ->
                        val redondeada = (raw * 10).roundToInt() / 10f
                        nota = redondeada
                        textoNota = formatear(redondeada)
                    },
                    valueRange = 0f..10f,
                    steps = 99,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonPurple,
                        activeTrackColor = NeonPurple,
                        inactiveTrackColor = Color.DarkGray
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(nota)
                onDismiss()
            }) {
                Text("CONFIRMAR", color = NeonPurple, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCELAR", color = Color.Gray)
            }
        },
        containerColor = DeepBlack
    )
}

fun Float.formatearNota(): String {
    return if (this % 1f == 0f) this.toInt().toString() else this.toString()
}