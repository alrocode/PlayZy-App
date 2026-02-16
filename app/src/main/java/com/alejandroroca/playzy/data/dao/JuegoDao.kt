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
    suspend fun insertGame(game: Juego)

    @Insert
    suspend fun insertarSesion(sesion: SesionJuego)


    // OJO: Como guardas INT, sumaremos las horas completas.
    @Query("UPDATE juegos SET horasJugadas = horasJugadas + :nuevasHoras WHERE id = :juegoId")
    suspend fun sumarHorasJuego(juegoId: Int, nuevasHoras: Float)

    @Query("UPDATE juegos SET estado = 'Completed', categoria = :categoria, nota = :nota WHERE id = :gameId")
    suspend fun marcarComoCompletado(gameId: Int, categoria: String, nota: Int?)

    @Query("UPDATE juegos SET horasJugadas = :horas WHERE id = :id")
    suspend fun updateHoras(id: Int, horas: Float)
}