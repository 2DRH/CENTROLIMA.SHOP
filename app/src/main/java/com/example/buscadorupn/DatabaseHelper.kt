package com.example.buscadorupn

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.buscadorupn.model.ItemBusqueda

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, "CentrolimaDB", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        // Esta tabla local guardará una copia de lo que traigas de Azure
        db.execSQL("""
            CREATE TABLE productos (
                id INTEGER PRIMARY KEY,
                nombre TEXT,
                establecimiento TEXT,
                descripcion TEXT,
                url_imagen TEXT,
                latitud REAL,
                longitud REAL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS productos")
        onCreate(db)
    }

    // MÉTODO PARA INSERTAR: Se usará cuando agregues un producto o descargues de Azure
    fun insertarProductoLocal(item: ItemBusqueda) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put("id", item.id)
            put("nombre", item.nombre)
            put("establecimiento", item.establecimiento)
            put("descripcion", item.descripcion)
            put("url_imagen", item.urlImagen)
            put("latitud", item.latitud)
            put("longitud", item.longitud)
        }
        // CONFLICT_REPLACE evita duplicados si el ID ya existe
        db.insertWithOnConflict("productos", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        db.close()
    }

    // MÉTODO PARA LEER: Útil si el docente te pregunta "¿Cómo funciona si no hay internet?"
    fun listarProductosLocales(): List<ItemBusqueda> {
        val lista = mutableListOf<ItemBusqueda>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM productos", null)

        if (cursor.moveToFirst()) {
            do {
                lista.add(
                    ItemBusqueda(
                        cursor.getInt(0),
                        cursor.getString(1),
                        "", // Categoría (podrías agregarla a la tabla si deseas)
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getString(4),
                        cursor.getDouble(5),
                        cursor.getDouble(6)
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return lista
    }
}