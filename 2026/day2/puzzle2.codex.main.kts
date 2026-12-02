#!/usr/bin/env kotlin

val program = readlnOrNull().orEmpty().trim()

// Repeating a color gives a full lap, so we use up each color before
// moving backward around the wheel to the next available color.
val order = "rvbgyo"
val lastOffset = program.maxOfOrNull { color ->
    val offset = order.indexOf(color)
    require(offset >= 0) { "Unknown waypoint color '$color'" }
    offset
} ?: 0

// Each switch costs one step per position moved backward. Those gaps
// add up to the offset of the last color used.
println(program.length.toLong() * order.length - lastOffset)
