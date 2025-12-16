package com.example.reserved

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.reserved.model.User
import com.example.reserved.network.RetrofitClient
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPass = etConfirmPassword.text.toString()

            // Validaciones básicas
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPass) {
                Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // --- AQUÍ ESTÁ EL CAMBIO CLAVE ---
            // Creamos el objeto Usuario
            val newUser = User(fullName = name, email = email, password = password)

            // Enviamos a la NUBE (Render)
            lifecycleScope.launch {
                try {
                    Toast.makeText(this@RegisterActivity, "Enviando a la nube...", Toast.LENGTH_SHORT).show()

                    val response = RetrofitClient.instance.registerUser(newUser)

                    if (response.isSuccessful && response.body() != null) {
                        Toast.makeText(this@RegisterActivity, "¡Cuenta creada en Oracle Cloud!", Toast.LENGTH_LONG).show()
                        finish() // Cierra y vuelve al Login
                    } else {
                        // Si el backend dice que no (ej. email repetido)
                        val errorMsg = response.errorBody()?.string() ?: "Error desconocido"
                        Toast.makeText(this@RegisterActivity, "Error: $errorMsg", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this@RegisterActivity, "Fallo de conexión: Revisa tu internet", Toast.LENGTH_LONG).show()
                    e.printStackTrace()
                }
            }
        }
    }
}