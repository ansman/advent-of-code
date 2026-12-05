#!/usr/bin/env kotlinr
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()

fun String.applyOperation(operation: String): String {
    return when {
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
}

var value = ""
val buttons = readln().removeSurrounding("[", "]").splitToSequence("] [").toList()

buttons.asSequence().map { "0".applyOperation(it) }.flatMap { v1 ->
    buttons.asSequence().map { v1.applyOperation(it) }.flatMap { v2 ->
        buttons.asSequence().map { v2.applyOperation(it) }.plus(v2)
    }.plus(v1)
}.plus("0").distinct().sumOf { it.toInt() }.also { println("$it") }

println("Runtime: ${start.elapsedNow()}")