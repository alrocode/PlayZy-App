package com.alejandroroca.playzy.data.bbdd

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.alejandroroca.playzy.data.dao.JuegoDao
import com.alejandroroca.playzy.data.dao.UsuarioDao
import com.alejandroroca.playzy.data.model.Juego
import com.alejandroroca.playzy.data.model.SesionJuego
import com.alejandroroca.playzy.data.model.Usuario

@Database(entities = [Juego::class, Usuario::class, SesionJuego::class], version = 1, exportSchema = false)
abstract class PlayZyBBDD : RoomDatabase(){
    abstract fun gameDao(): JuegoDao
    abstract fun usuarioDao(): UsuarioDao
    companion object {
        @Volatile
        private var INSTANCE: PlayZyBBDD? = null

        fun getDatabase(context: Context): PlayZyBBDD {
            // Si ya existe la devuelve si no la crea
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlayZyBBDD::class.java,
                    "playzy_bbdd" // Nombre del archivo .db
                )
                    // Esto borra la BD si cambias las tablas (útil mientras programas)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}