package com.example.clinicaveterinaria

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper (context: Context): SQLiteOpenHelper(context, "ClinicaDB", null, 6){
    private val sesion = context.applicationContext.getSharedPreferences("sesion_clinica", Context.MODE_PRIVATE)

    private fun idSesion(): String = resolverIdPersonalDeSesion(sesion.getInt("id_personal", -1)).toString()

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
        crearTablasClinicas(db)
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int){
        if (oldVersion < 2) {
            crearTablaClientes(db)
        }
        if (oldVersion < 3) {
            crearTablasClinicas(db)
        }
        if (oldVersion < 5) {
            migrarPersonalDiagnosticos(db)
        }
        if (oldVersion < 6 && !columnaExiste(db, "clientes", "id_personal")) {
            db.execSQL("ALTER TABLE clientes ADD COLUMN id_personal INTEGER NOT NULL DEFAULT 0")
        }
    }

    private fun columnaExiste(db: SQLiteDatabase, tabla: String, columna: String): Boolean {
        db.rawQuery("PRAGMA table_info($tabla)", null).use { cursor ->
            while (cursor.moveToNext()) {
                if (cursor.getString(cursor.getColumnIndexOrThrow("name")) == columna) return true
            }
        }
        return false
    }

    fun asignarRegistrosSinDueno(idPersonal: Int) {
        if (idPersonal <= 0) return
        try {
            val valores = ContentValues().apply { put("id_personal", resolverIdPersonalDeSesion(idPersonal)) }
            writableDatabase.update("clientes", valores, "id_personal = 0", null)
        } catch (_: android.database.SQLException) {
        }
    }

    private fun migrarPersonalDiagnosticos(db: SQLiteDatabase) {
        val tieneIdPersonal = db.rawQuery("PRAGMA table_info(diagnosticos)", null).use { cursor ->
            var existe = false
            while (cursor.moveToNext()) {
                if (cursor.getString(cursor.getColumnIndexOrThrow("name")) == "id_personal") existe = true
            }
            existe
        }
        if (!tieneIdPersonal) return
        db.execSQL("ALTER TABLE diagnosticos RENAME TO diagnosticos_anterior")
        crearTablasClinicas(db)
        db.execSQL("""
            INSERT INTO diagnosticos
            (id_diagnostico, id_mascota, personal, tipo, sintomas, temperatura, peso, diagnostico, gravedad, fecha, hora, estado)
            SELECT id_diagnostico, id_mascota, 'Veterinario', tipo, sintomas, temperatura, peso, diagnostico, gravedad, fecha, hora, estado
            FROM diagnosticos_anterior
        """.trimIndent())
        db.execSQL("DROP TABLE diagnosticos_anterior")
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
            SELECT ?, ?, ?, ?, ?, ?, ?
            WHERE NOT EXISTS (SELECT 1 FROM personal WHERE usuario = ? COLLATE NOCASE)
        """.trimIndent()
            db.compileStatement(sql).use { registro ->
                registro.bindAllArgsAsStrings(arrayOf(nombre, apellidos, direccion, telefono, correo, usuario, contrasena, usuario))
                registro.executeInsert() != -1L
            }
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
        asegurarUsuarioPorDefecto()
        return checkUser(usuario, contrasena)
    }

    private fun asegurarUsuarioPorDefecto() {
        val db = writableDatabase
        try {
            val cursor = db.rawQuery("SELECT count(*) FROM personal", null)
            if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                val sql = """
                    INSERT INTO personal
                    (nombre,apellidos,direccion,telefono,correo,usuario,contrasena)
                    VALUES(?,?,?,?,?,?,?)
                """.trimIndent()
                db.execSQL(sql, arrayOf("Admin", "Clinica", "Direccion", "123456789", "admin@clinica.com", "admin", "1234"))
            }
            cursor.close()
        } catch (_: android.database.SQLException) {
        } finally {
            db.close()
        }
    }

    private fun crearTablaClientes(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS clientes (
                id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                apellidos TEXT NOT NULL,
                direccion TEXT NOT NULL,
                telefono TEXT NOT NULL,
                correo TEXT NOT NULL,
                id_personal INTEGER NOT NULL DEFAULT 0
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
        valores.put("id_personal", idSesion().toInt())
        return try {
            writableDatabase.insertOrThrow("clientes", null, valores)
        } catch (e: android.database.SQLException) {
            -1L
        }
    }

    fun actualizarCliente(id: Long, nombre: String, apellidos: String, direccion: String,
                          telefono: String, correo: String): Boolean {
        val valores = ContentValues()
        valores.put("nombre", nombre)
        valores.put("apellidos", apellidos)
        valores.put("direccion", direccion)
        valores.put("telefono", telefono)
        valores.put("correo", correo)
        return try {
            writableDatabase.update("clientes", valores, "id_cliente = ? AND id_personal = ?", arrayOf(id.toString(), idSesion())) == 1
        } catch (e: android.database.SQLException) {
            false
        }
    }

    fun eliminarCliente(id: Long): Boolean {
        val dueno = idSesion()
        val db = writableDatabase
        return try {
            db.beginTransaction()
            db.delete(
                "diagnosticos",
                "id_mascota IN (SELECT id_mascota FROM mascotas WHERE id_cliente = ?)",
                arrayOf(id.toString())
            )
            db.delete("mascotas", "id_cliente = ?", arrayOf(id.toString()))
            val eliminado = db.delete("clientes", "id_cliente = ? AND id_personal = ?", arrayOf(id.toString(), dueno)) == 1
            if (eliminado) db.setTransactionSuccessful()
            eliminado
        } catch (e: android.database.SQLException) {
            false
        } finally {
            db.endTransaction()
        }
    }

    fun contarClientes(): Long {
        return android.database.DatabaseUtils.queryNumEntries(readableDatabase, "clientes", "id_personal = ?", arrayOf(idSesion()))
    }

    fun contarMascotas(): Long {
        return android.database.DatabaseUtils.queryNumEntries(
            readableDatabase, "mascotas", "id_cliente IN (SELECT id_cliente FROM clientes WHERE id_personal = ?)", arrayOf(idSesion())
        )
    }

    fun contarDiagnosticos(): Long {
        return android.database.DatabaseUtils.queryNumEntries(
            readableDatabase, "diagnosticos", "id_mascota IN (SELECT m.id_mascota FROM mascotas m JOIN clientes c ON c.id_cliente = m.id_cliente WHERE c.id_personal = ?)", arrayOf(idSesion())
        )
    }

    fun contarDiagnosticosPendientes(): Long {
        return android.database.DatabaseUtils.queryNumEntries(
            readableDatabase, "diagnosticos", "estado != ? AND id_mascota IN (SELECT m.id_mascota FROM mascotas m JOIN clientes c ON c.id_cliente = m.id_cliente WHERE c.id_personal = ?)", arrayOf("Finalizado", idSesion())
        )
    }

    fun obtenerClientes(): Cursor {
        return consultarClientes("")
    }

    fun consultarClientes(busqueda: String = ""): Cursor {
        val texto = busqueda.trim()
        val sql = """
            SELECT * FROM clientes
            WHERE id_personal = ? AND (? = '' OR CAST(id_cliente AS TEXT) = ?
                OR instr(lower(nombre || ' ' || apellidos), lower(?)) > 0
                OR instr(telefono, ?) > 0 OR instr(lower(correo), lower(?)) > 0)
            ORDER BY id_cliente DESC
        """.trimIndent()
        return readableDatabase.rawQuery(sql, arrayOf(idSesion(), texto, texto, texto, texto, texto))
    }

    private fun crearTablasClinicas(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS mascotas (
                id_mascota INTEGER PRIMARY KEY AUTOINCREMENT,
                id_cliente INTEGER NOT NULL,
                nombre TEXT NOT NULL,
                especie TEXT NOT NULL,
                raza TEXT NOT NULL,
                fecha_nacimiento TEXT NOT NULL,
                sexo TEXT NOT NULL,
                color TEXT NOT NULL,
                chip TEXT NOT NULL,
                esterilizado TEXT NOT NULL
            )
        """.trimIndent())
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS diagnosticos (
                id_diagnostico INTEGER PRIMARY KEY AUTOINCREMENT,
                id_mascota INTEGER NOT NULL,
                personal TEXT NOT NULL,
                tipo TEXT NOT NULL,
                sintomas TEXT NOT NULL,
                temperatura TEXT NOT NULL,
                peso TEXT NOT NULL,
                diagnostico TEXT NOT NULL,
                gravedad TEXT NOT NULL,
                fecha TEXT NOT NULL,
                hora TEXT NOT NULL,
                estado TEXT NOT NULL
            )
        """.trimIndent())
    }

    fun registrarMascota(id_cliente: Int, nombre: String, especie: String, raza: String, fecha_nacimiento: String, sexo: String, color: String, chip: String, esterilizado: String): Long {
        return try {
            val db = writableDatabase
            db.rawQuery("SELECT 1 FROM clientes WHERE id_cliente = ? AND id_personal = ?", arrayOf(id_cliente.toString(), idSesion())).use {
                if (!it.moveToFirst()) return -1L
            }
            val valores = ContentValues()
            valores.put("id_cliente", id_cliente)
            valores.put("nombre", nombre)
            valores.put("especie", especie)
            valores.put("raza", raza)
            valores.put("fecha_nacimiento", fecha_nacimiento)
            valores.put("sexo", sexo)
            valores.put("color", color)
            valores.put("chip", chip)
            valores.put("esterilizado", esterilizado)
            db.insertOrThrow("mascotas", null, valores)
        } catch (e: android.database.SQLException) {
            -1L
        }
    }

    fun obtenerListaClientes(): List<Cliente> {
        val lista = mutableListOf<Cliente>()
        readableDatabase.rawQuery("SELECT * FROM clientes WHERE id_personal = ? ORDER BY id_cliente ASC", arrayOf(idSesion())).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(Cliente(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente")),
                    cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                    cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                    cursor.getString(cursor.getColumnIndexOrThrow("telefono")),
                    cursor.getString(cursor.getColumnIndexOrThrow("correo"))
                ))
            }
        }
        return lista
    }

    fun obtenerMascotas(): List<Mascota> {
        val lista = mutableListOf<Mascota>()
        readableDatabase.rawQuery("SELECT * FROM mascotas WHERE id_cliente IN (SELECT id_cliente FROM clientes WHERE id_personal = ?) ORDER BY id_mascota DESC", arrayOf(idSesion())).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(Mascota(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id_mascota")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("id_cliente")),
                    cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    cursor.getString(cursor.getColumnIndexOrThrow("especie")),
                    cursor.getString(cursor.getColumnIndexOrThrow("raza")),
                    cursor.getString(cursor.getColumnIndexOrThrow("fecha_nacimiento")),
                    cursor.getString(cursor.getColumnIndexOrThrow("sexo")),
                    cursor.getString(cursor.getColumnIndexOrThrow("color")),
                    cursor.getString(cursor.getColumnIndexOrThrow("chip")),
                    cursor.getString(cursor.getColumnIndexOrThrow("esterilizado"))
                ))
            }
        }
        return lista
    }

    fun actualizarMascota(id_mascota: Int, id_cliente: Int, nombre: String, especie: String, raza: String, fecha_nacimiento: String, sexo: String, color: String, chip: String, esterilizado: String): Boolean {
        val valores = ContentValues().apply {
            put("id_cliente", id_cliente)
            put("nombre", nombre)
            put("especie", especie)
            put("raza", raza)
            put("fecha_nacimiento", fecha_nacimiento)
            put("sexo", sexo)
            put("color", color)
            put("chip", chip)
            put("esterilizado", esterilizado)
        }
        return try {
            writableDatabase.update("mascotas", valores, "id_mascota = ?", arrayOf(id_mascota.toString())) == 1
        } catch (e: android.database.SQLException) {
            false
        }
    }

    fun eliminarMascota(id_mascota: Int): Boolean {
        val db = writableDatabase
        return try {
            db.beginTransaction()
            db.delete("diagnosticos", "id_mascota = ?", arrayOf(id_mascota.toString()))
            val eliminado = db.delete("mascotas", "id_mascota = ?", arrayOf(id_mascota.toString())) == 1
            if (eliminado) db.setTransactionSuccessful()
            eliminado
        } catch (e: android.database.SQLException) {
            false
        } finally {
            db.endTransaction()
        }
    }

    fun registrarDiagnostico(id_mascota: Int, personal: String, tipo: String, sintomas: String, temperatura: String, peso: String, diagnostico: String, gravedad: String, fecha: String, hora: String, estado: String): Long {
        return try {
            val db = writableDatabase
            db.rawQuery("SELECT 1 FROM mascotas WHERE id_mascota = ? AND id_cliente IN (SELECT id_cliente FROM clientes WHERE id_personal = ?)", arrayOf(id_mascota.toString(), idSesion())).use {
                if (!it.moveToFirst()) return -1L
            }
            val valores = ContentValues()
            valores.put("id_mascota", id_mascota)
            valores.put("personal", personal)
            valores.put("tipo", tipo)
            valores.put("sintomas", sintomas)
            valores.put("temperatura", temperatura)
            valores.put("peso", peso)
            valores.put("diagnostico", diagnostico)
            valores.put("gravedad", gravedad)
            valores.put("fecha", fecha)
            valores.put("hora", hora)
            valores.put("estado", estado)
            db.insertOrThrow("diagnosticos", null, valores)
        } catch (e: android.database.SQLException) {
            -1L
        }
    }

    fun obtenerDiagnosticos(): List<Diagnostico> {
        val lista = mutableListOf<Diagnostico>()
        readableDatabase.rawQuery("SELECT * FROM diagnosticos WHERE id_mascota IN (SELECT m.id_mascota FROM mascotas m JOIN clientes c ON c.id_cliente = m.id_cliente WHERE c.id_personal = ?) ORDER BY id_diagnostico DESC", arrayOf(idSesion())).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(Diagnostico(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id_diagnostico")),
                    cursor.getInt(cursor.getColumnIndexOrThrow("id_mascota")),
                    cursor.getString(cursor.getColumnIndexOrThrow("tipo")),
                    cursor.getString(cursor.getColumnIndexOrThrow("sintomas")),
                    cursor.getString(cursor.getColumnIndexOrThrow("temperatura")),
                    cursor.getString(cursor.getColumnIndexOrThrow("peso")),
                    cursor.getString(cursor.getColumnIndexOrThrow("gravedad")),
                    cursor.getString(cursor.getColumnIndexOrThrow("fecha")),
                    cursor.getString(cursor.getColumnIndexOrThrow("personal")),
                    cursor.getString(cursor.getColumnIndexOrThrow("diagnostico")),
                    cursor.getString(cursor.getColumnIndexOrThrow("hora")),
                    cursor.getString(cursor.getColumnIndexOrThrow("estado"))
                ))
            }
        }
        return lista
    }

    fun actualizarDiagnostico(id_diagnostico: Int, id_mascota: Int, personal: String, tipo: String, sintomas: String, temperatura: String, peso: String, diagnostico: String, gravedad: String, fecha: String, hora: String, estado: String): Boolean {
        val valores = ContentValues().apply {
            put("id_mascota", id_mascota)
            put("personal", personal)
            put("tipo", tipo)
            put("sintomas", sintomas)
            put("temperatura", temperatura)
            put("peso", peso)
            put("diagnostico", diagnostico)
            put("gravedad", gravedad)
            put("fecha", fecha)
            put("hora", hora)
            put("estado", estado)
        }
        return try {
            writableDatabase.update("diagnosticos", valores, "id_diagnostico = ?", arrayOf(id_diagnostico.toString())) == 1
        } catch (e: android.database.SQLException) {
            false
        }
    }

    fun eliminarDiagnostico(id_diagnostico: Int): Boolean {
        return try {
            writableDatabase.delete(
                "diagnosticos",
                "id_diagnostico = ?",
                arrayOf(id_diagnostico.toString())
            ) == 1
        } catch (e: android.database.SQLException) {
            false
        }
    }

    fun obtenerIdPersonal(usuario: String, contrasena: String): Int? {
        readableDatabase.rawQuery(
            "SELECT id_personal FROM personal WHERE usuario = ? AND contrasena = ? ORDER BY id_personal DESC LIMIT 1",
            arrayOf(usuario, contrasena)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else null
        }
    }

    fun resolverIdPersonalDeSesion(idPersonal: Int): Int {
        if (idPersonal <= 0) return idPersonal
        readableDatabase.rawQuery(
            """
            SELECT nuevo.id_personal
            FROM personal AS actual JOIN personal AS nuevo
                ON nuevo.usuario = actual.usuario AND nuevo.contrasena = actual.contrasena
            WHERE actual.id_personal = ?
            ORDER BY nuevo.id_personal DESC LIMIT 1
            """.trimIndent(),
            arrayOf(idPersonal.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else idPersonal
        }
    }

    fun usuarioOcupado(usuario: String, idPersonal: Int): Boolean {
        readableDatabase.rawQuery(
            "SELECT 1 FROM personal WHERE usuario = ? COLLATE NOCASE AND id_personal != ?",
            arrayOf(usuario, idPersonal.toString())
        ).use { return it.moveToFirst() }
    }

    fun obtenerPersonal(idPersonal: Int = 1): Personal? {
        asegurarUsuarioPorDefecto()
        readableDatabase.rawQuery("SELECT * FROM personal WHERE id_personal = ?", arrayOf(idPersonal.toString())).use { cursor ->
            if (cursor.moveToFirst()) {
                return Personal(
                    cursor.getInt(cursor.getColumnIndexOrThrow("id_personal")),
                    cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    cursor.getString(cursor.getColumnIndexOrThrow("apellidos")),
                    cursor.getString(cursor.getColumnIndexOrThrow("direccion")),
                    cursor.getString(cursor.getColumnIndexOrThrow("telefono")),
                    cursor.getString(cursor.getColumnIndexOrThrow("correo")),
                    cursor.getString(cursor.getColumnIndexOrThrow("usuario"))
                )
            }
        }
        return null
    }

    fun actualizarPersonal(
        idPersonal: Int,
        nombre: String,
        apellidos: String,
        correo: String,
        usuario: String,
        contrasenaActual: String,
        contrasenaNueva: String?
    ): Boolean {
        asegurarUsuarioPorDefecto()
        val db = writableDatabase
        if (nombre.isBlank() || apellidos.isBlank() || usuario.isBlank() ||
            !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches() ||
            usuarioOcupado(usuario, idPersonal) ||
            (contrasenaNueva != null && contrasenaNueva.isBlank())) return false
        var passwordCorrect = false
        db.rawQuery("SELECT contrasena FROM personal WHERE id_personal = ?", arrayOf(idPersonal.toString())).use { cursor ->
            if (cursor.moveToFirst()) {
                val storedPass = cursor.getString(0)
                if (storedPass == contrasenaActual) {
                    passwordCorrect = true
                }
            }
        }
        if (!passwordCorrect) return false

        val valores = ContentValues().apply {
            put("nombre", nombre)
            put("apellidos", apellidos)
            put("correo", correo)
            put("usuario", usuario)
            if (!contrasenaNueva.isNullOrBlank()) {
                put("contrasena", contrasenaNueva)
            }
        }

        return try {
            db.update("personal", valores, "id_personal = ?", arrayOf(idPersonal.toString())) == 1
        } catch (e: android.database.SQLException) {
            false
        }
    }

    fun actualizarPerfil(
        idPersonal: Int,
        nombre: String,
        apellidos: String,
        direccion: String,
        telefono: String,
        correo: String,
        usuario: String
    ): Boolean {
        if (idPersonal <= 0 || nombre.isBlank() || apellidos.isBlank() || direccion.isBlank() ||
            telefono.isBlank() || usuario.isBlank() ||
            usuario.any { it.isWhitespace() } || correo.isBlank()) return false
        return try {
            val valores = ContentValues().apply {
                put("nombre", nombre)
                put("apellidos", apellidos)
                put("direccion", direccion)
                put("telefono", telefono)
                put("correo", correo)
                put("usuario", usuario)
            }
            // Mantener el mismo usuario es válido para cuentas creadas antes de impedir duplicados.
            val filtro = "id_personal = ? AND (usuario = ? OR NOT EXISTS (" +
                "SELECT 1 FROM personal AS otro WHERE otro.usuario = ? COLLATE NOCASE AND otro.id_personal != ?))"
            val id = idPersonal.toString()
            val argumentos = arrayOf(id, usuario, usuario, id)
            val correoValido = android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()
            if (correoValido) {
                writableDatabase.update("personal", valores, filtro, argumentos) == 1
            } else {
                // Una cuenta antigua puede conservar su correo anterior sin bloquear las demás ediciones.
                valores.remove("correo")
                writableDatabase.update(
                    "personal", valores, "$filtro AND trim(correo) = ?", argumentos + correo
                ) == 1
            }
        } catch (e: android.database.SQLException) {
            false
        }
    }

    fun recuperarContrasena(usuario: String, correo: String, nuevaContrasena: String): Boolean {
        if (usuario.isBlank() || nuevaContrasena.isBlank() ||
            !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) return false
        val db = writableDatabase
        db.beginTransaction()
        try {
            val id = db.rawQuery(
                "SELECT id_personal FROM personal WHERE usuario = ? AND correo = ? COLLATE NOCASE",
                arrayOf(usuario.trim(), correo.trim())
            ).use { cursor ->
                if (cursor.count != 1 || !cursor.moveToFirst()) return false
                cursor.getInt(0)
            }
            val valores = ContentValues().apply { put("contrasena", nuevaContrasena) }
            val actualizado = db.update("personal", valores, "id_personal = ?", arrayOf(id.toString())) == 1
            if (actualizado) db.setTransactionSuccessful()
            return actualizado
        } catch (e: android.database.SQLException) {
            return false
        } finally {
            db.endTransaction()
        }
    }
}
