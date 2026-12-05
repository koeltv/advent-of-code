package y2026

import readInput
import utils.compare

sealed class Instruction {
    companion object {
        private val patterns = mapOf<Regex, (MatchResult) -> Instruction>(
            Regex("\\[(\\d+)]") to { m -> AppendInstruction(m.groupValues[1].toInt()) },
            Regex("\\[\\*(\\d+)]") to { m -> MultiplyInstruction(m.groupValues[1].toInt()) },
            Regex("\\[/(\\d+)]") to { m -> DivideInstruction(m.groupValues[1].toInt()) },
            Regex("\\[(\\d+)->(\\d+)]") to { m ->
                ReplaceInstruction(
                    m.groupValues[1].toInt(),
                    m.groupValues[2].toInt()
                )
            },
            Regex("\\[oct]") to { _ -> OctalInstruction },
            Regex("\\[bksp]") to { _ -> LeftShiftInstruction }
        )

        fun parse(text: String): Instruction {
            return patterns.firstNotNullOfOrNull { (regex, factory) ->
                regex.matchEntire(text.trim())?.let(factory)
            } ?: throw IllegalArgumentException("\"$text\" is not a valid instruction")
        }
    }

    abstract fun apply(input: Int): Int

    data class AppendInstruction(val number: Int) : Instruction() {
        override fun apply(input: Int): Int = if (input == 0) number else "$input$number".toInt()
        override fun toString() = "[$number]"
    }

    data class MultiplyInstruction(val number: Int) : Instruction() {
        override fun apply(input: Int): Int = input * number
        override fun toString() = "[*$number]"
    }

    data class DivideInstruction(val number: Int) : Instruction() {
        override fun apply(input: Int): Int = input / number
        override fun toString() = "[/$number]"
    }

    data class ReplaceInstruction(val source: Int, val target: Int) : Instruction() {
        override fun apply(input: Int): Int = "$input".replace("$source", "$target").toInt()
        override fun toString() = "[$source->$target]"
    }

    object OctalInstruction : Instruction() {
        override fun apply(input: Int): Int = input.toString(8).toInt()
        override fun toString() = "[oct]"
    }

    object LeftShiftInstruction : Instruction() {
        override fun apply(input: Int): Int = "$input".dropLast(1).toIntOrNull() ?: 0
        override fun toString() = "[bksp]"
    }
}

object Day05 {
    private fun computePossibilitiesBounded(
        instructionSet: Set<Instruction>,
        start: Int = 0,
        maxPresses: Int = 3
    ): Set<Int> {
        var possibilities = instructionSet.map { listOf(it) }.toSet()
        repeat(maxPresses - 1) {
            possibilities = possibilities.flatMap { instructionSet.map { instruction -> it + instruction } }.toSet()
        }

        return possibilities
            .map { instructions -> instructions.fold(start) { acc, instruction -> instruction.apply(acc) } }
            .toSet()
    }

    private fun computePossibilitiesWithSafety(
        instructionSet: Set<Instruction>,
        start: Int = 0,
        maxLength: Int = 4
    ): Set<Int> {
        val encounteredNumbers = mutableSetOf(start)
        val newNumbers = mutableListOf(start)

        while (newNumbers.isNotEmpty()) {
            val sourceNumber = newNumbers.removeFirst()
            instructionSet.forEach { instruction ->
                val number = instruction.apply(sourceNumber)

                if (number !in encounteredNumbers && "$number".length <= maxLength) {
                    newNumbers.add(number)
                    encounteredNumbers.add(number)
                }
            }
        }

        return encounteredNumbers.toSet()
    }

    private fun parseInput(input: List<String>): Set<Instruction> =
        input[0].split(" ").map { Instruction.parse(it) }.toSet()

    fun part1(input: List<String>): Int {
        val instructionSet = parseInput(input)
        return computePossibilitiesBounded(instructionSet).sum()
    }

    fun part2(input: List<String>): Int {
        val instructionSet = parseInput(input)
        return computePossibilitiesWithSafety(instructionSet).sum()
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day05_test")
    compare(Day05.part1(testInput), 4268)
    compare(Day05.part2(testInput), 35332647)

    // apply on real input
    val input = readInput(2026, "Day05")
    println("Part 1: ${Day05.part1(input)}")
    println("Part 2: ${Day05.part2(input)}")
}
