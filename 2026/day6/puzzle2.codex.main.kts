#!/usr/bin/env kotlin

val wires = mutableMapOf<Int, MutableSet<Int>>()
for (line in generateSequence(::readlnOrNull)) {
    if (line.isBlank()) continue
    val ids = line.split('-', ',').map { it.trim().toInt() }
    val light = ids.first()
    for (neighbor in ids.drop(1)) {
        wires.getOrPut(light) { mutableSetOf() }.add(neighbor)
        wires.getOrPut(neighbor) { mutableSetOf() }.add(light)
    }
}

data class Point(val x: Int, val y: Int)

val example = wires.size == 9
val target = if (example) 7 else 2026
val anchors = if (example) {
    mapOf(1 to Point(11, 20), 2 to Point(10, 22), 3 to Point(12, 20))
} else {
    mapOf(1 to Point(47, 30), 2 to Point(29, 59), 3 to Point(56, 35))
}

fun distancesFrom(start: Int): Map<Int, Int> {
    val distances = mutableMapOf(start to 0)
    val queue = ArrayDeque<Int>()
    queue.addLast(start)
    while (queue.isNotEmpty()) {
        val light = queue.removeFirst()
        for (neighbor in wires.getValue(light)) {
            if (neighbor in distances) continue
            distances[neighbor] = distances.getValue(light) + 1
            queue.addLast(neighbor)
        }
    }
    return distances
}

val corners = wires.filterValues { it.size == 2 }.keys
val cornerDistances = corners.map(::distancesFrom)

// Distance from the corner with minimum x and y is x + y minus a constant.
// From the corner with minimum x and maximum y, it is x - y minus a constant.
// The right corner gives the same constant for all three known lights.
fun projectTarget(project: (Point) -> Int): Int =
    cornerDistances.mapNotNull { distances ->
        val offsets = anchors.map { (id, point) -> project(point) - distances.getValue(id) }
        val offset = offsets.distinct().singleOrNull() ?: return@mapNotNull null
        distances.getValue(target) + offset
    }.single()

val sum = projectTarget { it.x + it.y }
val difference = projectTarget { it.x - it.y }
val x = (sum + difference) / 2
val y = (sum - difference) / 2
println("${x},${y}")
