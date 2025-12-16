package com.example.reserved

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.reserved.model.Booking
import com.example.reserved.network.RetrofitClient
import com.example.reserved.utils.SessionManager
import kotlinx.coroutines.launch
import java.util.Calendar

class MyBookingsActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager
    private lateinit var listView: ListView
    private lateinit var tvNoBookings: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var contentContainer: LinearLayout
    private lateinit var adapter: ArrayAdapter<Booking>
    private var bookingsList = mutableListOf<Booking>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_bookings)

        sessionManager = SessionManager(this)

        progressBar = findViewById(R.id.progressBar)
        contentContainer = findViewById(R.id.contentContainer)
        listView = findViewById(R.id.listViewBookings)
        tvNoBookings = findViewById(R.id.tvNoBookings)
        val btnBackHome = findViewById<Button>(R.id.btnBackHome)

        btnBackHome.setOnClickListener { finish() }

        listView.setOnItemClickListener { _, _, position, _ ->
            val selectedBooking = bookingsList[position]
            mostrarDialogoEdicion(selectedBooking)
        }

        recargarDatos()
    }

    private fun recargarDatos() {
        progressBar.visibility = View.VISIBLE
        contentContainer.visibility = View.GONE

        lifecycleScope.launch {
            val email = sessionManager.getUserEmail()
            if (email != null) {
                try {
                    // --- GET BOOKINGS FROM API ---
                    val response = RetrofitClient.instance.getBookings(email)

                    if (response.isSuccessful && response.body() != null) {
                        bookingsList.clear()
                        bookingsList.addAll(response.body()!!)

                        progressBar.visibility = View.GONE
                        contentContainer.visibility = View.VISIBLE

                        if (bookingsList.isEmpty()) {
                            tvNoBookings.visibility = View.VISIBLE
                            listView.visibility = View.GONE
                        } else {
                            tvNoBookings.visibility = View.GONE
                            listView.visibility = View.VISIBLE
                            adapter = ArrayAdapter(this@MyBookingsActivity, android.R.layout.simple_list_item_1, bookingsList)
                            listView.adapter = adapter
                        }
                    } else {
                        mostrarError("Error al cargar: ${response.code()}")
                    }
                } catch (e: Exception) {
                    mostrarError("Fallo de conexión.")
                    e.printStackTrace()
                }
            }
        }
    }

    private fun mostrarDialogoEdicion(booking: Booking) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_booking, null)
        val dialog = AlertDialog.Builder(this).setView(dialogView).create()

        val btnIn = dialogView.findViewById<Button>(R.id.btnEditCheckIn)
        val btnOut = dialogView.findViewById<Button>(R.id.btnEditCheckOut)
        val btnMinus = dialogView.findViewById<Button>(R.id.btnEditMinus)
        val btnPlus = dialogView.findViewById<Button>(R.id.btnEditPlus)
        val tvGuests = dialogView.findViewById<TextView>(R.id.tvEditGuests)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSaveChanges)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDeleteBooking)

        var tempIn = booking.dateIn
        var tempOut = booking.dateOut
        var tempGuests = booking.guests

        btnIn.text = "Entrada: $tempIn"
        btnOut.text = "Salida: $tempOut"
        tvGuests.text = tempGuests.toString()

        btnIn.setOnClickListener { mostrarCalendario { fecha -> tempIn = fecha; btnIn.text = "Entrada: $fecha" } }
        btnOut.setOnClickListener { mostrarCalendario { fecha -> tempOut = fecha; btnOut.text = "Salida: $fecha" } }

        btnMinus.setOnClickListener { if (tempGuests > 1) { tempGuests--; tvGuests.text = tempGuests.toString() } }
        btnPlus.setOnClickListener { if (tempGuests < 10) { tempGuests++; tvGuests.text = tempGuests.toString() } }

        // --- BOTÓN GUARDAR CAMBIOS ---
        btnSave.setOnClickListener {
            val reservaActualizada = booking.copy(dateIn = tempIn, dateOut = tempOut, guests = tempGuests)

            lifecycleScope.launch {
                try {
                    // CORRECCIÓN AQUÍ: Agregamos !! para asegurar que el ID no es nulo
                    val response = RetrofitClient.instance.updateBooking(booking.id!!, reservaActualizada)

                    if (response.isSuccessful) {
                        Toast.makeText(this@MyBookingsActivity, "Actualizado en Nube", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                        recargarDatos()
                    } else {
                        Toast.makeText(this@MyBookingsActivity, "Error al actualizar", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@MyBookingsActivity, "Error conexión", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // --- BOTÓN ELIMINAR ---
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Seguro?")
                .setPositiveButton("Sí") { _, _ ->
                    lifecycleScope.launch {
                        try {
                            // CORRECCIÓN AQUÍ: Agregamos !! para asegurar que el ID no es nulo
                            val response = RetrofitClient.instance.deleteBooking(booking.id!!)

                            if (response.isSuccessful) {
                                Toast.makeText(this@MyBookingsActivity, "Eliminado de Nube", Toast.LENGTH_SHORT).show()
                                recargarDatos()
                                dialog.dismiss()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this@MyBookingsActivity, "Error conexión", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                .setNegativeButton("No", null)
                .show()
        }

        dialog.show()
    }

    private fun mostrarCalendario(onDateSelected: (String) -> Unit) {
        val c = Calendar.getInstance()
        DatePickerDialog(this, { _, y, m, d -> onDateSelected("$d/${m+1}/$y") }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun mostrarError(msg: String) {
        tvNoBookings.text = msg
        tvNoBookings.visibility = View.VISIBLE
        progressBar.visibility = View.GONE
    }
}