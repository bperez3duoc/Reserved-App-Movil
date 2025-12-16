package com.example.reserved.database

import android.provider.BaseColumns

object DatabaseContract {
    const val DATABASE_NAME = "ReservedDB.db"
    const val DATABASE_VERSION = 2 // ¡Versión actualizada!

    object UserEntry : BaseColumns {
        const val TABLE_NAME = "users"
        const val COLUMN_NAME_FULLNAME = "full_name"
        const val COLUMN_NAME_EMAIL = "email"
        const val COLUMN_NAME_PASSWORD = "password"
    }

    object BookingEntry : BaseColumns {
        const val TABLE_NAME = "bookings"
        const val COLUMN_USER_EMAIL = "user_email"
        const val COLUMN_HOTEL_NAME = "hotel_name"
        const val COLUMN_DATE_IN = "date_in"
        const val COLUMN_DATE_OUT = "date_out"
        const val COLUMN_GUESTS = "guests"
    }

    const val SQL_CREATE_ENTRIES =
        "CREATE TABLE ${UserEntry.TABLE_NAME} (" +
                "${BaseColumns._ID} INTEGER PRIMARY KEY," +
                "${UserEntry.COLUMN_NAME_FULLNAME} TEXT," +
                "${UserEntry.COLUMN_NAME_EMAIL} TEXT UNIQUE," +
                "${UserEntry.COLUMN_NAME_PASSWORD} TEXT)"

    const val SQL_CREATE_BOOKINGS =
        "CREATE TABLE ${BookingEntry.TABLE_NAME} (" +
                "${BaseColumns._ID} INTEGER PRIMARY KEY," +
                "${BookingEntry.COLUMN_USER_EMAIL} TEXT," +
                "${BookingEntry.COLUMN_HOTEL_NAME} TEXT," +
                "${BookingEntry.COLUMN_DATE_IN} TEXT," +
                "${BookingEntry.COLUMN_DATE_OUT} TEXT," +
                "${BookingEntry.COLUMN_GUESTS} INTEGER)"

    const val SQL_DELETE_ENTRIES = "DROP TABLE IF EXISTS ${UserEntry.TABLE_NAME}"
    const val SQL_DELETE_BOOKINGS = "DROP TABLE IF EXISTS ${BookingEntry.TABLE_NAME}"
}