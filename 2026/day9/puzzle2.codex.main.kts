#!/usr/bin/env kotlinr

val rows = generateSequence(::readlnOrNull).toList()
// The separator prevents horizontal steps from wrapping into the next row.
val board = rows.joinToString("#")
val stride = rows.first().length + 1
val tiles = board.indices.filter { board[it] != '#' }

data class Trace(val exits: Set<Int>, val time: Int)

val traces = mapOf(
    '|' to Trace(setOf(-stride, stride), 2),
    '-' to Trace(setOf(-1, 1), 3),
    'F' to Trace(setOf(stride, 1), 5),
    '7' to Trace(setOf(stride, -1), 7),
    'L' to Trace(setOf(-stride, 1), 11),
    'J' to Trace(setOf(-stride, -1), 13),
)

fun allows(tile: Int, step: Int) = when (val shape = board.getOrNull(tile)) {
    null, '#' -> false
    '.' -> true
    else -> step in traces.getValue(shape).exits
}

val undecided = Array(board.length) { mutableSetOf<Int>() }
val connected = Array(board.length) { mutableSetOf<Int>() }
for (tile in tiles) {
    for (step in listOf(1, stride)) {
        if (allows(tile, step) && allows(tile + step, -step)) {
            undecided[tile].add(step)
            undecided[tile + step].add(-step)
        }
    }
}

val pending = ArrayDeque(tiles)
fun removeOption(tile: Int, step: Int) {
    undecided[tile].remove(step)
    undecided[tile + step].remove(-step)
    pending.addLast(tile)
    pending.addLast(tile + step)
}

// Each isolated tile starts as a path whose two ends coincide.
val otherEnd = IntArray(board.length) { it }
var remaining = tiles.size
while (pending.isNotEmpty()) {
    val tile = pending.removeFirst()
    val needed = 2 - connected[tile].size
    val options = undecided[tile]
    check(needed in 0..options.size) { "Inconsistent connections at tile $tile" }
    if (options.isEmpty()) continue
    if (needed != 0 && needed < options.size) continue

    // Either the tile is full or every remaining option is forced.
    // Deciding one edge requeues both tiles for the next deduction.
    val step = options.first()
    removeOption(tile, step)
    if (needed == 0) continue

    val neighbor = tile + step
    connected[tile].add(step)
    connected[neighbor].add(-step)
    remaining--

    val a = otherEnd[tile]
    val b = otherEnd[neighbor]
    check((a == neighbor) == (remaining == 0)) { "Invalid loop closure" }
    otherEnd[a] = b
    otherEnd[b] = a

    // Closing the merged path now would strand every tile outside it.
    if (remaining > 1 && b - a in undecided[a]) {
        removeOption(a, b - a)
    }
}
check(remaining == 0) { "$remaining connections still undecided" }

val times = traces.values.associate { it.exits to it.time }
val total = tiles.sumOf { tile ->
    val x = tile % stride
    val y = tile / stride
    times.getValue(connected[tile]) * (1L + y + 1000L * x)
}
println(total)
