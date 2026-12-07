package com.example.turniejmobilny.data.model

data class Match(
    val id: Long = 0,
    val tournamentId: Long,
    val homeTeamId: Long,
    val awayTeamId: Long,
    val matchDateTime: String,
    val pitch: String,
    val status: String = STATUS_SCHEDULED,
    val homeScore: Int? = null,
    val awayScore: Int? = null
) {
    companion object {
        const val STATUS_SCHEDULED = "SCHEDULED"
        const val STATUS_PLAYED = "PLAYED"
    }
}