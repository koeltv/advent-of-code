package y2026

import readInput
import utils.compare

object Day04 {
    fun computeMinInstructions(input: String): Int {
        val characterSet = input.filter { it.isLetter() }.toSet()
        if (characterSet.isEmpty() && input.contains('?')) {
            return 1
        }

        for (patternLength in characterSet.size..input.length) {
            val buckets = mutableMapOf<Int, MutableSet<Char>>()
            for (position in input.indices) {
                buckets.computeIfAbsent(position % patternLength) { mutableSetOf() }.add(input[position])
            }

            if (validateBuckets(buckets)) {
                return patternLength
            }
        }
        throw IllegalArgumentException("No pattern could be found")
    }

    private fun validateBuckets(buckets: Map<Int, Set<Char>>): Boolean {
        return buckets.values.all { bucketContent -> bucketContent.count { it != '?' } <= 1 }
    }

    fun part1(input: List<String>): Int {
        return input.sumOf { computeMinInstructions(it) }
    }

    fun part2(input: List<String>): Int {
        return computeMinInstructions(input.joinToString(""))
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day04_test")
    compare(Day04.part1(testInput), 16)
    val testInput2 = readInput(2026, "Day04_test2")
    compare(Day04.part2(testInput2), 16)

    // apply on real input
    val input = readInput(2026, "Day04")
    println("Part 1: ${Day04.part1(input)}")
    println("Part 2: ${Day04.part2(input)}")
}
