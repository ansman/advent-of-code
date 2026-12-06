#!/usr/bin/env kotlin

val wires = mutableMapOf<String, MutableSet<String>>()
for (line in generateSequence(::readlnOrNull)) {
    if (line.isBlank()) continue
    val (light, neighbors) = line.trim().split('-')
    for (neighbor in neighbors.split(',')) {
        wires.getOrPut(light) { mutableSetOf() }.add(neighbor)
        wires.getOrPut(neighbor) { mutableSetOf() }.add(light)
    }
}

// Only the outer ring has fewer than four neighbors. Each step inward
// finds the next ring, until just the center remains.
var ring = wires.filterValues { it.size < 4 }.keys
val visited = mutableSetOf<String>()
while (ring.size > 1) {
    visited += ring
    ring = ring.flatMapTo(mutableSetOf()) { wires.getValue(it) } - visited
}

println(ring.single())
