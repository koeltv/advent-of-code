package y2026

import readInput
import utils.*
import kotlin.jvm.optionals.getOrNull

typealias Board = Map<Coordinates, Tile>

interface Tile {
    companion object {
        fun parse(char: Char): Tile {
            return when (char) {
                '#' -> Obstruction
                '.' -> DamagedTrace
                else -> Trace.entries.find { it.char == char } ?: throw IllegalArgumentException()
            }
        }
    }

    fun printTimeAt(coordinate: Coordinates): Int = 0
    fun connects(direction: Direction): Boolean
}

object Obstruction : Tile {
    override fun toString() = "#"
    override fun connects(direction: Direction) = false
}

object DamagedTrace : Tile {
    override fun toString() = "."
    override fun connects(direction: Direction) = true
}

enum class Trace(val char: Char, val printTime: Int, val directions: Set<Direction>) : Tile {
    VERTICAL('|', 2, setOf(Direction.NORTH, Direction.SOUTH)),
    HORIZONTAL('-', 3, setOf(Direction.WEST, Direction.EAST)),
    SOUTH_EAST('F', 5, setOf(Direction.SOUTH, Direction.EAST)),
    SOUTH_WEST('7', 7, setOf(Direction.SOUTH, Direction.WEST)),
    NORTH_EAST('L', 11, setOf(Direction.NORTH, Direction.EAST)),
    NORTH_WEST('J', 13, setOf(Direction.NORTH, Direction.WEST));

    companion object {
        fun fromDirections(directions: Set<Direction>): Trace {
            if (directions.size != 2) throw IllegalArgumentException()
            return Trace.entries.first { directions.containsAll(it.directions) }
        }
    }

    override fun printTimeAt(coordinate: Coordinates) = printTime * (1 + coordinate.x * 1000 + coordinate.y)

    override fun connects(direction: Direction) = direction in directions

    override fun toString() = char.toString()
}

object Day09 {
    private fun deduceMissingPieces(sourceMap: Board, size: Int, showMap: Boolean): Board {
        val map = sourceMap.toMutableMap()
//        if (showMap) showOnMap(size, map)

        val newlyModified = mutableSetOf<Coordinates>()
        do {
            newlyModified.clear()

            for (y in 0 until size) {
                for (x in 0 until size) {
                    val coordinates = Coordinates(x, y)
                    val tile = map[coordinates]
                    if (tile is DamagedTrace) {
                        val possibleConnections = coordinates.neighborsWithDirection()
                            .mapKeys { (direction, _) -> direction.opposite() }
                            .filter { (_, coords) -> coords.x in 0 until size && coords.y in 0 until size }
                            .filter { (direction, coords) -> map[coords]!!.connects(direction) }

                        if (possibleConnections.size == 2) {
                            val newTrace = Trace.fromDirections(possibleConnections.keys.map { it.opposite() }.toSet())
                            map[coordinates] = newTrace
                            newlyModified.add(coordinates)
                        } else if (possibleConnections.size > 2) {
                            val nonDamagedConnections = possibleConnections
                                .mapValues { (_, coords) -> map[coords]!! }
                                .filter { (_, tile) -> tile is Trace }

                            if (nonDamagedConnections.size == 2) {
                                val newTrace =
                                    Trace.fromDirections(nonDamagedConnections.keys.map { it.opposite() }.toSet())
                                map[coordinates] = newTrace
                                newlyModified.add(coordinates)
                            }
                        }
                    }
                }
            }

            if (showMap) showOnMap(size, map, newlyModified)
        } while (newlyModified.isNotEmpty())

        return map.toMap()
    }

    private fun parseMap(input: List<String>): Board {
        val map = mutableMapOf<Coordinates, Tile>()
        for (y in input.indices) {
            for (x in input[y].indices) {
                val coordinates = Coordinates(x, y)
                val char = input[y][x]
                map[coordinates] = Tile.parse(char)
            }
        }
        return map.toMap()
    }

    private fun showOnMap(size: Int, traceByCoordinates: Board, newlyModified: Set<Coordinates> = emptySet()) {
        println("\n###############################\n")
        for (y in 0 until size) {
            for (x in 0 until size) {
                val coordinates = Coordinates(x, y)
                val tile = traceByCoordinates[coordinates]

                val char = tile.toString()
                    .replace('-', '─')
                    .replace('F', '┌')
                    .replace('L', '└')
                    .replace('7', '┐')
                    .replace('J', '┘')

                if (tile is Trace) {
                    colorPrint(
                        char,
                        if (coordinates in newlyModified) EscapeSequence.Color.RedBright else EscapeSequence.Color.YellowBright
                    )
                } else {
                    print(char)
                }
            }
            println()
        }
    }

