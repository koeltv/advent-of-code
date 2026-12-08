package y2026

import readInput
import utils.compare
import kotlin.math.sqrt

object Day08 {
    private fun parseInput(input: List<String>): Triple<String, Int, Int> {
        val seed = input[0].substringAfter("Seed: ")
        val passwordStart = input[1].substringAfter("Password start: ").toInt()
        val passwordLength = input[2].substringAfter("Password length: ").toInt()
        return Triple(seed, passwordStart, passwordLength)
    }

    /**
     * Triangular number formula:
     * S(n) = n(n+1)/2 = x  
     * Reversed (quadratic formula), it becomes:
     * n = (V(8 x S(n) + 1) - 1) / 2
     */
    private fun flip(index: Long): Long {
        val step = ((sqrt(8.0 * index + 1) - 1) / 2).toLong()
        val offset = index - (step * (step + 1)) / 2
        return step * 2 - offset
    }

    /**
     * Compute the character at a given index based on the seed
     */
    fun charAt(index: Long, seed: String): Char {
        return if (index < seed.length) seed[index.toInt()] else charAt(flip(index - seed.length), seed)
    }

    fun part1(input: List<String>): String {
        val (seed, passwordStart, passwordLength) = parseInput(input)

        var n = 0
        var string = seed
        while (string.length < passwordStart + passwordLength) {
            string += string.substring(n, n * 2 + 1).reversed()
            n++
        }
        return string.substring(passwordStart - 1, passwordStart + passwordLength - 1)
    }

    fun part2(input: List<String>): String {
        val (seed, passwordStart, passwordLength) = parseInput(input)
        val startIndex = passwordStart - 1 + 100_000_000_000_000L

        val password = (startIndex..<startIndex + passwordLength)
            .map { charAt(it, seed) }
            .joinToString("")
        return password
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day08_test")
    compare(Day08.part1(testInput), "dceacbed")
    compare(Day08.part2(testInput), "edebcaac")

    // apply on real input
    val input = readInput(2026, "Day08")
    println("Part 1: ${Day08.part1(input)}")
    println("Part 2: ${Day08.part2(input)}")
}
