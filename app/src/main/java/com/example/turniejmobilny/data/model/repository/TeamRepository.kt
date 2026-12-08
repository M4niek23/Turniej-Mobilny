package com.example.turniejmobilny.data.model.repository

import android.content.ContentValues
import android.content.Context
import android.provider.BaseColumns
import com.example.turniejmobilny.data.model.Team
import com.example.turniejmobilny.data.model.db.DatabaseContract.TeamEntry
import com.example.turniejmobilny.data.model.db.TournamentDbHelper

class TeamRepository(context: Context) {

    private val dbHelper = TournamentDbHelper(context.applicationContext)

    fun insertTeam(team: Team): Long {
        val cleanName = team.name.trim()
        require(team.tournamentId > 0) { "Nieprawidłowy identyfikator turnieju" }
        require(cleanName.isNotBlank()) { "Nazwa drużyny nie może być pusta" }
        require(!teamExistsInTournament(team.tournamentId, cleanName)) {
            "Drużyna o tej nazwie już istnieje w tym turnieju"
        }

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(TeamEntry.COLUMN_TOURNAMENT_ID, team.tournamentId)
            put(TeamEntry.COLUMN_NAME, cleanName)
        }
        return db.insert(TeamEntry.TABLE_NAME, null, values)
    }

    fun getTeamById(teamId: Long): Team? {
        if (teamId <= 0) return null
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TeamEntry.TABLE_NAME,
            null,
            "${BaseColumns._ID} = ?",
            arrayOf(teamId.toString()),
            null,
            null,
            null
        )
        cursor.use {
            if (it.moveToFirst()) {
                return Team(
                    id = it.getLong(it.getColumnIndexOrThrow(BaseColumns._ID)),
                    tournamentId = it.getLong(it.getColumnIndexOrThrow(TeamEntry.COLUMN_TOURNAMENT_ID)),
                    name = it.getString(it.getColumnIndexOrThrow(TeamEntry.COLUMN_NAME))
                )
            }
        }
        return null
    }
    fun getTeamsByTournament(tournamentId: Long): List<Team> {
        if (tournamentId <= 0) return emptyList()
        val db = dbHelper.readableDatabase
        val teams = mutableListOf<Team>()

        val cursor = db.query(
            TeamEntry.TABLE_NAME,
            null,
            "${TeamEntry.COLUMN_TOURNAMENT_ID} = ?",
            arrayOf(tournamentId.toString()),
            null,
            null,
            "${TeamEntry.COLUMN_NAME} ASC"
        )

        cursor.use {
            val idIdx = it.getColumnIndexOrThrow(BaseColumns._ID)
            val tournamentIdx = it.getColumnIndexOrThrow(TeamEntry.COLUMN_TOURNAMENT_ID)
            val nameIdx = it.getColumnIndexOrThrow(TeamEntry.COLUMN_NAME)

            while (it.moveToNext()) {
                teams.add(
                    Team(
                        id = it.getLong(idIdx),
                        tournamentId = it.getLong(tournamentIdx),
                        name = it.getString(nameIdx)
                    )
                )
            }
        }
        return teams
    }

    fun deleteTeam(teamId: Long): Int {
        require(teamId > 0) { "Nieprawidłowy identyfikator drużyny" }
        val db = dbHelper.writableDatabase
        return db.delete(
            TeamEntry.TABLE_NAME,
            "${BaseColumns._ID} = ?",
            arrayOf(teamId.toString())
        )
    }

    fun teamExistsInTournament(tournamentId: Long, name: String): Boolean {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            TeamEntry.TABLE_NAME,
            arrayOf(BaseColumns._ID),
            "${TeamEntry.COLUMN_TOURNAMENT_ID} = ? AND LOWER(${TeamEntry.COLUMN_NAME}) = LOWER(?)",
            arrayOf(tournamentId.toString(), name.trim()),
            null,
            null,
            null
        )
        cursor.use {
            return it.moveToFirst()
        }
    }
}