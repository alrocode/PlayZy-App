package com.alejandroroca.playzy.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.TextWhite
import com.alejandroroca.playzy.ui.viewmodel.JuegoViewModel
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.random.Random
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import kotlinx.coroutines.launch
import android.media.AudioAttributes
import android.media.SoundPool
import com.alejandroroca.playzy.R
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import coil.imageLoader
import coil.request.ImageRequest
import kotlinx.coroutines.Job
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.FilterQuality
import androidx.core.content.ContextCompat
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import com.alejandroroca.playzy.util.SesionPlayZoneManager


@Composable
fun ZonaJuegoScreen(viewModel: JuegoViewModel) {
    val context = LocalContext.current

    val juegosActivos by viewModel.juegosActivos.collectAsState()

    val juegoSeleccionado = SesionPlayZoneManager.juegoSeleccionado
    val estaJugando = SesionPlayZoneManager.estaJugando
    val tiempoSeg = SesionPlayZoneManager.tiempoSeg
    val puedeCambiarJuego = SesionPlayZoneManager.puedeCambiarJuego

    var mostrarSelectorDialog by remember { mutableStateOf(false) }
    var mostrarRuletaDialog by remember { mutableStateOf(false) }
    var busquedaJuego by remember { mutableStateOf("") }

    fun iniciarSesionServicio() {
        if (tiempoSeg == 0L) {
            SesionPlayZoneManager.iniciar(context)
        } else {
            SesionPlayZoneManager.reanudar(context)
        }
    }
    val permisoNotificacionesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (!concedido) {
            Toast.makeText(
                context,
                "Sin permiso de notificaciones no se verá el cronómetro en la barra",
                Toast.LENGTH_SHORT
            ).show()
        }
        iniciarSesionServicio()
    }
    fun alPulsarBotonPrincipal() {
        if (juegoSeleccionado == null) return
        if (estaJugando) {
            SesionPlayZoneManager.pausar(context)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val yaConcedido = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!yaConcedido) {
                permisoNotificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        iniciarSesionServicio()
    }

    // Sincroniza el juego seleccionado si cambia la lista en Room
    LaunchedEffect(juegosActivos) {
        SesionPlayZoneManager.sincronizarConJuegosActivos(juegosActivos)
    }

    // Refresca el cronómetro en UI cada segundo mientras está en marcha
    LaunchedEffect(estaJugando) {
        SesionPlayZoneManager.refrescarTiempo()
        while (estaJugando) {
            delay(1000L)
            SesionPlayZoneManager.refrescarTiempo()
        }
    }


    // Evita que quede un cronómetro colgado si el juego seleccionado desaparece o pasa a null
    LaunchedEffect(juegoSeleccionado) {
        if (juegoSeleccionado == null && (estaJugando || tiempoSeg > 0L)) {
            SesionPlayZoneManager.resetearEstado(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Cabecera limpia
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Play Zone",
                color = TextWhite,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CD giratorio con color borroso de la portada y crono en el centro
        CronometroCD(
            tiempoSeg = tiempoSeg,
            estaJugando = estaJugando,
            imageUrl = juegoSeleccionado?.imageUrl
        )

        Spacer(modifier = Modifier.height(34.dp))

        // Tarjeta del juego seleccionado (centrada con mando cuando está vacía)
        TarjetaJuegoSeleccionado(
            juego = juegoSeleccionado,
            puedeLimpiar = puedeCambiarJuego,
            onLimpiar = { SesionPlayZoneManager.seleccionarJuego(null) },
            onClick = {
                if (puedeCambiarJuego && juegosActivos.isNotEmpty()) {
                    busquedaJuego = ""
                    mostrarSelectorDialog = true
                }
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Botones Random (Ruleta CS/Wii) y Elegir (con buscador)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BotonSelectorNegro(
                texto = "Random",
                icono = Icons.Default.Casino,
                enabled = puedeCambiarJuego && juegosActivos.isNotEmpty(),
                modifier = Modifier.weight(1f),
                onClick = {
                    if (juegosActivos.size == 1) {
                        val unico = juegosActivos.first()
                        SesionPlayZoneManager.seleccionarJuego(unico)
                        Toast.makeText(
                            context,
                            "Solo tienes 1 juego activo: ${unico.titulo}",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else if (juegosActivos.size > 1) {
                        mostrarRuletaDialog = true
                    }
                }
            )

            BotonSelectorNegro(
                texto = "Elegir",
                icono = Icons.AutoMirrored.Filled.List,
                enabled = puedeCambiarJuego && juegosActivos.isNotEmpty(),
                modifier = Modifier.weight(1f),
                onClick = {
                    busquedaJuego = ""
                    mostrarSelectorDialog = true
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botón principal 3D (se hunde en cualquier toque, corto o largo)
        Boton3D(
            texto = when {
                estaJugando -> "Pausar sesión"
                tiempoSeg > 0L -> "Reanudar sesión"
                else -> "Iniciar sesión"
            },
            icono = if (estaJugando) Icons.Default.Pause else Icons.Default.PlayArrow,
            enabled = juegoSeleccionado != null,
            colorSuperior = NeonPurple,
            colorBase = Color(0xFF5E3A96),
            colorContenido = DeepBlack,
            onClick = { alPulsarBotonPrincipal() }
        )

        // Botón para finalizar y guardar (solo visible cuando hay sesión iniciada)
        AnimatedVisibility(visible = tiempoSeg > 0L) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedButton(
                    onClick = {
                        val (juego, totalSeg) = SesionPlayZoneManager.obtenerSegundosFinalesYReset(context)
                        if (juego != null) {
                            if (totalSeg >= 60L) {
                                viewModel.finalizarSesion(juego.id, totalSeg)
                                Toast.makeText(
                                    context,
                                    "Sesión guardada en ${juego.titulo} ✅",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Sesión descartada (mínimo 1 min para guardar) 🗑️",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFFF5C5C).copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFFF6B6B)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Finalizar sesión",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // Diálogo de Elegir juego con buscador y lupa
    if (mostrarSelectorDialog) {
        val queryLimpia = busquedaJuego.trim()
        val juegosFiltrados = remember(juegosActivos, queryLimpia) {
            if (queryLimpia.isEmpty()) {
                juegosActivos
            } else {
                juegosActivos.filter { juego ->
                    juego.titulo.contains(queryLimpia, ignoreCase = true) ||
                            (juego.genero?.contains(queryLimpia, ignoreCase = true) == true)
                }
            }
        }

        Dialog(onDismissRequest = { mostrarSelectorDialog = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Elige tu juego",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buscador con lupa
                    OutlinedTextField(
                        value = busquedaJuego,
                        onValueChange = { busquedaJuego = it },
                        singleLine = true,
                        placeholder = {
                            Text("Buscar juego o género...", color = Color.Gray, fontSize = 14.sp)
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = if (busquedaJuego.isNotBlank()) NeonPurple else Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (busquedaJuego.isNotEmpty()) {
                                IconButton(onClick = { busquedaJuego = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpiar búsqueda",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DeepBlack,
                            unfocusedContainerColor = DeepBlack,
                            focusedBorderColor = NeonPurple,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            cursorColor = NeonPurple
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (juegosFiltrados.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (queryLimpia.isEmpty()) {
                                    "No tienes juegos activos en tu biblioteca."
                                } else {
                                    "Sin resultados para \"$queryLimpia\""
                                },
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(juegosFiltrados, key = { it.id }) { juego ->
                                val esActual = juego.id == juegoSeleccionado?.id
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (esActual) NeonPurple.copy(alpha = 0.16f)
                                            else Color.White.copy(alpha = 0.04f)
                                        )
                                        .clickable {
                                            SesionPlayZoneManager.seleccionarJuego(juego)
                                            mostrarSelectorDialog = false
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 40.dp, height = 52.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF1E1A2A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!juego.imageUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = juego.imageUrl,
                                                contentDescription = juego.titulo,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.SportsEsports,
                                                contentDescription = null,
                                                tint = Color.Gray,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = juego.titulo,
                                            color = TextWhite,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = juego.genero ?: "Sin género",
                                            color = Color.Gray,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo de Ruleta horizontal estilo Caja CS:GO + Cover Flow Wii
    if (mostrarRuletaDialog && juegosActivos.size > 1) {
        RuletaCSDialog(
            juegos = juegosActivos,
            juegoActual = juegoSeleccionado,
            onSeleccionar = { ganador ->
                SesionPlayZoneManager.seleccionarJuego(ganador)
                mostrarRuletaDialog = false
            },
            onCancelar = { mostrarRuletaDialog = false }
        )
    }
}
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
private fun RuletaCSDialog(
    juegos: List<Juego>,
    juegoActual: Juego?,
    onSeleccionar: (Juego) -> Unit,
    onCancelar: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val localDensity = LocalDensity.current
    val context = LocalContext.current

    val gifLoader = remember {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    val soundPool = remember {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(attrs)
            .build()
    }
    val sonidoGanadorId = remember(soundPool) {
        soundPool.load(context, R.raw.pokemon_received_item, 1)
    }
    DisposableEffect(soundPool) {
        onDispose { soundPool.release() }
    }

    val cardWidthDp = 104.dp
    val cardHeightDp = 142.dp
    val spacingDp = 12.dp

    val cardWidthPx = with(localDensity) { cardWidthDp.toPx() }
    val stepPx = with(localDensity) { (cardWidthDp + spacingDp).toPx() }
    val umbralFlingPx = with(localDensity) { 320.dp.toPx() }
    val thumbWidthPx = with(localDensity) { cardWidthDp.roundToPx() }
    val thumbHeightPx = with(localDensity) { cardHeightDp.roundToPx() }

    // Precarga de portadas para evitar el lag al tirar
    LaunchedEffect(juegos) {
        val loader = context.imageLoader
        juegos.forEach { juego ->
            if (!juego.imageUrl.isNullOrBlank()) {
                val request = ImageRequest.Builder(context)
                    .data(juego.imageUrl)
                    .size(thumbWidthPx, thumbHeightPx)
                    .build()
                loader.enqueue(request)
            }
        }
    }

    val tiraJuegos = remember(juegos) { generarTiraRuleta(juegos, totalItems = 120) }
    val scrollAnim = remember { Animatable(0f) }

    val cardShape = remember { RoundedCornerShape(12.dp) }
    val titleGradient = remember {
        Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f)))
    }

    var spinJob by remember { mutableStateOf<Job?>(null) }
    var viewportWidthPx by remember { mutableFloatStateOf(0f) }
    var scrollInicializado by remember { mutableStateOf(false) }
    var estaGirando by remember { mutableStateOf(false) }
    var ganadorActual by remember { mutableStateOf<Juego?>(null) }
    var indiceGanadorFinal by remember { mutableStateOf<Int?>(null) }
    var ultimoGanadorId by remember { mutableStateOf(juegoActual?.id) }
    var mensajeEstado by remember { mutableStateOf("Desliza fuerte con el dedo o pulsa Girar") }

    fun lanzarGiro(direction: Int, cardsToTravel: Int) {
        if (viewportWidthPx <= 0f) return
        val centro = viewportWidthPx / 2f

        spinJob?.cancel()
        spinJob = scope.launch {
            estaGirando = true
            ganadorActual = null
            indiceGanadorFinal = null
            mensajeEstado = "A ver qué cae..."

            val indiceActual = floor((scrollAnim.value + centro) / stepPx).toInt()
            var targetIndex = indiceActual + (direction * cardsToTravel)

            if (juegos.size > 1 && ultimoGanadorId != null) {
                val candidato = tiraJuegos[modIndex(targetIndex, tiraJuegos.size)]
                if (candidato.id == ultimoGanadorId) {
                    targetIndex += direction
                }
            }

            val jitterPx = (Random.nextFloat() * 2f - 1f) * 0.36f * cardWidthPx
            val targetScroll = (targetIndex * stepPx + cardWidthPx / 2f) - centro + jitterPx
            val duracionMs = (8000 + (cardsToTravel - 80) * 20).coerceIn(8000, 9500)

            val soundJob = launch {
                delay((duracionMs - 550L).coerceAtLeast(0L))
                soundPool.play(sonidoGanadorId, 1f, 1f, 1, 0, 1f)
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            }

            scrollAnim.animateTo(
                targetValue = targetScroll,
                animationSpec = tween(
                    durationMillis = duracionMs,
                    easing = CubicBezierEasing(0.02f, 0.97f, 0.05f, 1.0f)
                )
            )
            soundJob.join()

            val ganador = tiraJuegos[modIndex(targetIndex, tiraJuegos.size)]
            indiceGanadorFinal = targetIndex
            ganadorActual = ganador
            ultimoGanadorId = ganador.id
            estaGirando = false
        }
    }

    Dialog(
        onDismissRequest = {
            spinJob?.cancel()
            onCancelar()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // Box exterior para que Mario y Luigi sobresalgan por encima de la tarjeta
        Box(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .wrapContentHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF14111D),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 56.dp)
                    .wrapContentHeight()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when {
                            estaGirando -> "Girando ruleta..."
                            ganadorActual != null -> "¡Te ha tocado!"
                            else -> "Ruleta PlayZy"
                        },
                        color = TextWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(186.dp)
                            .background(DeepBlack)
                            .clipToBounds()
                            .pointerInput(Unit) {
                                val velocityTracker = VelocityTracker()
                                detectHorizontalDragGestures(
                                    onDragStart = {
                                        velocityTracker.resetTracking()
                                        spinJob?.cancel()
                                        estaGirando = false
                                        ganadorActual = null
                                        indiceGanadorFinal = null
                                        scope.launch { scrollAnim.stop() }
                                    },
                                    onHorizontalDrag = { change, dragAmount ->
                                        change.consume()
                                        velocityTracker.addPosition(change.uptimeMillis, change.position)
                                        mensajeEstado = "Suelta fuerte para lanzar..."
                                        scope.launch {
                                            scrollAnim.snapTo(scrollAnim.value - dragAmount)
                                        }
                                    },
                                    onDragCancel = {
                                        mensajeEstado = "Desliza fuerte con el dedo o pulsa Girar"
                                    },
                                    onDragEnd = {
                                        val velocityX = velocityTracker.calculateVelocity().x
                                        val absVel = abs(velocityX)
                                        if (absVel >= umbralFlingPx) {
                                            val direction = if (velocityX < 0f) 1 else -1
                                            val velDpSec = absVel / localDensity.density
                                            val cards = (80 + ((velDpSec - 320f) / 30f).toInt())
                                                .coerceIn(80, 140)
                                            lanzarGiro(direction = direction, cardsToTravel = cards)
                                        } else {
                                            mensajeEstado = "¡Dale más fuerte con el dedo!"
                                        }
                                    }
                                )
                            }
                    ) {
                        val anchoActualPx = with(localDensity) { maxWidth.toPx() }
                        val viewportCenterPx = anchoActualPx / 2f

                        LaunchedEffect(anchoActualPx) {
                            if (anchoActualPx > 0f) {
                                viewportWidthPx = anchoActualPx
                                if (!scrollInicializado) {
                                    scrollAnim.snapTo((cardWidthPx / 2f) - viewportCenterPx)
                                    scrollInicializado = true
                                }
                            }
                        }

                        val scrollActual = scrollAnim.value
                        val indiceBajoAguja = floor((scrollActual + viewportCenterPx) / stepPx).toInt()
                        var ultimoIndiceTick by remember { mutableIntStateOf(indiceBajoAguja) }
                        LaunchedEffect(indiceBajoAguja) {
                            if (scrollInicializado && indiceBajoAguja != ultimoIndiceTick) {
                                ultimoIndiceTick = indiceBajoAguja
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        }

                        if (anchoActualPx > 0f) {
                            val firstVisible = floor((scrollActual - cardWidthPx) / stepPx).toInt()
                            val lastVisible = ceil((scrollActual + anchoActualPx + cardWidthPx) / stepPx).toInt()

                            for (i in firstVisible..lastVisible) {
                                key(i) {
                                    val juego = tiraJuegos[modIndex(i, tiraJuegos.size)]
                                    val leftPx = (i * stepPx) - scrollActual
                                    val cardCenterPx = leftPx + (cardWidthPx / 2f)
                                    val signedNorm =
                                        ((cardCenterPx - viewportCenterPx) / (anchoActualPx * 0.55f))
                                            .coerceIn(-1f, 1f)
                                    val proximidad = (1f - abs(signedNorm)).coerceIn(0f, 1f)
                                    val esGanadorFinal = !estaGirando && i == indiceGanadorFinal

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .size(width = cardWidthDp, height = cardHeightDp)
                                            .graphicsLayer {
                                                translationX = leftPx
                                                val escala =
                                                    if (esGanadorFinal) 1.08f else 0.84f + (0.18f * proximidad)
                                                scaleX = escala
                                                scaleY = escala
                                                rotationY = -signedNorm * 20f
                                                cameraDistance = 12f * this.density
                                                alpha =
                                                    if (esGanadorFinal) 1f else 0.52f + (0.48f * proximidad)
                                            }
                                            .clip(cardShape)
                                            .background(Color(0xFF1E1A2A))
                                            .border(
                                                width = if (esGanadorFinal) 2.5.dp else 1.dp,
                                                color = if (esGanadorFinal) NeonPurple else Color.White.copy(alpha = 0.14f),
                                                shape = cardShape
                                            )
                                    ) {
                                        if (!juego.imageUrl.isNullOrBlank()) {
                                            val imageRequest = remember(juego.imageUrl) {
                                                ImageRequest.Builder(context)
                                                    .data(juego.imageUrl)
                                                    .size(thumbWidthPx, thumbHeightPx)
                                                    .crossfade(false)
                                                    .build()
                                            }
                                            AsyncImage(
                                                model = imageRequest,
                                                contentDescription = juego.titulo,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.SportsEsports,
                                                    contentDescription = null,
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(32.dp)
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.BottomCenter)
                                                .background(titleGradient)
                                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = juego.titulo,
                                                color = TextWhite,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Viñetas laterales
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(44.dp)
                                .align(Alignment.CenterStart)
                                .background(Brush.horizontalGradient(listOf(DeepBlack, Color.Transparent)))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(44.dp)
                                .align(Alignment.CenterEnd)
                                .background(Brush.horizontalGradient(listOf(Color.Transparent, DeepBlack)))
                        )

                        // Aguja central
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .width(2.5.dp)
                                .fillMaxHeight()
                                .background(NeonPurple)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .size(width = 16.dp, height = 6.dp)
                                .clip(RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
                                .background(NeonPurple)
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .size(width = 16.dp, height = 6.dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(NeonPurple)
                        )

                        EfectoTeracristalizacion(
                            activo = !estaGirando && ganadorActual != null,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val ganador = ganadorActual
                        if (!estaGirando && ganador != null) {
                            Text(
                                text = ganador.titulo,
                                color = TextWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ganador.genero ?: "Sin género",
                                color = Color(0xFF9A95A8),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = mensajeEstado,
                                color = Color.Gray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            enabled = !estaGirando,
                            onClick = {
                                lanzarGiro(direction = 1, cardsToTravel = Random.nextInt(95, 130))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (!estaGirando) Color.White.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = if (!estaGirando) NeonPurple else Color.Gray,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (ganadorActual == null) "Girar" else "Una más",
                                color = if (!estaGirando) TextWhite else Color.Gray,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        Button(
                            enabled = !estaGirando && ganadorActual != null,
                            onClick = { ganadorActual?.let(onSeleccionar) },
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonPurple,
                                contentColor = DeepBlack,
                                disabledContainerColor = NeonPurple.copy(alpha = 0.3f),
                                disabledContentColor = DeepBlack.copy(alpha = 0.5f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Seleccionar",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    TextButton(
                        onClick = {
                            spinJob?.cancel()
                            onCancelar()
                        }
                    ) {
                        Text("Cancelar", color = Color.Gray)
                    }
                }
            }

            // Mario (izquierda) y Luigi (derecha) bailando encima del borde superior
            if (!estaGirando && ganadorActual != null) {
                AsyncImage(
                    model = R.drawable.mariodance,
                    imageLoader = gifLoader,
                    contentDescription = "Mario celebrando",
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 24.dp)
                        .offset(y = 6.dp)
                        .size(64.dp)
                )
                AsyncImage(
                    model = R.drawable.kirbydancedefinitive,
                    imageLoader = gifLoader,
                    contentDescription = "Kirby celebrando",
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = -60.dp)
                        .size(200.dp)
                )

                AsyncImage(
                    model = R.drawable.luigidance,
                    imageLoader = gifLoader,
                    contentDescription = "Luigi celebrando",
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 24.dp)
                        .offset(y = 6.dp)
                        .size(64.dp)
                )
            }
        }
    }
}

private fun modIndex(index: Int, size: Int): Int {
    val r = index % size
    return if (r < 0) r + size else r
}

private fun generarTiraRuleta(juegos: List<Juego>, totalItems: Int): List<Juego> {
    val resultado = MutableList(totalItems) { juegos.first() }
    for (i in 0 until totalItems) {
        val prohibidoAnterior = if (i > 0) resultado[i - 1].id else null
        val opciones = juegos.filter { it.id != prohibidoAnterior }.ifEmpty { juegos }
        resultado[i] = opciones.random()
    }
    // Evitamos que se repita el mismo juego justo al dar la vuelta circular
    if (juegos.size > 1 && resultado.last().id == resultado.first().id) {
        val prohibidos = setOf(resultado.first().id, resultado[totalItems - 2].id)
        resultado[totalItems - 1] =
            juegos.filter { it.id !in prohibidos }
                .ifEmpty { juegos.filter { it.id != resultado.first().id } }
                .random()
    }
    return resultado
}

@Composable
private fun TarjetaJuegoSeleccionado(
    juego: Juego?,
    puedeLimpiar: Boolean,
    onLimpiar: () -> Unit,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)

    if (juego == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(shape)
                .background(Color(0xFF15121D))
                .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Selecciona un juego",
                    color = Color.Gray,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp)
                .clip(shape)
                .background(Color(0xFF15121D))
                .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
                .clickable(onClick = onClick)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 62.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1F1B2B)),
                contentAlignment = Alignment.Center
            ) {
                if (!juego.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = juego.imageUrl,
                        contentDescription = juego.titulo,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = juego.titulo,
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = juego.genero ?: "Sin género",
                    color = Color(0xFF9A95A8),
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (puedeLimpiar) {
                IconButton(
                    onClick = onLimpiar,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Quitar juego",
                        tint = Color(0xFF8E899C),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BotonSelectorNegro(
    texto: String,
    icono: ImageVector,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val alpha = if (enabled) 1f else 0.45f
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .background(DeepBlack)
            .border(1.dp, Color.White.copy(alpha = 0.14f * alpha), shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = NeonPurple.copy(alpha = alpha),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = texto,
            color = TextWhite.copy(alpha = alpha),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun Boton3D(
    texto: String,
    icono: ImageVector,
    enabled: Boolean,
    colorSuperior: Color,
    colorBase: Color,
    colorContenido: Color,
    modifier: Modifier = Modifier,
    altura: Dp = 54.dp,
    profundidad: Dp = 5.dp,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val presionado by interactionSource.collectIsPressedAsState()
    var clickTrigger by remember { mutableIntStateOf(0) }
    var animandoClick by remember { mutableStateOf(false) }

    LaunchedEffect(clickTrigger) {
        if (clickTrigger > 0) {
            animandoClick = true
            delay(110L)
            animandoClick = false
        }
    }

    val desplazamiento by animateDpAsState(
        targetValue = if ((presionado || animandoClick) && enabled) profundidad else 0.dp,
        animationSpec = tween(durationMillis = 75),
        label = "boton3DOffset"
    )

    val shape = RoundedCornerShape(12.dp)
    val supColor = if (enabled) colorSuperior else colorSuperior.copy(alpha = 0.35f)
    val baseColor = if (enabled) colorBase else colorBase.copy(alpha = 0.25f)
    val contentColor = if (enabled) colorContenido else colorContenido.copy(alpha = 0.55f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(altura + profundidad)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(altura)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(baseColor)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(altura)
                .offset(y = desplazamiento)
                .clip(shape)
                .background(supColor)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    enabled = enabled,
                    onClick = {
                        clickTrigger++
                        onClick()
                    }
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = texto,
                color = contentColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

    }

}
@Composable
private fun EfectoTeracristalizacion(
    activo: Boolean,
    modifier: Modifier = Modifier
) {
    val progreso = remember { Animatable(0f) }

    LaunchedEffect(activo) {
        if (activo) {
            progreso.snapTo(0f)
            progreso.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200)
            )
        } else {
            progreso.snapTo(0f)
        }
    }

    val p = progreso.value
    if (!activo || p <= 0f || p >= 1f) return

    val coloresCristal = remember {
        listOf(
            Color(0xFF00F0FF), // Cian cristal
            NeonPurple,        // Morado PlayZy
            Color(0xFFFF7CE5), // Rosa prismático
            Color(0xFFFFE66D), // Destello dorado
            Color.White
        )
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val alphaGlobal = (1f - p).coerceIn(0f, 1f)

        // 1. Onda hexagonal de cristal expandiéndose desde la carátula
        val radioHex = size.minDimension * (0.28f + p * 0.65f)
        val hexPath = Path().apply {
            for (k in 0 until 6) {
                val ang = (k * 60.0 - 30.0) * PI / 180.0
                val x = cx + (radioHex * cos(ang)).toFloat()
                val y = cy + (radioHex * sin(ang)).toFloat()
                if (k == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(
            path = hexPath,
            color = Color(0xFF00F0FF).copy(alpha = alphaGlobal * 0.65f),
            style = Stroke(width = (4.dp.toPx() * (1f - p * 0.6f)))
        )

        // 2. Fragmentos de cristal prismáticos (rombos) saliendo disparados
        val numCristales = 14
        for (i in 0 until numCristales) {
            val anguloRad = (i * (360.0 / numCristales) + 12.0) * PI / 180.0
            val velocidad = if (i % 2 == 0) 0.95f else 0.65f
            val dist = size.minDimension * (0.18f + p * velocidad * 0.72f)
            val px = cx + (dist * cos(anguloRad)).toFloat()
            val py = cy + (dist * sin(anguloRad)).toFloat()
            val tam = (if (i % 2 == 0) 11.dp.toPx() else 7.dp.toPx()) * (1f - p * 0.45f)
            val color = coloresCristal[i % coloresCristal.size].copy(alpha = alphaGlobal)

            rotate(degrees = (i * 35f) + p * 140f, pivot = Offset(px, py)) {
                val rombo = Path().apply {
                    moveTo(px, py - tam)
                    lineTo(px + tam * 0.62f, py)
                    lineTo(px, py + tam)
                    lineTo(px - tam * 0.62f, py)
                    close()
                }
                drawPath(path = rombo, color = color)
                drawPath(
                    path = rombo,
                    color = Color.White.copy(alpha = alphaGlobal * 0.8f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        // 3. Destellos de 4 puntas tipo brillo tera
        val destellos = listOf(
            Offset(cx - 58.dp.toPx(), cy - 52.dp.toPx()),
            Offset(cx + 62.dp.toPx(), cy - 44.dp.toPx()),
            Offset(cx - 52.dp.toPx(), cy + 50.dp.toPx()),
            Offset(cx + 56.dp.toPx(), cy + 48.dp.toPx())
        )
        destellos.forEachIndexed { idx, centro ->
            val fase = ((p * 1.4f) - idx * 0.12f).coerceIn(0f, 1f)
            val a = sin(fase * PI).toFloat().coerceIn(0f, 1f)
            val r = 10.dp.toPx() * a
            if (r > 0.5f) {
                val estrella = Path().apply {
                    moveTo(centro.x, centro.y - r)
                    lineTo(centro.x + r * 0.25f, centro.y - r * 0.25f)
                    lineTo(centro.x + r, centro.y)
                    lineTo(centro.x + r * 0.25f, centro.y + r * 0.25f)
                    lineTo(centro.x, centro.y + r)
                    lineTo(centro.x - r * 0.25f, centro.y + r * 0.25f)
                    lineTo(centro.x - r, centro.y)
                    lineTo(centro.x - r * 0.25f, centro.y - r * 0.25f)
                    close()
                }
                drawPath(path = estrella, color = Color.White.copy(alpha = a))
            }
        }
    }
}

@Composable
private fun KirbyBailando(
    invertido: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "kirbyDance")

    val inclinacion by infiniteTransition.animateFloat(
        initialValue = if (invertido) 15f else -15f,
        targetValue = if (invertido) -15f else 15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kirbyTilt"
    )

    val rebote by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 180),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kirbyBounce"
    )

    Canvas(
        modifier = modifier
            .size(36.dp)
            .graphicsLayer {
                translationY = rebote * this.density
                rotationZ = inclinacion
            }
    ) {
        val w = size.width
        val h = size.height
        val rosa = Color(0xFFFFA6C9)
        val rojoZapato = Color(0xFFD92652)
        val moflete = Color(0xFFFF6699)

        // Zapatitos rojos
        drawOval(
            color = rojoZapato,
            topLeft = Offset(w * 0.10f, h * 0.72f),
            size = Size(w * 0.36f, h * 0.22f)
        )
        drawOval(
            color = rojoZapato,
            topLeft = Offset(w * 0.54f, h * 0.72f),
            size = Size(w * 0.36f, h * 0.22f)
        )

        // Bracitos arriba celebrando
        drawOval(
            color = rosa,
            topLeft = Offset(w * 0.02f, h * 0.24f),
            size = Size(w * 0.26f, h * 0.22f)
        )
        drawOval(
            color = rosa,
            topLeft = Offset(w * 0.72f, h * 0.24f),
            size = Size(w * 0.26f, h * 0.22f)
        )

        // Cuerpo redondito
        drawCircle(
            color = rosa,
            radius = w * 0.38f,
            center = Offset(w * 0.5f, h * 0.52f)
        )

        // Ojos kawaii + brillito blanco
        drawOval(
            color = Color(0xFF151525),
            topLeft = Offset(w * 0.35f, h * 0.35f),
            size = Size(w * 0.09f, h * 0.20f)
        )
        drawOval(
            color = Color(0xFF151525),
            topLeft = Offset(w * 0.56f, h * 0.35f),
            size = Size(w * 0.09f, h * 0.20f)
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.028f,
            center = Offset(w * 0.395f, h * 0.40f)
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.028f,
            center = Offset(w * 0.605f, h * 0.40f)
        )

        // Mofletes
        drawOval(
            color = moflete,
            topLeft = Offset(w * 0.22f, h * 0.53f),
            size = Size(w * 0.13f, h * 0.08f)
        )
        drawOval(
            color = moflete,
            topLeft = Offset(w * 0.65f, h * 0.53f),
            size = Size(w * 0.13f, h * 0.08f)
        )

        // Boquita feliz
        drawOval(
            color = Color(0xFFC92A54),
            topLeft = Offset(w * 0.45f, h * 0.57f),
            size = Size(w * 0.10f, h * 0.11f)
        )
    }
}