package com.alejandroroca.playzy.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.StatusYellow
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel
import kotlin.math.roundToInt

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

    // MATEMÁTICAS (Ahora usando Float de la BBDD)
    val minutosTotalesDelJuego = (juego.horasJugadas * 60).roundToInt()
    val horasEnteras = minutosTotalesDelJuego / 60
    val minutosRestantes = minutosTotalesDelJuego % 60

    var isEditingTime by remember { mutableStateOf(false) }
    var editHours by remember { mutableStateOf(horasEnteras.toString()) }
    var editMinutes by remember { mutableStateOf(minutosRestantes.toString()) }

    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {

        // 1. BOTÓN ATRÁS (Con zIndex para que flote ENCIMA de todo)
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(top = 40.dp, start = 16.dp) // Margen para la status bar
                .zIndex(10f) // 👈 ¡ESTO ASEGURA QUE ESTÉ ARRIBA DEL TODO!
                .background(DeepBlack.copy(alpha = 0.7f), CircleShape)
                .border(1.dp, Color.Gray, CircleShape)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = TextWhite)
        }

        // 2. CONTENIDO CON SCROLL
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // --- HEADER IMAGEN ---
            Box(modifier = Modifier.height(350.dp).fillMaxWidth()) {
                if (juego.imageUrl != null) {
                    AsyncImage(
                        model = juego.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Degradado para leer el texto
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

                // Texto sobre la imagen (Título y Fecha)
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

            // --- CUERPO DE LA FICHA ---
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {

                Spacer(modifier = Modifier.height(12.dp))

                // 👇 AQUÍ ESTÁ EL GÉNERO (Donde pediste)
                Surface(
                    color = NeonGreen.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NeonGreen)
                ) {
                    Text(
                        text = juego.genero ?: "Género desconocido", // Pillado de la BBDD
                        color = NeonGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // 👇 SINOPSIS / DESCRIPCIÓN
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

                // --- TARJETA DE TIEMPO (EDITOR) ---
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
                                Text("Tiempo jugado", color = TextWhite, fontWeight = FontWeight.Bold)
                            }
                            if (!isEditingTime) {
                                IconButton(onClick = { isEditingTime = true }) {
                                    Icon(Icons.Default.Edit, null, tint = Color.Gray)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (!isEditingTime) {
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
                                    value = editHours,
                                    onValueChange = { if (it.all { c -> c.isDigit() }) editHours = it },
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
                                    value = editMinutes,
                                    onValueChange = { if (it.all { c -> c.isDigit() }) editMinutes = it },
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
                                    onClick = { isEditingTime = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cancelar", color = TextWhite) }

                                Button(
                                    onClick = {
                                        val h = editHours.toIntOrNull() ?: 0
                                        val m = editMinutes.toIntOrNull() ?: 0
                                        // Guardamos como Float (ej: 1h 30m = 1.5)
                                        val nuevoTotal = h + (m / 60f)

                                        // LLAMADA AL VIEWMODEL (Asegúrate de que recibe Float)
                                        viewModel.actualizarHorasJuego(juego.id, nuevoTotal)
                                        isEditingTime = false
                                        Toast.makeText(context, "Guardado ✅", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Guardar", color = DeepBlack) }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // --- TARJETA ESTADO ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 50.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estado actual", color = Color.Gray)
                        Text(
                            text = juego.estado,
                            color = if (juego.estado == "Completed") StatusYellow else TextWhite,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}