package com.example.reserved.network

import com.example.reserved.model.Booking
import com.example.reserved.model.User // <--- Necesitas importar el modelo User
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ===========================
    //      USUARIOS (LOGIN)
    // ===========================
    @POST("users/register")
    suspend fun registerUser(@Body user: User): Response<User>

    @POST("users/login")
    suspend fun loginUser(@Body credentials: Map<String, String>): Response<User>


    // ===========================
    //        RESERVAS
    // ===========================
    // 1. Traer reservas
    @GET("bookings/{email}")
    suspend fun getBookings(@Path("email") email: String): Response<List<Booking>>

    // 2. Crear reserva
    @POST("bookings")
    suspend fun createBooking(@Body booking: Booking): Response<Booking>

    // 3. Actualizar reserva
    @PUT("bookings/{id}")
    suspend fun updateBooking(@Path("id") id: Long, @Body booking: Booking): Response<Booking>

    // 4. Borrar reserva
    @DELETE("bookings/{id}")
    suspend fun deleteBooking(@Path("id") id: Long): Response<Void>
}