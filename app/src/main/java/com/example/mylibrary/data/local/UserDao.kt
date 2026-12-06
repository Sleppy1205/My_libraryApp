package com.example.mylibrary.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface UserDao {

    @Query("SELECT * FROM usuario WHERE email = :email")
    suspend fun findByEmail(email: String): UsuarioEntity?

    /** Lanza SQLiteConstraintException si el correo ya existe (índice único). */
    @Insert
    suspend fun insertUsuario(usuario: UsuarioEntity): Long
}
