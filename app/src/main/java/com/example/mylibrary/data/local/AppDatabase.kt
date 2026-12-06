package com.example.mylibrary.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [GeneroEntity::class, AutorEntity::class, LibroEntity::class, UsuarioEntity::class],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun bookDao(): BookDao

    abstract fun userDao(): UserDao

    companion object {
        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "mylibrary.db")
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}
