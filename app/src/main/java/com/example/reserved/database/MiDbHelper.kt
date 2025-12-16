package com.example.reserved.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MiDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DatabaseContract.DATABASE_NAME,
    null,
    DatabaseContract.DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(DatabaseContract.SQL_CREATE_ENTRIES)
        db.execSQL(DatabaseContract.SQL_CREATE_BOOKINGS)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(DatabaseContract.SQL_DELETE_ENTRIES)
        db.execSQL(DatabaseContract.SQL_DELETE_BOOKINGS)
        onCreate(db)
    }
}