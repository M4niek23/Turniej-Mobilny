package com.example.turniejmobilny.data.model.db

import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns
import com.example.turniejmobilny.data.model.db.DatabaseContract.TournamentEntry

class TournamentDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DatabaseContract.DATABASE_NAME,
    null,
    DatabaseContract.DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        val createTournamentsTable = """
            CREATE TABLE ${TournamentEntry.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${TournamentEntry.COLUMN_NAME} TEXT NOT NULL,
                ${TournamentEntry.COLUMN_SPORT_TYPE} TEXT NOT NULL,
                ${TournamentEntry.COLUMN_DATE} TEXT NOT NULL,
                ${TournamentEntry.COLUMN_CREATED_AT} INTEGER NOT NULL,
                ${TournamentEntry.COLUMN_STATUS} TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTournamentsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${TournamentEntry.TABLE_NAME}")
        onCreate(db)
    }
}
