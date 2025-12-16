package com.example.reserved.model

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

data class Booking(
    val id: Long? = null,
    val userEmail: String,
    val hotelName: String,
    val dateIn: String,
    val dateOut: String,
    val guests: Int
) {
    // Lógica del Precio (Punto 4 de tu cuaderno)
    fun calcularPrecioTotal(): Long {
        return try {
            val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
            val inDateObj = sdf.parse(dateIn)
            val outDateObj = sdf.parse(dateOut)

            // Calcular diferencia en días
            val diff = outDateObj!!.time - inDateObj!!.time
            val dias = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS)

            // Regla: 15.000 por huésped por día
            val precioBase = 15000
            val total = dias * guests * precioBase

            if (total < 0) 0 else total
        } catch (e: Exception) {
            0 // Si fallan las fechas, precio 0
        }
    }

    // ID Público en la lista (Punto 5 de tu cuaderno)
    override fun toString(): String {
        val total = calcularPrecioTotal()
        // Formato de dinero chileno básico
        val precioFormateado = String.format("%,d", total).replace(',', '.')

        return "Reserva #$id\n🏨 $hotelName\n📅 $dateIn - $dateOut\n👥 $guests pers. | 💰 $$precioFormateado"
    }
}