package com.example.clinicaveterinaria

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper (context: Context): SQLiteOpenHelper(context, "ClinicaDB", null, 2){
    override fun onCreate(db: SQLiteDatabase){
        val sql="""
            CREATE TABLE personal (
            id_personal INTEGER PRIMARY KEY AUTOINCREMENT,
            nombre TEXT NOT NULL,
            apellidos TEXT NOT NULL,
            direccion TEXT NOT NULL,
            telefono TEXT NOT NULL,
            correo TEXT NOT NULL,
            usuario TEXT NOT NULL,
            contrasena TEXT NOT NULL
            )
        """.trimMargin()
        db.execSQL(sql)
        crearTablaClientes(db)
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int){
        if (oldVersion < 2) {
            crearTablaClientes(db)
        }
    }
    //FUNCION PARA REGISTRAR EN TABLA PERSONAL
    fun registrarPersonal(
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String,
        correo: String,
        usuario: String,
        contrasena: String,
    ): Boolean{
        val db = writableDatabase
        return try{
            val sql="""
            INSERT INTO personal
            (nombre,apellidos,direccion,telefono,correo,usuario,contrasena)
            VALUES(?,?,?,?,?,?,?)
        """.trimIndent()
            db.execSQL(sql, arrayOf(nombre,apellidos,direccion,telefono,correo,usuario,contrasena))
            true
        }catch (e: android.database.SQLException){
            false
        }finally {
            db.close()
        }
    }

    fun checkUser(usuario: String, contrasena: String): Boolean{
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM personal WHERE usuario = ? AND contrasena = ?", arrayOf(usuario, contrasena))
        val resultado = cursor.count > 0
        cursor.close()
        db.close()
        return resultado
    }

    fun validarUsuario(usuario: String, contrasena: String): Boolean {
        return checkUser(usuario, contrasena)
    }

    private fun crearTablaClientes(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS clientes (
                id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                apellidos TEXT NOT NULL,
                direccion TEXT NOT NULL,
                telefono TEXT NOT NULL,
                correo TEXT NOT NULL
            )
        """.trimIndent())
    }

    fun registrarCliente(nombre: String, apellidos: String, direccion: String,
                         telefono: String, correo: String): Long {
        val valores = ContentValues()
        valores.put("nombre", nombre)
        valores.put("apellidos", apellidos)
        valores.put("direccion", direccion)
        valores.put("telefono", telefono)
        valores.put("correo", correo)
        return try {
            writableDatabase.insertOrThrow("clientes", null, valores)
        } catch (e: android.database.SQLException) {
            -1L
        }
    }

    fun consultarClientes(busqueda: String = ""): List<Cliente> {
        val clientes = mutableListOf<Cliente>()
        val texto = busqueda.trim()
        val sql = """
            SELECT * FROM clientes
            WHERE ? = '' OR CAST(id_cliente AS TEXT) = ?
                OR instr(lower(nombre || ' ' || apellidos), lower(?)) > 0
                OR instr(telefono, ?) > 0 OR instr(lower(correo), lower(?)) > 0
            ORDER BY id_cliente DESC
        """.trimIndent()
        readableDatabase.rawQuery(sql, arrayOf(texto, texto, texto, texto, texto)).use { cursor ->
            while (cursor.moveToNext()) {
                clientes.add(Cliente(
                    cursor.getLong(cursor.getColumnIndexOrThrow("id_cliente")),
                    cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                    cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                    cursor.getString(cursor.getColumnIndexOrThrow("telefono")),
                    cursor.getString(cursor.getColumnIndexOrThrow("correo"))
                ))
            }
        }
        return clientes
    }
}
