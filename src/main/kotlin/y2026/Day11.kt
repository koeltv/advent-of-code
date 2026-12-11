package y2026

import readInput
import utils.compare
import utils.intersectedByNullable
import utils.length
import utils.mergeRanges

sealed class Condition {
    companion object {
        fun parse(regexGroupValues: List<String>): Condition? =
            if (regexGroupValues[2].isNotBlank()) parse(regexGroupValues[3][0], regexGroupValues[4].toLong())
            else null

        private fun parse(sign: Char, value: Long): Condition = when (sign) {
            '<' -> LesserThanCondition(value)
            '>' -> GreaterThanCondition(value)
            else -> throw IllegalArgumentException("Invalid condition: if acc $sign $value")
        }
    }

    abstract fun evaluate(acc: Long): Boolean
    abstract fun comparator(): Long
}

data class LesserThanCondition(val comparator: Long) : Condition() {
    override fun evaluate(acc: Long) = acc < comparator
    override fun comparator() = comparator
}

data class GreaterThanCondition(val comparator: Long) : Condition() {
    override fun evaluate(acc: Long) = acc > comparator
    override fun comparator() = comparator
}

sealed class AccInstruction(val condition: Condition?) {
    companion object {
        val patterns = mapOf<Regex, (List<String>) -> AccInstruction>(
            Regex("acc = acc \\+ (-?\\d+)( if acc ([<>]) (-?\\d+))?") to { values ->
                AddInstruction(values[1].toLong(), Condition.parse(values))
            },
            Regex("acc = (-?\\d+) - acc( if acc ([<>]) (-?\\d+))?") to { values ->
                SubtractInstruction(values[1].toLong(), Condition.parse(values))
            }
        )

        fun parse(line: String): AccInstruction {
            return patterns.firstNotNullOfOrNull { (regex, factory) ->
                regex.find(line)?.groupValues?.let(factory)
            } ?: throw IllegalArgumentException("\"$line\" is not a valid instruction")
        }
    }

    fun evaluate(acc: Long) = if (condition == null || condition.evaluate(acc)) apply(acc) else acc

    fun reverse(result: LongRange): List<LongRange> {
        val toReturn = mutableListOf<LongRange>()
        val revertedRange = applyReverse(result)

        when (condition) {
            null -> toReturn.add(revertedRange)
            is LesserThanCondition -> {
                revertedRange.intersectedByNullable(Long.MIN_VALUE..<condition.comparator())
                    ?.let { toReturn.add(it) }

                result.intersectedByNullable(condition.comparator()..Long.MAX_VALUE)
                    ?.let { toReturn.add(it) }
            }
            else -> {
                revertedRange.intersectedByNullable(condition.comparator() + 1..Long.MAX_VALUE)
                    ?.let { toReturn.add(it) }

                result.intersectedByNullable(Long.MIN_VALUE..condition.comparator())
                    ?.let { toReturn.add(it) }
            }
        }

        return toReturn
    }

    protected abstract fun applyReverse(result: Long): Long
    fun applyReverse(result: LongRange): LongRange {
        val bound1 = applyReverse(result.first)
        val bound2 = applyReverse(result.last)
        return if (bound1 <= bound2) bound1..bound2 else bound2..bound1
    }
    protected abstract fun apply(acc: Long): Long
}

class AddInstruction(val x: Long, condition: Condition?) : AccInstruction(condition) {
    override fun apply(acc: Long) = acc + x
    override fun applyReverse(result: Long) = result - x
}

class SubtractInstruction(val x: Long, condition: Condition?) : AccInstruction(condition) {
    override fun apply(acc: Long) = x - acc
    override fun applyReverse(result: Long) = x - result
}

object Day11 {
    private fun applyInstructions(operations: List<AccInstruction>, initial: Long): Long =
        operations.fold(initial) { acc, instruction ->
            instruction.evaluate(acc)
        }

    private fun extractInstructions(input: List<String>): List<AccInstruction> = input.map { AccInstruction.parse(it) }

    fun part1(input: List<String>): Long {
        val initial = 2026L
        val operations = extractInstructions(input)

        return applyInstructions(operations, initial)
    }

    fun part2(input: List<String>, printPossibilities: Boolean = false): Long {
        val sought = 2026L
        val operations = extractInstructions(input)

        var possibilities = listOf(sought..sought)
        for (operation in operations.reversed()) {
            possibilities = mergeRanges(possibilities.flatMap { possibility ->
                operation.reverse(possibility)
            })
            if (printPossibilities) println(possibilities.joinToString(" ", prefix = "\n"))
        }

        return possibilities.sumOf { it.length() }
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day11_test")
    compare(Day11.part1(testInput), 3545L)
    compare(Day11.part2(testInput, printPossibilities = true), 40L)

    // apply on real input
    val input = readInput(2026, "Day11")
    println("Part 1: ${Day11.part1(input)}")
    println("Part 2: ${Day11.part2(input)}")
}
