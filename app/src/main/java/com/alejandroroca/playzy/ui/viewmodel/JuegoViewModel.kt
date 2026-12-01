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
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.userProfileChangeRequest
class JuegoViewModel(private val juegoDao: JuegoDao,
                     private val usuarioDao: UsuarioDao
) : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    var currentUserId by mutableIntStateOf(-1)
    var usuarioActivo by mutableStateOf<Usuario?>(null)
    // juegos Completados
    @OptIn(ExperimentalCoroutinesApi::class)
    val juegosCompletados: StateFlow<List<Juego>> = snapshotFlow { currentUserId }
        .flatMapLatest { id ->
            if (id != -1) juegoDao.getGamesByUser(id) else flowOf(emptyList())
        }
        .map { lista ->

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
            juegoDao.insertGame(juegoConUsuario)
        }
    }
    fun registrarUsuario(name: String, username: String, email: String, passRaw: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val emailLimpio = email.trim()
        val nombreLimpio = name.trim()
        val nickLimpio = username.trim()
        viewModelScope.launch {
            try {
                val resultado = auth.createUserWithEmailAndPassword(emailLimpio, passRaw).await()
                val firebaseUser = resultado.user
                    ?: throw Exception("No se pudo obtener el usuario creado")
                val perfilFirebase = userProfileChangeRequest {
                    displayName = "$nombreLimpio ($nickLimpio)"
                }
                firebaseUser.updateProfile(perfilFirebase).await()
                firebaseUser.sendEmailVerification().await()

                val existenteLocal = usuarioDao.buscarPorEmail(emailLimpio)
                if (existenteLocal == null) {
                    val nuevoUsuario = Usuario(
                        name = nombreLimpio,
                        username = nickLimpio,
                        email = emailLimpio,
                        passwordHash = "firebase_auth"
                    )
                    usuarioDao.registrarUsuario(nuevoUsuario)
                }

                auth.signOut()
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Error al registrar la cuenta")
            }
        }
    }
    fun loginUsuario(
        email: String,
        passRaw: String,
        onSuccess: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        val emailLimpio = email.trim()

        viewModelScope.launch {
            try {
                val resultado = auth.signInWithEmailAndPassword(emailLimpio, passRaw).await()
                val firebaseUser = resultado.user
                    ?: throw Exception("No se encontró el usuario")

                firebaseUser.reload().await()

                if (!firebaseUser.isEmailVerified) {
                    onError("Debes verificar tu correo antes de entrar. Revisa tu bandeja o spam.")
                    return@launch
                }

                var usuarioLocal = usuarioDao.buscarPorEmail(emailLimpio)
                if (usuarioLocal == null) {
                    val rawDisplay = firebaseUser.displayName.orEmpty()
                    val nombreReal = rawDisplay.substringBefore(" (").ifBlank {
                        emailLimpio.substringBefore("@").ifBlank { "gamer" }
                    }.trim()
                    val nickReal = rawDisplay.substringAfter(" (", missingDelimiterValue = "")
                        .removeSuffix(")")
                        .ifBlank { nombreReal }
                        .trim()
                    val nuevoLocal = Usuario(
                        name = nombreReal,
                        username = nickReal,
                        email = emailLimpio,
                        passwordHash = "firebase_auth"
                    )
                    usuarioDao.registrarUsuario(nuevoLocal)
                    usuarioLocal = usuarioDao.buscarPorEmail(emailLimpio)
                }

                if (usuarioLocal != null) {
                    currentUserId = usuarioLocal.id
                    usuarioActivo = usuarioLocal
                    onSuccess(usuarioLocal.id)
                } else {
                    onError("No se pudo cargar el perfil local")
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Email o contraseña incorrectos")
            }
        }
    }

    fun reenviarCorreoVerificacion(
        email: String,
        passRaw: String,
        onEnviado: () -> Unit,
        onError: (String) -> Unit
    ){
        viewModelScope.launch {
        try {
            val resultado = auth.signInWithEmailAndPassword(email.trim(), passRaw).await()
            val user = resultado.user ?: throw Exception("No se pudo iniciar sesión")
            user.reload().await()
            if (user.isEmailVerified) {
                onError("Tu correo ya está verificado, pulsa ENTRAR.")
                return@launch
            }
            user.sendEmailVerification().await()
            auth.signOut()
            onEnviado()
        } catch (e: Exception) {
            onError(e.localizedMessage ?: "No se pudo reenviar el correo")
        }
    }

    }
    fun comprobarSesionActiva(
        onSesionValida: (Int) -> Unit,
        onSinSesion: () -> Unit
    ) {
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) {
            onSinSesion()
            return
        }

        viewModelScope.launch {
            try {
                firebaseUser.reload().await()
                val emailLimpio = firebaseUser.email?.trim().orEmpty()

                if (!firebaseUser.isEmailVerified || emailLimpio.isEmpty()) {
                    auth.signOut()
                    onSinSesion()
                    return@launch
                }

                var usuarioLocal = usuarioDao.buscarPorEmail(emailLimpio)
                if (usuarioLocal == null) {
                    val rawDisplay = firebaseUser.displayName.orEmpty()
                    val nombreReal = rawDisplay.substringBefore(" (").ifBlank {
                        emailLimpio.substringBefore("@").ifBlank { "gamer" }
                    }.trim()
                    val nickReal = rawDisplay.substringAfter(" (", missingDelimiterValue = "")
                        .removeSuffix(")")
                        .ifBlank { nombreReal }
                        .trim()

                    val nuevoLocal = Usuario(
                        name = nombreReal,
                        username = nickReal,
                        email = emailLimpio,
                        passwordHash = "firebase_auth"
                    )
                    usuarioDao.registrarUsuario(nuevoLocal)
                    usuarioLocal = usuarioDao.buscarPorEmail(emailLimpio)
                }

                if (usuarioLocal != null) {
                    currentUserId = usuarioLocal.id
                    usuarioActivo = usuarioLocal
                    onSesionValida(usuarioLocal.id)
                } else {
                    onSinSesion()
                }
            } catch (e: Exception) {
                // Si falla la red al recargar pero el usuario ya estaba verificado en caché y existe en Room, le dejamos entrar offline
                val emailCache = firebaseUser.email?.trim().orEmpty()
                val usuarioLocal = if (emailCache.isNotEmpty()) usuarioDao.buscarPorEmail(emailCache) else null
                if (firebaseUser.isEmailVerified && usuarioLocal != null) {
                    currentUserId = usuarioLocal.id
                    usuarioActivo = usuarioLocal
                    onSesionValida(usuarioLocal.id)
                } else {
                    onSinSesion()
                }
            }
        }
    }

    fun cerrarSesion() {
        auth.signOut()
        currentUserId = -1
        usuarioActivo = null
    }

    fun enviarCorreoRecuperacion(
        email: String,
        onEnviado: () -> Unit,
        onError: (String) -> Unit
    ) {
        val emailLimpio = email.trim()
        if (emailLimpio.isBlank()) {
            onError("Escribe un correo electrónico válido")
            return
        }

        viewModelScope.launch {
            try {
                auth.sendPasswordResetEmail(emailLimpio).await()
                onEnviado()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "No se pudo enviar el correo de recuperación")
            }
        }
    }

    fun generarDatosDePrueba(onSuccess: () -> Unit){
        viewModelScope.launch {
            // 1. Buscamos si ya existe
            var testUser = usuarioDao.buscarPorEmail("test@test.com")
            if(testUser == null) {

                val hash = SeguridadUtils.hashPassword("1234")
                val nuevo = Usuario( //Si no existye se crea al momento
                    name = "PlayZy Tester",
                    username = "tester",
                    email = "test@test.com",
                    passwordHash = hash
                )
                usuarioDao.registrarUsuario(nuevo)
                testUser = usuarioDao.buscarPorEmail("test@test.com")
            }
                testUser?.let { usuario ->
                    currentUserId = usuario.id
                    usuarioActivo=usuario
                    juegoDao.borrarJuegosDeUsuario(usuario.id)
                    val uriElden = "android.resource://com.alejandroroca.playzy/drawable/eldenring"
                    val uriRdr2 = "android.resource://com.alejandroroca.playzy/drawable/rdr2"
                    val uriCyberpunk = "android.resource://com.alejandroroca.playzy/drawable/cyberpunk"
                    val juegoprueba1 = Juego(titulo = "Elden Ring",
                        imageUrl = uriElden,
                        fechaSalida = "2022",
                        estado = "Playing",
                        id_usuario = usuario.id,
                        genero = "Action, RPG",
                        descripcion = "Levántate, Sinluz, y déjate guiar por la gracia para esgrimir el poder del Círculo de Elden y convertirte en un Señor del Círculo en las Tierras Intermedias."                        )
                    val juegoprueba2 = Juego(
                        titulo = "Red Dead Redemption 2",
                        imageUrl = uriRdr2,
                        fechaSalida = "2018",
                        estado = "Completed",
                        id_usuario = usuario.id,
                        genero = "Action, Adventure",
                        descripcion = "América, 1899. Arthur Morgan y la banda de Van der Linde son forajidos en busca y captura. Deberán atracar, robar y luchar para sobrevivir en el escarpado territorio del corazón de los Estados Unidos."
                    )

                    val juegoprueba3 = Juego(
                        titulo = "Cyberpunk 2077",
                        imageUrl = uriCyberpunk,
                        fechaSalida = "2020",
                        estado = "Backlog",
                        id_usuario = usuario.id,
                        genero = "RPG, Cyberpunk",
                        descripcion = "Un RPG de aventura y acción de mundo abierto ambientado en la megalópolis de Night City, donde juegas como V, un mercenario ciberpunk envuelto en una lucha por la supervivencia."
                    )
                    juegoDao.insertGame(juegoprueba1)
                    juegoDao.insertGame(juegoprueba2)
                    juegoDao.insertGame(juegoprueba3)
                    kotlinx.coroutines.Dispatchers.Main.dispatch(
                        kotlin.coroutines.EmptyCoroutineContext,
                        Runnable { onSuccess() }
                    )
                }

        }
    }
    @OptIn(ExperimentalCoroutinesApi::class)
    val juegosActivos: StateFlow<List<Juego>> = snapshotFlow { currentUserId }
        .flatMapLatest { id ->
            if (id != -1) juegoDao.getGamesByUser(id) else flowOf(emptyList())
        }
        .map { lista ->

            lista.filter { it.estado != "Completed" }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())



    fun finalizarSesion(juegoId: Int, segundosJugados: Long) {
        viewModelScope.launch {

            val minutosParaHistorial = segundosJugados / 60

            //  si es menos de 1 minuto no añadimos
            if (minutosParaHistorial >= 1) {
                val nuevaSesion = SesionJuego(
                    id_juego = juegoId,
                    duracionMinutos = minutosParaHistorial,
                    fecha = System.currentTimeMillis()
                )

                juegoDao.insertarSesion(nuevaSesion)
            }
            else{return@launch}

         //actualizar
            val juegoActual = juegosActivos.value.find { it.id == juegoId }
                ?: juegosCompletados.value.find { it.id == juegoId }

            if (juegoActual != null) {

                val horasNuevas = segundosJugados / 3600f

                val totalActualizado = juegoActual.horasJugadas + horasNuevas


                juegoDao.updateHoras(juegoId, totalActualizado)
            }
        }
    }

    fun completarJuegoConNota(gameId: Int, nota: Float?) {
        viewModelScope.launch {
            val categoriaAsignada = when {
                nota == null -> "Sin categoría"
                nota == 10f -> "Obra maestra"
                nota >= 9f -> "Top"
                nota >= 7f -> "Good"
                nota >= 5f -> "Mid"
                nota >= 1f -> "Malo"
                nota >= 0f -> "Injugable"
                else -> "Sin categoría"
            }


            juegoDao.marcarComoCompletado(gameId, categoriaAsignada, nota)
        }
    }

    fun cambiarEstadoJuego(juegoId: Int, nuevoEstado: String){
        viewModelScope.launch {
            juegoDao.actualizarEstado(juegoId, nuevoEstado)
        }
    }
    fun actualizarFotoPerfil(uri: String?) {
        viewModelScope.launch {
            usuarioActivo?.let { user ->

                val usuarioActualizado = user.copy(fotoPerfil = uri)
                usuarioDao.updateUsuario(usuarioActualizado)

                usuarioActivo = usuarioActualizado
            }
        }
    }

    fun actualizarHorasJuego(juegoId: Int, nuevasHoras: Float) {
        viewModelScope.launch {
            juegoDao.updateHoras(juegoId, nuevasHoras)

        }
    }

}