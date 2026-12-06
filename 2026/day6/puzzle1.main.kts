#!/usr/bin/env kotlinr
import kotlin.math.sqrt
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

fun Array<IntArray>.print() {
    if (debug) {
        forEachIndexed { i, row ->
            if (i > 0) {
                print("|")
                repeat(size - 1) { print("  |") }
                println()
            }
            row.forEachIndexed { j, c ->
                if (j > 0) {
                    print("--")
                }
                print(c)
            }
            println()
        }
    }
}

val connections = generateSequence { readlnOrNull() }
    .map { it.split('-') }
    .map { [a, bs] -> a.toInt() to bs.split(',').map { it.toInt() } }
    .flatMap { [a, bs] ->
        bs.flatMap { listOf(a to it, it to a) }
    }
    .groupBy({ it.first }, { it.second })
    .mapValues { it.value.toSet() }

val size = sqrt(connections.size.toDouble()).toInt()

val grid = Array(size) { IntArray(size) { 0 } }

var curr = connections.entries.first { it.value.size == 2 }.key
var col = 0
var row = 0
var prev = 0
var dx = 0
var dy = 0
while (grid[row][col] == 0) {
    grid[row][col] = curr
    val cs = connections[curr]!!
//    println("curr=$curr, prev=$prev, row=$row, col=$col, dx=$dx, dy=$dy, cs=$cs")
    if (cs.size == 2) {
        when {
            dx == 1 -> {
                dx = 0
                dy = 1
            }

            dy == 1 -> {
                dx = -1
                dy = 0
            }

            dx == -1 -> {
                dx = 0
                dy = -1
            }

            else -> {
                dx = 1
                dy = 0
            }
        }
    }
    row += dy
    col += dx
    curr = cs.first { connections[it]!!.size <= 3 && it != prev }.also { prev = curr }
}
grid.print()

row = 1
while (row < size - 1) {
    col = 1
    while (col < size - 1) {
        val left = grid[row][col - 1]
        val above = grid[row - 1][col]
        val corner = grid[row - 1][col - 1]
        grid[row][col] = connections[above]!!.intersect(connections[left]!!).minus(corner).single()
        ++col
    }
    ++row
}

grid.print()
println(grid[size / 2][size / 2])

println("Runtime: ${start.elapsedNow()}")