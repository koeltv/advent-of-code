package y2026

import readInput
import utils.compare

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

    data class LesserThanCondition(val comparator: Long) : Condition() {
        override fun evaluate(acc: Long) = acc < comparator
    }

    data class GreaterThanCondition(val comparator: Long) : Condition() {
        override fun evaluate(acc: Long) = acc > comparator
    }
}

sealed class AccInstruction(val condition: Condition?) {
    companion object {
        val addRegex = Regex("acc = acc \\+ (-?\\d+)( if acc ([<>]) (-?\\d+))?")
        val subtractRegex = Regex("acc = (-?\\d+) - acc( if acc ([<>]) (-?\\d+))?")

        fun parse(line: String): AccInstruction {
            subtractRegex.find(line)?.groupValues?.let { values ->
                val condition = Condition.parse(values)
                return SubtractInstruction(values[1].toLong(), condition)
            }

            return addRegex.find(line)?.groupValues?.let { values ->
                val condition = Condition.parse(values)
                AddInstruction(values[1].toLong(), condition)
            } ?: throw IllegalArgumentException("Not parseable: '$line'")
        }
    }

    fun evaluate(acc: Long) = if (condition == null || condition.evaluate(acc)) apply(acc) else acc

    fun reverse(result: Long): Set<Long> {
        val reverted = applyReverse(result)

        return if (condition == null) setOf(reverted) else setOf(result, reverted)

//        if (condition == null) {
//            return setOf(reverted)
//        } else {
//            val sources = mutableSetOf<Long>()
//            if (condition.evaluate(reverted)) {
//                // add reverted
//                sources += reverted
//            }
//            if (!condition.evaluate(result)) {
//                // add result
//                sources += result
//            }
//            return sources
//        }
    }

    protected abstract fun applyReverse(result: Long): Long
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
    fun part1(input: List<String>): Long {
        val initial = 2026L
        val operations = extractInstructions(input)

        return applyInstructions(operations, initial)
    }

    private fun applyInstructions(operations: List<AccInstruction>, initial: Long): Long =
        operations.fold(initial) { acc, instruction ->
            instruction.evaluate(acc)
        }

    fun part2(input: List<String>): Long {
        val sought = 2026L
        val operations = extractInstructions(input)

        var possibilities = setOf(sought)
        println(possibilities.joinToString(" "))
        for ([index, operation] in operations.reversed().withIndex()) {
            possibilities = possibilities
                .flatMap { possibility ->
                    operation
                        .reverse(possibility)
                        .filter { operations[operations.lastIndex - index].evaluate(it) == possibility }
                }
                .toSet()
        }

        return possibilities.count().toLong()
    }

    private fun extractInstructions(input: List<String>): List<AccInstruction> = input.map { AccInstruction.parse(it) }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day11_test")
    compare(Day11.part1(testInput), 3545L)
    compare(Day11.part2(testInput), 40L)

    // apply on real input
    val input = readInput(2026, "Day11")
    println("Part 1: ${Day11.part1(input)}")
    println("Part 2: ${Day11.part2(input)}")
}
