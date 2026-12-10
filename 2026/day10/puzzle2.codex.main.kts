#!/usr/bin/env kotlinr

import java.math.BigInteger
import java.util.PriorityQueue

data class State(val robots: List<Int>, val steps: Int, val remaining: Int)

fun minimumBroadcasts(rows: List<String>): Int {
    // A wall between rows prevents horizontal moves from wrapping around.
    val width = rows.first().length + 1
    val grid = rows.joinToString("#")
    val directions = intArrayOf(-width, width, -1, 1)
    val start = grid.indices.filter { grid[it] == '@' }

    // Find each tile's distance to the nearest shelter, ignoring other robots.
    val distance = IntArray(grid.length) { -1 }
    val queue = ArrayDeque<Int>()
    for (tile in grid.indices) {
        if (grid[tile] == 'S') {
            distance[tile] = 0
            queue.addLast(tile)
        }
    }
    while (queue.isNotEmpty()) {
        val tile = queue.removeFirst()
        for (direction in directions) {
            val next = tile + direction
            if (next !in grid.indices || grid[next] == '#' || distance[next] >= 0) continue
            distance[next] = distance[tile] + 1
            queue.addLast(next)
        }
    }
    require(start.all { distance[it] >= 0 }) { "A robot cannot reach any shelter" }

    fun broadcast(robots: List<Int>, direction: Int): List<Int> {
        val moved = robots.toMutableList()
        // Move the front robots first so others can follow into vacated tiles.
        val order = if (direction > 0) robots.indices.reversed() else robots.indices
        for (i in order) {
            val next = robots[i] + direction
            if (next in grid.indices && grid[next] != '#' && next !in moved) {
                moved[i] = next
            }
        }
        moved.sort()
        return moved
    }

    // A broadcast moves each robot at most once, so the largest distance
    // is a lower bound. A* finds the minimum when it pops the first goal.
    val frontier = PriorityQueue(compareBy<State> { it.steps + it.remaining }.thenBy { it.remaining })
    val best = mutableMapOf(start to 0)
    frontier.add(State(start, 0, start.maxOf { distance[it] }))
    while (frontier.isNotEmpty()) {
        val (robots, steps, remaining) = frontier.remove()
        if (steps != best[robots]) continue
        if (remaining == 0) return steps

        for (direction in directions) {
            val next = broadcast(robots, direction)
            if (steps + 1 >= (best[next] ?: Int.MAX_VALUE)) continue
            best[next] = steps + 1
            frontier.add(State(next, steps + 1, next.maxOf { distance[it] }))
        }
    }
    error("No broadcast sequence can shelter every robot in this region")
}

var product = BigInteger.ONE
val region = mutableListOf<String>()
for (line in generateSequence(::readlnOrNull) + "") {
    if (line.isNotBlank()) {
        region.add(line)
    } else if (region.isNotEmpty()) {
        product *= minimumBroadcasts(region).toBigInteger()
        region.clear()
    }
}
println(product)
