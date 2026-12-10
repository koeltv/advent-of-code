package y2026

import readInput
import utils.*
import java.util.*

object Day10 {
    /**
     * Solve region individually using Dijkstra's algorithm
     */
    fun solveRegionIndividually(region: List<String>, robotsStartingPosition: Set<Coordinates>): List<Long> {
        return robotsStartingPosition.map { robotStartingPoint ->
            val queue = PriorityQueue<Pair<Coordinates, Long>>(compareBy { it.second })
            val visited = mutableSetOf<Coordinates>()
            queue.add(robotStartingPoint to 0)

            while (queue.isNotEmpty()) {
                val (nextMove, instructionCount) = queue.poll()
                visited.add(nextMove)

                if (region[nextMove.y][nextMove.x] == 'S') {
                    return@map instructionCount
                }

                nextMove.neighbors()
                    .filter { region[it.y][it.x] != '#' }
                    .filter { it !in visited }
                    .forEach { queue.add(it to instructionCount + 1) }
            }

            throw RuntimeException("Unsolvable region")
        }
    }

    /**
     * Solve region with simultaneous movements using A* algorithm
     */
    fun solveRegionBroadcasted(
        region: List<String>,
        robotsStartingPosition: Set<Coordinates>,
        showMap: Boolean = false
    ): Long {
        val heuristic =
            { region: List<String>, positions: Set<Coordinates> -> solveRegionIndividually(region, positions).max() }

        val visitedPositionsCost = mutableMapOf<Set<Coordinates>, Long>()
        val queue = PriorityQueue<Triple<Set<Coordinates>, Long, Long>>(compareBy { it.second + it.third })
        queue.add(Triple(robotsStartingPosition, 0, heuristic(region, robotsStartingPosition)))
        while (queue.isNotEmpty()) {
            val (robots, instructionCount) = queue.poll()

            if (visitedPositionsCost.containsKey(robots) && visitedPositionsCost[robots]!! <= instructionCount) {
                continue
            }
            visitedPositionsCost[robots] = instructionCount

            if (showMap) showOnMap(region, robots)

            if (robots.all { region[it.y][it.x] == 'S' }) return instructionCount

            Direction.entries
                .map {
                    robots.map { coordinates ->
                        val newCoordinates = coordinates.moveToward(it)
                        if (region[newCoordinates.y][newCoordinates.x] == '#') coordinates else newCoordinates
                    }.toSet()
                }
                .forEach { robots -> queue.add(Triple(robots, instructionCount + 1, heuristic(region, robots))) }
        }

        throw RuntimeException("Unsolvable region")
    }

    private fun findRobots(region: List<String>): Set<Coordinates> {
        val robots = mutableSetOf<Coordinates>()
        for (y in region.indices) {
            for (x in region[y].indices) {
                if (region[y][x] == '@') {
                    robots.add(Coordinates(x, y))
                }
            }
        }
        return robots.toSet()
    }

    private fun showOnMap(region: List<String>, interestPoints: Set<Coordinates> = emptySet()) {
        println("\n###############################\n")
        for (y in 0 until region.size) {
            for (x in 0 until region[y].length) {
                val char = region[y][x]

                if (Coordinates(x, y) in interestPoints) {
                    colorPrint('@', EscapeSequence.Color.YellowBright)
                } else {
                    print(if (char == '@') '.' else char)
                }
            }
            println()
        }
        Thread.sleep(200)
    }

    fun part1(input: List<String>): Long {
        val regions = input.splitOn { it.isBlank() }

        var result = 1L
        for (region in regions) {
            val robots = findRobots(region)
            result *= solveRegionIndividually(region, robots).sum()
        }
        return result
    }

    fun part2(input: List<String>, showMap: Boolean = false): Long {
        val regions = input.splitOn { it.isBlank() }

        var result = 1L
        for (region in regions) {
            val robotsStartingPosition = findRobots(region)
            result *= solveRegionBroadcasted(region, robotsStartingPosition, showMap)
        }
        return result
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day10_test")
    compare(Day10.part1(testInput), 48384L)
    compare(Day10.part2(testInput, showMap = true), 11424L)

    // apply on real input
    val input = readInput(2026, "Day10")
    println("Part 1: ${Day10.part1(input)}")
    println("Part 2: ${Day10.part2(input)}")
}
