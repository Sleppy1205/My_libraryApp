package com.example.mylibrary.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Tabla maestra: géneros. */
@Entity(tableName = "genero", indices = [Index(value = ["nombre"], unique = true)])
data class GeneroEntity(
    @PrimaryKey(autoGenerate = true) val idGenero: Int = 0,
    val nombre: String,
    val descripcion: String = ""
)

/** Tabla maestra: autores. */
@Entity(tableName = "autor", indices = [Index(value = ["nombre"], unique = true)])
data class AutorEntity(
    @PrimaryKey(autoGenerate = true) val idAutor: Int = 0,
    val nombre: String
)

/** Tabla transaccional: libros. */
@Entity(
    tableName = "libro",
    foreignKeys = [
        ForeignKey(
            entity = AutorEntity::class,
            parentColumns = ["idAutor"],
            childColumns = ["idAutor"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = GeneroEntity::class,
            parentColumns = ["idGenero"],
            childColumns = ["idGenero"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["idUsuario"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("idAutor"), Index("idGenero"), Index("idUsuario")]
)
data class LibroEntity(
    @PrimaryKey(autoGenerate = true) val idLibro: Int = 0,
    val idUsuario: Int,
    val titulo: String,
    val idAutor: Int,
    val idGenero: Int,
    val numeroPaginas: Int,
    val estado: String,
    val calificacion: Int,
    val favorito: Boolean,
    val sinopsis: String,
    val colorPortada: Int,
    val fechaRegistro: Long,
    val paginaActual: Int = 0,
    val motivoAbandono: String = "",
    val portada: String = ""
)

/** Cuentas locales. La contraseña nunca se guarda en claro: solo su hash PBKDF2 y la sal (hexadecimal). */
@Entity(tableName = "usuario", indices = [Index(value = ["email"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val idUsuario: Int = 0,
    val nombre: String,
    val email: String,
    val passwordHash: String,
    val salt: String
)

/** Resultado del JOIN libro + autor + género. */
data class LibroConDetalle(
    @Embedded val libro: LibroEntity,
    val autorNombre: String,
    val generoNombre: String
)
