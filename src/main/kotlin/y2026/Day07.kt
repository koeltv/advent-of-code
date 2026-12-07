package y2026

import readInput
import utils.Coordinates
import utils.compare

sealed class LocationInstruction(val id: String) {
    abstract fun resolve(others: Collection<LocationInstruction>): Coordinates

    companion object {
        private val patterns = mapOf<Regex, (MatchResult) -> LocationInstruction>(
            Regex("([A-Z]+) is at (\\d+),(\\d+)") to { m ->
                ExactInstruction(m.groupValues[1], Coordinates(m.groupValues[2].toInt(), m.groupValues[3].toInt()))
            },
            Regex("([A-Z]+) is ([-+]\\d+),([-+]\\d+) from ([A-Z]+)") to { m ->
                FromInstruction(
                    m.groupValues[1],
                    m.groupValues[4],
                    Coordinates(m.groupValues[2].replace("+", "").toInt(), m.groupValues[3].replace("+", "").toInt())
                )
            },
            Regex("([A-Z]+) is between ([A-Z]+) and ([A-Z]+)") to { m ->
                BetweenInstruction(m.groupValues[1], m.groupValues[2] to m.groupValues[3])
            },
        )

        fun parse(text: String): LocationInstruction {
            return patterns.firstNotNullOfOrNull { (regex, factory) ->
                regex.matchEntire(text.trim())?.let(factory)
            } ?: throw IllegalArgumentException("\"$text\" is not a valid instruction")
        }
    }

    class ExactInstruction(id: String, val position: Coordinates) : LocationInstruction(id) {
        override fun resolve(others: Collection<LocationInstruction>) = position
    }

    class FromInstruction(id: String, val refId: String, val refDistance: Coordinates) : LocationInstruction(id) {
        override fun resolve(others: Collection<LocationInstruction>) = others.find { it.id == refId }
            ?.resolve(others)
            ?.let { Coordinates(it.x + refDistance.x, it.y + refDistance.y) }
            ?: throw NoSuchElementException("No coordinates found with id $refId")
    }

    class BetweenInstruction(id: String, val surroundingPair: Pair<String, String>) : LocationInstruction(id) {
        override fun resolve(others: Collection<LocationInstruction>): Coordinates {
            val firstLocation = others.find { it.id == surroundingPair.first }?.resolve(others)
                ?: throw NoSuchElementException("No coordinates found with id $surroundingPair.first")
            val secondLocation = others.find { it.id == surroundingPair.second }?.resolve(others)
                ?: throw NoSuchElementException("No coordinates found with id $surroundingPair.second")

            return Coordinates((secondLocation.x + firstLocation.x) / 2, (secondLocation.y + firstLocation.y) / 2)
        }
    }
}

object Day07 {
    fun part1(input: List<String>): Coordinates {
        val instructions = input.map { LocationInstruction.parse(it) }
        return instructions.find { it.id == "SHOVEL" }
            ?.resolve(instructions)
            ?: throw NoSuchElementException("No coordinates found with id SHOVEL")
    }

    fun part2(input: List<String>): Coordinates {
        val instructions = input.map { LocationInstruction.parse(it) }
        return instructions.find { it.id == "SPG" }
            ?.resolve(instructions)
            ?: throw NoSuchElementException("No coordinates found with id SPG")
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day07_test")
    compare(Day07.part1(testInput), Coordinates(10185, 13797))
//    compare(Day07.part2(testInput), 0)

    // apply on real input
    val input = readInput(2026, "Day07")
    println("Part 1: ${Day07.part1(input)}")
    println("Part 2: ${Day07.part2(input)}")
}
