#!/usr/bin/env kotlinr
import kotlin.math.ceil
import kotlin.math.sqrt
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

val seed = readln().removePrefix("Seed: ")
val offset = 100000000000000
val passwordStart = offset + readln().removePrefix("Password start: ").toLong()
val passwordLength = readln().removePrefix("Password length: ").toInt()
var step = 1

fun stepFor(length: Long): Long {
    if (length <= seed.length) {
        return 0L
    }
    return ceil((sqrt(1.0 + 8.0 * (length - seed.length)) - 1.0) / 2.0).toLong()
}

fun lengthAfter(step: Long): Long = seed.length + step * (step + 1) / 2

fun characterAt(index: Long): Char {
    if (index <= seed.length) {
        return seed[index.toInt() - 1]
    }
    val step = stepFor(index)
    val previousLength = lengthAfter(step - 1)
    val indexInStep = index - previousLength
    val indexInPreviousStep = step - indexInStep
    return characterAt(step + indexInPreviousStep)
}

repeat(passwordLength) { i ->
    print(characterAt(passwordStart + i))
}
println()

println("Runtime: ${start.elapsedNow()}")