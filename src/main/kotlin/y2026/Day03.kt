package y2026

import readInput
import utils.Coordinates
import utils.EscapeSequence
import utils.colorPrint
import utils.compare

object Day03 {
    // Simple version for part1
    private fun countSquaresAligned(map: List<List<Char>>, enableDisplay: Boolean = false): Int {
        var squareCount = 0
        for (y in 0 until map.lastIndex) {
            for (x in 0 until map[y].lastIndex) {
                // Search upper-left corner
                if (map[y][x] != '#') continue

                var k = 1
                // Search for bottom-right corner and then check for the 2 others
                while (y + k <= map.lastIndex && x + k <= map[y].lastIndex) {
                    if (map[y + k][x + k] == '#'
                        && map[y][x + k] == '#'
                        && map[y + k][x] == '#'
                    ) {
                        ++squareCount

                        // For graphics purpose
                        if (enableDisplay) {
                            showOnMap(
                                map, listOf(
                                    Coordinates(x, y),
                                    Coordinates(x + k, y + k),
                                    Coordinates(x + k, y),
                                    Coordinates(x, y + k),
                                )
                            )
                        }
                    }
                    ++k
                }
            }
        }
        return squareCount
    }

    // Complete version for part2
    private fun countAllSquares(map: List<List<Char>>, enableDisplay: Boolean = false): Int {
        var squareCount = 0
        for (y in 0 until map.lastIndex) {
            for (x in 0 until map[y].lastIndex) {
                // Search upper-left corner
                if (map[y][x] != '#') continue

                // Expected length of square
                var k = 1
                // We verify that at least one rotation of the square can fit
                while (y + k <= map.lastIndex || x - (k - 1) >= 0 || x + k <= map[y].lastIndex) {
                    // Drift: amount of rotation
                    for (drift in 0 until k) {
                        // Ignore off-grid cases
                        if (y + k > map.lastIndex
                            || y + drift > map.lastIndex
                            || y + k - drift !in map.indices
                            || x - drift < 0
                            || x + k - drift !in map[y].indices
                        ) continue
                        
                        if (map[y + k][x + k - drift * 2] == '#'
                            && map[y + drift][x + k - drift] == '#'
                            && map[y + k - drift][x - drift] == '#'
                        ) {
                            ++squareCount

                            // For graphics purpose
                            if (enableDisplay) {
                                showOnMap(
                                    map, listOf(
                                        Coordinates(x, y),
                                        Coordinates(x + k - drift * 2, y + k),
                                        Coordinates(x + k - drift, y + drift),
                                        Coordinates(x - drift, y + k - drift),
                                    )
                                )
                            }
                        }
                    }
                    k++
                }
            }
        }
        return squareCount
    }

    private fun showOnMap(map: List<List<Char>>, points: List<Coordinates>) {
        println("\n###############################\n")
        for (y in 0..map.lastIndex) {
            for (x in 0..map.lastIndex) {
                if (Coordinates(x, y) in points) {
                    colorPrint(map[y][x], EscapeSequence.Color.YellowBright)
                } else {
                    print(map[y][x])
                }
            }
            println()
        }
    }

    fun part1(input: List<String>, enableDisplay: Boolean = false): Int {
        val map = input.map { s -> s.map { it } }
        return countSquaresAligned(map, enableDisplay)
    }

    fun part2(input: List<String>, enableDisplay: Boolean = false): Int {
        val map = input.map { s -> s.map { it } }
        return countAllSquares(map, enableDisplay)
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day03_test")
    compare(Day03.part1(testInput, enableDisplay = true), 5)
    compare(Day03.part2(testInput, enableDisplay = true), 6)

    // apply on real input
    val input = readInput(2026, "Day03")
    println("Part 1: ${Day03.part1(input)}")
    println("Part 2: ${Day03.part2(input)}")
}
