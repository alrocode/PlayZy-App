package com.alejandroroca.playzy.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.alejandroroca.playzy.data.model.Juego
import kotlinx.coroutines.flow.Flow

@Dao
interface JuegoDao {
    @Query("SELECT * FROM juegos WHERE id_usuario = :userId ORDER BY titulo ASC")
    fun getGamesByUser(userId: Int): Flow<List<Juego>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: Juego)

    @Query("DELETE FROM juegos")
    suspend fun deleteAll()
}