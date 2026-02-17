package com.alejandroroca.playzy.data.model
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


    @Entity(
        tableName = "sesiones_juego",
        foreignKeys = [
            ForeignKey(
                entity = Juego::class, // El padre es el Juego
                parentColumns = ["id"],
                childColumns = ["id_juego"], // La etiqueta que apunta al juego
                onDelete = ForeignKey.CASCADE
            )
        ],
        indices = [Index(value = ["id_juego"])]
    )
    data class SesionJuego(
        @PrimaryKey(autoGenerate = true)
        val id: Int = 0,
        val fecha: Long = System.currentTimeMillis(),
        val duracionMinutos: Long,
        val id_juego: Int
    )
