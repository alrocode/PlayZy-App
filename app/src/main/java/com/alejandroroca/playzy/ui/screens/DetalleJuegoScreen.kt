package com.alejandroroca.playzy.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.StatusYellow
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL
import kotlin.math.roundToInt
import androidx.compose.material.icons.filled.Delete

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
    var showAjustarPortada by remember { mutableStateOf(false) }
    var showConfirmarEliminar by remember { mutableStateOf(false) }

    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize().background(DeepBlack)) {

        // boton atras
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(top = 40.dp, start = 16.dp)
                .zIndex(10f)
                .background(DeepBlack.copy(alpha = 0.7f), CircleShape)
                .border(1.dp, Color.Gray, CircleShape)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = TextWhite)
        }

        // boton ajustar / subir portada (arriba a la derecha)
        IconButton(
            onClick = { showAjustarPortada = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 40.dp, end = 16.dp)
                .zIndex(10f)
                .background(DeepBlack.copy(alpha = 0.7f), CircleShape)
                .border(1.dp, NeonPurple.copy(alpha = 0.85f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.OpenWith,
                contentDescription = "Ajustar portada",
                tint = TextWhite
            )
        }

        // contenido con scroll
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // imagen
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

                // titulo y fecha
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

                // tarjeta editando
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
                                text = "$horasEnteras h$minutosRestantes min",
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

                // estado tarjeta completado o como este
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        showStatusMenu = true
                                    }
                                    .padding(
                                        horizontal = 12.dp,
                                        vertical = 8.dp
                                    )
                            ) {
                                Text(
                                    text = juego.estado,
                                    color = if (juego.estado == "Completed") StatusYellow else TextWhite,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Desplegar estados",
                                    tint = if (juego.estado == "Completed") StatusYellow else TextWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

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

                if (showAjustarPortada) {
                    DialogoAjustarPortada(
                        juegoId = juego.id,
                        imageUrlActual = juego.imageUrl,
                        onDismiss = { showAjustarPortada = false },
                        onGuardado = { nuevaUri ->
                            viewModel.actualizarImagenJuego(juego.id, nuevaUri)
                            showAjustarPortada = false
                            Toast.makeText(context, "Portada ajustada ✅", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedButton(
                    onClick = { showConfirmarEliminar = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFFF4D4D).copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFFF6B6B)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar juego",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Eliminar juego",
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (showConfirmarEliminar) {
                    AlertDialog(
                        onDismissRequest = { showConfirmarEliminar = false },
                        containerColor = Color(0xFF1A1625),
                        title = {
                            Text(
                                text = "¿Eliminar ${juego.titulo}?",
                                color = TextWhite,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = "Se borrará de tu biblioteca junto con sus horas y sesiones guardadas.",
                                color = Color(0xFFBEB9CC)
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showConfirmarEliminar = false
                                    viewModel.eliminarJuego(juego.id, context)
                                    Toast.makeText(
                                        context,
                                        "${juego.titulo} eliminado",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    navController.popBackStack()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF4D4D),
                                    contentColor = TextWhite
                                )
                            ) {
                                Text("Eliminar", fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showConfirmarEliminar = false }) {
                                Text("Cancelar", color = Color.Gray)
                            }
                        }
                    )
                }
                Spacer(modifier = Modifier.height(50.dp))
            }
        }
    }
}

@Composable
private fun DialogoAjustarPortada(
    juegoId: Int,
    imageUrlActual: String?,
    onDismiss: () -> Unit,
    onGuardado: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bitmapOriginal by remember { mutableStateOf<Bitmap?>(null) }
    var cargando by remember { mutableStateOf(true) }
    var guardando by remember { mutableStateOf(false) }
    var errorCarga by remember { mutableStateOf(false) }
    var fotoSubidaPendiente by remember { mutableStateOf(false) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var viewportW by remember { mutableFloatStateOf(0f) }
    var viewportH by remember { mutableFloatStateOf(0f) }

    val currentBmp by rememberUpdatedState(bitmapOriginal)
    val currentViewportW by rememberUpdatedState(viewportW)
    val currentViewportH by rememberUpdatedState(viewportH)

    // Selector de galería para subir una foto propia
    val subirFotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                cargando = true
                errorCarga = false
                val nuevoBmp = withContext(Dispatchers.IO) {
                    decodificarBitmapDesdeUri(context, uri.toString())?.let {
                        limitarTamanoBitmap(it, maxLado = 1600)
                    }
                }
                if (nuevoBmp != null) {
                    bitmapOriginal = nuevoBmp
                    fotoSubidaPendiente = true
                    scale = 1f
                    offsetX = 0f
                    offsetY = 0f
                } else {
                    Toast.makeText(context, "No se pudo leer esa foto", Toast.LENGTH_SHORT).show()
                }
                cargando = false
            }
        }
    }

    // Carga la original (si ya existe en playzy_covers_orig la reutiliza sin pérdida)
    LaunchedEffect(juegoId, imageUrlActual) {
        cargando = true
        errorCarga = false
        val bmp = if (!imageUrlActual.isNullOrBlank()) {
            withContext(Dispatchers.IO) {
                cargarOCachearOriginalPortada(context, juegoId, imageUrlActual)
            }
        } else {
            null
        }
        bitmapOriginal = bmp
        errorCarga = bmp == null && !imageUrlActual.isNullOrBlank()
        cargando = false
    }

    val imageBitmap = remember(bitmapOriginal) { bitmapOriginal?.asImageBitmap() }

    Dialog(
        onDismissRequest = { if (!guardando) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = DeepBlack
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Barra superior
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { if (!guardando) onDismiss() }) {
                        Icon(Icons.Default.Close, contentDescription = "Cancelar", tint = TextWhite)
                    }

                    Text(
                        text = "Ajustar portada",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    TextButton(
                        enabled = !cargando && !guardando,
                        onClick = {
                            subirFotoLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Subir foto propia",
                            tint = NeonPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Subir foto", color = NeonPurple, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Text(
                    text = "Arrastra y haz zoom",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Marco interactivo 3:4 (proporción carátula PlayZy)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        cargando -> {
                            CircularProgressIndicator(color = NeonPurple)
                        }
                        imageBitmap == null || bitmapOriginal == null -> {
                            Text(
                                text = if (errorCarga) {
                                    "No se pudo cargar la imagen. Prueba a subir una foto."
                                } else {
                                    "Este juego no tiene portada. Pulsa \"Subir foto\" arriba."
                                },
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight(0.92f)
                                    .aspectRatio(3f / 4f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clipToBounds()
                                    .background(Color(0xFF14111D))
                                    .border(2.dp, NeonPurple, RoundedCornerShape(16.dp))
                                    .onSizeChanged { size ->
                                        viewportW = size.width.toFloat()
                                        viewportH = size.height.toFloat()
                                    }
                                    .pointerInput(Unit) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            val bmp = currentBmp ?: return@detectTransformGestures
                                            val vw = currentViewportW
                                            val vh = currentViewportH
                                            if (vw <= 0f || vh <= 0f) return@detectTransformGestures

                                            val baseScale = maxOf(
                                                vw / bmp.width.toFloat(),
                                                vh / bmp.height.toFloat()
                                            )
                                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                                            val zoomRatio = newScale / scale

                                            val renderedW = bmp.width * baseScale * newScale
                                            val renderedH = bmp.height * baseScale * newScale
                                            val maxX = ((renderedW - vw) / 2f).coerceAtLeast(0f)
                                            val maxY = ((renderedH - vh) / 2f).coerceAtLeast(0f)

                                            scale = newScale
                                            offsetX = (offsetX * zoomRatio + pan.x).coerceIn(-maxX, maxX)
                                            offsetY = (offsetY * zoomRatio + pan.y).coerceIn(-maxY, maxY)
                                        }
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val bmp = bitmapOriginal ?: return@Canvas
                                    val vw = size.width
                                    val vh = size.height
                                    if (vw <= 0f || vh <= 0f) return@Canvas

                                    val baseScale = maxOf(
                                        vw / bmp.width.toFloat(),
                                        vh / bmp.height.toFloat()
                                    )
                                    val renderedW = bmp.width * baseScale * scale
                                    val renderedH = bmp.height * baseScale * scale
                                    val left = (vw - renderedW) / 2f + offsetX
                                    val top = (vh - renderedH) / 2f + offsetY

                                    drawImage(
                                        image = imageBitmap,
                                        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                                        dstSize = IntSize(renderedW.roundToInt(), renderedH.roundToInt())
                                    )

                                    // Cuadrícula sutil de tercios
                                    val gridColor = Color.White.copy(alpha = 0.22f)
                                    val strokeW = 1.dp.toPx()
                                    drawLine(gridColor, Offset(vw / 3f, 0f), Offset(vw / 3f, vh), strokeW)
                                    drawLine(gridColor, Offset(vw * 2f / 3f, 0f), Offset(vw * 2f / 3f, vh), strokeW)
                                    drawLine(gridColor, Offset(0f, vh / 3f), Offset(vw, vh / 3f), strokeW)
                                    drawLine(gridColor, Offset(0f, vh * 2f / 3f), Offset(vw, vh * 2f / 3f), strokeW)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Slider de zoom cómodo para una mano
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Zoom",
                        tint = NeonPurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = scale,
                        onValueChange = { nuevoZoom ->
                            val bmp = bitmapOriginal
                            if (bmp != null && viewportW > 0f && viewportH > 0f) {
                                val baseScale = maxOf(
                                    viewportW / bmp.width.toFloat(),
                                    viewportH / bmp.height.toFloat()
                                )
                                val zoomRatio = nuevoZoom / scale
                                val renderedW = bmp.width * baseScale * nuevoZoom
                                val renderedH = bmp.height * baseScale * nuevoZoom
                                val maxX = ((renderedW - viewportW) / 2f).coerceAtLeast(0f)
                                val maxY = ((renderedH - viewportH) / 2f).coerceAtLeast(0f)
                                scale = nuevoZoom
                                offsetX = (offsetX * zoomRatio).coerceIn(-maxX, maxX)
                                offsetY = (offsetY * zoomRatio).coerceIn(-maxY, maxY)
                            } else {
                                scale = nuevoZoom
                            }
                        },
                        valueRange = 1f..4f,
                        enabled = !cargando && !guardando && bitmapOriginal != null,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = NeonPurple,
                            activeTrackColor = NeonPurple,
                            inactiveTrackColor = Color.DarkGray
                        )
                    )
                    Text(
                        text = String.format("%.1fx", scale),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.width(38.dp),
                        textAlign = TextAlign.End
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Botones inferiores
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        enabled = !cargando && !guardando,
                        onClick = {
                            scope.launch {
                                guardando = true
                                val uriOriginal = withContext(Dispatchers.IO) {
                                    restaurarPortadaOriginal(context, juegoId)
                                }
                                guardando = false
                                if (uriOriginal != null) {
                                    onGuardado(uriOriginal)
                                } else {
                                    Toast.makeText(context, "No hay copia original guardada", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text("Original", color = TextWhite, fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        enabled = !cargando && !guardando && bitmapOriginal != null && viewportW > 0f && viewportH > 0f,
                        onClick = {
                            val bmp = bitmapOriginal ?: return@Button
                            scope.launch {
                                guardando = true
                                val nuevaUri = withContext(Dispatchers.IO) {
                                    if (fotoSubidaPendiente) {
                                        guardarCopiaOriginalPortada(context, juegoId, bmp)
                                    }
                                    recortarYGuardarPortada(
                                        context = context,
                                        juegoId = juegoId,
                                        source = bmp,
                                        viewportW = viewportW,
                                        viewportH = viewportH,
                                        scale = scale,
                                        offsetX = offsetX,
                                        offsetY = offsetY
                                    )
                                }
                                guardando = false
                                if (nuevaUri != null) {
                                    onGuardado(nuevaUri)
                                } else {
                                    Toast.makeText(context, "Error al guardar el recorte", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonPurple,
                            contentColor = DeepBlack
                        )
                    ) {
                        if (guardando) {
                            CircularProgressIndicator(
                                color = DeepBlack,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Aplicar portada", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun guardarCopiaOriginalPortada(
    context: Context,
    juegoId: Int,
    bitmap: Bitmap
) {
    try {
        val dirOriginales = File(context.filesDir, "playzy_covers_orig").apply { mkdirs() }
        val archivoOriginal = File(dirOriginales, "orig_$juegoId.jpg")
        if (archivoOriginal.exists()) return
        FileOutputStream(archivoOriginal).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
    } catch (_: Exception) {
        // Si falla el caché de original no bloquea el guardado del recorte
    }
}

private fun cargarOCachearOriginalPortada(
    context: Context,
    juegoId: Int,
    imageUrlActual: String
): Bitmap? {
    return try {
        val dirOriginales = File(context.filesDir, "playzy_covers_orig").apply { mkdirs() }
        val archivoOriginal = File(dirOriginales, "orig_$juegoId.jpg")

        if (archivoOriginal.exists()) {
            val cached = BitmapFactory.decodeFile(archivoOriginal.absolutePath)
            if (cached != null) return cached
        }

        val descargado = decodificarBitmapDesdeUri(context, imageUrlActual) ?: return null
        val escalado = limitarTamanoBitmap(descargado, maxLado = 1600)

        FileOutputStream(archivoOriginal).use { out ->
            escalado.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        escalado
    } catch (_: Exception) {
        null
    }
}

private fun restaurarPortadaOriginal(context: Context, juegoId: Int): String? {
    return try {
        val archivoOriginal = File(File(context.filesDir, "playzy_covers_orig"), "orig_$juegoId.jpg")
        if (!archivoOriginal.exists()) return null

        val dirCovers = File(context.filesDir, "playzy_covers").apply { mkdirs() }
        dirCovers.listFiles { f -> f.name.startsWith("cover_${juegoId}_") }?.forEach { it.delete() }

        val destino = File(dirCovers, "cover_${juegoId}_${System.currentTimeMillis()}.jpg")
        archivoOriginal.copyTo(destino, overwrite = true)
        Uri.fromFile(destino).toString()
    } catch (_: Exception) {
        null
    }
}

private fun recortarYGuardarPortada(
    context: Context,
    juegoId: Int,
    source: Bitmap,
    viewportW: Float,
    viewportH: Float,
    scale: Float,
    offsetX: Float,
    offsetY: Float
): String? {
    return try {
        val baseScale = maxOf(
            viewportW / source.width.toFloat(),
            viewportH / source.height.toFloat()
        )
        val totalScale = baseScale * scale

        val srcLeftF = (source.width / 2f) - ((viewportW / 2f) + offsetX) / totalScale
        val srcTopF = (source.height / 2f) - ((viewportH / 2f) + offsetY) / totalScale
        val srcRightF = (source.width / 2f) + ((viewportW / 2f) - offsetX) / totalScale
        val srcBottomF = (source.height / 2f) + ((viewportH / 2f) - offsetY) / totalScale

        val left = srcLeftF.roundToInt().coerceIn(0, source.width - 1)
        val top = srcTopF.roundToInt().coerceIn(0, source.height - 1)
        val right = srcRightF.roundToInt().coerceIn(left + 1, source.width)
        val bottom = srcBottomF.roundToInt().coerceIn(top + 1, source.height)

        val outW = 750
        val outH = 1000
        val output = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(output)
        val paint = android.graphics.Paint(
            android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG
        )
        val srcRect = android.graphics.Rect(left, top, right, bottom)
        val dstRect = android.graphics.RectF(0f, 0f, outW.toFloat(), outH.toFloat())
        canvas.drawBitmap(source, srcRect, dstRect, paint)

        val dirCovers = File(context.filesDir, "playzy_covers").apply { mkdirs() }
        dirCovers.listFiles { f -> f.name.startsWith("cover_${juegoId}_") }?.forEach { it.delete() }

        val archivoFinal = File(dirCovers, "cover_${juegoId}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivoFinal).use { out ->
            output.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        output.recycle()

        Uri.fromFile(archivoFinal).toString()
    } catch (_: Exception) {
        null
    }
}

private fun decodificarBitmapDesdeUri(context: Context, uriStr: String): Bitmap? {
    return try {
        when {
            uriStr.startsWith("android.resource://") -> {
                val resName = uriStr.substringAfterLast("/")
                val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                if (resId != 0) BitmapFactory.decodeResource(context.resources, resId) else null
            }
            uriStr.startsWith("content://") || uriStr.startsWith("file://") -> {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                    BitmapFactory.decodeStream(it)
                }
            }
            else -> {
                URL(uriStr).openStream().use { BitmapFactory.decodeStream(it) }
            }
        }
    } catch (_: Exception) {
        null
    }
}

private fun limitarTamanoBitmap(source: Bitmap, maxLado: Int): Bitmap {
    val mayor = maxOf(source.width, source.height)
    if (mayor <= maxLado) return source
    val factor = maxLado.toFloat() / mayor.toFloat()
    val nuevoAncho = (source.width * factor).roundToInt().coerceAtLeast(1)
    val nuevoAlto = (source.height * factor).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, nuevoAncho, nuevoAlto, true)
}

@Composable
fun DialogoPuntuarJuego(
    tituloDialogo: String = "Puntuar Juego",
    notaInicial: Float = 5f,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit
) {
    fun formatear(valor: Float): String =
        if (valor % 1f == 0f) valor.toInt().toString() else valor.toString()

    var nota by remember { mutableFloatStateOf(notaInicial) }
    var textoNota by remember { mutableStateOf(formatear(notaInicial)) }

    val regexNota = remember { Regex("^((10([.,]0?)?)|([0-9]([.,][0-9]?)?))?$") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tituloDialogo, color = TextWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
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