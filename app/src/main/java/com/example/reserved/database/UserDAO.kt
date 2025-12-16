package com.example.reserved.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns
import android.util.Log

class UserDAO(context: Context) {

    private val dbHelper = MiDbHelper(context)

    // --- C R E A T E (Insertar) ---
    /**
     * Inserta un nuevo usuario en la tabla 'users'.
     * Retorna el ID de la nueva fila, o -1 si falla (p. ej., email duplicado).
     */
    fun insertUser(fullName: String, email: String, passwordHash: String): Long {
        val db = dbHelper.writableDatabase // Abrir conexión en modo escritura

        val values = ContentValues().apply {
            put(DatabaseContract.UserEntry.COLUMN_NAME_FULLNAME, fullName)
            put(DatabaseContract.UserEntry.COLUMN_NAME_EMAIL, email)
            put(DatabaseContract.UserEntry.COLUMN_NAME_PASSWORD, passwordHash)
        }

        val newRowId = try {
            db.insert(DatabaseContract.UserEntry.TABLE_NAME, null, values)
        } catch (e: Exception) {
            Log.e("UserDAO", "Error al insertar usuario: ${e.message}")
            -1L
        }

        db.close()
        return newRowId
    }

    // --- R E A D (Verificación para Login) ---
    /**
     * Intenta obtener el ID de un usuario basado en email y contraseña.
     * Retorna el ID del usuario si las credenciales son correctas, o -1 si no se encuentra.
     */
    fun getUserForLogin(email: String, passwordHash: String): Long {
        val db = dbHelper.readableDatabase // Modo lectura
        var userId: Long = -1

        // Definimos las columnas que queremos consultar
        val projection = arrayOf(BaseColumns._ID)

        // La cláusula WHERE para buscar por email y contraseña
        val selection = "${DatabaseContract.UserEntry.COLUMN_NAME_EMAIL} = ? AND " +
                "${DatabaseContract.UserEntry.COLUMN_NAME_PASSWORD} = ?"

        val selectionArgs = arrayOf(email, passwordHash) // Los valores para sustituir los '?'

        val cursor = db.query(
            DatabaseContract.UserEntry.TABLE_NAME,
            projection,
            selection,
            selectionArgs,
            null,
            null,
            null
        )

        // Si el cursor tiene un resultado y puede moverse a él
        if (cursor.moveToFirst()) {
            // Obtenemos el ID del usuario
            // Nota: getColumnIndexOrThrow es más seguro que getColumnIndex
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(BaseColumns._ID))
        }

        cursor.close()
        db.close()
        return userId
    }
}