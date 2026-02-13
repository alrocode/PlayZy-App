package com.alejandroroca.playzy.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alejandroroca.playzy.data.dao.JuegoDao
import com.alejandroroca.playzy.data.model.Juego
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JuegoViewModel(private val juegoDao: JuegoDao) : ViewModel() {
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
}