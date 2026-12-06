#!/usr/bin/env kotlinr

@file:CompilerOptions("-jvm-target", "11")
@file:DependsOn("org.jetbrains.kotlinx:multik-kotlin-jvm:0.3.1")

import org.jetbrains.kotlinx.multik.api.d2arrayIndices
import org.jetbrains.kotlinx.multik.api.mk
import org.jetbrains.kotlinx.multik.api.ndarray
import org.jetbrains.kotlinx.multik.ndarray.data.D2Array
import org.jetbrains.kotlinx.multik.ndarray.data.get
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
        println()
    }
}

inline fun <reified T : Any> D2Array<T>.rotateClockwise(): D2Array<T> {
    val [rows, cols] = shape
    return mk.d2arrayIndices(cols, rows) { row, col ->
        this[rows - 1 - col, row]
    }
}

inline fun <reified T : Any> D2Array<T>.cartIndxFor(value: T, offset: List<Int> = listOf(0, 0)): List<Int> {
    val [rows, cols] = shape
    repeat(rows) { row ->
        repeat(cols) { col ->
            if (this[rows - row - 1, col] == value) {
                return listOf(col + offset[0], row + offset[1])
            }
        }
    }
    error("$value not found")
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
var matrix = mk.ndarray(grid)

var target1 = if (size == 3) listOf(11, 20) else listOf(47, 30)
var target2 = if (size == 3) listOf(10, 22) else listOf(29, 59)
var target3 = if (size == 3) listOf(12, 20) else listOf(56, 35)
var final = if (size == 3) 7 else 2026

repeat(2) {
    repeat(4) {
        val t1 = matrix.cartIndxFor(1)
        val offset = listOf(target1[0] - t1[0], target1[1] - t1[1])
        if (debug) println(matrix.cartIndxFor(1, offset))
        if (debug) println(matrix.cartIndxFor(2, offset))
        if (debug) println(matrix.cartIndxFor(3, offset))

        if (matrix.cartIndxFor(2, offset) == target2 && matrix.cartIndxFor(3, offset) == target3) {
            if (debug) println("Got 'em")
            println(matrix.cartIndxFor(final, offset).joinToString(","))
        }
        matrix = matrix.rotateClockwise()
        if (debug) println()
        if (debug) println("Rotated")
    }
    matrix = matrix.transpose()
    if (debug) println("Transposed")
    if (debug) println()
}


println("Runtime: ${start.elapsedNow()}")