package com.example.turniejmobilny.domain

import com.example.turniejmobilny.data.model.Match
import com.example.turniejmobilny.data.model.Team

class StandingsCalculator {

    private class MutableStats(
        val teamId: Long,
        val teamName: String,
        var played: Int = 0,
        var wins: Int = 0,
        var draws: Int = 0,
        var losses: Int = 0,
        var goalsFor: Int = 0,
        var goalsAgainst: Int = 0,
        var points: Int = 0
    ) {
        val goalDifference: Int
            get() = goalsFor - goalsAgainst
    }

    fun calculate(teams: List<Team>, matches: List<Match>): List<StandingRow> {
        val statsMap = teams.associate { team ->
            team.id to MutableStats(teamId = team.id, teamName = team.name)
        }

        for (match in matches) {
            if (match.status != Match.STATUS_PLAYED) continue
            val homeScore = match.homeScore ?: continue
            val awayScore = match.awayScore ?: continue
            if (homeScore < 0 || awayScore < 0) continue
            if (match.homeTeamId == match.awayTeamId) continue

            val homeStats = statsMap[match.homeTeamId] ?: continue
            val awayStats = statsMap[match.awayTeamId] ?: continue

            homeStats.played++
            awayStats.played++

            homeStats.goalsFor += homeScore
            homeStats.goalsAgainst += awayScore
            awayStats.goalsFor += awayScore
            awayStats.goalsAgainst += homeScore

            when {
                homeScore > awayScore -> {
                    homeStats.wins++
                    homeStats.points += POINTS_WIN
                    awayStats.losses++
                }
                homeScore < awayScore -> {
                    awayStats.wins++
                    awayStats.points += POINTS_WIN
                    homeStats.losses++
                }
                else -> {
                    homeStats.draws++
                    awayStats.draws++
                    homeStats.points += POINTS_DRAW
                    awayStats.points += POINTS_DRAW
                }
            }
        }

        val sorted = statsMap.values.sortedWith(
            compareByDescending<MutableStats> { it.points }
                .thenByDescending { it.goalDifference }
                .thenByDescending { it.goalsFor }
                .thenByDescending { it.wins }
                .thenBy { it.teamName.lowercase() }
                .thenBy { it.teamId }
        )

        return sorted.mapIndexed { index, stats ->
            StandingRow(
                position = index + 1,
                teamId = stats.teamId,
                teamName = stats.teamName,
                played = stats.played,
                wins = stats.wins,
                draws = stats.draws,
                losses = stats.losses,
                goalsFor = stats.goalsFor,
                goalsAgainst = stats.goalsAgainst,
                goalDifference = stats.goalDifference,
                points = stats.points
            )
        }
    }

    companion object {
        const val POINTS_WIN = 3
        const val POINTS_DRAW = 1
        const val POINTS_LOSS = 0
    }
}