package com.example.turniejmobilny.domain

import com.example.turniejmobilny.data.model.Match
import com.example.turniejmobilny.data.model.Team
import org.junit.Assert.assertEquals
import org.junit.Test

class StandingsCalculatorTest {

    private val calculator = StandingsCalculator()

    @Test
    fun `poprawnie wylicza punkty, bilans i pozycje dla rozegranych meczow`() {
        val teams = listOf(
            Team(id = 1, tournamentId = 1, name = "Alpha"),
            Team(id = 2, tournamentId = 1, name = "Beta"),
            Team(id = 3, tournamentId = 1, name = "Gamma")
        )
        val matches = listOf(
            Match(1, 1, 1, 2, "2026-06-01 10:00", "A", Match.STATUS_PLAYED, 2, 0),
            Match(2, 1, 2, 3, "2026-06-01 11:00", "A", Match.STATUS_PLAYED, 1, 1),
            Match(3, 1, 1, 3, "2026-06-01 12:00", "A", Match.STATUS_PLAYED, 0, 1)
        )

        val rows = calculator.calculate(teams, matches)

        assertEquals(3, rows.size)

        // 1. Gamma: 4 pkt (1W, 1R, 0P), bramki 2:1 (RB +1)
        assertEquals(1, rows[0].position)
        assertEquals("Gamma", rows[0].teamName)
        assertEquals(4, rows[0].points)
        assertEquals(2, rows[0].goalsFor)
        assertEquals(1, rows[0].goalsAgainst)
        assertEquals(1, rows[0].goalDifference)

        // 2. Alpha: 3 pkt (1W, 0R, 1P), bramki 2:1 (RB +1)
        assertEquals(2, rows[1].position)
        assertEquals("Alpha", rows[1].teamName)
        assertEquals(3, rows[1].points)

        // 3. Beta: 1 pkt (0W, 1R, 1P), bramki 1:3 (RB -2)
        assertEquals(3, rows[2].position)
        assertEquals("Beta", rows[2].teamName)
        assertEquals(1, rows[2].points)
        assertEquals(-2, rows[2].goalDifference)
    }

    @Test
    fun `ignoruje mecze nierozegrane, z brakiem wyniku, ujemne oraz mecz tej samej druzyny`() {
        val teams = listOf(
            Team(id = 1, tournamentId = 1, name = "Alpha"),
            Team(id = 2, tournamentId = 1, name = "Beta")
        )
        val matches = listOf(
            Match(1, 1, 1, 2, "2026-06-01 10:00", "A", Match.STATUS_SCHEDULED, 3, 0),
            Match(2, 1, 1, 2, "2026-06-01 11:00", "A", Match.STATUS_PLAYED, null, 1),
            Match(3, 1, 1, 2, "2026-06-01 12:00", "A", Match.STATUS_PLAYED, -1, 2),
            Match(4, 1, 1, 1, "2026-06-01 13:00", "A", Match.STATUS_PLAYED, 2, 0)
        )

        val rows = calculator.calculate(teams, matches)

        assertEquals(2, rows.size)
        rows.forEach { row ->
            assertEquals(0, row.played)
            assertEquals(0, row.points)
            assertEquals(0, row.goalsFor)
            assertEquals(0, row.goalsAgainst)
        }
    }

    @Test
    fun `rozstrzyga remis punktowy przez roznice bramek`() {
        val teams = listOf(
            Team(id = 1, tournamentId = 1, name = "Alpha"),
            Team(id = 2, tournamentId = 1, name = "Beta"),
            Team(id = 3, tournamentId = 1, name = "Gamma")
        )
        val matches = listOf(
            // Alpha wygrywa 1:0 (3 pkt, RB +1)
            Match(1, 1, 1, 3, "2026-06-01 10:00", "A", Match.STATUS_PLAYED, 1, 0),
            // Beta wygrywa 3:0 (3 pkt, RB +3)
            Match(2, 1, 2, 3, "2026-06-01 11:00", "A", Match.STATUS_PLAYED, 3, 0)
        )

        val rows = calculator.calculate(teams, matches)

        assertEquals("Beta", rows[0].teamName)
        assertEquals("Alpha", rows[1].teamName)
    }

    @Test
    fun `rozstrzyga remis punktowy i roznicy bramek przez bramki zdobyte`() {
        val teams = listOf(
            Team(id = 1, tournamentId = 1, name = "Alpha"),
            Team(id = 2, tournamentId = 1, name = "Beta"),
            Team(id = 3, tournamentId = 1, name = "Gamma")
        )
        val matches = listOf(
            // Alpha: 1:0 (3 pkt, RB +1, BZ 1)
            Match(1, 1, 1, 3, "2026-06-01 10:00", "A", Match.STATUS_PLAYED, 1, 0),
            // Beta: 3:2 (3 pkt, RB +1, BZ 3)
            Match(2, 1, 2, 3, "2026-06-01 11:00", "A", Match.STATUS_PLAYED, 3, 2)
        )

        val rows = calculator.calculate(teams, matches)

        assertEquals("Beta", rows[0].teamName)
        assertEquals("Alpha", rows[1].teamName)
    }

    @Test
    fun `rozstrzyga pelny remis statystyk alfabetycznie po nazwie druzyny`() {
        val teams = listOf(
            Team(id = 1, tournamentId = 1, name = "Zebra"),
            Team(id = 2, tournamentId = 1, name = "Arka")
        )
        val matches = listOf(
            Match(1, 1, 1, 2, "2026-06-01 10:00", "A", Match.STATUS_PLAYED, 1, 1)
        )

        val rows = calculator.calculate(teams, matches)

        assertEquals("Arka", rows[0].teamName)
        assertEquals("Zebra", rows[1].teamName)
    }
    @Test
    fun `poprawnie przelicza tabele po poprawie wyniku meczu`()
    {
        val teams = listOf(
            Team(id = 1, tournamentId = 1, name = "Alpha"),
            Team(id = 2, tournamentId = 1, name = "Beta")
        )
        // Pierwotny wynik: Alpha wygrywa 2:0
        val initialMatches = listOf(
            Match(1, 1, 1, 2, "2026-06-01 10:00", "A", Match.STATUS_PLAYED, 2, 0)
        )
        val initialRows = calculator.calculate(teams, initialMatches)

        assertEquals("Alpha", initialRows[0].teamName)
        assertEquals(3, initialRows[0].points)
        assertEquals(2, initialRows[0].goalDifference)
        assertEquals("Beta", initialRows[1].teamName)
        assertEquals(0, initialRows[1].points)

        // Poprawa wyniku tego samego meczu: Beta wygrywa 3:1
        val correctedMatches = listOf(
            Match(1, 1, 1, 2, "2026-06-01 10:00", "A", Match.STATUS_PLAYED, 1, 3)
        )
        val correctedRows = calculator.calculate(teams, correctedMatches)

        assertEquals("Beta", correctedRows[0].teamName)
        assertEquals(3, correctedRows[0].points)
        assertEquals(3, correctedRows[0].goalsFor)
        assertEquals(1, correctedRows[0].goalsAgainst)
        assertEquals(2, correctedRows[0].goalDifference)

        assertEquals("Alpha", correctedRows[1].teamName)
        assertEquals(0, correctedRows[1].points)
        assertEquals(1, correctedRows[1].goalsFor)
        assertEquals(3, correctedRows[1].goalsAgainst)
        assertEquals(-2, correctedRows[1].goalDifference)
    }
}