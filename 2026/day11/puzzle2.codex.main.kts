#!/usr/bin/env kotlinr

import java.math.BigInteger
import java.math.BigInteger.ONE
import java.math.BigInteger.ZERO

data class Instruction(
    val x: BigInteger,
    val isAddition: Boolean,
    val comparison: String,
    val threshold: BigInteger,
)

val pattern = Regex("""acc = (?:acc \+ (-?\d+)|(-?\d+) - acc)(?: if acc ([<>]) (-?\d+))?""")
val program = generateSequence(::readlnOrNull).filter { it.isNotBlank() }.map { line ->
    val match = pattern.matchEntire(line.trim()) ?: error("Invalid instruction: $line")
    val (addend, minuend, comparison, threshold) = match.destructured
    Instruction(
        x = addend.ifEmpty { minuend }.toBigInteger(),
        isAddition = addend.isNotEmpty(),
        comparison = comparison,
        threshold = threshold.ifEmpty { "0" }.toBigInteger(),
    )
}.toList()

val target = 2026.toBigInteger()
// Undoing either operation increases |acc| by at most |x|, so this covers every possible ID.
val bound = target + program.sumOf { it.x.abs() }
var ranges = mapOf((-bound..bound) to ONE)

for ((x, isAddition, comparison, threshold) in program) {
    val next = mutableMapOf<ClosedRange<BigInteger>, BigInteger>()
    for ((range, weight) in ranges) {
        // Each value in the range represents 'weight' starting IDs. Overlaps add up.
        fun record(low: BigInteger, high: BigInteger, execute: Boolean) {
            if (low > high) return
            val result = when {
                !execute -> low..high
                isAddition -> (low + x)..(high + x)
                else -> (x - high)..(x - low)
            }
            next[result] = (next[result] ?: ZERO) + weight
        }

        val low = range.start
        val high = range.endInclusive
        when (comparison) {
            "<" -> {
                record(low, minOf(high, threshold - ONE), execute = true)
                record(maxOf(low, threshold), high, execute = false)
            }
            ">" -> {
                record(low, minOf(high, threshold), execute = false)
                record(maxOf(low, threshold + ONE), high, execute = true)
            }
            else -> record(low, high, execute = true)
        }
    }
    ranges = next
}

println(ranges.filterKeys { target in it }.values.sumOf { it })
