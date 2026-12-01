#!/usr/bin/env kotlin

import java.io.File

val counts = File(args.firstOrNull() ?: "input.txt").useLines { lines ->
    lines.filter { it.isNotBlank() }
        .groupingBy { it.trim().toLong() }
        .eachCount()
}

val leastCommon = counts.entries.sortedBy { it.value }.take(3)
require(leastCommon.size == 3) { "Expected at least three distinct IDs" }
println(leastCommon.fold(1L) { product, (id, _) -> product * id })
