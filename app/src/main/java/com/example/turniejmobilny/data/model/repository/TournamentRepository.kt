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
        validateTournament(tournament)
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(TournamentEntry.COLUMN_NAME, tournament.name.trim())
            put(TournamentEntry.COLUMN_SPORT_TYPE, tournament.sportType.trim())
            put(TournamentEntry.COLUMN_DATE, tournament.date.trim())
            put(TournamentEntry.COLUMN_CREATED_AT, tournament.createdAt)
            put(TournamentEntry.COLUMN_STATUS, tournament.status)
        }
        return db.insert(TournamentEntry.TABLE_NAME, null, values)
    }

    fun updateTournament(tournament: Tournament): Int {
        require(tournament.id > 0) {"Nieprawidłowy identyfikator turnieju"}
        validateTournament(tournament)

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(TournamentEntry.COLUMN_NAME, tournament.name.trim())
            put(TournamentEntry.COLUMN_SPORT_TYPE, tournament.sportType.trim())
            put(TournamentEntry.COLUMN_DATE, tournament.date.trim())
            put(TournamentEntry.COLUMN_STATUS, tournament.status)
        }
        return db.update(
            TournamentEntry.TABLE_NAME,
            values,
            "${BaseColumns._ID} = ?",
            arrayOf(tournament.id.toString())
        )
    }

    fun getTournamentById(id: Long): Tournament? {
        if (id <= 0) return null
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TournamentEntry.TABLE_NAME,
            null,
            "${BaseColumns._ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return Tournament(
                    id = it.getLong(it.getColumnIndexOrThrow(BaseColumns._ID)),
                    name = it.getString(it.getColumnIndexOrThrow(TournamentEntry.COLUMN_NAME)),
                    sportType = it.getString(it.getColumnIndexOrThrow(TournamentEntry.COLUMN_SPORT_TYPE)),
                    date = it.getString(it.getColumnIndexOrThrow(TournamentEntry.COLUMN_DATE)),
                    createdAt = it.getLong(it.getColumnIndexOrThrow(TournamentEntry.COLUMN_CREATED_AT)),
                    status = it.getString(it.getColumnIndexOrThrow(TournamentEntry.COLUMN_STATUS))
                )
            }
        }
        return null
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
            val dateIdx = it.getColumnIndexOrThrow(TournamentEntry.COLUMN_DATE)
            val createdIdx = it.getColumnIndexOrThrow(TournamentEntry.COLUMN_CREATED_AT)
            val statusIdx = it.getColumnIndexOrThrow(TournamentEntry.COLUMN_STATUS)

            while (it.moveToNext()) {
                tournaments.add(
                    Tournament(
                        id = it.getLong(idIdx),
                        name = it.getString(nameIdx),
                        sportType = it.getString(sportIdx),
                        date = it.getString(dateIdx),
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

    private  fun validateTournament(tournament: Tournament){
        require(tournament.name.isNotBlank()) {"Nazwa turnieju nie może być pusta"}
        require(tournament.sportType.isNotBlank()) {"Dyscyplina nie może być pusta"}
        require(tournament.date.isNotBlank()) {"Data turnieju nie może być pusta"}

    }

}