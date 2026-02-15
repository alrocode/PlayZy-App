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
                onDelete = ForeignKey.CASCADE // Si borras el juego, se borra todo
            )
        ],
        indices = [Index(value = ["id_juego"])]
    )
    data class SesionJuego(
        @PrimaryKey(autoGenerate = true)
        val id: Int = 0,
        val fecha: Long = System.currentTimeMillis(),        // Ej: "2026-02-13"
        val duracionMinutos: Long, // Cuánto tiempo has estado dándole al mando
        val id_juego: Int         // ID del juego al que pertenece esta sesión
    )
