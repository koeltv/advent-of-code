package y2026

import readInput
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class Day03Test {
    private lateinit var testInput: List<String>

    @BeforeTest
    fun setup() {
        testInput = readInput(2026, "Day03_test")
    }

    @Test
    fun testPart1() {
        assertEquals(0, Day03.part1(testInput))
    }

    @Test
    fun testPart2() {
        assertEquals(0, Day03.part2(testInput))
    }
}