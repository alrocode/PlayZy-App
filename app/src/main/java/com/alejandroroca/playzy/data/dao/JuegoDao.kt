package com.alejandroroca.playzy.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.data.model.SesionJuego
import kotlinx.coroutines.flow.Flow

@Dao
interface JuegoDao {
    @Query("SELECT * FROM juegos WHERE id_usuario = :userId ORDER BY titulo ASC")
    fun getGamesByUser(userId: Int): Flow<List<Juego>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: Juego): Long

    @Query("DELETE FROM juegos WHERE id_usuario = :userId")
    suspend fun borrarJuegosDeUsuario(userId: Int)

    @Insert
    suspend fun insertarSesion(sesion: SesionJuego)

    @Query("UPDATE juegos SET estado = :nuevoEstado WHERE id = :juegoId")
    suspend fun actualizarEstado(juegoId: Int, nuevoEstado: String)

    @Query("UPDATE juegos SET horasJugadas = horasJugadas + :nuevasHoras WHERE id = :juegoId")
    suspend fun sumarHorasJuego(juegoId: Int, nuevasHoras: Float)

    @Query("UPDATE juegos SET estado = 'Completed', categoria = :categoria, nota = :nota WHERE id = :gameId")
    suspend fun marcarComoCompletado(gameId: Int, categoria: String, nota: Float?)

    @Query("UPDATE juegos SET horasJugadas = :horas WHERE id = :id")
    suspend fun updateHoras(id: Int, horas: Float)

    @Query("SELECT * FROM sesiones_juego WHERE id_juego = :juegoId")
    suspend fun getSesionesPorJuego(juegoId: Int): List<SesionJuego>

    @Query("SELECT * FROM juegos WHERE id = :juegoId LIMIT 1")
    suspend fun getGameById(juegoId: Int): Juego?

    @Query("UPDATE juegos SET imageUrl = :nuevaUrl WHERE id = :juegoId")
    suspend fun actualizarImagenJuego(juegoId: Int, nuevaUrl: String?)

    @Query("DELETE FROM sesiones_juego WHERE id_juego = :juegoId")
    suspend fun borrarSesionesDeJuego(juegoId: Int)

    @Query("DELETE FROM juegos WHERE id = :juegoId")
    suspend fun borrarJuegoPorId(juegoId: Int)
}