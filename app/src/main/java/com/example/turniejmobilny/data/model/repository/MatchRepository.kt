package com.example.turniejmobilny.data.model.repository

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.provider.BaseColumns
import com.example.turniejmobilny.data.model.Match
import com.example.turniejmobilny.data.model.db.DatabaseContract.MatchEntry
import com.example.turniejmobilny.data.model.db.TournamentDbHelper

class MatchRepository(context: Context) {

    private val dbHelper = TournamentDbHelper(context.applicationContext)

    fun insertMatch(match: Match): Long {
        validateMatch(match)
        require(!hasPitchConflict(match.tournamentId, match.matchDateTime, match.pitch)) {
            "Konflikt terminu: to boisko jest już zajęte o podanej godzinie"
        }

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(MatchEntry.COLUMN_TOURNAMENT_ID, match.tournamentId)
            put(MatchEntry.COLUMN_HOME_TEAM_ID, match.homeTeamId)
            put(MatchEntry.COLUMN_AWAY_TEAM_ID, match.awayTeamId)
            put(MatchEntry.COLUMN_MATCH_DATE_TIME, match.matchDateTime.trim())
            put(MatchEntry.COLUMN_PITCH, match.pitch.trim())
            put(MatchEntry.COLUMN_STATUS, match.status)
            if (match.status == Match.STATUS_PLAYED) {
                put(MatchEntry.COLUMN_HOME_SCORE, match.homeScore)
                put(MatchEntry.COLUMN_AWAY_SCORE, match.awayScore)
            } else {
                putNull(MatchEntry.COLUMN_HOME_SCORE)
                putNull(MatchEntry.COLUMN_AWAY_SCORE)
            }
        }
        return db.insert(MatchEntry.TABLE_NAME, null, values)
    }

    fun getMatchesByTournament(tournamentId: Long): List<Match> {
        if (tournamentId <= 0) return emptyList()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            MatchEntry.TABLE_NAME,
            null,
            "${MatchEntry.COLUMN_TOURNAMENT_ID} = ?",
            arrayOf(tournamentId.toString()),
            null,
            null,
            "${MatchEntry.COLUMN_MATCH_DATE_TIME} ASC"
        )
        return readMatches(cursor)
    }

    fun getMatchesByTeam(tournamentId: Long, teamId: Long): List<Match> {
        if (tournamentId <= 0 || teamId <= 0) return emptyList()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            MatchEntry.TABLE_NAME,
            null,
            "${MatchEntry.COLUMN_TOURNAMENT_ID} = ? AND (${MatchEntry.COLUMN_HOME_TEAM_ID} = ? OR ${MatchEntry.COLUMN_AWAY_TEAM_ID} = ?)",
            arrayOf(tournamentId.toString(), teamId.toString(), teamId.toString()),
            null,
            null,
            "${MatchEntry.COLUMN_MATCH_DATE_TIME} ASC"
        )
        return readMatches(cursor)
    }

    fun updateMatchScore(matchId: Long, homeScore: Int?, awayScore: Int?, status: String): Int {
        require(matchId > 0) { "Nieprawidłowy identyfikator meczu" }
        if (status == Match.STATUS_PLAYED) {
            require(homeScore != null && awayScore != null) { "Podaj wynik dla rozegranego meczu" }
            require(homeScore >= 0 && awayScore >= 0) { "Wynik nie może być ujemny" }
        }

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(MatchEntry.COLUMN_STATUS, status)
            if (status == Match.STATUS_PLAYED) {
                put(MatchEntry.COLUMN_HOME_SCORE, homeScore)
                put(MatchEntry.COLUMN_AWAY_SCORE, awayScore)
            } else {
                putNull(MatchEntry.COLUMN_HOME_SCORE)
                putNull(MatchEntry.COLUMN_AWAY_SCORE)
            }
        }
        return db.update(
            MatchEntry.TABLE_NAME,
            values,
            "${BaseColumns._ID} = ?",
            arrayOf(matchId.toString())
        )
    }

    fun deleteMatch(matchId: Long): Int {
        require(matchId > 0) { "Nieprawidłowy identyfikator meczu" }
        val db = dbHelper.writableDatabase
        return db.delete(
            MatchEntry.TABLE_NAME,
            "${BaseColumns._ID} = ?",
            arrayOf(matchId.toString())
        )
    }

    fun getMatchById(matchId: Long): Match? {
        if (matchId <= 0) return null
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            MatchEntry.TABLE_NAME,
            null,
            "${BaseColumns._ID} = ?",
            arrayOf(matchId.toString()),
            null,
            null,
            null
        )
        return readMatches(cursor).firstOrNull()
    }
    fun hasPitchConflict(
        tournamentId: Long,
        matchDateTime: String,
        pitch: String,
        excludeMatchId: Long = -1L
    ): Boolean {
        val db = dbHelper.readableDatabase
        val selection = if (excludeMatchId > 0) {
            "${MatchEntry.COLUMN_TOURNAMENT_ID} = ? AND ${MatchEntry.COLUMN_MATCH_DATE_TIME} = ? AND LOWER(${MatchEntry.COLUMN_PITCH}) = LOWER(?) AND ${BaseColumns._ID} != ?"
        } else {
            "${MatchEntry.COLUMN_TOURNAMENT_ID} = ? AND ${MatchEntry.COLUMN_MATCH_DATE_TIME} = ? AND LOWER(${MatchEntry.COLUMN_PITCH}) = LOWER(?)"
        }
        val args = if (excludeMatchId > 0) {
            arrayOf(tournamentId.toString(), matchDateTime.trim(), pitch.trim(), excludeMatchId.toString())
        } else {
            arrayOf(tournamentId.toString(), matchDateTime.trim(), pitch.trim())
        }

        val cursor = db.query(
            MatchEntry.TABLE_NAME,
            arrayOf(BaseColumns._ID),
            selection,
            args,
            null,
            null,
            null
        )
        cursor.use {
            return it.moveToFirst()
        }
    }

    private fun validateMatch(match: Match) {
        require(match.tournamentId > 0) { "Nieprawidłowy identyfikator turnieju" }
        require(match.homeTeamId > 0 && match.awayTeamId > 0) { "Wybierz obie drużyny" }
        require(match.homeTeamId != match.awayTeamId) { "Drużyna nie może grać sama ze sobą" }
        require(match.matchDateTime.isNotBlank()) { "Podaj termin meczu" }
        require(match.pitch.isNotBlank()) { "Podaj nazwę lub numer boiska" }
        if (match.status == Match.STATUS_PLAYED) {
            require(match.homeScore != null && match.awayScore != null) { "Podaj wynik meczu" }
            require(match.homeScore >= 0 && match.awayScore >= 0) { "Wynik nie może być ujemny" }
        }
    }

    private fun readMatches(cursor: Cursor): List<Match> {
        val matches = mutableListOf<Match>()
        cursor.use {
            val idIdx = it.getColumnIndexOrThrow(BaseColumns._ID)
            val tournamentIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_TOURNAMENT_ID)
            val homeIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_HOME_TEAM_ID)
            val awayIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_AWAY_TEAM_ID)
            val dateTimeIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_MATCH_DATE_TIME)
            val pitchIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_PITCH)
            val statusIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_STATUS)
            val homeScoreIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_HOME_SCORE)
            val awayScoreIdx = it.getColumnIndexOrThrow(MatchEntry.COLUMN_AWAY_SCORE)

            while (it.moveToNext()) {
                matches.add(
                    Match(
                        id = it.getLong(idIdx),
                        tournamentId = it.getLong(tournamentIdx),
                        homeTeamId = it.getLong(homeIdx),
                        awayTeamId = it.getLong(awayIdx),
                        matchDateTime = it.getString(dateTimeIdx),
                        pitch = it.getString(pitchIdx),
                        status = it.getString(statusIdx),
                        homeScore = if (it.isNull(homeScoreIdx)) null else it.getInt(homeScoreIdx),
                        awayScore = if (it.isNull(awayScoreIdx)) null else it.getInt(awayScoreIdx)
                    )
                )
            }
        }
        return matches
    }
}