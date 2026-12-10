#!/usr/bin/env -S kotlinr -J-Xss32m
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

var grid = generateSequence { readlnOrNull() }.map { it.toCharArray() }.toList()

data class TileConnections(
    val top: Boolean = false,
    val right: Boolean = false,
    val bottom: Boolean = false,
    val left: Boolean = false,
    val cost: Int = 0,
) {
    val isTrace: Boolean get() = cost > 0
}

val tiles = mapOf(
    '#' to TileConnections(),
    '.' to TileConnections(top = true, bottom = true, left = true, right = true),
    '7' to TileConnections(left = true, bottom = true, cost = 7),
    '|' to TileConnections(top = true, bottom = true, cost = 2),
    '-' to TileConnections(left = true, right = true, cost = 3),
    'F' to TileConnections(right = true, bottom = true, cost = 5),
    'L' to TileConnections(right = true, top = true, cost = 11),
    'J' to TileConnections(left = true, top = true, cost = 13),
)

val Char.connections get() = tiles.getValue(this)

fun List<CharArray>.getTile(x: Int, y: Int): Char =
    if (y in indices && x in this[y].indices) {
        this[y][x]
    } else {
        '#'
    }

fun List<CharArray>.costToPrint(x: Int, y: Int): Long =
    getConnections(x, y).cost * (1 + y + 1000L * x)

fun List<CharArray>.getConnections(x: Int, y: Int): TileConnections = getTile(x, y).connections

fun List<CharArray>.possibleShapes(x: Int, y: Int): List<Char> {
    require(this[y][x] == '.')
    val above = getConnections(x, y - 1)
    val left = getConnections(x - 1, y)
    val below = getConnections(x, y + 1)
    val right = getConnections(x + 1, y)

    return tiles.entries.asSequence()
        .filter { [_, connections] ->
            when {
                !connections.isTrace -> false

                connections.top && !above.bottom -> false
                above.isTrace && above.bottom && !connections.top -> false

                connections.bottom && !below.top -> false
                below.isTrace && below.top && !connections.bottom -> false

                connections.left && !left.right -> false
                left.isTrace && left.right && !connections.left -> false

                connections.right && !right.left -> false
                right.isTrace && right.left && !connections.right -> false

                else -> true
            }
        }
        .map { it.key }
        .toList()
}

fun List<CharArray>.inferShape(x: Int, y: Int): Boolean {
    val shape = possibleShapes(x, y).singleOrNull()
        ?: return false
    this[y][x] = shape
    return true
}

fun List<CharArray>.isFilled(steps: Int, traceCount: Int): Boolean =
    steps == traceCount && all { row -> row.all { it != '.' } }

fun List<CharArray>.copy() = map { it.copyOf() }

// Treat unresolved tiles as open on all sides when checking for cut-off traces.
fun List<CharArray>.canConnect(x: Int, y: Int, traceCount: Int): Boolean {
    val pending = ArrayDeque(listOf(x to y))
    val reachable = mutableSetOf(x to y)

    fun visitNeighbor(x: Int, y: Int, connectsBack: Boolean) {
        if (connectsBack && reachable.add(x to y)) {
            pending.addLast(x to y)
        }
    }

    while (pending.isNotEmpty()) {
        val [tileX, tileY] = pending.removeFirst()
        (val top, val right, val bottom, val left) = getConnections(tileX, tileY)
        if (top) visitNeighbor(tileX, tileY - 1, getConnections(tileX, tileY - 1).bottom)
        if (right) visitNeighbor(tileX + 1, tileY, getConnections(tileX + 1, tileY).left)
        if (bottom) visitNeighbor(tileX, tileY + 1, getConnections(tileX, tileY + 1).top)
        if (left) visitNeighbor(tileX - 1, tileY, getConnections(tileX - 1, tileY).right)
    }
    return reachable.size == traceCount
}

fun List<CharArray>.runBfsAt(
    x: Int,
    y: Int,
    startX: Int = x,
    startY: Int = y,
    prevX: Int = -1,
    prevY: Int = -1,
    steps: Int = 0,
    traceCount: Int = sumOf { row -> row.count { it != '#' } },
): List<CharArray>? {
    if (steps > 0 && x == startX && y == startY) {
        return this.takeIf { isFilled(steps = steps, traceCount = traceCount) }
    }

    fun List<CharArray>.tryAt(nextX: Int, nextY: Int): List<CharArray>? =
        if (nextX != prevX || nextY != prevY) runBfsAt(
            x = nextX,
            y = nextY,
            startX = startX,
            startY = startY,
            prevX = x,
            prevY = y,
            steps = steps + 1,
            traceCount = traceCount,
        ) else null

    fun List<CharArray>.tryNext(): List<CharArray>? {
        (val top, val right, val bottom, val left) = getConnections(x, y)
        return Unit.takeIf { top }?.let { tryAt(x, y - 1) } ?: Unit.takeIf { left }?.let { tryAt(x - 1, y) }
        ?: Unit.takeIf { bottom }?.let { tryAt(x, y + 1) } ?: Unit.takeIf { right }?.let { tryAt(x + 1, y) }
    }

    fun List<CharArray>.isImpossible(nextX: Int, nextY: Int): Boolean =
        getTile(nextX, nextY) == '.' && possibleShapes(nextX, nextY).isEmpty()

    fun List<CharArray>.isImpossible(): Boolean =
        isImpossible(x - 1, y) ||
                isImpossible(x + 1, y) ||
                isImpossible(x, y - 1) ||
                isImpossible(x, y + 1)

    if (this[y][x] == '.') {
        val shapes = possibleShapes(x, y)
        if (shapes.size == 6 || shapes.isEmpty()) {
            return null
        }

        for (shape in shapes) {
            this[y][x] = shape
            val copy = copy()
            copy.infer()
            if (!copy.isImpossible() && copy.canConnect(x = x, y = y, traceCount = traceCount)) {
                copy.tryNext()?.let { return it }
            }
        }

        this[y][x] = '.'
        return null
    } else {
        return tryNext()
    }
}

fun List<CharArray>.print() {
    forEach { println(it.concatToString()) }
    println()
}

fun List<CharArray>.infer() {
    while (true) {
        var didMutate = false
        forEachIndexed { y, row ->
            row.forEachIndexed { x, c ->
                if (c == '.') {
                    didMutate = inferShape(x, y) || didMutate
                }
            }
        }
        if (!didMutate) break
    }
}

grid.infer()

if (debug) {
    grid.print()
}

outer@ for (y in grid.indices) {
    for (x in grid[0].indices) {
        if (grid.getTile(x, y) == '.') {
            grid = grid.runBfsAt(x, y)!!
            break@outer
        }
    }
}

if (debug) {
    grid.print()
}

println(grid.indices.sumOf { y -> grid[0].indices.sumOf { x -> grid.costToPrint(x, y) } })

println("Runtime: ${start.elapsedNow()}")
