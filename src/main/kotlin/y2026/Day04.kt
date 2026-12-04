package y2026

import readInput
import utils.compare

object Day04 {
    fun part1(input: List<String>): Int {
        return input.sumOf {
            val minInstructions = computeMinInstructions(it)
            println(minInstructions)
            minInstructions
        }
    }

    fun computeMinInstructions(input: String): Int {
        for (i in input.indices) {
            val partialPattern = input.substring(0..i)
            val patterns = computePossiblePatterns(partialPattern)
            for (pattern in patterns) {
                var j = i + 1
                while (j <= input.lastIndex) {
                    val subPart =
                        if (j + pattern.length > input.lastIndex) input.substring(j..input.lastIndex) else input.substring(
                            j until j + partialPattern.length
                        )
                    if (!checkMatches(pattern, subPart)) break
                    j += pattern.length
                }
                if (j >= input.length) {
                    return i + 1
                }
            }
        }
        throw IllegalArgumentException("Invalid input")
    }

    val possibilities = listOf('r', 'o', 'y', 'g', 'b', 'v')

    fun computePossiblePatterns(input: String): List<String> {
        val processed = mutableSetOf<String>()
        val unprocessed = mutableListOf(input)
        while (unprocessed.isNotEmpty()) {
            val element = unprocessed.removeFirst()
            val unknownIndex = input.indexOf('?')
            if (unknownIndex != -1) {
                possibilities
                    .map { element.replaceFirst('?', it) }
                    .filter { it !in unprocessed }
                    .forEach {
                        if (!it.contains('?')) {
                            processed.add(it)
                        } else {
                            unprocessed.add(it)
                        }
                    }
            } else {
                processed.add(element)
            }
        }
        return processed.toList()
    }

    private fun checkMatches(pattern: String, part: String): Boolean {
        for (i in part.indices) {
            if (pattern[i] != part[i] && pattern[i] != '?' && part[i] != '?') return false
        }
        return true
    }

    fun part2(input: List<String>): Int {
        return computeMinInstructions(input.joinToString(""))
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day04_test")
    compare(Day04.part1(testInput), 16)
//    val testInput2 = readInput(2026, "Day04_test2")
//    compare(Day04.part2(testInput2), 16)

    // apply on real input
    val input = readInput(2026, "Day04")
    println("Part 1: ${Day04.part1(input)}")
    println("Part 2: ${Day04.part2(input)}")
}
