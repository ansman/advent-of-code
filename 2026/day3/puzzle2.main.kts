#!/usr/bin/env kotlin
import kotlin.math.absoluteValue
import kotlin.math.min
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()

val grid = generateSequence { readlnOrNull() }.toList()
val width = grid[0].length
val height = grid.size
var squares = 0

fun List<String>.hasTreeSize(col: Int, row: Int): Boolean =
    row in 0 until height && col in 0 until width && this[row][col] == '#'

fun List<String>.countSquaresOfSize(squareSize: Int, col: Int, row: Int): Int {
    if (!hasTreeSize(col, row)) return 0
    var squares = 0
    for (dy in 0 until squareSize) {
        val absoluteDy = dy.absoluteValue
        val dx = squareSize - absoluteDy
        val hasSquare = hasTreeSize(col + dx, row + dy) &&
            hasTreeSize(col + dx - dy, row + dy + dx) &&
            hasTreeSize(col - dy, row + dx)
        if (hasSquare) {
            ++squares
        }

    }
    return squares
}

val maxSquareSize = min(width, height) - 1
for (col in 0 until width) {
    for (row in 0 until height) {
        for (size in 1..maxSquareSize) {
                squares += grid.countSquaresOfSize(size, col, row)
        }
    }
}

println(squares)
println("Runtime: ${start.elapsedNow()}")