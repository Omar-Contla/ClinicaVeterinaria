package com.example.clinicaveterinaria

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper (context: Context): SQLiteOpenHelper(context, "ClinicaDB", null, 1){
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
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int){
        TODO("Not yet implemented")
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
}
