package y2026

import readInput
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class Day08Test {
    private lateinit var testInput: List<String>

    @BeforeTest
    fun setup() {
        testInput = readInput(2026, "Day08_test")
    }

    @Test
    fun testPart1() {
        assertEquals(0, Day08.part1(testInput))
    }

    @Test
    fun testPart2() {
        assertEquals(0, Day08.part2(testInput))
    }
}