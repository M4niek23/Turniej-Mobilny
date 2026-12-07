package com.example.turniejmobilny.data.model.db

import android.provider.BaseColumns

object DatabaseContract {
    const val DATABASE_NAME = "turniej_mobliny.db"
    const val DATABASE_VERSION = 3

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
}