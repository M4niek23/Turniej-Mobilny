package com.example.turniejmobilny.data.model.db

import android.provider.BaseColumns

object DatabaseContract {
    const val DATABASE_NAME = "turniej_mobliny.db"
    const val DATABASE_VERSION = 4

    object TournamentEntry : BaseColumns {
        const val TABLE_NAME = "tournaments"
        const val COLUMN_NAME = "name"
        const val COLUMN_SPORT_TYPE = "sport_type"
        const val COLUMN_DATE = "event_date"
        const val COLUMN_CREATED_AT = "created_at"
        const val COLUMN_STATUS = "status"
    }

    object TeamEntry : BaseColumns {
        const val TABLE_NAME = "teams"
        const val COLUMN_TOURNAMENT_ID = "tournament_id"
        const val COLUMN_NAME = "name"
    }

    object MatchEntry : BaseColumns {
        const val TABLE_NAME = "matches"
        const val COLUMN_TOURNAMENT_ID = "tournament_id"
        const val COLUMN_HOME_TEAM_ID = "home_team_id"
        const val COLUMN_AWAY_TEAM_ID = "away_team_id"
        const val COLUMN_MATCH_DATE_TIME = "match_date_time"
        const val COLUMN_PITCH = "pitch"
        const val COLUMN_STATUS = "status"
        const val COLUMN_HOME_SCORE = "home_score"
        const val COLUMN_AWAY_SCORE = "away_score"
    }
}