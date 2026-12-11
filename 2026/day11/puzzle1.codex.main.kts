#!/usr/bin/env kotlinr

val instruction = Regex("""acc = (?:acc \+ (-?\d+)|(-?\d+) - acc)(?: if acc ([<>]) (-?\d+))?""")
var acc = 2026L

for (line in generateSequence(::readlnOrNull)) {
    if (line.isBlank()) continue
    val match = instruction.matchEntire(line.trim()) ?: error("Invalid instruction: $line")
    val (addend, minuend, comparison, threshold) = match.destructured

    if (comparison == "<" && acc >= threshold.toLong()) continue
    if (comparison == ">" && acc <= threshold.toLong()) continue

    acc = if (addend.isNotEmpty()) acc + addend.toLong() else minuend.toLong() - acc
}

println(acc)
