#!/usr/bin/env kotlin

val grid = generateSequence(::readlnOrNull).toList()
val width = grid.firstOrNull()?.length ?: 0
val rows = grid.map { it.replace('.', '0').replace('#', '1').toBigInteger(radix = 2) }

var squares = 0L
for (side in 1 until minOf(width, rows.size)) {
    for (top in 0 until rows.size - side) {
        // Each shared column forms a vertical edge. Pair edges exactly one side length apart.
        val edges = rows[top].and(rows[top + side])
        squares += edges.and(edges.shiftRight(side)).bitCount()
    }
}
println(squares)
