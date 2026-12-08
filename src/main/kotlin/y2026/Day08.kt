package y2026

import readInput
import utils.compare

object Day08 {
    fun part1(input: List<String>): String {
        val seed = input[0].substringAfter("Seed: ")
        val passwordStart = input[1].substringAfter("Password start: ").toInt()
        val passwordLength = input[2].substringAfter("Password length: ").toInt()

        var n = 0
        var string = seed
        while (string.length < passwordStart + passwordLength) {
            string += string.substring(n, n * 2 + 1).reversed()
            n++
        }
        return string.substring(passwordStart - 1, passwordStart + passwordLength - 1)
    }

    fun part2(input: List<String>): Int {
        return 0
    }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day08_test")
    compare(Day08.part1(testInput), "dceacbed")
    compare(Day08.part2(testInput), 0)

    // apply on real input
    val input = readInput(2026, "Day08")
    println("Part 1: ${Day08.part1(input)}")
    println("Part 2: ${Day08.part2(input)}")
}
