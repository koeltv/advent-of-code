package y2026

import readInput
import utils.compare

enum class Waypoint {
    RED,
    ORANGE,
    YELLOW,
    GREEN,
    BLUE,
    VIOLET;

    fun distanceTo(other: Waypoint): Int {
        return if (other.ordinal > this.ordinal) other.ordinal - this.ordinal else (entries.size - this.ordinal) + other.ordinal
    }

    companion object {
        fun from(c: Char): Waypoint {
            return when (c.uppercaseChar()) {
                'R' -> RED
                'O' -> ORANGE
                'Y' -> YELLOW
                'G' -> GREEN
                'B' -> BLUE
                'V' -> VIOLET
                else -> throw IllegalArgumentException()
            }
        }
    }
}

object Day02 {
    private fun parse(input: List<String>): List<Waypoint> = input[0].map { Waypoint.from(it) }

    private fun walk(instructions: List<Waypoint>): Int {
        var position = Waypoint.RED
        var distance = 0
        for (instruction in instructions) {
            distance += position.distanceTo(instruction)
            position = instruction
        }
        return distance
    }

    private fun optimize(instructions: List<Waypoint>): MutableList<Waypoint> {
        val originalInstructions = instructions.toMutableList()
        val optimizedInstructions = mutableListOf<Waypoint>()
        var current = Waypoint.RED
        while (originalInstructions.isNotEmpty()) {
            var furthestIndex = 0
            var distance = 0
            for ((index, instruction) in originalInstructions.withIndex()) {
                val newDistance = current.distanceTo(instruction)
                if (newDistance > distance) {
                    distance = newDistance
                    furthestIndex = index
                }
            }
            val waypoint = originalInstructions.removeAt(furthestIndex)
            current = waypoint
            optimizedInstructions.add(waypoint)
        }
        return optimizedInstructions
    }

    fun part1(input: List<String>): Int {
        val instructions = parse(input)
        return walk(instructions)
    }

    fun part2(input: List<String>): Int {
        val instructions = parse(input).toMutableList()
        val optimizedInstructions = optimize(instructions)
        return walk(optimizedInstructions)
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day02_test")
    compare(Day02.part1(testInput), 16)
    val testInputBis = readInput(2026, "Day02_test_bis")
    compare(Day02.part2(testInputBis), 32)

    // apply on real input
    val input = readInput(2026, "Day02")
    println("Part 1: ${Day02.part1(input)}")
    println("Part 2: ${Day02.part2(input)}")
}
