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
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class JuegoViewModel(
    private val juegoDao: JuegoDao,
    private val usuarioDao: UsuarioDao
) : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    var currentUserId by mutableIntStateOf(-1)
    var usuarioActivo by mutableStateOf<Usuario?>(null)

    // Para importar
    enum class ModoImportacion {
        FUSIONAR,
        REEMPLAZAR_TODO
    }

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
    val juegosDelUsuario: StateFlow<List<Juego>> = snapshotFlow { currentUserId }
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

    fun registrarUsuario(
        name: String,
        username: String,
        email: String,
        passRaw: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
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
    ) {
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

    fun generarDatosDePrueba(onSuccess: () -> Unit) {
        viewModelScope.launch {
            var testUser = usuarioDao.buscarPorEmail("test@test.com")
            if (testUser == null) {
                val hash = SeguridadUtils.hashPassword("1234")
                val nuevo = Usuario(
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
                usuarioActivo = usuario
                juegoDao.borrarJuegosDeUsuario(usuario.id)
                val uriElden = "android.resource://com.alejandroroca.playzy/drawable/eldenring"
                val uriRdr2 = "android.resource://com.alejandroroca.playzy/drawable/rdr2"
                val uriCyberpunk = "android.resource://com.alejandroroca.playzy/drawable/cyberpunk"
                val juegoprueba1 = Juego(
                    titulo = "Elden Ring",
                    imageUrl = uriElden,
                    fechaSalida = "2022",
                    estado = "Playing",
                    id_usuario = usuario.id,
                    genero = "Action, RPG",
                    descripcion = "Levántate, Sinluz, y déjate guiar por la gracia para esgrimir el poder del Círculo de Elden y convertirte en un Señor del Círculo en las Tierras Intermedias."
                )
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

            // si es menos de 1 minuto no añadimos
            if (minutosParaHistorial >= 1) {
                val nuevaSesion = SesionJuego(
                    id_juego = juegoId,
                    duracionMinutos = minutosParaHistorial,
                    fecha = System.currentTimeMillis()
                )
                juegoDao.insertarSesion(nuevaSesion)
            } else {
                return@launch
            }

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
                nota >= 9.5f -> "Obra maestra"
                nota >= 8.5f -> "Top"
                nota >= 6.5f -> "Good"
                nota >= 5.5f -> "Mid"
                nota >= 3.0f -> "Malo"
                nota >= 0.0f -> "Injugable"
                else -> "Sin categoría"
            }

            juegoDao.marcarComoCompletado(gameId, categoriaAsignada, nota)
        }
    }

    fun cambiarEstadoJuego(juegoId: Int, nuevoEstado: String) {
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

    fun actualizarPerfilUsuario(
        nuevoNombre: String,
        nuevoUsername: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val nombreLimpio = nuevoNombre.trim()
        val nickLimpio = nuevoUsername.trim()
        val usuarioActual = usuarioActivo
        val firebaseUser = auth.currentUser

        if (usuarioActual == null || firebaseUser == null) {
            onError("No hay una sesión activa")
            return
        }

        viewModelScope.launch {
            try {
                val perfilFirebase = userProfileChangeRequest {
                    displayName = "$nombreLimpio ($nickLimpio)"
                }
                firebaseUser.updateProfile(perfilFirebase).await()

                val usuarioActualizado = usuarioActual.copy(
                    name = nombreLimpio,
                    username = nickLimpio
                )
                usuarioDao.updateUsuario(usuarioActualizado)
                usuarioActivo = usuarioActualizado
                onSuccess()
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "No se pudieron guardar los cambios")
            }
        }
    }

    fun actualizarHorasJuego(juegoId: Int, nuevasHoras: Float) {
        viewModelScope.launch {
            juegoDao.updateHoras(juegoId, nuevasHoras)
        }
    }

    fun actualizarImagenJuego(juegoId: Int, nuevaUrl: String?) {
        viewModelScope.launch {
            juegoDao.actualizarImagenJuego(juegoId, nuevaUrl)
        }
    }
    fun eliminarJuego(juegoId: Int, context: android.content.Context) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            juegoDao.borrarSesionesDeJuego(juegoId)
            juegoDao.borrarJuegoPorId(juegoId)

            // Borra las portadas recortadas y la copia original de ese juego
            val dirCovers = java.io.File(context.filesDir, "playzy_covers")
            dirCovers.listFiles { f -> f.name.startsWith("cover_${juegoId}_") }?.forEach { it.delete() }
            java.io.File(java.io.File(context.filesDir, "playzy_covers_orig"), "orig_${juegoId}.jpg").delete()

            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                if (com.alejandroroca.playzy.util.SesionPlayZoneManager.juegoSeleccionado?.id == juegoId) {
                    com.alejandroroca.playzy.util.SesionPlayZoneManager.resetearEstado(context)
                    com.alejandroroca.playzy.util.SesionPlayZoneManager.seleccionarJuego(null)
                }
            }
        }
    }

    fun exportarBackupZip(
        uriDestino: android.net.Uri,
        context: android.content.Context,
        onExito: () -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = currentUserId
        val user = usuarioActivo
        if (userId == -1 || user == null) {
            onError("No hay ningún usuario activo para exportar")
            return
        }

        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val juegosActuales = juegosDelUsuario.value
                val carpetaTemp = java.io.File(context.cacheDir, "playzy_export_tmp").apply {
                    deleteRecursively()
                    mkdirs()
                }
                val dirOriginales = java.io.File(context.filesDir, "playzy_covers_orig")
                val entradasImagenes = mutableListOf<Pair<String, java.io.File>>()

                var fotoZipPath: String? = null
                user.fotoPerfil?.let { fotoStr ->
                    val archFoto = copiarUriAArchivoTemporal(context, fotoStr, carpetaTemp, "avatar_$userId")
                    if (archFoto != null) {
                        val entryName = "images/${archFoto.name}"
                        entradasImagenes.add(entryName to archFoto)
                        fotoZipPath = entryName
                    }
                }

                val jsonJuegos = org.json.JSONArray()
                juegosActuales.forEachIndexed { idx, juego ->
                    var portadaZipPath: String? = null
                    juego.imageUrl?.let { imgStr ->
                        if (!imgStr.startsWith("android.resource://")) {
                            val archPortada = copiarUriAArchivoTemporal(
                                context,
                                imgStr,
                                carpetaTemp,
                                "portada_${juego.id}_$idx"
                            )
                            if (archPortada != null) {
                                val entryName = "images/${archPortada.name}"
                                entradasImagenes.add(entryName to archPortada)
                                portadaZipPath = entryName
                            }
                        }
                    }

                    // También guardamos la foto original sin recortar si existe para ese juego
                    var originalZipPath: String? = null
                    val archivoOriginal = java.io.File(dirOriginales, "orig_${juego.id}.jpg")
                    if (archivoOriginal.exists()) {
                        val copiaOrig = java.io.File(carpetaTemp, "orig_${juego.id}_$idx.jpg")
                        archivoOriginal.copyTo(copiaOrig, overwrite = true)
                        val entryNameOrig = "images/${copiaOrig.name}"
                        entradasImagenes.add(entryNameOrig to copiaOrig)
                        originalZipPath = entryNameOrig
                    }

                    val sesiones = juegoDao.getSesionesPorJuego(juego.id)
                    val jsonSesiones = org.json.JSONArray()
                    sesiones.forEach { sesion ->
                        jsonSesiones.put(
                            org.json.JSONObject().apply {
                                put("fecha", sesion.fecha)
                                put("duracionMinutos", sesion.duracionMinutos)
                            }
                        )
                    }

                    jsonJuegos.put(
                        org.json.JSONObject().apply {
                            put("titulo", juego.titulo)
                            put("fechaSalida", juego.fechaSalida ?: org.json.JSONObject.NULL)
                            put("imageUrlOriginal", juego.imageUrl ?: org.json.JSONObject.NULL)
                            put("imageZipPath", portadaZipPath ?: org.json.JSONObject.NULL)
                            put("originalZipPath", originalZipPath ?: org.json.JSONObject.NULL)
                            put("estado", juego.estado)
                            put("horasJugadas", juego.horasJugadas.toDouble())
                            put("genero", juego.genero ?: org.json.JSONObject.NULL)
                            put("descripcion", juego.descripcion ?: org.json.JSONObject.NULL)
                            put("categoria", juego.categoria ?: org.json.JSONObject.NULL)
                            put("nota", juego.nota?.toDouble() ?: org.json.JSONObject.NULL)
                            put("sesiones", jsonSesiones)
                        }
                    )
                }

                val rootJson = org.json.JSONObject().apply {
                    put("version", 1)
                    put("exportedAt", System.currentTimeMillis())
                    put(
                        "usuario",
                        org.json.JSONObject().apply {
                            put("name", user.name)
                            put("username", user.username)
                            put("email", user.email)
                            put("fotoZipPath", fotoZipPath ?: org.json.JSONObject.NULL)
                        }
                    )
                    put("juegos", jsonJuegos)
                }

                context.contentResolver.openOutputStream(uriDestino)?.use { outStream ->
                    java.util.zip.ZipOutputStream(java.io.BufferedOutputStream(outStream)).use { zipOut ->
                        zipOut.putNextEntry(java.util.zip.ZipEntry("backup.json"))
                        zipOut.write(rootJson.toString(2).toByteArray(Charsets.UTF_8))
                        zipOut.closeEntry()

                        entradasImagenes.forEach { (zipEntryName, archivo) ->
                            zipOut.putNextEntry(java.util.zip.ZipEntry(zipEntryName))
                            archivo.inputStream().use { input -> input.copyTo(zipOut) }
                            zipOut.closeEntry()
                        }
                    }
                } ?: throw Exception("No se pudo abrir el archivo de destino")

                carpetaTemp.deleteRecursively()
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    onExito()
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    onError(e.localizedMessage ?: "Error al exportar el .zip")
                }
            }
        }
    }

    fun prepararBackupZipParaCompartir(
        context: android.content.Context,
        onListo: (android.net.Uri) -> Unit,
        onError: (String) -> Unit
    ) {
        val carpetaCompartir = java.io.File(context.cacheDir, "shared_backups").apply {
            deleteRecursively()
            mkdirs()
        }
        val archivoZip = java.io.File(carpetaCompartir, "playzy_backup.zip")
        val uriLocal = android.net.Uri.fromFile(archivoZip)

        exportarBackupZip(
            uriDestino = uriLocal,
            context = context,
            onExito = {
                try {
                    val contentUri = androidx.core.content.FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        archivoZip
                    )
                    onListo(contentUri)
                } catch (e: Exception) {
                    onError(e.localizedMessage ?: "No se pudo preparar el archivo para compartir")
                }
            },
            onError = onError
        )
    }

    fun importarBackupZip(
        uriOrigen: android.net.Uri,
        modo: ModoImportacion,
        context: android.content.Context,
        onExito: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        val userId = currentUserId
        if (userId == -1) {
            onError("No hay ningún usuario activo para importar")
            return
        }

        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val carpetaExtraccion = java.io.File(context.cacheDir, "playzy_import_tmp").apply {
                    deleteRecursively()
                    mkdirs()
                }
                val carpetaMedia = java.io.File(context.filesDir, "playzy_media_$userId").apply {
                    mkdirs()
                }
                val dirOriginales = java.io.File(context.filesDir, "playzy_covers_orig").apply {
                    mkdirs()
                }

                context.contentResolver.openInputStream(uriOrigen)?.use { inStream ->
                    java.util.zip.ZipInputStream(java.io.BufferedInputStream(inStream)).use { zipIn ->
                        var entry = zipIn.nextEntry
                        while (entry != null) {
                            val limpio = entry.name.replace("\\", "/")
                            if (!entry.isDirectory && !limpio.contains("..")) {
                                val outFile = java.io.File(carpetaExtraccion, limpio)
                                outFile.parentFile?.mkdirs()
                                outFile.outputStream().use { out -> zipIn.copyTo(out) }
                            }
                            zipIn.closeEntry()
                            entry = zipIn.nextEntry
                        }
                    }
                } ?: throw Exception("No se pudo leer el archivo .zip seleccionado")

                val archivoJson = java.io.File(carpetaExtraccion, "backup.json")
                if (!archivoJson.exists()) {
                    throw Exception("El archivo .zip no contiene backup.json")
                }

                val rootJson = org.json.JSONObject(archivoJson.readText(Charsets.UTF_8))

                val usuarioObj = rootJson.optJSONObject("usuario")
                val fotoZip = usuarioObj?.optString("fotoZipPath")?.takeIf { it.isNotBlank() && it != "null" }
                var nuevaFotoUri: String? = null
                if (fotoZip != null) {
                    val origenFoto = java.io.File(carpetaExtraccion, fotoZip)
                    if (origenFoto.exists()) {
                        val destFoto = java.io.File(carpetaMedia, "perfil_${System.currentTimeMillis()}_${origenFoto.name}")
                        origenFoto.copyTo(destFoto, overwrite = true)
                        nuevaFotoUri = android.net.Uri.fromFile(destFoto).toString()
                    }
                }

                if (modo == ModoImportacion.REEMPLAZAR_TODO) {
                    juegoDao.borrarJuegosDeUsuario(userId)
                }

                val juegosExistentes = if (modo == ModoImportacion.FUSIONAR) {
                    juegoDao.getGamesByUser(userId).firstOrNull() ?: emptyList()
                } else {
                    emptyList()
                }

                val juegosArray = rootJson.optJSONArray("juegos") ?: org.json.JSONArray()
                var totalAnadidos = 0

                for (i in 0 until juegosArray.length()) {
                    val item = juegosArray.getJSONObject(i)
                    val titulo = item.optString("titulo").trim()
                    if (titulo.isEmpty()) continue

                    val yaExiste = modo == ModoImportacion.FUSIONAR &&
                            juegosExistentes.any { it.titulo.equals(titulo, ignoreCase = true) }

                    if (yaExiste) {
                        continue
                    }

                    val portadaZip = item.optString("imageZipPath").takeIf { it.isNotBlank() && it != "null" }
                    val portadaOriginal = item.optString("imageUrlOriginal").takeIf { it.isNotBlank() && it != "null" }

                    val imagenFinal = if (portadaZip != null && java.io.File(carpetaExtraccion, portadaZip).exists()) {
                        val origenPortada = java.io.File(carpetaExtraccion, portadaZip)
                        val destPortada = java.io.File(carpetaMedia, "portada_${System.currentTimeMillis()}_${i}_${origenPortada.name}")
                        origenPortada.copyTo(destPortada, overwrite = true)
                        android.net.Uri.fromFile(destPortada).toString()
                    } else {
                        portadaOriginal
                    }

                    val fechaSalida = item.optString("fechaSalida").takeIf { it.isNotBlank() && it != "null" }
                    val estado = item.optString("estado", "Backlog")
                    val horasJugadas = item.optDouble("horasJugadas", 0.0).toFloat()
                    val genero = item.optString("genero").takeIf { it.isNotBlank() && it != "null" } ?: "Desconocido"
                    val descripcion = item.optString("descripcion").takeIf { it.isNotBlank() && it != "null" } ?: "Sin descripción disponible."
                    val categoria = item.optString("categoria").takeIf { it.isNotBlank() && it != "null" }
                    val nota = if (item.has("nota") && !item.isNull("nota")) {
                        item.optDouble("nota").toFloat()
                    } else {
                        null
                    }

                    val nuevoJuego = Juego(
                        titulo = titulo,
                        fechaSalida = fechaSalida,
                        imageUrl = imagenFinal,
                        estado = estado,
                        horasJugadas = horasJugadas,
                        genero = genero,
                        descripcion = descripcion,
                        categoria = categoria,
                        nota = nota,
                        id_usuario = userId
                    )
                    val juegoIdDestino = juegoDao.insertGame(nuevoJuego).toInt()

                    // Restaura la foto original sin recortar para que funcione el botón "Original"
                    val originalZip = item.optString("originalZipPath")
                        .takeIf { it.isNotBlank() && it != "null" }
                    if (originalZip != null) {
                        val origenOriginal = java.io.File(carpetaExtraccion, originalZip)
                        if (origenOriginal.exists()) {
                            val destOriginal = java.io.File(dirOriginales, "orig_${juegoIdDestino}.jpg")
                            origenOriginal.copyTo(destOriginal, overwrite = true)
                        }
                    }

                    val sesionesArray = item.optJSONArray("sesiones") ?: org.json.JSONArray()
                    for (s in 0 until sesionesArray.length()) {
                        val sObj = sesionesArray.getJSONObject(s)
                        val fechaSesion = sObj.optLong("fecha", System.currentTimeMillis())
                        val duracionMin = sObj.optLong("duracionMinutos", 0L)
                        juegoDao.insertarSesion(
                            SesionJuego(
                                fecha = fechaSesion,
                                duracionMinutos = duracionMin,
                                id_juego = juegoIdDestino
                            )
                        )
                    }

                    totalAnadidos++
                }

                if (nuevaFotoUri != null) {
                    usuarioActivo?.let { actual ->
                        val userActualizado = actual.copy(fotoPerfil = nuevaFotoUri)
                        usuarioDao.updateUsuario(userActualizado)
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                            usuarioActivo = userActualizado
                        }
                    }
                }

                carpetaExtraccion.deleteRecursively()
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    onExito(totalAnadidos)
                }
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    onError(e.localizedMessage ?: "Error al importar el .zip")
                }
            }
        }
    }

    private fun copiarUriAArchivoTemporal(
        context: android.content.Context,
        uriStr: String,
        carpetaDestino: java.io.File,
        prefijo: String
    ): java.io.File? {
        return try {
            val uri = android.net.Uri.parse(uriStr)
            if (uri.scheme == "file") {
                val origen = uri.path?.let { java.io.File(it) } ?: return null
                if (!origen.exists()) return null
                val ext = origen.extension.ifBlank { "jpg" }
                val outFile = java.io.File(carpetaDestino, "$prefijo.$ext")
                origen.copyTo(outFile, overwrite = true)
                return outFile
            }
            val ext = context.contentResolver.getType(uri)
                ?.substringAfter("/")
                ?.substringBefore("+")
                ?: "jpg"
            val outFile = java.io.File(carpetaDestino, "$prefijo.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            outFile
        } catch (_: Exception) {
            null
        }
    }
}