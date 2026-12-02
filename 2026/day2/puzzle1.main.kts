#!/usr/bin/env kotlin

val colors = arrayOf('r', 'o', 'y', 'g', 'b', 'v')
var costs = mutableMapOf<Pair<Char, Char>, Int>()
colors.forEachIndexed { i, ch ->
    repeat(colors.size) { steps ->
        val next = colors[(i + steps) % colors.size]
        costs[ch to next] = if (ch == next) colors.size else steps
    }
}

var placement = 'r'
var totalCost = 0
readln().forEach { next ->
    val cost = costs.getValue(placement to next)
    totalCost += cost
    placement = next
}
println(totalCost)