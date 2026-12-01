#!/usr/bin/env kotlin

import java.io.File

val counts = File(args.firstOrNull() ?: "input.txt").useLines { lines ->
    lines.filter { it.isNotBlank() }
        .groupingBy { it.trim().toLong() }
        .eachCount()
}

val topThree = counts.entries.sortedByDescending { it.value }.take(3)
require(topThree.size == 3) { "Expected at least three distinct IDs" }
println(topThree.fold(1L) { product, (id, _) -> product * id })
