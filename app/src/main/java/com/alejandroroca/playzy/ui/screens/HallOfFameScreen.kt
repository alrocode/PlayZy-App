package com.alejandroroca.playzy.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.alejandroroca.playzy.R
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.StatusYellow
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel
import kotlin.math.ceil
import kotlin.math.roundToInt


// Letra de tierlist que se muestra para cada categoría de la BBDD
private fun letraCategoria(categoria: String): String = when (categoria) {
    "Obra maestra" -> "S+"
    "Top" -> "S"
    "Good" -> "A"
    "Mid" -> "B"
    "Malo" -> "C"
    "Injugable" -> "F"
    else -> "?"
}

// Paleta escalonada por rango sobre fondo oscuro (S+ dorado, S morado, resto con matiz propio)
private fun colorCategoria(categoria: String): Color = when (categoria) {
    "Obra maestra" -> StatusYellow
    "Top" -> NeonPurple
    "Good" -> Color(0xFF4ECDC4)
    "Mid" -> Color(0xFF74C0FC)
    "Malo" -> Color(0xFFFFA94D)
    "Injugable" -> Color(0xFFFF6B6B)
    else -> Color(0xFF9A95A8)
}

@Composable
fun HallOfFameScreen(navController: NavController, viewModel: JuegoViewModel) {

    val juegosCompletadosBBDD by viewModel.juegosCompletados.collectAsState()
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("playzy_prefs", Context.MODE_PRIVATE)
    }
    val claveOrden = "orden_hof_${viewModel.currentUserId}"

    var categoriasSeleccionadas by remember { mutableStateOf<Set<String>>(emptySet()) }
    var criterioOrden by remember { mutableStateOf("Nota (mayor a menor)") }
    var mostrarMenuOrden by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.currentUserId) {
        criterioOrden = prefs.getString(claveOrden, "Nota (mayor a menor)") ?: "Nota (mayor a menor)"
    }

    val opcionesOrden = listOf(
        "Nota (mayor a menor)",
        "Nota (menor a mayor)",
        "Más jugados",
        "A - Z",
        "Recientes"
    )

    val juegosOrdenados = remember(juegosCompletadosBBDD, criterioOrden) {
        when (criterioOrden) {
            "Nota (menor a mayor)" -> juegosCompletadosBBDD.sortedWith(
                compareBy<Juego> { it.nota == null }.thenBy { it.nota ?: Float.MAX_VALUE }
            )
            "Más jugados" -> juegosCompletadosBBDD.sortedByDescending { it.horasJugadas }
            "A - Z" -> juegosCompletadosBBDD.sortedBy { it.titulo.lowercase() }
            "Recientes" -> juegosCompletadosBBDD.sortedByDescending { it.id }
            else -> juegosCompletadosBBDD.sortedWith(
                compareBy<Juego> { it.nota == null }.thenByDescending { it.nota ?: -1f }
            )
        }
    }

    val juegosPorCategoria = juegosOrdenados.groupBy { it.categoria ?: "Sin categoría" }

    // En orden
    val todasCategorias =
        listOf("Obra maestra", "Top", "Good", "Mid", "Malo", "Injugable", "Sin categoría")

    // Solo nos quedamos con las categorías que tienen juegos de verdad
    val categoriasConJuegos = todasCategorias.filter { !juegosPorCategoria[it].isNullOrEmpty() }

    val categoriasAMostrar = if (categoriasSeleccionadas.isEmpty()) {
        categoriasConJuegos
    } else {
        categoriasConJuegos.filter { it in categoriasSeleccionadas }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Cabecera de Hall of Fame y botón ordenar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = "Hall of Fame",
                style = MaterialTheme.typography.headlineMedium,
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.weight(1f))
            Box {
                val ordenPersonalizado = criterioOrden != "Nota (mayor a menor)"
                IconButton(
                    onClick = { mostrarMenuOrden = true },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = if (ordenPersonalizado) StatusYellow else NeonPurple
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = "Ordenar",
                        modifier = Modifier.size(28.dp)
                    )
                }

                DropdownMenu(
                    expanded = mostrarMenuOrden,
                    onDismissRequest = { mostrarMenuOrden = false },
                    modifier = Modifier
                        .background(DeepBlack)
                        .border(1.dp, NeonPurple, RoundedCornerShape(8.dp))
                ) {
                    opcionesOrden.forEach { opcion ->
                        val seleccionada = criterioOrden == opcion
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = opcion,
                                    color = if (seleccionada) NeonPurple else TextWhite,
                                    fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            trailingIcon = {
                                if (seleccionada) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = NeonPurple,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            },
                            onClick = {
                                criterioOrden = opcion
                                prefs.edit().putString(claveOrden, opcion).apply()
                                mostrarMenuOrden = false
                            }
                        )
                    }
                }
            }
        }

        // Tarjeta juegos completados
        TarjetaCompletados(total = juegosCompletadosBBDD.size)

        Spacer(modifier = Modifier.height(16.dp))

        // Filtros
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            item {
                val estaSeleccionado = categoriasSeleccionadas.isEmpty()
                FilterChip(
                    selected = estaSeleccionado,
                    onClick = {
                        categoriasSeleccionadas = emptySet()
                    },
                    label = { Text("Todas (${juegosCompletadosBBDD.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonPurple,
                        selectedLabelColor = DeepBlack,
                        containerColor = Color.Transparent,
                        labelColor = TextWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = estaSeleccionado,
                        borderColor = if (estaSeleccionado) NeonPurple else Color.White.copy(alpha = 0.12f),
                        borderWidth = 1.dp,
                    )
                )
            }

            items(categoriasConJuegos) { categoria ->
                val contador = juegosPorCategoria[categoria]?.size ?: 0
                val estaSeleccionado = categoria in categoriasSeleccionadas
                val acento = colorCategoria(categoria)

                FilterChip(
                    selected = estaSeleccionado,
                    onClick = {
                        categoriasSeleccionadas = if (estaSeleccionado) {
                            categoriasSeleccionadas - categoria
                        } else {
                            categoriasSeleccionadas + categoria
                        }
                    },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Mini insignia con la letra del tier
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (estaSeleccionado) DeepBlack.copy(alpha = 0.18f)
                                        else acento.copy(alpha = 0.18f)
                                    )
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letraCategoria(categoria),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (estaSeleccionado) DeepBlack else acento
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("$categoria ($contador)")
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = acento,
                        selectedLabelColor = DeepBlack,
                        containerColor = Color.Transparent,
                        labelColor = TextWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = estaSeleccionado,
                        borderColor = if (estaSeleccionado) acento else Color.White.copy(alpha = 0.12f),
                        borderWidth = 1.dp
                    )
                )
            }
        }

        // Lista de juegos Hall of Fame
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(categoriasAMostrar, key = { it }) { categoria ->
                val juegos = juegosPorCategoria[categoria]
                if (!juegos.isNullOrEmpty()) {
                    SeccionCategoria(categoria, juegos, navController)
                }
            }
        }
    }
}

