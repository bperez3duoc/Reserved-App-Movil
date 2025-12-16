package com.example.reserved.database

import android.content.ContentValues
import android.content.Context
import android.provider.BaseColumns
import com.example.reserved.model.Booking // <--- Asegúrate de que esta línea no esté en rojo

class BookingDAO(context: Context) {
    private val dbHelper = MiDbHelper(context)

    // --- 1. INSERTAR (Crear nueva reserva) ---
    fun insertBooking(email: String, hotelName: String, dateIn: String, dateOut: String, guests: Int): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseContract.BookingEntry.COLUMN_USER_EMAIL, email)
            put(DatabaseContract.BookingEntry.COLUMN_HOTEL_NAME, hotelName)
            put(DatabaseContract.BookingEntry.COLUMN_DATE_IN, dateIn)
            put(DatabaseContract.BookingEntry.COLUMN_DATE_OUT, dateOut)
            put(DatabaseContract.BookingEntry.COLUMN_GUESTS, guests)
        }
        val id = db.insert(DatabaseContract.BookingEntry.TABLE_NAME, null, values)
        db.close()
        return id
    }

    // --- 2. ACTUALIZAR (Editar reserva existente) ---
    fun updateBooking(id: Long, dateIn: String, dateOut: String, guests: Int): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseContract.BookingEntry.COLUMN_DATE_IN, dateIn)
            put(DatabaseContract.BookingEntry.COLUMN_DATE_OUT, dateOut)
            put(DatabaseContract.BookingEntry.COLUMN_GUESTS, guests)
        }

        // Actualiza la fila donde el ID coincida
        val filasAfectadas = db.update(
            DatabaseContract.BookingEntry.TABLE_NAME,
            values,
            "${BaseColumns._ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filasAfectadas
    }

    // --- 3. ELIMINAR (Borrar reserva) ---
    fun deleteBooking(id: Long): Int {
        val db = dbHelper.writableDatabase

        // Borra solo la fila que tenga el ID correcto
        val filasEliminadas = db.delete(
            DatabaseContract.BookingEntry.TABLE_NAME,
            "${BaseColumns._ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return filasEliminadas
    }

    // --- 4. LEER (Obtener Objetos) ---
    fun getBookingsByUser(email: String): List<Booking> {
        val db = dbHelper.readableDatabase
        val lista = mutableListOf<Booking>()

        val selection = "${DatabaseContract.BookingEntry.COLUMN_USER_EMAIL} = ?"
        val selectionArgs = arrayOf(email)

        val cursor = db.query(
            DatabaseContract.BookingEntry.TABLE_NAME,
            null, selection, selectionArgs, null, null,
            "${BaseColumns._ID} DESC"
        )

        with(cursor) {
            while (moveToNext()) {
                // Obtenemos el ID (vital para editar/borrar después)
                val id = getLong(getColumnIndexOrThrow(BaseColumns._ID))
                val hotel = getString(getColumnIndexOrThrow(DatabaseContract.BookingEntry.COLUMN_HOTEL_NAME))
                val dIn = getString(getColumnIndexOrThrow(DatabaseContract.BookingEntry.COLUMN_DATE_IN))
                val dOut = getString(getColumnIndexOrThrow(DatabaseContract.BookingEntry.COLUMN_DATE_OUT))
                val gst = getInt(getColumnIndexOrThrow(DatabaseContract.BookingEntry.COLUMN_GUESTS))

                // Creamos el objeto Booking completo
                lista.add(Booking(id, email, hotel, dIn, dOut, gst))
            }
        }
        cursor.close()
        db.close()
        return lista
    }
}