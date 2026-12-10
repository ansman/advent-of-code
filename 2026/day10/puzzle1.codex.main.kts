#!/usr/bin/env kotlinr

import java.math.BigInteger

data class Tile(val x: Int, val y: Int) {
    fun neighbors() = listOf(Tile(x - 1, y), Tile(x + 1, y), Tile(x, y - 1), Tile(x, y + 1))
}

fun shelterDistances(start: Tile, paths: Map<Tile, Char>): Map<Tile, Int> {
    val distances = mutableMapOf(start to 0)
    val queue = ArrayDeque<Tile>()
    queue.addLast(start)
    while (queue.isNotEmpty()) {
        val tile = queue.removeFirst()
        for (next in tile.neighbors()) {
            if (next !in paths || next in distances) continue
            distances[next] = distances.getValue(tile) + 1
            queue.addLast(next)
        }
    }
    return distances.filterKeys { paths[it] == 'S' }
}

fun minimumMoves(rows: List<String>): Long {
    val paths = buildMap {
        for ((y, row) in rows.withIndex()) {
            for ((x, tile) in row.withIndex()) {
                if (tile != '#') put(Tile(x, y), tile)
            }
        }
    }

    // On a route to an empty shelter, the last robot along the route can
    // finish it. The original robot can take over that robot's route via
    // its vacated tile. This preserves the total length and avoids collisions.
    // So we only need the cheapest assignment for each set of used shelters.
    var costs = mapOf(emptySet<Tile>() to 0L)
    for (robot in paths.filterValues { it == '@' }.keys) {
        val distances = shelterDistances(robot, paths)
        val nextCosts = mutableMapOf<Set<Tile>, Long>()
        for ((used, cost) in costs) {
            for ((shelter, distance) in distances) {
                if (shelter in used) continue
                val assigned = used + shelter
                nextCosts[assigned] = minOf(nextCosts[assigned] ?: Long.MAX_VALUE, cost + distance)
            }
        }
        costs = nextCosts
    }
    return costs.values.minOrNull() ?: error("No way to shelter every robot in this region")
}

var product = BigInteger.ONE
val region = mutableListOf<String>()
// A final blank line flushes the last region even if stdin ends without a newline.
for (line in generateSequence(::readlnOrNull) + "") {
    if (line.isNotBlank()) {
        region.add(line)
    } else if (region.isNotEmpty()) {
        product *= minimumMoves(region).toBigInteger()
        region.clear()
    }
}
println(product)
