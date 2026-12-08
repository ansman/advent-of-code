#!/usr/bin/env kotlin

import java.math.BigDecimal

data class Point(val x: BigDecimal, val y: BigDecimal) {
    operator fun plus(other: Point) = Point(x + other.x, y + other.y)

    fun midpoint(other: Point) = Point(
        x = (x + other.x).divide(2.toBigDecimal()),
        y = (y + other.y).divide(2.toBigDecimal()),
    )
}

fun parsePoint(text: String): Point {
    val (x, y) = text.split(',')
    return Point(x.toBigDecimal(), y.toBigDecimal())
}

val instructions = generateSequence(::readlnOrNull)
    .map { it.split(' ') }
    .groupBy { it.first() }

val locations = mutableMapOf<String, Point>()

fun locate(name: String): Point = locations.getOrPut(name) {
    val words = instructions.getValue(name).single()
    when (words[2]) {
        "at" -> parsePoint(words[3])
        "between" -> locate(words[3]).midpoint(locate(words[5]))
        else -> locate(words[4]) + parsePoint(words[2])
    }
}

val shovel = locate("SHOVEL")
println("${shovel.x.stripTrailingZeros().toPlainString()},${shovel.y.stripTrailingZeros().toPlainString()}")
