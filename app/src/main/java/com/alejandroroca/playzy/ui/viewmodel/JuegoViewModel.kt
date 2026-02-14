package com.alejandroroca.playzy.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alejandroroca.playzy.data.dao.JuegoDao
import com.alejandroroca.playzy.data.dao.UsuarioDao
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.data.model.Usuario
import com.alejandroroca.playzy.util.SeguridadUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JuegoViewModel(private val juegoDao: JuegoDao,
                     private val usuarioDao: UsuarioDao
) : ViewModel() {
    var currentUserId by mutableIntStateOf(-1)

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

            // El DAO busca el email y el HASH, nunca la contraseña plana
            val usuario = usuarioDao.login(email, hash)

            if (usuario != null) {
                currentUserId = usuario.id
                onSuccess(usuario.id)
            } else {
                onError()
            }
        }
    }

}