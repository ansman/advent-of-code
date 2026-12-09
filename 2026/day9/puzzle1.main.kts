#!/usr/bin/env kotlinr
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

val grid = generateSequence { readlnOrNull() }.map { it.toCharArray() }.toList()

data class TileConnections(
    val top: Boolean = false,
    val right: Boolean = false,
    val bottom: Boolean = false,
    val left: Boolean = false,
    val cost: Int = 0,
) {
    val isTrace: Boolean get() =  cost > 0
}

val tiles = mapOf(
    '#' to TileConnections(),
    '.' to TileConnections(top = true, bottom = true, left = true, right = true),
    '|' to TileConnections(top = true, bottom = true, cost = 2),
    '-' to TileConnections(left = true, right = true, cost = 3),
    'F' to TileConnections(right = true, bottom = true, cost = 5),
    '7' to TileConnections(left = true, bottom = true, cost = 7),
    'L' to TileConnections(right = true, top = true, cost = 11),
    'J' to TileConnections(left = true, top = true, cost = 13),
)

val Char.connections get() = tiles.getValue(this)

fun List<CharArray>.getTile(x: Int, y: Int): Char =
    if (x in indices && y in this[x].indices) {
        this[y][x]
    } else {
        '#'
    }

fun List<CharArray>.costToPrint(x: Int, y: Int): Long =
    getConnections(x, y).cost * (1 + y + 1000L * x)

fun List<CharArray>.getConnections(x: Int, y: Int): TileConnections = getTile(x, y).connections

fun List<CharArray>.possibleShapes(x: Int, y: Int, required: Boolean): List<Char> {
    require(this[y][x] == '.')
    val above = getConnections(x, y - 1).takeIf { it.isTrace || !required }?.bottom ?: false
    val left = getConnections(x - 1, y).takeIf { it.isTrace || !required }?.right ?: false
    val below = getConnections(x, y + 1).takeIf { it.isTrace || !required }?.top ?: false
    val right = getConnections(x + 1, y).takeIf { it.isTrace || !required }?.left ?: false

    return tiles.entries.asSequence()
        .filter { [_, connections] ->
            when {
                !connections.isTrace -> false
                connections.top && !above -> false
                connections.bottom && !below -> false
                connections.left && !left -> false
                connections.right && !right -> false
                else -> true
            }
        }
        .map { it.key }
        .toList()
}

fun List<CharArray>.setDeducedShape(x: Int, y: Int): Boolean {
    val shape = possibleShapes(x, y, required = true)
        .ifEmpty { possibleShapes(x, y, required = false) }
        .singleOrNull()
        ?: return false
    this[y][x] = shape
    return true
}

while (true) {
    var didMutate = false
    grid.forEachIndexed { y, row ->
        row.forEachIndexed { x, c ->
            if (c == '.') {
                didMutate = grid.setDeducedShape(x, y) || didMutate
            }
        }
    }
    if (!didMutate) break
}

if (debug) {
    grid.forEach { println(it.concatToString()) }
}

println(grid.indices.sumOf { y -> grid[0].indices.sumOf { x -> grid.costToPrint(x, y) } })

println("Runtime: ${start.elapsedNow()}")