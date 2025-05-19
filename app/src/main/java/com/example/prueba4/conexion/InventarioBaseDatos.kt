package com.example.prueba4.conexion

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.prueba4.dao.InventarioDao
import com.example.prueba4.modelo.MangaBBDD

@Database(entities = [MangaBBDD::class], version = 1, exportSchema = false)
abstract class InventarioBaseDatos: RoomDatabase() {

    abstract fun inventarioDao(): InventarioDao

    companion object{
        @Volatile
        private var Instance: InventarioBaseDatos?=null

        fun obtenerBaseDatos(context: Context): InventarioBaseDatos {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext, // 🛠 Se usa `applicationContext`
                    InventarioBaseDatos::class.java, "inventariodb"
                ).build().also { Instance = it }
            }
        }

    }
}