    fun completeBoard(board: Board, size: Int, showMap: Boolean): Board? {
        if (!isValid(board, size)) {
            println("Board is invalid")
//            showOnMap(size, board)
            return null
        } else if (isComplete(board)) {
            return board
        }

        val newBoard = deduceMissingPieces(board, size, showMap)
        if (!isValid(newBoard, size)) {
            println("Board is invalid")
//            showOnMap(size, board)
            return null
        } else if (isComplete(newBoard)) {
            return newBoard
        }

        return repairOneRandom(newBoard, size)
            .stream()
            .mapMulti { repairedMap, consumer ->
                completeBoard(
                    repairedMap,
                    size,
                    showMap
                )?.let { consumer.accept(it) }
            }
            .findAny()
            .getOrNull()
    }

    private fun isComplete(board: Board): Boolean {
        return board.values.filterIsInstance<DamagedTrace>().count() == 0
    }

    private fun isValid(board: Board, size: Int): Boolean {
//        colorPrint("\n=========================\nStarting validation...\n=========================\n", EscapeSequence.Color.GreenBright)

        val visited = mutableSetOf<Coordinates>()
        val traceCoordinates = board.filter { (_, tile) -> tile is Trace }.keys
        var isIncomplete = false
        do {
            val startingPoint = traceCoordinates.first { it !in visited }
            var visitor = startingPoint
            do {
                visited.add(visitor)

                val currentTrace = board[visitor]!!
                val possibleNextCoordinates = visitor.neighborsWithDirection()
                    .filter { (_, coordinates) -> coordinates.x in 0 until size && coordinates.y in 0 until size }
                    .filter { (direction, _) -> currentTrace.connects(direction) }

                val connectedTraces = possibleNextCoordinates.filter { (direction, coordinates) ->
                    val tile = board[coordinates]!!
                    tile is Trace && tile.connects(direction.opposite())
                }.values.toSet()

                if (visited.containsAll(connectedTraces)) {
                    // We are looping, check for full loop
//                    showOnMap(size, board, visited - visitor)
                    return isIncomplete || possibleNextCoordinates.size > connectedTraces.size || visited.size >= traceCoordinates.size
                } else if (possibleNextCoordinates.size > connectedTraces.size) {
                    // The path is not a loop, check for another
                    isIncomplete = true
                    break
                }

                visitor = connectedTraces.first { it !in visited }
            } while (true)
        } while (visited.size < traceCoordinates.size)

        return true
    }

    private fun repairOneRandom(map: Board, size: Int): List<Board> {
        for (y in 0 until size) {
            for (x in 0 until size) {
                val coordinates = Coordinates(x, y)
                val tile = map[coordinates]
                if (tile is DamagedTrace) {
                    val possibleDirections = coordinates.neighborsWithDirection()
                        .mapKeys { (direction, _) -> direction.opposite() }
                        .filter { (_, coords) -> coords.x in 0 until size && coords.y in 0 until size }
                        .mapValues { (_, coords) -> map[coords]!! }
                        .filter { (direction, tile) -> tile.connects(direction) }
                        .mapKeys { (direction, _) -> direction.opposite() }

                    if (possibleDirections.size > 2) {
                        val surroundingTraces = possibleDirections
                            .filter { (_, tile) -> tile is Trace }
                            .keys

                        return Trace.entries
                            .filter { possibleDirections.keys.containsAll(it.directions) }
                            .filter { it.directions.containsAll(surroundingTraces) }
                            .map { newTrace ->
                                val newMap = map.toMutableMap()
                                newMap[coordinates] = newTrace
                                newMap
                            }
                    }
                }
            }
        }

        throw IllegalStateException("Nothing to repair for this map")
    }

    fun part1(input: List<String>, showMap: Boolean = false): Long {
        val map = parseMap(input)

        val fixedBoard = deduceMissingPieces(map, input.size, showMap)

        return fixedBoard
            .map { (coordinate, tile) -> tile.printTimeAt(coordinate).toLong() }
            .sum()
    }

    fun part2(input: List<String>, showMap: Boolean = false): Long {
        val board = parseMap(input)

        if (showMap) showOnMap(input.size, board)

        val completedBoard = completeBoard(board, input.size, showMap)
            ?: throw IllegalArgumentException("The circuit can't be completed")

        showOnMap(input.size, completedBoard)

        return completedBoard
            .map { (coordinate, tile) -> tile.printTimeAt(coordinate).toLong() }
            .sum()
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day09_test")
    compare(Day09.part1(testInput, showMap = false), 290521L)
    print("\n======================PART 2========================\n")
    compare(Day09.part2(testInput, showMap = false), 662985L)

    // apply on real input
    val input = readInput(2026, "Day09")
    println("Part 1: ${Day09.part1(input)}")
    println("Part 2: ${Day09.part2(input, showMap = false)}")
}
