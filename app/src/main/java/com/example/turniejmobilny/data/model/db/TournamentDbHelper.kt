package com.example.turniejmobilny.data.model.db

import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import android.provider.BaseColumns
import com.example.turniejmobilny.data.model.db.DatabaseContract.TournamentEntry
import com.example.turniejmobilny.data.model.db.DatabaseContract.TeamEntry
import com.example.turniejmobilny.data.model.db.DatabaseContract.MatchEntry
class TournamentDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DatabaseContract.DATABASE_NAME,
    null,
    DatabaseContract.DATABASE_VERSION
) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }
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

        val createTeamsTable = """
            CREATE TABLE ${TeamEntry.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${TeamEntry.COLUMN_TOURNAMENT_ID} INTEGER NOT NULL,
                ${TeamEntry.COLUMN_NAME} TEXT NOT NULL,
                FOREIGN KEY (${TeamEntry.COLUMN_TOURNAMENT_ID})
                    REFERENCES ${TournamentEntry.TABLE_NAME}(${BaseColumns._ID})
                    ON DELETE CASCADE
            )
        """.trimIndent()

        val createMatchesTable = """
            CREATE TABLE ${MatchEntry.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${MatchEntry.COLUMN_TOURNAMENT_ID} INTEGER NOT NULL,
                ${MatchEntry.COLUMN_HOME_TEAM_ID} INTEGER NOT NULL,
                ${MatchEntry.COLUMN_AWAY_TEAM_ID} INTEGER NOT NULL,
                ${MatchEntry.COLUMN_MATCH_DATE_TIME} TEXT NOT NULL,
                ${MatchEntry.COLUMN_PITCH} TEXT NOT NULL,
                ${MatchEntry.COLUMN_STATUS} TEXT NOT NULL,
                ${MatchEntry.COLUMN_HOME_SCORE} INTEGER,
                ${MatchEntry.COLUMN_AWAY_SCORE} INTEGER,
                FOREIGN KEY (${MatchEntry.COLUMN_TOURNAMENT_ID})
                    REFERENCES ${TournamentEntry.TABLE_NAME}(${BaseColumns._ID})
                    ON DELETE CASCADE,
                FOREIGN KEY (${MatchEntry.COLUMN_HOME_TEAM_ID})
                    REFERENCES ${TeamEntry.TABLE_NAME}(${BaseColumns._ID})
                    ON DELETE CASCADE,
                FOREIGN KEY (${MatchEntry.COLUMN_AWAY_TEAM_ID})
                    REFERENCES ${TeamEntry.TABLE_NAME}(${BaseColumns._ID})
                    ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createTournamentsTable)
        db.execSQL(createTeamsTable)
        db.execSQL(createMatchesTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${TournamentEntry.TABLE_NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${TeamEntry.TABLE_NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${MatchEntry.TABLE_NAME}")
        onCreate(db)
    }
}
