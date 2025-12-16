package com.example.reserved

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.preference.PreferenceManager
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.reserved.model.Booking
import com.example.reserved.network.RetrofitClient
import com.example.reserved.utils.SessionManager
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class HotelBookingActivity : AppCompatActivity() {

    private var guestCount = 1
    private lateinit var mapView: MapView
    private lateinit var sessionManager: SessionManager
    private val hotelLat = -33.4302
    private val hotelLon = -70.6392

    // Referencias de UI (Interfaz)
    private lateinit var tvTotal: TextView
    private lateinit var btnIn: Button
    private lateinit var btnOut: Button
    private lateinit var tvGuests: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configuración necesaria para el mapa (OSMDroid)
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this))
        setContentView(R.layout.activity_hotel_booking)

        sessionManager = SessionManager(this)

        setupUI()
        setupMap()
    }

    private fun setupUI() {
        // 1. Vinculamos las variables con los IDs del XML
        btnIn = findViewById<Button>(R.id.btnCheckInDate)
        btnOut = findViewById<Button>(R.id.btnCheckOutDate)
        tvGuests = findViewById<TextView>(R.id.tvGuestCount)
        tvTotal = findViewById<TextView>(R.id.tvTotalPrice)

        val btnMyBookings = findViewById<Button>(R.id.btnMyBookings)
        val btnConfirm = findViewById<Button>(R.id.btnConfirmBooking)

        // 2. Botón "Mis Reservas"
        btnMyBookings.setOnClickListener {
            if (sessionManager.isLoggedIn()) {
                startActivity(Intent(this, MyBookingsActivity::class.java))
            } else {
                mostrarAlertaRegistro()
            }
        }

        // 3. Botón "Confirmar Reserva" (Enviar a la Nube)
        btnConfirm.setOnClickListener {
            val inDate = btnIn.text.toString()
            val outDate = btnOut.text.toString()

            // Validar que se hayan seleccionado fechas
            if (inDate.contains("Seleccionar") || outDate.contains("Seleccionar")) {
                Toast.makeText(this, "Selecciona ambas fechas", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (sessionManager.isLoggedIn()) {
                val email = sessionManager.getUserEmail()

                // Validación de seguridad para evitar crashes
                if (email.isNullOrEmpty()) {
                    Toast.makeText(this, "Sesión expirada. Ingresa nuevamente.", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                    return@setOnClickListener
                }

                // Crear objeto Booking para enviar
                val newBooking = Booking(
                    userEmail = email,
                    hotelName = "Hotel Reserved Santiago",
                    dateIn = inDate,
                    dateOut = outDate,
                    guests = guestCount
                )

                // Enviar a Render usando Corrutinas
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.instance.createBooking(newBooking)
                        if (response.isSuccessful) {

                            // 📳 RECURSO NATIVO 2: VIBRACIÓN AL ÉXITO
                            vibrarExito()

                            Toast.makeText(this@HotelBookingActivity, "¡Reserva guardada con éxito!", Toast.LENGTH_LONG).show()
                            finish()
                        } else {
                            Toast.makeText(this@HotelBookingActivity, "Error del servidor: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@HotelBookingActivity, "Fallo de conexión. Revisa tu internet.", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                mostrarAlertaRegistro()
            }
        }

        // 4. Listeners de FECHAS (Calculan precio al cambiar)
        btnIn.setOnClickListener {
            mostrarFecha(true, null) { date ->
                btnIn.text = date
                calcularYMostrarTotal()
            }
        }
        btnOut.setOnClickListener {
            if (btnIn.text.contains("Seleccionar")) {
                Toast.makeText(this, "Primero selecciona fecha entrada", Toast.LENGTH_SHORT).show()
            } else {
                mostrarFecha(false, btnIn.text.toString()) { date ->
                    btnOut.text = date
                    calcularYMostrarTotal()
                }
            }
        }

        // 5. Listeners de HUÉSPEDES (Calculan precio al cambiar)
        findViewById<Button>(R.id.btnDecreaseGuests).setOnClickListener {
            if (guestCount > 1) {
                guestCount--
                tvGuests.text = "$guestCount Huésped(es)"
                calcularYMostrarTotal()
            }
        }
        findViewById<Button>(R.id.btnIncreaseGuests).setOnClickListener {
            if (guestCount < 10) {
                guestCount++
                tvGuests.text = "$guestCount Huésped(es)"
                calcularYMostrarTotal()
            }
        }
    }

    // --- FUNCIÓN PARA VIBRAR (RECURSO NATIVO) ---
    private fun vibrarExito() {
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                // Deprecated en API 26+ pero necesario para versiones viejas
                @Suppress("DEPRECATION")
                vibrator.vibrate(500)
            }
        }
    }

    // --- LÓGICA DE PRECIO ---
    private fun calcularYMostrarTotal() {
        val inText = btnIn.text.toString()
        val outText = btnOut.text.toString()

        if (inText.contains("Seleccionar") || outText.contains("Seleccionar")) {
            tvTotal.text = "Total: $0"
            return
        }

        try {
            val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
            val dateIn = sdf.parse(inText)
            val dateOut = sdf.parse(outText)

            val diff = dateOut!!.time - dateIn!!.time
            val dias = TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS)

            if (dias > 0) {
                val total = dias * guestCount * 15000
                val totalFormateado = String.format("%,d", total).replace(',', '.')
                tvTotal.text = "Total: $$totalFormateado CLP"
            } else {
                tvTotal.text = "Total: $0 (Fecha inválida)"
            }
        } catch (e: Exception) {
            tvTotal.text = "Total: $0"
        }
    }

    private fun mostrarAlertaRegistro() {
        AlertDialog.Builder(this)
            .setTitle("Cuenta Requerida")
            .setMessage("Inicia sesión o crea una cuenta para reservar.")
            .setPositiveButton("Ir a Registro") { _, _ ->
                startActivity(Intent(this, RegisterActivity::class.java))
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun setupMap() {
        mapView = findViewById(R.id.mapView)
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(15.0)
        val point = GeoPoint(hotelLat, hotelLon)
        mapView.controller.setCenter(point)
        val marker = Marker(mapView)
        marker.position = point
        marker.title = "Hotel Reserved"
        mapView.overlays.add(marker)
    }

    private fun mostrarFecha(isCheckIn: Boolean, checkInDateStr: String?, onSelect: (String) -> Unit) {
        val cal = Calendar.getInstance()
        val dpd = DatePickerDialog(this, { _, y, m, d -> onSelect("$d/${m+1}/$y") }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))

        dpd.datePicker.minDate = if (isCheckIn) System.currentTimeMillis() else {
            val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
            try {
                val date = sdf.parse(checkInDateStr!!)
                date!!.time + 86400000 // Mínimo 1 día después
            } catch (e: Exception) { System.currentTimeMillis() }
        }
        dpd.show()
    }

    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { super.onPause(); mapView.onPause() }
}