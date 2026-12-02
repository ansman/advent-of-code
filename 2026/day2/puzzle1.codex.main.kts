#!/usr/bin/env kotlin

import java.io.File

val colors = "roygbv"
var current = 0
var distance = 0

for (color in File("input.txt").readText().trim()) {
    val next = colors.indexOf(color)
    require(next >= 0) { "Unknown waypoint color '$color'" }

    val offset = next - current
    distance += if (offset > 0) offset else offset + colors.length
    current = next
}

println(distance)
