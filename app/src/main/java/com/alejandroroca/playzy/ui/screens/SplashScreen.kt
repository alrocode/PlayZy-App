package com.alejandroroca.playzy.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.alejandroroca.playzy.R
import com.alejandroroca.playzy.ui.theme.DeepBlack
import com.alejandroroca.playzy.ui.theme.NeonGreen
import com.alejandroroca.playzy.ui.theme.NeonPurple
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    // 1. Entrada suave (escala y opacidad)
    val entrada = remember { Animatable(0f) }
    // 2. Progreso del barrido neón (de -0.25 a 1.25 para que entre y salga del todo)
    val barrido = remember { Animatable(-0.25f) }

    // Filtro de blanco y negro
    val matrizGris = remember {
        ColorMatrix().apply { setToSaturation(0f) }
    }

    LaunchedEffect(Unit) {
        // Aparece el logo en blanco y negro con un pequeño zoom
        entrada.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing)
        )
        delay(150)
        // Pasa el degradado neón y va revelando los colores
        barrido.animateTo(
            targetValue = 1.25f,
            animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing)
        )
        // Se queda un instante quieto a todo color antes de pasar al Login
        delay(450)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack),
        contentAlignment = Alignment.Center
    ) {
        // Resplandor suave detrás del logo que se enciende con el barrido
        val intensidadGlow = barrido.value.coerceIn(0f, 1f) * 0.45f
        Box(
            modifier = Modifier
                .size(280.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            NeonPurple.copy(alpha = intensidadGlow),
                            NeonGreen.copy(alpha = intensidadGlow * 0.4f),
                            Color.Transparent
                        )
                    )
                )
        )

        // Contenedor del logo (recortado para ocultar las esquinas blancas)
        Box(
            modifier = Modifier
                .size(210.dp)
                .graphicsLayer {
                    val escala = 0.85f + (0.15f * entrada.value)
                    scaleX = escala
                    scaleY = escala
                    alpha = entrada.value
                }
                .clip(RoundedCornerShape(20))
        ) {
            // CAPA 1: Logo en blanco y negro
            Image(
                painter = painterResource(id = R.drawable.logo_playzy),
                contentDescription = "Logo PlayZy",
                contentScale = ContentScale.Crop,
                colorFilter = ColorFilter.colorMatrix(matrizGris),
                modifier = Modifier.fillMaxSize()
            )

            // CAPA 2: Logo a color, revelado solo hasta donde ha llegado el barrido
            Image(
                painter = painterResource(id = R.drawable.logo_playzy),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        val bordeColor = (size.width * barrido.value).coerceIn(0f, size.width)
                        clipRect(right = bordeColor) {
                            this@drawWithContent.drawContent()
                        }
                    }
            )

            // CAPA 3: La banda luminosa neón que va pintando el color
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centroX = size.width * barrido.value
                val anchoBanda = size.width * 0.35f
                val inicioX = centroX - anchoBanda / 2f
                val finX = centroX + anchoBanda / 2f

                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            NeonPurple.copy(alpha = 0.75f),
                            Color.White.copy(alpha = 0.85f),
                            NeonGreen.copy(alpha = 0.75f),
                            Color.Transparent
                        ),
                        startX = inicioX,
                        endX = finX
                    )
                )
            }
        }
    }
}