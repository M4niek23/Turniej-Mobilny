package com.example.turniejmobilny.data.model.repository

import android.content.ContentValues
import android.content.Context
import android.provider.BaseColumns
import com.example.turniejmobilny.data.model.db.DatabaseContract.TournamentEntry
import com.example.turniejmobilny.data.model.db.TournamentDbHelper
import com.example.turniejmobilny.data.model.Tournament

class TournamentRepository(context: Context) {

    private val dbHelper = TournamentDbHelper(context.applicationContext)

    fun insertTournament(tournament: Tournament): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(TournamentEntry.COLUMN_NAME, tournament.name)
            put(TournamentEntry.COLUMN_SPORT_TYPE, tournament.sportType)
            put(TournamentEntry.COLUMN_CREATED_AT, tournament.createdAt)
            put(TournamentEntry.COLUMN_STATUS, tournament.status)
        }
        return db.insert(TournamentEntry.TABLE_NAME, null, values)
    }

    fun getAllTournaments(): List<Tournament> {
        val db = dbHelper.readableDatabase
        val tournaments = mutableListOf<Tournament>()

        val cursor = db.query(
            TournamentEntry.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            "${TournamentEntry.COLUMN_CREATED_AT} DESC"
        )

        cursor.use {
            val idIdx = it.getColumnIndexOrThrow(BaseColumns._ID)
            val nameIdx = it.getColumnIndexOrThrow(TournamentEntry.COLUMN_NAME)
            val sportIdx = it.getColumnIndexOrThrow(TournamentEntry.COLUMN_SPORT_TYPE)
            val createdIdx = it.getColumnIndexOrThrow(TournamentEntry.COLUMN_CREATED_AT)
            val statusIdx = it.getColumnIndexOrThrow(TournamentEntry.COLUMN_STATUS)

            while (it.moveToNext()) {
                tournaments.add(
                    Tournament(
                        id = it.getLong(idIdx),
                        name = it.getString(nameIdx),
                        sportType = it.getString(sportIdx),
                        createdAt = it.getLong(createdIdx),
                        status = it.getString(statusIdx)
                    )
                )
            }
        }
        return tournaments
    }

    fun deleteTournament(id: Long): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            TournamentEntry.TABLE_NAME,
            "${BaseColumns._ID} = ?",
            arrayOf(id.toString())
        )
    }

    fun clearAllTournaments(): Int {
        val db = dbHelper.writableDatabase
        return db.delete(TournamentEntry.TABLE_NAME, null, null)
    }
}