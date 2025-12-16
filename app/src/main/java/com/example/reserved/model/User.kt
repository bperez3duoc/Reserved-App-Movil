package com.example.reserved.model

data class User(
    val id: Long? = null,
    val fullName: String,
    val email: String,
    val password: String
)