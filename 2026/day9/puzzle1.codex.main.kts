#!/usr/bin/env kotlinr

val board = generateSequence(::readlnOrNull).map { it.toCharArray() }.toList()
val printTimes = mapOf('|' to 2, '-' to 3, 'F' to 5, '7' to 7, 'L' to 11, 'J' to 13)

val up = "|LJ"
val down = "|F7"
val left = "-7J"
val right = "-FL"

fun tileAt(x: Int, y: Int) = board.getOrNull(y)?.getOrNull(x) ?: '#'

// Known neighbors must agree on both the presence and the absence of a connection.
fun matches(tile: Char, neighbor: Char, toward: String, back: String) =
    neighbor == '.' || (tile in toward) == (neighbor in back)

var changed: Boolean
do {
    changed = false
    for ((y, row) in board.withIndex()) {
        for (x in row.indices) {
            if (row[x] != '.') continue
            val shape = printTimes.keys.singleOrNull { tile ->
                matches(tile, tileAt(x, y - 1), up, down) &&
                    matches(tile, tileAt(x, y + 1), down, up) &&
                    matches(tile, tileAt(x - 1, y), left, right) &&
                    matches(tile, tileAt(x + 1, y), right, left)
            } ?: continue
            row[x] = shape
            changed = true
        }
    }
} while (changed)

var total = 0L
for ((y, row) in board.withIndex()) {
    for ((x, tile) in row.withIndex()) {
        val base = printTimes[tile] ?: continue
        total += base * (1L + y + 1000L * x)
    }
}
println(total)
