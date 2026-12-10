package com.alejandroroca.playzy.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette
import com.alejandroroca.playzy.R
import com.alejandroroca.playzy.data.bbdd.PlayZyBBDD
import com.alejandroroca.playzy.data.model.SesionJuego
import com.alejandroroca.playzy.ui.MainActivity
import com.alejandroroca.playzy.util.SesionPlayZoneManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.net.URL

class PlayZoneTimerService : Service() {

    companion object {
        const val CHANNEL_ID = "playzy_session_channel"
        const val NOTIFICATION_ID = 1042

        const val ACTION_START_OR_UPDATE = "com.alejandroroca.playzy.action.START_OR_UPDATE"
        const val ACTION_PAUSE = "com.alejandroroca.playzy.action.PAUSE"
        const val ACTION_RESUME = "com.alejandroroca.playzy.action.RESUME"
        const val ACTION_REQUEST_FINISH = "com.alejandroroca.playzy.action.REQUEST_FINISH"
        const val ACTION_CONFIRM_SAVE = "com.alejandroroca.playzy.action.CONFIRM_SAVE"
        const val ACTION_CONFIRM_DISCARD = "com.alejandroroca.playzy.action.CONFIRM_DISCARD"
        const val ACTION_CANCEL_FINISH = "com.alejandroroca.playzy.action.CANCEL_FINISH"
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val handler = Handler(Looper.getMainLooper())
    private var portadaBitmapCache: Bitmap? = null
    private var portadaUrlCache: String? = null
    private var fondoGradienteCompactCache: Bitmap? = null
    private var fondoGradienteBigCache: Bitmap? = null
    private var colorAcentoCache: Int? = null

    private var modoConfirmacion = false
    private var estabaJugandoAntesDeConfirmar = false
    private var mensajeDespedida: String? = null
    private var subtituloDespedida: String? = null

    private val tickRunnable = object : Runnable {
        override fun run() {
            SesionPlayZoneManager.refrescarTiempo()
            actualizarNotificacion()
            if (SesionPlayZoneManager.estaJugando && !modoConfirmacion && mensajeDespedida == null) {
                handler.postDelayed(this, 1000L)
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        crearCanalNotificacion()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> {
                if (mensajeDespedida != null) return START_NOT_STICKY
                SesionPlayZoneManager.pausar(this)
                handler.removeCallbacks(tickRunnable)
                arrancarEnPrimerPlano(construirNotificacion())
                cargarPortadaYColorSiCambia()
            }
            ACTION_RESUME -> {
                modoConfirmacion = false
                mensajeDespedida = null
                SesionPlayZoneManager.reanudar(this)
                arrancarEnPrimerPlano(construirNotificacion())
                cargarPortadaYColorSiCambia()
                handler.removeCallbacks(tickRunnable)
                handler.postDelayed(tickRunnable, 1000L)
            }
            ACTION_REQUEST_FINISH -> {
                if (mensajeDespedida != null) return START_NOT_STICKY
                estabaJugandoAntesDeConfirmar = SesionPlayZoneManager.estaJugando
                modoConfirmacion = true
                handler.removeCallbacks(tickRunnable)
                if (SesionPlayZoneManager.estaJugando) {
                    SesionPlayZoneManager.pausar(this)
                }
                actualizarNotificacion()
            }
            ACTION_CANCEL_FINISH -> {
                modoConfirmacion = false
                if (estabaJugandoAntesDeConfirmar) {
                    SesionPlayZoneManager.reanudar(this)
                    handler.removeCallbacks(tickRunnable)
                    handler.postDelayed(tickRunnable, 1000L)
                }
                actualizarNotificacion()
            }
            ACTION_CONFIRM_SAVE -> {
                cerrarSesionDesdeNotificacion(guardar = true)
            }
            ACTION_CONFIRM_DISCARD -> {
                cerrarSesionDesdeNotificacion(guardar = false)
            }
            else -> {
                modoConfirmacion = false
                mensajeDespedida = null
                subtituloDespedida = null
                SesionPlayZoneManager.refrescarTiempo()
                arrancarEnPrimerPlano(construirNotificacion())
                cargarPortadaYColorSiCambia()
                handler.removeCallbacks(tickRunnable)
                if (SesionPlayZoneManager.estaJugando) {
                    handler.postDelayed(tickRunnable, 1000L)
                }
            }
        }
        return START_STICKY
    }

    private fun arrancarEnPrimerPlano(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun actualizarNotificacion() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, construirNotificacion())
    }

    private fun cerrarSesionDesdeNotificacion(guardar: Boolean) {
        handler.removeCallbacks(tickRunnable)
        modoConfirmacion = false

        SesionPlayZoneManager.refrescarTiempo()
        val juego = SesionPlayZoneManager.juegoSeleccionado
        val totalSeg = SesionPlayZoneManager.tiempoSeg
        val tiempoFmt = formatearTiempo(totalSeg)

        mensajeDespedida = when {
            !guardar -> "Sesión descartada"
            juego != null && totalSeg >= 60L -> "✓ Sesión guardada"
            else -> "Mínimo 1 min · Descartada"
        }
        subtituloDespedida = "${juego?.titulo ?: "Play Zone"} · $tiempoFmt"
        actualizarNotificacion()

        serviceScope.launch {
            if (guardar && juego != null && totalSeg >= 60L) {
                val minutos = totalSeg / 60L
                val horasNuevas = totalSeg / 3600f
                val dao = PlayZyBBDD.getDatabase(applicationContext).gameDao()
                dao.insertarSesion(
                    SesionJuego(
                        id_juego = juego.id,
                        duracionMinutos = minutos,
                        fecha = System.currentTimeMillis()
                    )
                )
                dao.sumarHorasJuego(juego.id, horasNuevas)
            }

            // Deja el aviso visible un momento antes de retirarse
            delay(1500L)
            handler.post {
                mensajeDespedida = null
                subtituloDespedida = null
                SesionPlayZoneManager.resetearEstado(this@PlayZoneTimerService)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
    }

    private fun cargarPortadaYColorSiCambia() {
        val url = SesionPlayZoneManager.juegoSeleccionado?.imageUrl
        if (url == portadaUrlCache && portadaBitmapCache != null) return
        portadaUrlCache = url
        if (url.isNullOrBlank()) {
            portadaBitmapCache = null
            colorAcentoCache = null
            val fallback = Color.parseColor("#4B2E83")
            fondoGradienteCompactCache = crearFondoGradienteRedondeado(fallback, 640, 140, 34f)
            fondoGradienteBigCache = crearFondoGradienteRedondeado(fallback, 640, 280, 42f)
            actualizarNotificacion()
            return
        }

        serviceScope.launch {
            val bmpOriginal = decodificarBitmap(url)
            val bmpRedondeado = bmpOriginal?.let {
                prepararPortadaCuadradaRedondeada(
                    source = it,
                    tamanoPx = 180,
                    radioPx = 28f
                )
            }
            portadaBitmapCache = bmpRedondeado
            if (bmpOriginal != null) {
                Palette.from(bmpOriginal).generate { palette ->
                    val colorBase = palette?.darkVibrantSwatch?.rgb
                        ?: palette?.vibrantSwatch?.rgb
                        ?: palette?.dominantSwatch?.rgb
                        ?: palette?.darkMutedSwatch?.rgb
                        ?: Color.parseColor("#4B2E83")

                    colorAcentoCache = colorBase
                    fondoGradienteCompactCache =
                        crearFondoGradienteRedondeado(colorBase, 640, 140, 34f)
                    fondoGradienteBigCache =
                        crearFondoGradienteRedondeado(colorBase, 640, 280, 42f)
                    handler.post { actualizarNotificacion() }
                }
            } else {
                colorAcentoCache = null
                fondoGradienteCompactCache = null
                fondoGradienteBigCache = null
                handler.post { actualizarNotificacion() }
            }
        }
    }

    private fun crearFondoGradienteRedondeado(
        colorBase: Int,
        ancho: Int,
        alto: Int,
        radioPx: Float
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(ancho, alto, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val colorInicio = ColorUtils.blendARGB(colorBase, Color.parseColor("#14141B"), 0.36f)
        val colorFin = ColorUtils.blendARGB(colorBase, Color.parseColor("#0D0D13"), 0.72f)

        val rect = RectF(2f, 2f, ancho - 2f, alto - 2f)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, ancho.toFloat(), alto.toFloat(),
                colorInicio, colorFin,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, radioPx, radioPx, fillPaint)

        // Borde negro/sutil redondeado para integrarse suave con el marco del sistema
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.parseColor("#4D000000")
        }
        canvas.drawRoundRect(rect, radioPx, radioPx, strokePaint)

        return bitmap
    }

    private fun prepararPortadaCuadradaRedondeada(
        source: Bitmap,
        tamanoPx: Int,
        radioPx: Float
    ): Bitmap {
        val lado = minOf(source.width, source.height)
        val left = (source.width - lado) / 2
        val top = (source.height - lado) / 2
        val srcRect = Rect(left, top, left + lado, top + lado)

        val output = Bitmap.createBitmap(tamanoPx, tamanoPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rectDestino = RectF(0f, 0f, tamanoPx.toFloat(), tamanoPx.toFloat())

        canvas.drawRoundRect(rectDestino, radioPx, radioPx, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(source, srcRect, rectDestino, paint)
        return output
    }

    private fun decodificarBitmap(uriStr: String): Bitmap? {
        return try {
            when {
                uriStr.startsWith("android.resource://") -> {
                    val resName = uriStr.substringAfterLast("/")
                    val resId = resources.getIdentifier(resName, "drawable", packageName)
                    if (resId != 0) BitmapFactory.decodeResource(resources, resId) else null
                }
                uriStr.startsWith("content://") || uriStr.startsWith("file://") -> {
                    contentResolver.openInputStream(android.net.Uri.parse(uriStr))?.use {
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

    private fun formatearTiempo(seg: Long): String {
        val horas = seg / 3600
        val minutos = (seg % 3600) / 60
        val segundos = seg % 60
        return String.format("%02d:%02d:%02d", horas, minutos, segundos)
    }

    private fun rellenarRemoteViews(
        layoutResId: Int,
        fondoBitmap: Bitmap?,
        titulo: String,
        subtitulo: String,
        iconoPausaReanudarRes: Int,
        pendingPausa: PendingIntent,
        pendingSolicitarFin: PendingIntent,
        pendingGuardar: PendingIntent,
        pendingDescartar: PendingIntent,
        pendingCancelarFin: PendingIntent
    ): RemoteViews {
        return RemoteViews(packageName, layoutResId).apply {
            setTextViewText(R.id.tvTituloJuegoNoti, titulo)
            setTextViewText(R.id.tvEstadoTiempoNoti, subtitulo)

            setImageViewResource(R.id.btnPausarReanudarNoti, iconoPausaReanudarRes)
            setOnClickPendingIntent(R.id.btnPausarReanudarNoti, pendingPausa)
            setOnClickPendingIntent(R.id.btnFinalizarNoti, pendingSolicitarFin)

            setOnClickPendingIntent(R.id.btnConfirmarGuardarNoti, pendingGuardar)
            setOnClickPendingIntent(R.id.btnConfirmarDescartarNoti, pendingDescartar)
            setOnClickPendingIntent(R.id.btnCancelarFinNoti, pendingCancelarFin)

            when {
                mensajeDespedida != null -> {
                    setViewVisibility(R.id.layoutBotonesNormales, View.GONE)
                    setViewVisibility(R.id.layoutBotonesConfirmar, View.GONE)
                }
                modoConfirmacion -> {
                    setViewVisibility(R.id.layoutBotonesNormales, View.GONE)
                    setViewVisibility(R.id.layoutBotonesConfirmar, View.VISIBLE)
                }
                else -> {
                    setViewVisibility(R.id.layoutBotonesNormales, View.VISIBLE)
                    setViewVisibility(R.id.layoutBotonesConfirmar, View.GONE)
                }
            }

            if (fondoBitmap != null) {
                setImageViewBitmap(R.id.ivFondoNoti, fondoBitmap)
            }

            val bmp = portadaBitmapCache
            if (bmp != null) {
                setImageViewBitmap(R.id.ivPortadaNoti, bmp)
                setViewVisibility(R.id.ivPortadaNoti, View.VISIBLE)
            } else {
                setImageViewResource(R.id.ivPortadaNoti, R.drawable.logo_playzy)
                setViewVisibility(R.id.ivPortadaNoti, View.VISIBLE)
            }
        }
    }

    private fun construirNotificacion(): Notification {
        val juego = SesionPlayZoneManager.juegoSeleccionado
        val tituloJuego = juego?.titulo ?: "Play Zone"
        val tiempoFormateado = formatearTiempo(SesionPlayZoneManager.tiempoSeg)
        val estadoTexto = if (SesionPlayZoneManager.estaJugando) "En sesión" else "En pausa"

        val tituloMostrado = when {
            mensajeDespedida != null -> mensajeDespedida!!
            modoConfirmacion -> "¿Guardar sesión?"
            else -> tituloJuego
        }
        val subtituloMostrado = when {
            subtituloDespedida != null -> subtituloDespedida!!
            modoConfirmacion -> "$tituloJuego · $tiempoFormateado"
            else -> "$estadoTexto · $tiempoFormateado"
        }

        val abrirAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val abrirAppPending = PendingIntent.getActivity(
            this,
            0,
            abrirAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconoPausaReanudar = if (SesionPlayZoneManager.estaJugando) {
            R.drawable.ic_noti_pause
        } else {
            R.drawable.ic_noti_play
        }
        val accionPausaReanudar = if (SesionPlayZoneManager.estaJugando) ACTION_PAUSE else ACTION_RESUME

        val pendingPausaReanudar = pendingIntentServicio(
            requestCode = if (SesionPlayZoneManager.estaJugando) 1 else 2,
            action = accionPausaReanudar
        )
        val pendingSolicitarFin = pendingIntentServicio(3, ACTION_REQUEST_FINISH)
        val pendingGuardar = pendingIntentServicio(4, ACTION_CONFIRM_SAVE)
        val pendingDescartar = pendingIntentServicio(5, ACTION_CONFIRM_DISCARD)
        val pendingCancelarFin = pendingIntentServicio(6, ACTION_CANCEL_FINISH)

        val vistaCompacta = rellenarRemoteViews(
            layoutResId = R.layout.notificacion_playzone_compact,
            fondoBitmap = fondoGradienteCompactCache,
            titulo = tituloMostrado,
            subtitulo = subtituloMostrado,
            iconoPausaReanudarRes = iconoPausaReanudar,
            pendingPausa = pendingPausaReanudar,
            pendingSolicitarFin = pendingSolicitarFin,
            pendingGuardar = pendingGuardar,
            pendingDescartar = pendingDescartar,
            pendingCancelarFin = pendingCancelarFin
        )

        val vistaGrande = rellenarRemoteViews(
            layoutResId = R.layout.notificacion_playzone_big,
            fondoBitmap = fondoGradienteBigCache,
            titulo = tituloMostrado,
            subtitulo = subtituloMostrado,
            iconoPausaReanudarRes = iconoPausaReanudar,
            pendingPausa = pendingPausaReanudar,
            pendingSolicitarFin = pendingSolicitarFin,
            pendingGuardar = pendingGuardar,
            pendingDescartar = pendingDescartar,
            pendingCancelarFin = pendingCancelarFin
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(abrirAppPending)
            .setCustomContentView(vistaCompacta)
            .setCustomBigContentView(vistaGrande)
            .setOngoing(mensajeDespedida == null)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)

        colorAcentoCache?.let { rgb ->
            builder.setColor(rgb)
        }

        return builder.build()
    }

    private fun pendingIntentServicio(
        requestCode: Int,
        action: String
    ): PendingIntent {
        val intent = Intent(this, PlayZoneTimerService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun crearCanalNotificacion() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CHANNEL_ID,
                "Sesiones de Play Zone",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Cronómetro de sesión de juego en segundo plano"
                setShowBadge(false)
                setSound(null, null)
                enableVibration(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(tickRunnable)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}