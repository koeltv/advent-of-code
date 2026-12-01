package y2026

import readInput
import utils.compare

object Day01 {
    fun part1(input: List<String>): Int {
        return countInventory(input)
            .sortedByDescending { it.second }
            .take(3)
            .map { it.first }
            .reduce { a, b -> a * b }
            
    }

    fun part2(input: List<String>): Int {
        return countInventory(input)
            .sortedBy { it.second }
            .take(3)
            .map { it.first }
            .reduce { a, b -> a * b }
    }

    private fun countInventory(input: List<String>): Sequence<Pair<Int, Int>> = input
        .map { Integer.parseInt(it) }
        .groupBy { it }
        .mapValues { (_, v) -> v.count() }
        .asSequence()
        .map { Pair(it.key, it.value) }
}

fun main() {
    // test if implementation meets criteria from the description, like:
    val testInput = readInput(2026, "Day01_test")
    compare(Day01.part1(testInput), 186276)
    compare(Day01.part2(testInput), 193050)

    // apply on real input
    val input = readInput(2026, "Day01")
    println("Part 1: ${Day01.part1(input)}")
    println("Part 2: ${Day01.part2(input)}")
}
