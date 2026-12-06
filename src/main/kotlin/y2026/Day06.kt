package y2026

import readInput
import utils.Coordinates
import utils.compare

class Connection(first: Int, second: Int) {
    val points = setOf(first, second)

    companion object {
        fun parse(input: String): Set<Connection> {
            val (id, others) = input.split('-')
            return others.split(',')
                .map { it.toInt() }
                .map { second -> Connection(id.toInt(), second) }
                .toSet()
        }
    }

    operator fun component1() = points.first()
    operator fun component2() = points.last()
}

object Day06 {
    private fun establishRelations(connections: Set<Connection>): MutableMap<Int, MutableSet<Int>> {
        val connectionsById = mutableMapOf<Int, MutableSet<Int>>()
        for ((left, right) in connections) {
            connectionsById.compute(left) { _, v -> v?.also { it.add(right) } ?: mutableSetOf(right) }
            connectionsById.compute(right) { _, v -> v?.also { it.add(left) } ?: mutableSetOf(left) }
        }
        return connectionsById
    }

    private fun buildGrid(
        firstCorner: Int,
        connectionsById: Map<Int, Set<Int>>,
        flip: Boolean = false
    ): Array<Array<Int>> {
        // Find first line (from random corner)
        var currentId = firstCorner
        val firstLine = mutableListOf(currentId)
        do {
            currentId = connectionsById[currentId]!!.first { connectionsById[it]!!.size <= 3 && it !in firstLine }
            firstLine.add(currentId)
        } while (connectionsById[currentId]!!.size > 2)

        // Create grid with first line
        val length = firstLine.size
        val grid = Array(length) { Array(length) { -1 } }
        for (i in grid[0].indices) {
            grid[0][i] = firstLine[i]
        }

        for (y in 1..grid.lastIndex) {
            for (x in grid[y].indices) {
                grid[y][x] =
                    connectionsById[grid[y - 1][x]]!!.first { it !in grid[y - 1] && (y < 2 || it !in grid[y - 2]) }
            }
        }

        if (flip) {
            val transposedGrid = Array(length) { Array(length) { -1 } }
            for (y in grid[0].indices) {
                for (x in grid[y].indices) {
                    transposedGrid[x][y] = grid[y][x]
                }
            }
            return transposedGrid
        } else {
            return grid
        }
    }

    private fun displayGrid(grid: Array<Array<Int>>) {
        println(grid.indices.map { '=' }.joinToString("==", "\n"))
        for (y in grid.indices) {
            for (x in grid[y].indices) {
                print(grid[y][x])
                if (x < grid[y].lastIndex) print("--")
            }
            println()
            if (y < grid.lastIndex) println(grid.indices.map { '|' }.joinToString("  "))
        }
        println(grid.indices.map { '=' }.joinToString("==", "", "\n"))
    }

    private fun findCoordinates(id: Int, grid: Array<Array<Int>>): Coordinates {
        for (y in grid.indices) {
            for (x in grid[y].indices) {
                if (grid[y][x] == id) return Coordinates(x, y)
            }
        }
        throw IllegalArgumentException("The id $id does not exist in grid $grid")
    }

    fun part1(input: List<String>, displayGrid: Boolean = false): Int {
        val connections = input.flatMap { Connection.parse(it) }.toSet()
        val connectionsById = establishRelations(connections)

        val cornersId = connectionsById.filter { (_, v) -> v.size <= 2 }.keys
        val grid = buildGrid(cornersId.first(), connectionsById)

        if (displayGrid) displayGrid(grid)

        return grid[grid.size / 2][grid.size / 2]
    }

    fun part2(
        input: List<String>,
        requiredPositions: Map<Int, Coordinates>,
        soughtId: Int,
        displayGrid: Boolean = false
    ): Coordinates {
        val connections = input.flatMap { Connection.parse(it) }.toSet()
        val connectionsById = establishRelations(connections)

        val corners = connectionsById.filter { (_, v) -> v.size <= 2 }.keys
        // 8 Possible combinations: 4 rotations x 2 orientations (flips)
        for (corner in corners) {
            for (flip in listOf(true, false)) {
                val grid = buildGrid(corner, connectionsById, flip)

                if (displayGrid) displayGrid(grid)

                val firstRequiredPosition = requiredPositions.keys.first()
                val refCoordinates = findCoordinates(firstRequiredPosition, grid)
                val dx = refCoordinates.x - requiredPositions[firstRequiredPosition]!!.x
                val dy = refCoordinates.y - requiredPositions[firstRequiredPosition]!!.y

                val orientationFitRequirements = requiredPositions
                    .mapValues { (_, coordinates) -> Coordinates(coordinates.x + dx, coordinates.y + dy) }
                    .all { (id, coordinates) ->
                        coordinates.y in grid.indices
                                && coordinates.x in grid.indices
                                && grid[coordinates.y][coordinates.x] == id
                    }

                if (orientationFitRequirements) {
                    return findCoordinates(soughtId, grid).let { Coordinates(it.x - dx, it.y - dy) }
                }
            }
        }

        throw IllegalArgumentException("The required positions $requiredPositions can't be obtained from the input")
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day06_test")
    compare(Day06.part1(testInput, displayGrid = true), 6)
    compare(
        Day06.part2(
            testInput, mapOf(
                1 to Coordinates(11, 20),
                2 to Coordinates(10, 22),
                3 to Coordinates(12, 20)
            ), 7, displayGrid = true
        ), Coordinates(12, 22)
    )

    // apply on real input
    val input = readInput(2026, "Day06")
    println("Part 1: ${Day06.part1(input)}")
    println(
        "Part 2: ${
            Day06.part2(
                input, mapOf(
                    1 to Coordinates(47, 30),
                    2 to Coordinates(29, 59),
                    3 to Coordinates(56, 35)
                ), 2026
            )
        }"
    )
}
