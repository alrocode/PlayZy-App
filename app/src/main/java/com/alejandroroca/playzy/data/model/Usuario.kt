package com.alejandroroca.playzy.data.model
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, // El DNI del usuario (1, 2, 3...)

    val name: String,      // Nombre real (ej: Alejandro)
    val username: String,  // Nick (ej: ElSapoDeFuego)
    val email: String,

    // ¡OJO! Aquí guardaremos la contraseña encriptada (el churro raro)
    // para llevarte el +1 punto del proyecto.
    val passwordHash: String
)