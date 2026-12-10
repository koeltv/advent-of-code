package y2026

import readInput
import utils.Coordinates
import utils.compare
import utils.contains
import utils.splitOn
import java.util.*

object Day10 {
    fun part1(input: List<String>): Long {
        val regions = input.splitOn { it.isBlank() }

        var result = 1L
        for (region in regions) {
            result *= solveRegion(region)
        }
        return result
    }

    fun solveRegion(region: List<String>): Long {
        val robots = mutableListOf<Coordinates>()
        for (y in region.indices) {
            for (x in region[y].indices) {
                if (region[y][x] == '@') {
                    robots.add(Coordinates(x, y))
                }
            }
        }

        val occupiedShelters = mutableSetOf<Coordinates>()
        return robots.sumOf { robotStartingPoint ->
            val queue = PriorityQueue<Pair<Coordinates, Int>>(compareBy { it.second })
            val visited = mutableSetOf<Coordinates>()
            var totalInstructions = 0L
            queue.add(robotStartingPoint to 0)

            while (queue.isNotEmpty()) {
                val (nextMove, instructionCount) = queue.poll()
                visited.add(nextMove)

                if (region[nextMove.y][nextMove.x] == 'S') {
                    totalInstructions += instructionCount
                    occupiedShelters.add(nextMove)
                    break
                }

                nextMove.neighbors()
                    .filter { region.contains(it) && !occupiedShelters.contains(it) }
                    .filter { region[it.y][it.x] == 'S' || region[it.y][it.x] == '.' }
                    .filter { it !in visited }
                    .forEach { queue.add(it to instructionCount + 1) }
            }

            totalInstructions
        }
    }

    fun part2(input: List<String>): Int {
        return 0
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day10_test")
    compare(Day10.part1(testInput), 48384L)
    compare(Day10.part2(testInput), 0)

    // apply on real input
    val input = readInput(2026, "Day10")
    println("Part 1: ${Day10.part1(input)}")
    println("Part 2: ${Day10.part2(input)}")
}
