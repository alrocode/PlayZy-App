package com.alejandroroca.playzy.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.Coil
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonPurple
import com.alejandroroca.playzy.ui.theme.TextWhite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CronometroCD(
    tiempoSeg: Long,
    estaJugando: Boolean,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    tamanio: Dp = 270.dp
) {
    val context = LocalContext.current

    // Colores por defecto cuando no hay juego o no tiene portada
    var colorPrimarioObjetivo by remember { mutableStateOf(NeonPurple) }
    var colorSecundarioObjetivo by remember { mutableStateOf(Color(0xFF3A1C71)) }

    // Extraemos colores difuminados de la portada con Coil
    LaunchedEffect(imageUrl) {
        if (imageUrl.isNullOrBlank()) {
            colorPrimarioObjetivo = NeonPurple
            colorSecundarioObjetivo = Color(0xFF3A1C71)
            return@LaunchedEffect
        }

        val (c1, c2) = withContext(Dispatchers.IO) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .size(32, 32)
                    .allowHardware(false)
                    .build()
                val result = Coil.imageLoader(context).execute(request)
                val drawable = (result as? SuccessResult)?.drawable
                val bitmap = drawable?.toBitmap(32, 32, Bitmap.Config.ARGB_8888)
                if (bitmap != null) {
                    extraerPaletaPortada(bitmap)
                } else {
                    NeonPurple to Color(0xFF3A1C71)
                }
            } catch (_: Exception) {
                NeonPurple to Color(0xFF3A1C71)
            }
        }
        colorPrimarioObjetivo = c1
        colorSecundarioObjetivo = c2
    }

    val colorPrimario by animateColorAsState(
        targetValue = colorPrimarioObjetivo,
        animationSpec = tween(durationMillis = 700),
        label = "cdColorPrimario"
    )
    val colorSecundario by animateColorAsState(
        targetValue = colorSecundarioObjetivo,
        animationSpec = tween(durationMillis = 700),
        label = "cdColorSecundario"
    )

    // Rotación suave que se pausa en el ángulo exacto
    var angulo by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(estaJugando) {
        var ultimoFrame = withFrameNanos { it }
        while (estaJugando) {
            val ahora = withFrameNanos { it }
            val deltaSeg = (ahora - ultimoFrame) / 1_000_000_000f
            ultimoFrame = ahora
            angulo = (angulo + deltaSeg * 40f) % 360f // ~1 vuelta cada 9 segundos
        }
    }

    val horas = String.format("%02d", tiempoSeg / 3600)
    val minutos = String.format("%02d", (tiempoSeg % 3600) / 60)
    val segundos = String.format("%02d", tiempoSeg % 60)

    val textoEstado = when {
        estaJugando -> "EN MARCHA"
        tiempoSeg > 0L -> "EN PAUSA"
        else -> null
    }

    val colorPuntoEstado = when {
        estaJugando -> colorPrimario
        tiempoSeg > 0L -> Color(0xFFFFB74D)
        else -> Color.Gray
    }

    Box(
        modifier = modifier.size(tamanio + 26.dp),
        contentAlignment = Alignment.Center
    ) {
        // Halo ambiental sutil + anillo punteado exterior (fijo)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radioExterior = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colorPrimario.copy(alpha = if (estaJugando) 0.24f else 0.12f),
                        Color.Transparent
                    ),
                    radius = radioExterior
                ),
                radius = radioExterior
            )
            drawCircle(
                color = colorPrimario.copy(alpha = 0.25f),
                radius = radioExterior - 4.dp.toPx(),
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f), 0f)
                )
            )
            // Puntito indicador superior del aro
            val rad = Math.toRadians((angulo - 90.0))
            val px = center.x + (radioExterior - 4.dp.toPx()) * cos(rad).toFloat()
            val py = center.y + (radioExterior - 4.dp.toPx()) * sin(rad).toFloat()
            drawCircle(
                color = colorPrimario,
                radius = 4.dp.toPx(),
                center = Offset(px, py)
            )
        }

        // Cuerpo del CD que SÍ gira
        Box(
            modifier = Modifier
                .size(tamanio)
                .graphicsLayer { rotationZ = angulo }
                .clip(CircleShape)
                .background(Color(0xFF100E17))
                .border(1.5.dp, Color.White.copy(alpha = 0.14f), CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = size.minDimension / 2f

                // Base con barrido cromático de la portada (efecto borroso de color)
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            colorPrimario.copy(alpha = 0.55f),
                            colorSecundario.copy(alpha = 0.35f),
                            Color(0xFF14111E),
                            colorPrimario.copy(alpha = 0.45f),
                            colorSecundario.copy(alpha = 0.55f),
                            Color(0xFF14111E),
                            colorPrimario.copy(alpha = 0.55f)
                        )
                    ),
                    radius = r
                )

                // Dos manchas radiales asimétricas para que se note bien el giro
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colorPrimario.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(center.x - r * 0.42f, center.y - r * 0.35f),
                        radius = r * 0.85f
                    ),
                    radius = r
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colorSecundario.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(center.x + r * 0.42f, center.y + r * 0.35f),
                        radius = r * 0.85f
                    ),
                    radius = r
                )

                // Reflejo diagonal tipo disco óptico
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent,
                            Color.Transparent,
                            Color.White.copy(alpha = 0.10f),
                            Color.Transparent
                        )
                    ),
                    radius = r
                )

                // Surcos concéntricos sutiles del CD
                for (factor in listOf(0.92f, 0.84f, 0.76f)) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f),
                        radius = r * factor,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }
        }

        // Centro fijo del CD donde vive el cronómetro (NO gira)
        Box(
            modifier = Modifier
                .size(tamanio * 0.66f)
                .clip(CircleShape)
                .background(DeepBlack.copy(alpha = 0.90f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = horas,
                    color = TextWhite,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = ":",
                    color = colorPrimario,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
                Text(
                    text = minutos,
                    color = TextWhite,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = ":",
                    color = colorPrimario,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 3.dp)
                )
                Text(
                    text = segundos,
                    color = TextWhite,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            if (textoEstado != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.offset(y = 34.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(colorPuntoEstado)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = textoEstado,
                        color = Color.Gray,
                        fontSize = 11.sp,
                        letterSpacing = 2.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }


    }
}

private fun extraerPaletaPortada(bitmap: Bitmap): Pair<Color, Color> {
    val hsv = FloatArray(3)
    var mejorVibrante = NeonPurple
    var mejorScore = -1f
    var sumaR = 0L
    var sumaG = 0L
    var sumaB = 0L
    var total = 0

    for (y in 0 until bitmap.height step 2) {
        for (x in 0 until bitmap.width step 2) {
            val pixel = bitmap.getPixel(x, y)
            if (AndroidColor.alpha(pixel) < 128) continue

            val r = AndroidColor.red(pixel)
            val g = AndroidColor.green(pixel)
            val b = AndroidColor.blue(pixel)
            sumaR += r
            sumaG += g
            sumaB += b
            total++

            AndroidColor.RGBToHSV(r, g, b, hsv)
            val saturacion = hsv[1]
            val brillo = hsv[2]
            // Buscamos un color vivo que no sea ni negro puro ni blanco quemado
            if (brillo in 0.25f..0.95f) {
                val score = saturacion * 1.4f + brillo * 0.4f
                if (score > mejorScore) {
                    mejorScore = score
                    mejorVibrante = Color(r, g, b)
                }
            }
        }
    }

    val colorPromedio = if (total > 0) {
        Color(
            red = (sumaR / total).toInt().coerceIn(0, 255),
            green = (sumaG / total).toInt().coerceIn(0, 255),
            blue = (sumaB / total).toInt().coerceIn(0, 255)
        )
    } else {
        Color(0xFF3A1C71)
    }

    return mejorVibrante to colorPromedio
}