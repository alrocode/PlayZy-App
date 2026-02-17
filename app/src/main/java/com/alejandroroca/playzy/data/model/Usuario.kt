package com.alejandroroca.playzy.data.model
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val username: String,
    val email: String,

    // contraseña encriptada
    val passwordHash: String,
    val fotoPerfil: String? = null
)