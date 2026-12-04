#!/usr/bin/env kotlin

val grid = generateSequence(::readlnOrNull).toList()
val trees = buildList {
    grid.forEachIndexed { y, row ->
        row.forEachIndexed { x, cell ->
            if (cell == '#') add(x to y)
        }
    }
}

var squares = 0L
for (i in trees.indices) {
    val (x, y) = trees[i]

    // Start at the topmost corner (leftmost on ties) and follow the clockwise edge.
    // In row order, every later tree is on the same row or below.
    for (j in i + 1 until trees.size) {
        val (nextX, nextY) = trees[j]
        val dx = nextX - x
        val dy = nextY - y

        // Rotating (dx, dy) clockwise gives (-dy, dx). Add it to both endpoints.
        if (dy > x) break
        if (dx <= 0 || nextY + dx >= grid.size) continue
        if (grid[y + dx][x - dy] == '#' && grid[nextY + dx][nextX - dy] == '#') {
            squares++
        }
    }
}
println(squares)
