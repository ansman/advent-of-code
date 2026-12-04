#!/usr/bin/env kotlinr

fun canPrint(barcode: String, period: Int): Boolean {
    val instructions = CharArray(period) { '?' }
    for ((index, color) in barcode.withIndex()) {
        if (color == '?') continue

        val slot = index % period
        if (instructions[slot] != '?' && instructions[slot] != color) return false
        instructions[slot] = color
    }
    return true
}

val total = generateSequence(::readlnOrNull).filter { it.isNotBlank() }.sumOf { barcode ->
    (1..barcode.length).first { period -> canPrint(barcode, period) }
}
println(total)
