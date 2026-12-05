#!/usr/bin/env kotlinr
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()

fun String.pushButton(operation: String): String {
    val maxDigits = 4
    val value = when {
        operation == "bksp" -> dropLast(1).ifBlank { "0" }
        operation == "oct" -> toInt().toString(8)
        "->" in operation -> {
            val [from, to] = operation.split("->")
            replace(from, to)
        }
        operation.startsWith('*') -> (toInt() * operation.removePrefix("*").toInt()).toString()
        operation.startsWith('/') -> (toInt() / operation.removePrefix("/").toInt()).toString()
        else -> this + operation
    }.toInt().toString()
    return if (value.length > maxDigits) {
        this
    } else {
        value
    }
}

val buttons = readln().removeSurrounding("[", "]").splitToSequence("] [").toList()
var value = "0"
val seen = mutableSetOf<String>("0")
val queue = ArrayDeque<String>()
queue.add("0")
var sum = 0L
while (queue.isNotEmpty()) {
    val next = queue.removeFirst()
    for (button in buttons) {
        val v = next.pushButton(button)
        if (seen.add(v)) {
            queue.add(v)
            sum += v.toInt()
        }
    }
}

println(sum)

println("Runtime: ${start.elapsedNow()}")