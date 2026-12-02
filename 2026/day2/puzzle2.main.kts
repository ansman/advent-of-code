#!/usr/bin/env kotlin
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
val colors = arrayOf('r', 'o', 'y', 'g', 'b', 'v')
var costs = mutableMapOf<Pair<Char, Char>, Int>()
colors.forEachIndexed { i, ch ->
    repeat(colors.size) { steps ->
        val next = colors[(i + steps) % colors.size]
        costs[ch to next] = if (ch == next) colors.size else steps
    }
}

fun String.rearrange(): String = buildString {
    val groups = this@rearrange.groupBy { it }.values.toMutableList()
    var position = 'r'
    while (groups.isNotEmpty()) {
        groups.sortByDescending { costs[position to it.first()] }
        groups.removeFirst().joinTo(this, "")
        position = last()
    }
}

val program = readln().rearrange()
var placement = 'r'
var totalCost = 0
program.forEach { next ->
    val cost = costs.getValue(placement to next)
    totalCost += cost
    placement = next
}
println(totalCost)
println("Runtime: ${start.elapsedNow()}")