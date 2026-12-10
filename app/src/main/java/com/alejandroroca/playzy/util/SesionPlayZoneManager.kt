package com.alejandroroca.playzy.util

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.service.PlayZoneTimerService

object SesionPlayZoneManager {
    var juegoSeleccionado by mutableStateOf<Juego?>(null)
        private set

    var estaJugando by mutableStateOf(false)
        private set

    var tiempoSeg by mutableLongStateOf(0L)
        private set

    private var tiempoAcumuladoSeg = 0L
    private var inicioTramoElapsedMs: Long? = null

    val puedeCambiarJuego: Boolean
        get() = !estaJugando && tiempoSeg == 0L

    fun seleccionarJuego(juego: Juego?) {
        if (puedeCambiarJuego) {
            juegoSeleccionado = juego
        }
    }

    fun sincronizarConJuegosActivos(juegosActivos: List<Juego>) {
        val actual = juegoSeleccionado ?: return
        val encontrado = juegosActivos.find { it.id == actual.id }
        if (encontrado != null) {
            juegoSeleccionado = encontrado
        } else if (!estaJugando && tiempoSeg == 0L) {
            juegoSeleccionado = null
        }
    }

    fun refrescarTiempo() {
        val inicio = inicioTramoElapsedMs
        tiempoSeg = if (estaJugando && inicio != null) {
            val transcurrido = ((SystemClock.elapsedRealtime() - inicio) / 1000L).coerceAtLeast(0L)
            tiempoAcumuladoSeg + transcurrido
        } else {
            tiempoAcumuladoSeg
        }
    }

    fun iniciar(context: Context) {
        if (juegoSeleccionado == null || estaJugando) return
        inicioTramoElapsedMs = SystemClock.elapsedRealtime()
        estaJugando = true
        refrescarTiempo()
        enviarComandoServicio(context, PlayZoneTimerService.ACTION_START_OR_UPDATE)
    }

    fun pausar(context: Context) {
        if (!estaJugando) return
        refrescarTiempo()
        tiempoAcumuladoSeg = tiempoSeg
        inicioTramoElapsedMs = null
        estaJugando = false
        enviarComandoServicio(context, PlayZoneTimerService.ACTION_PAUSE)
    }

    fun reanudar(context: Context) {
        if (juegoSeleccionado == null || estaJugando) return
        inicioTramoElapsedMs = SystemClock.elapsedRealtime()
        estaJugando = true
        refrescarTiempo()
        enviarComandoServicio(context, PlayZoneTimerService.ACTION_RESUME)
    }

    fun alternarPausa(context: Context) {
        if (estaJugando) pausar(context) else reanudar(context)
    }

    fun resetearEstado(context: Context) {
        estaJugando = false
        inicioTramoElapsedMs = null
        tiempoAcumuladoSeg = 0L
        tiempoSeg = 0L
        context.stopService(Intent(context, PlayZoneTimerService::class.java))
    }

    fun obtenerSegundosFinalesYReset(context: Context): Pair<Juego?, Long> {
        refrescarTiempo()
        val juego = juegoSeleccionado
        val totalSeg = tiempoSeg
        resetearEstado(context)
        return juego to totalSeg
    }

    private fun enviarComandoServicio(context: Context, action: String) {
        val intent = Intent(context, PlayZoneTimerService::class.java).apply {
            this.action = action
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent)
        } else {
            context.startService(intent)
        }
    }
}