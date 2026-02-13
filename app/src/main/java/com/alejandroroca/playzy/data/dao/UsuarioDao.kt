package com.alejandroroca.playzy.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.alejandroroca.playzy.data.model.Usuario

@Dao
interface UsuarioDao {
    @Insert
    suspend fun registrarUsuario(usuario: Usuario)

    @Query("SELECT * FROM usuarios WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): Usuario?

    @Query("SELECT EXISTS(SELECT 1 FROM usuarios WHERE email = :email)")
    suspend fun emailExists(email: String): Boolean
}