@Composable
private fun TarjetaCompletados(total: Int) {
    val context = LocalContext.current
    val bitmapPatron = remember {
        android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.fondohalloffame)
            ?.asImageBitmap()
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.dp, NeonPurple.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Patrón repetitivo pixel art de fondo sin emborronar y a baja opacidad
            if (bitmapPatron != null) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val tileW = 240.dp.toPx()
                    val tileH = (tileW * (bitmapPatron.height.toFloat() / bitmapPatron.width.toFloat()))
                        .coerceAtLeast(56.dp.toPx())
                    val cols = ceil(size.width / tileW).toInt()
                    val rows = ceil(size.height / tileH).toInt()

                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            drawImage(
                                image = bitmapPatron,
                                dstOffset = IntOffset(
                                    x = (c * tileW).roundToInt(),
                                    y = (r * tileH).roundToInt()
                                ),
                                dstSize = IntSize(
                                    width = tileW.roundToInt(),
                                    height = tileH.roundToInt()
                                ),
                                alpha = 0.16f,
                                filterQuality = FilterQuality.None
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Número grande con dos dígitos
                Text(
                    text = String.format("%02d", total),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Black,
                    color = NeonPurple
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "Juegos\ncompletados",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                // Trofeo dentro de un círculo punteado
                Box(
                    modifier = Modifier.size(60.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = NeonPurple.copy(alpha = 0.6f),
                            radius = size.minDimension / 2 - 2.dp.toPx(),
                            style = Stroke(
                                width = 2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                            )
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        tint = StatusYellow,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
        // Línea inferior de acento
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(NeonPurple.copy(alpha = 0.65f))
        )
    }
}

@Composable
fun SeccionCategoria(categoria: String, juegos: List<Juego>, navController: NavController) {
    val acento = colorCategoria(categoria)

    Column {
        // Cabecera estilo tierlist: insignia + nombre + línea + contador
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(acento.copy(alpha = 0.15f))
                    .border(1.dp, acento, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letraCategoria(categoria),
                    color = acento,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = categoria,
                style = MaterialTheme.typography.titleLarge,
                color = TextWhite,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(acento.copy(alpha = 0.3f))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = String.format("%02d", juegos.size),
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(juegos, key = { it.id }) { juego ->
                FichaJuegoCompletado(
                    juego,
                    acento = acento,
                    onClick = { navController.navigate("detalle_juego/${juego.id}") }
                )
            }
        }
    }
}

@Composable
fun FichaJuegoCompletado(
    juego: Juego,
    onClick: () -> Unit,
    acento: Color = NeonPurple
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .width(160.dp)
            .height(220.dp)
            .clickable { onClick() },
        border = BorderStroke(1.dp, acento.copy(alpha = 0.5f)),
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (juego.imageUrl != null) {
                AsyncImage(
                    model = juego.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.DarkGray)
                ) {
                    Icon(
                        Icons.Default.Gamepad,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp),
                        tint = Color.White.copy(alpha = 0.2f)
                    )
                }
            }

            // Nota del juego arriba a la derecha
            Surface(
                color = acento,
                shape = RoundedCornerShape(bottomStart = 12.dp),
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                val textoNota = if (juego.nota != null) "${juego.nota.formatearNota()}/10" else "Done"
                Text(
                    text = textoNota,
                    modifier = Modifier.padding(8.dp, 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepBlack,
                    fontWeight = FontWeight.Bold
                )
            }

            // Degradado con título
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black)))
                    .padding(8.dp)
            ) {//titulo
                Text(
                    juego.titulo,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    fontSize = 14.sp
                )
            }
        }
    }
}