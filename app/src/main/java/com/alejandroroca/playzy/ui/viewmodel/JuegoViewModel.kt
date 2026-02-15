package com.alejandroroca.playzy.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alejandroroca.playzy.data.dao.JuegoDao
import com.alejandroroca.playzy.data.dao.UsuarioDao
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.data.model.SesionJuego
import com.alejandroroca.playzy.data.model.Usuario

import com.alejandroroca.playzy.util.SeguridadUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JuegoViewModel(private val juegoDao: JuegoDao,
                     private val usuarioDao: UsuarioDao
) : ViewModel() {
    var currentUserId by mutableIntStateOf(-1)
    var usuarioActivo by mutableStateOf<Usuario?>(null)
    // 👇 LISTA SOLO PARA EL HALL OF FAME (Juegos Completados)
    @OptIn(ExperimentalCoroutinesApi::class)
    val juegosCompletados: StateFlow<List<Juego>> = snapshotFlow { currentUserId }
        .flatMapLatest { id ->
            if (id != -1) juegoDao.getGamesByUser(id) else flowOf(emptyList())
        }
        .map { lista ->
            // Filtramos SOLO los completados
            lista.filter { it.estado == "Completed" }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val juegosDelUsuario: StateFlow<List<Juego>> = androidx.compose.runtime.snapshotFlow { currentUserId }
        .flatMapLatest { id ->
            if (id != -1) juegoDao.getGamesByUser(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun insertarJuego(juego: Juego) {
        if (currentUserId == -1) return
        viewModelScope.launch {
            val juegoConUsuario = juego.copy(id_usuario = currentUserId)
            juegoDao.insertGame(juego)
        }
    }
    fun registrarUsuario(name: String, username: String, email: String, passRaw: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val existe = usuarioDao.buscarPorEmail(email)
            if (existe != null) {
                onError("Ese email ya existe 💀")
            } else {
                val hash = SeguridadUtils.hashPassword(passRaw)

                val nuevoUsuario = Usuario(
                    name = name,
                    username = username,
                    email = email,
                    passwordHash = hash // ¡Guardamos el hash!
                )
                usuarioDao.registrarUsuario(nuevoUsuario)
                onSuccess()
            }
        }
    }
    fun loginUsuario(email: String, passRaw: String, onSuccess: (Int) -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            // 👇 ENCRIPTAMOS LO QUE ESCRIBE PARA COMPARARLO CON LO GUARDADO
            val hash = SeguridadUtils.hashPassword(passRaw)
            val userEncontrado = usuarioDao.login(email, hash)

            // El DAO busca el email y el HASH, nunca la contraseña plana
            val usuario = usuarioDao.login(email, hash)

            if (userEncontrado != null) {
                currentUserId = userEncontrado.id
                usuarioActivo = userEncontrado // 👈 ¡AQUÍ GUARDAMOS TUS DATOS REALES!
                onSuccess(userEncontrado.id)
            }else {
                onError()
            }
        }
    }
    @OptIn(ExperimentalCoroutinesApi::class)
    val juegosActivos: StateFlow<List<Juego>> = snapshotFlow { currentUserId }
        .flatMapLatest { id ->
            if (id != -1) juegoDao.getGamesByUser(id) else flowOf(emptyList())
        }
        .map { lista ->
            //  FILTRO ANTI-COMPLETED:
            lista.filter { it.estado != "Completed" }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())



    fun finalizarSesion(juegoId: Int, segundosJugados: Long) {
        viewModelScope.launch {
            // Conversión: Segundos -> Minutos (para tu SesionJuego)
            val minutosJugados = segundosJugados / 60

            // Si has jugado menos de 1 minuto no cuenta
            if (minutosJugados < 1) return@launch

            //  Guardamos la sesión
            val nuevaSesion = SesionJuego(
                id_juego = juegoId,
                duracionMinutos = minutosJugados,
                fecha = System.currentTimeMillis() // La fecha actual
            )
            juegoDao.insertarSesion(nuevaSesion)

            // Actualizamos el juego padre
            val horasASumar = (minutosJugados / 60).toInt()

            // Solo molestamos a la BBDD si hay horas que sumar
            if (horasASumar > 0) {
                juegoDao.sumarHorasJuego(juegoId, horasASumar)
            }
        }
    }

    fun completarJuegoConNota(gameId: Int, nota: Int?) {
        viewModelScope.launch {
            // 1. Calculamos la categoría (igual que antes)
            val categoriaAsignada = when (nota) {
                10 -> "Obra maestra"
                9 -> "Top"
                in 7..8 -> "Good"
                in 5..6 -> "Mid"
                in 1..4 -> "Malo"
                0 -> "Injugable"
                else -> "Sin categoría"
            }


            juegoDao.marcarComoCompletado(gameId, categoriaAsignada, nota)
        }
    }
    fun actualizarFotoPerfil(uri: String?) {
        viewModelScope.launch {
            usuarioActivo?.let { user ->
                // 1. Creamos una copia del usuario con la nueva foto
                val usuarioActualizado = user.copy(fotoPerfil = uri)

                // 2. Lo guardamos en la BBDD (Necesitas tener un update en tu DAO, si no lo tienes, usa insert con REPLACE)
                usuarioDao.updateUsuario(usuarioActualizado)

                // 3. Actualizamos la memoria para que se vea al instante
                usuarioActivo = usuarioActualizado
            }
        }
    }

}