package y2026

import readInput
import utils.*
import y2026.Room.Companion.entrances
import java.util.*

typealias Grid = List<List<Char>>

private data class Room(val name: Char, val layout: Grid, val cost: Map<Set<Direction>, Long>) {
    constructor(name: Char, layout: Grid, mundane: Grid) : this(name, layout, initialCosts(mundane))

    companion object {
        val ROOM_REGEX = Regex("Room \"(\\w)\":")
        const val HEADER_LENGTH = 2

        fun parse(input: List<String>): List<Room> {
            val rooms = mutableListOf<Room>()

            val patternLength = input
                .dropWhile { it.isNotBlank() }
                .drop(1)
                .takeWhile { it.isNotBlank() }
                .size

            var i = 0
            while (i < input.lastIndex) {
                val match = ROOM_REGEX.matchEntire(input[i])
                if (match != null) {
                    rooms.add(
                        Room(
                            match.groupValues[1][0],
                            input.subList(
                                i + HEADER_LENGTH,
                                i + HEADER_LENGTH + patternLength
                            ).map { s -> s.map { it } },
                            input.subList(
                                i + HEADER_LENGTH + patternLength + 1,
                                i + HEADER_LENGTH + 2 * patternLength + 1
                            ).map { s -> s.map { it } }
                        ))
                    i += HEADER_LENGTH + 2 * patternLength + 1
                } else {
                    ++i
                }
            }

            return rooms.toList()
        }

        /** Retrieves the coordinates of the entrance / exit points, assuming middle of edges. */
        fun List<List<*>>.entrances(): Map<Direction, Coordinates> {
            require(this.size == this[0].size) { "Grid is not a square" }
            require(this.size % 2 == 1) { "Grid has an even length whereas odd length was expected" }

            val length = this.size
            return mapOf(
                Direction.SOUTH to Coordinates(length / 2, length - 1),
                Direction.EAST to Coordinates(length - 1, length / 2),
                Direction.NORTH to Coordinates(length / 2, 0),
                Direction.WEST to Coordinates(0, length / 2),
            )
        }

        /** Pathfinds the mundane [layout] of a room, and returns the cost of traversing it in all possible paths using Dijkstra's algorithm */
        fun initialCosts(layout: Grid): Map<Set<Direction>, Long> {
            fun distances(layout: Grid, from: Coordinates): Map<Coordinates, Long> = buildMap {
                val visited = mutableSetOf<Coordinates>()
                val queue = PriorityQueue<Pair<Coordinates, Long>>(compareBy { it.second })
                queue.add(from to 0L)

                while (queue.isNotEmpty()) {
                    val [node, depth] = queue.poll()
                    if (!visited.add(node)) continue
                    this[node] = depth
                    Direction.entries
                        .asSequence()
                        .map(node::moveToward)
                        .filter { it in layout && layout[it] != '#' }
                        .map { it to depth + 1 }
                        .forEach(queue::add)
                }
            }

            return buildMap {
                val entrances = layout.entrances()
                for (entranceDirection in entrances.keys) {
                    val startPoint = entrances.getValue(entranceDirection)
                    require(layout[startPoint] == '.') { "Entrance position does not match expectations" }
                    val cost = distances(layout, startPoint)

                    for (exitDirection in entrances.keys) {
                        if (entranceDirection == exitDirection) continue

                        val endPoint = entrances.getValue(exitDirection)
                        require(layout[endPoint] == '.') { "Exit position does not match expectations" }
                        val distance = cost[endPoint] ?: continue

                        this[setOf(entranceDirection, exitDirection)] = distance + 1
                    }
                }
            }
        }
    }
}

object Day12 {
    /**
     * Knowing the [cost] of subcells, use Dijkstra's algorithm to find the cost of travel to each direction
     */
    private fun solve(layout: Grid, cost: Map<Char, Map<Set<Direction>, Long>>): Map<Set<Direction>, Long> {
        val entrances = layout.entrances()
        val exits = entrances.values.toSet()

        /** Calculate the cost of exiting through any other possible directions after [fromDirection]ing the room. */
        fun distances(fromDirection: Direction): Map<Direction, Long> = buildMap {
            val visited = mutableSetOf<Coordinates>()
            val queue = PriorityQueue<Triple<Direction, Coordinates, Long>>(compareBy { it.third })
            queue.add(Triple(fromDirection, entrances.getValue(fromDirection), 0L))

            while (queue.isNotEmpty()) {
                val [fromDirection, coordinates, costSoFar] = queue.poll()
                if (!visited.add(coordinates)) continue

                val currentRoom = layout[coordinates]
                val currentCost = cost.getValue(currentRoom).filterKeys { fromDirection in it }

                if (costSoFar != 0L && coordinates in exits) {
                    val exitDirection = entrances.entries.first { it.value == coordinates }.key
                    currentCost[setOf(fromDirection, exitDirection)]?.let {
                        this[exitDirection] = minOf(costSoFar + it, this[exitDirection] ?: Long.MAX_VALUE)
                    }
                }

                Direction.entries
                    .asSequence()
                    .filter { coordinates.moveToward(it) in layout }
                    .mapNotNull { exitTo ->
                        setOf(fromDirection, exitTo).takeIf { it in currentCost }?.let { path ->
                            Triple(
                                exitTo.opposite(),
                                coordinates.moveToward(exitTo),
                                costSoFar + currentCost.getValue(path),
                            )
                        }
                    }
                    .forEach(queue::add)
            }
        }

        return buildMap {
            for (start in entrances.keys) {
                val cost = distances(start)
                for (end in entrances.keys) {
                    if (start == end) continue
                    val distance = cost[end] ?: continue
                    this[setOf(start, end)] = distance
                }
            }
        }
    }

    fun part1(input: List<String>): Long {
        val roomsByName = Room.parse(input).associateBy(Room::name)

        var costs = roomsByName.mapValues { [_, room] -> room.cost }
        repeat(8) {
            costs = roomsByName.mapValues { [_, room] -> solve(room.layout, costs) }
        }

        return solve(roomsByName['T']!!.layout, costs).getValue(setOf(Direction.WEST, Direction.EAST)) - 1
    }

    fun part2(input: List<String>): Int {
        return 0
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day12_test")
    compare(Day12.part1(testInput), 19472200L)
    compare(Day12.part2(testInput), 0)

    // apply on real input
    val input = readInput(2026, "Day12")
    println("Part 1: ${Day12.part1(input)}")
    println("Part 2: ${Day12.part2(input)}")
}