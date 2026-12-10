package com.example.turniejmobilny.data.model.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.turniejmobilny.data.model.Match
import com.example.turniejmobilny.data.model.db.DatabaseContract.MatchEntry
import com.example.turniejmobilny.data.model.db.DatabaseContract.TournamentEntry
import com.example.turniejmobilny.data.model.db.DatabaseContract.TeamEntry
object DatabaseSeederForDemoVer {

    fun resetAndSeed(context: Context) {
        val db = TournamentDbHelper(context.applicationContext).writableDatabase
        db.beginTransaction()
        try {
            db.delete(MatchEntry.TABLE_NAME, null, null)
            db.delete(TeamEntry.TABLE_NAME, null, null)
            db.delete(TournamentEntry.TABLE_NAME, null, null)
            seed(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun seed(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()

        // Turniej 1 (główny — 4 drużyny, 6 meczów)
        val t1Id = insertTournament(
            db = db,
            name = "Puchar Śląska 2026",
            sportType = "Piłka nożna halowa",
            date = "2026-12-12",
            createdAt = now,
            status = "Aktywny"
        )

        val katowiceId = insertTeam(db, t1Id, "FC Katowice")
        val chorzowId = insertTeam(db, t1Id, "GKS Chorzów")
        val zabrzeId = insertTeam(db, t1Id, "Piast Zabrze")
        val gliwiceId = insertTeam(db, t1Id, "Orzeł Gliwice")

        // 5 meczów rozegranych (GKS 6 pkt, Piast 4 pkt RB +2, Katowice 4 pkt RB +1, Orzeł 0 pkt)
        insertMatch(db, t1Id, katowiceId, chorzowId, "2026-12-12 10:00", "Boisko A", Match.STATUS_PLAYED, 2, 1)
        insertMatch(db, t1Id, zabrzeId, gliwiceId, "2026-12-12 10:00", "Boisko B", Match.STATUS_PLAYED, 3, 0)
        insertMatch(db, t1Id, katowiceId, zabrzeId, "2026-12-12 11:00", "Boisko A", Match.STATUS_PLAYED, 1, 1)
        insertMatch(db, t1Id, chorzowId, gliwiceId, "2026-12-12 11:00", "Boisko B", Match.STATUS_PLAYED, 2, 0)
        insertMatch(db, t1Id, chorzowId, zabrzeId, "2026-12-12 12:00", "Boisko A", Match.STATUS_PLAYED, 1, 0)

        // 6. mecz zaplanowany (do przetestowania wpisywania wyniku na żywo)
        insertMatch(db, t1Id, katowiceId, gliwiceId, "2026-12-12 12:00", "Boisko B", Match.STATUS_SCHEDULED, null, null)

        // Turniej 2 (dodatkowy — do testowania przełączania turniejów i obrotu ekranu)
        val t2Id = insertTournament(
            db = db,
            name = "Liga Zimowa 2026",
            sportType = "Siatkówka",
            date = "2026-12-19",
            createdAt = now - 1000,
            status = "Planowany"
        )

        val tychyId = insertTeam(db, t2Id, "Siatkarz Tychy")
        val bytomId = insertTeam(db, t2Id, "Blok Bytom")
        insertMatch(db, t2Id, tychyId, bytomId, "2026-12-19 14:00", "Hala 1", Match.STATUS_SCHEDULED, null, null)
    }

    private fun insertTournament(
        db: SQLiteDatabase,
        name: String,
        sportType: String,
        date: String,
        createdAt: Long,
        status: String
    ): Long {
        val values = ContentValues().apply {
            put(TournamentEntry.COLUMN_NAME, name)
            put(TournamentEntry.COLUMN_SPORT_TYPE, sportType)
            put(TournamentEntry.COLUMN_DATE, date)
            put(TournamentEntry.COLUMN_CREATED_AT, createdAt)
            put(TournamentEntry.COLUMN_STATUS, status)
        }
        return db.insert(TournamentEntry.TABLE_NAME, null, values)
    }

    private fun insertTeam(db: SQLiteDatabase, tournamentId: Long, name: String): Long {
        val values = ContentValues().apply {
            put(TeamEntry.COLUMN_TOURNAMENT_ID, tournamentId)
            put(TeamEntry.COLUMN_NAME, name)
        }
        return db.insert(TeamEntry.TABLE_NAME, null, values)
    }

    private fun insertMatch(
        db: SQLiteDatabase,
        tournamentId: Long,
        homeTeamId: Long,
        awayTeamId: Long,
        dateTime: String,
        pitch: String,
        status: String,
        homeScore: Int?,
        awayScore: Int?
    ): Long {
        val values = ContentValues().apply {
            put(MatchEntry.COLUMN_TOURNAMENT_ID, tournamentId)
            put(MatchEntry.COLUMN_HOME_TEAM_ID, homeTeamId)
            put(MatchEntry.COLUMN_AWAY_TEAM_ID, awayTeamId)
            put(MatchEntry.COLUMN_MATCH_DATE_TIME, dateTime)
            put(MatchEntry.COLUMN_PITCH, pitch)
            put(MatchEntry.COLUMN_STATUS, status)
            if (homeScore != null && awayScore != null) {
                put(MatchEntry.COLUMN_HOME_SCORE, homeScore)
                put(MatchEntry.COLUMN_AWAY_SCORE, awayScore)
            } else {
                putNull(MatchEntry.COLUMN_HOME_SCORE)
                putNull(MatchEntry.COLUMN_AWAY_SCORE)
            }
        }
        return db.insert(MatchEntry.TABLE_NAME, null, values)
    }
}