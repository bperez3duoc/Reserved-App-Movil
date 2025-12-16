package com.example.reserved

import android.content.Intent
import android.net.Uri // <--- IMPORTANTE: Agregado para procesar el número
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.reserved.network.RetrofitClient
import com.example.reserved.utils.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

class LoginActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        sessionManager = SessionManager(this)

        // Referencias a la vista
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnCreateAccount = findViewById<Button>(R.id.btnCreateAccount)
        val btnContinueWithoutAccount = findViewById<Button>(R.id.btnContinueWithoutAccount)
        val tvIndicador = findViewById<TextView>(R.id.tvIndicador)

        // --- Referencia al botón de Llamar ---
        val btnLlamarHotel = findViewById<Button>(R.id.btnLlamarHotel)

        // 1. RECURSO NATIVO: LLAMAR AL HOTEL
        btnLlamarHotel.setOnClickListener {
            val numero = "+56930846253" // Número simulado
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$numero")
            }
            startActivity(intent)
        }

        // 2. CONSUMIR API EXTERNA (DÓLAR)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Consultamos la API pública
                val respuesta = URL("https://mindicador.cl/api").readText()

                // Procesamos el JSON
                val json = JSONObject(respuesta)
                val valorDolar = json.getJSONObject("dolar").getInt("valor")

                // Mostramos en pantalla (Volvemos al hilo principal)
                withContext(Dispatchers.Main) {
                    tvIndicador.text = "🇺🇸 Dólar hoy: $$valorDolar CLP"
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    tvIndicador.text = "Sin datos económicos"
                }
            }
        }

        // 3. LOGICA DE LOGIN (Conectar con Render)
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                val credentials = mapOf("email" to email, "password" to password)

                lifecycleScope.launch {
                    try {
                        Toast.makeText(this@LoginActivity, "Conectando...", Toast.LENGTH_SHORT).show()

                        // Llamamos al Backend en la Nube
                        val response = RetrofitClient.instance.loginUser(credentials)

                        if (response.isSuccessful && response.body() != null) {
                            // Login exitoso
                            sessionManager.saveUserSession(email)
                            Toast.makeText(this@LoginActivity, "¡Conectado a la Nube!", Toast.LENGTH_SHORT).show()
                            irAReserva()
                        } else {
                            Toast.makeText(this@LoginActivity, "Credenciales incorrectas", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@LoginActivity, "Error de conexión con el servidor", Toast.LENGTH_SHORT).show()
                        e.printStackTrace()
                    }
                }
            } else {
                Toast.makeText(this, "Por favor completa los campos", Toast.LENGTH_SHORT).show()
            }
        }

        // Boton Continuar sin Cuenta
        btnContinueWithoutAccount.setOnClickListener {
            sessionManager.logout()
            irAReserva()
        }

        // Boton para ir al Registro
        btnCreateAccount.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun irAReserva() {
        startActivity(Intent(this, HotelBookingActivity::class.java))
        finish()
    }
}