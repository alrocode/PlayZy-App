package com.alejandroroca.playzy.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "juegos",
    foreignKeys = [
        ForeignKey(
            entity = Usuario::class, // hace fk a la tabla alumno
            parentColumns = ["id"],
            childColumns = ["id_usuario"],
            onDelete = ForeignKey.CASCADE // borrado en cascada

        )
    ],
    indices = [Index(value = ["id_usuario"])]
)
data class Juego(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val titulo: String,
    val fechaSalida: String?,
    val imageUrl: String?,
    val estado: String,       // "Playing", "Backlog", "Completed"
    val horasJugadas: Float = 0f,

    // 👇 CAMBIO 2: Nuevos campos para lo que pides
    val genero: String? = "Desconocido",
    val descripcion: String? = "Sin descripción disponible.",
    val categoria: String? = null,
    val nota: Int? = null,
    val id_usuario: Int
)

