#!/usr/bin/env kotlin

import java.math.BigInteger
import java.math.BigInteger.ONE
import java.math.BigInteger.ZERO

// Each equation has the same coefficients for both axes.
class Equation(coordinates: String = "0,0") {
    val terms = mutableMapOf<String, BigInteger>()
    var x = coordinates.substringBefore(',').toBigInteger()
    var y = coordinates.substringAfter(',').toBigInteger()

    fun add(name: String, coefficient: BigInteger) {
        val sum = (terms[name] ?: ZERO) + coefficient
        if (sum == ZERO) {
            terms.remove(name)
        } else {
            terms[name] = sum
        }
    }

    fun eliminate(name: String, other: Equation) {
        val a = terms.getValue(name)
        val b = other.terms.getValue(name)
        val gcd = a.gcd(b)
        val scale = b / gcd
        val subtract = a / gcd

        // Match the coefficients before subtracting to keep all arithmetic integral.
        terms.replaceAll { _, value -> value * scale }
        for ((key, value) in other.terms) {
            add(key, -value * subtract)
        }
        x = x * scale - other.x * subtract
        y = y * scale - other.y * subtract
    }
}

fun parse(line: String): Equation {
    val words = line.split(' ')
    val name = words[0]
    return when (words[2]) {
        "at" -> Equation(words[3]).apply { add(name, ONE) }
        "between" -> Equation().apply {
            add(name, ONE + ONE)
            add(words[3], -ONE)
            add(words[5], -ONE)
        }
        else -> Equation(words[2]).apply {
            add(name, ONE)
            add(words[4], -ONE)
        }
    }
}

val target = args.firstOrNull() ?: "X"
// Eliminate the target last so any row led by it contains no other locations.
val order = compareBy<String> { it == target }.thenBy { it }
val pivots = mutableMapOf<String, Equation>()

for (line in generateSequence(::readlnOrNull)) {
    val row = parse(line)
    while (row.terms.isNotEmpty()) {
        val name = row.terms.keys.minWith(order)
        val pivot = pivots[name]
        if (pivot == null) {
            pivots[name] = row
            break
        }
        row.eliminate(name, pivot)
    }
    check(row.terms.isNotEmpty() || (row.x == ZERO && row.y == ZERO)) {
        "Inconsistent instructions"
    }
}

val result = pivots[target] ?: error("The instructions do not uniquely locate $target")
val coefficient = result.terms.getValue(target)
check(result.x % coefficient == ZERO && result.y % coefficient == ZERO)
println("${result.x / coefficient},${result.y / coefficient}")
