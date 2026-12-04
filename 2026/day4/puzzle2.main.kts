#!/usr/bin/env kotlinr
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()

fun canUseInstructionLength(barcode: String, length: Int): Boolean {
    val initial = barcode.take(length).toCharArray()
    return (length until barcode.length step length).all { i ->
        barcode.drop(i).take(length).withIndex().all { [index, ch] ->
            when {
                ch == '?' -> {
                    true
                }
                initial[index] == '?' -> {
                    initial[index] = ch
                    true
                }
                else -> {
                    initial[index] == ch
                }
            }
        }
    }
}

fun computeMinInstructions(barcode: String): Int =
    (1 .. barcode.length).first { canUseInstructionLength(barcode, it) }

generateSequence { readlnOrNull() }
    .joinToString("")
    .let { bc -> computeMinInstructions(bc) }
    .also(::println)

println("Runtime: ${start.elapsedNow()}")