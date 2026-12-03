#!/usr/bin/env kotlin
import kotlin.math.min
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()

val grid = generateSequence { readlnOrNull() }.toList()
val width = grid[0].length
val height = grid.size
var squares = 0

fun List<String>.hasTreeSize(row: Int, col: Int): Boolean = this[row][col] == '#'

fun List<String>.hasSquareOfSize(squareSize: Int, row: Int, col: Int): Boolean =
    hasTreeSize(row, col) &&
            hasTreeSize(row, col + squareSize) &&
            hasTreeSize(row + squareSize, col) &&
            hasTreeSize(row + squareSize, col + squareSize)

for (row in 0 until width) {
    for (col in 0 until height) {
        val maxSquareSize = min(width - row, height - col) - 1
        if (maxSquareSize <= 0) continue
        for (size in 1..maxSquareSize) {
            if (grid.hasSquareOfSize(size, row, col)) {
                ++squares
            }
        }
    }
}

println(squares)
println("Runtime: ${start.elapsedNow()}")