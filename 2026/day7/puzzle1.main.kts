#!/usr/bin/env kotlinr
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

data class XY(val x: Int, val y: Int) {
    operator fun plus(other: XY): XY = XY(x + other.x, y + other.y)

    override fun toString(): String = "$x,$y"

    companion object {
        fun between(from: XY, to: XY): XY = XY((from.x + to.x) / 2, (from.y + to.y) / 2)
    }
}

sealed class Location {
    companion object {
        fun parse(input: String) =
            Exact.tryParse(input)
                ?: Relative.tryParse(input)
                ?: Between.tryParse(input)
                ?: error("Unknown input $input")
    }

    data class Exact(val coordinates: XY) : Location() {
        companion object {
            private val Pattern = Regex("""at (\d+),(\d+)""")

            fun tryParse(input: String): Exact? {
                val [x, y] = Pattern.matchEntire(input)?.destructured ?: return null
                return Exact(XY(x.toInt(), y.toInt()))
            }
        }
    }

    data class Relative(val to: String, val offset: XY) : Location() {
        companion object {
            private val Pattern = Regex("""\+?(-?\d+),\+?(-?\d+) from (\w+)""")

            fun tryParse(input: String): Relative? {
                val [x, y, to] = Pattern.matchEntire(input)?.destructured ?: return null
                return Relative(to, XY(x.toInt(), y.toInt()))
            }
        }
    }

    data class Between(val from: String, val to: String) : Location() {
        companion object {
            private val Pattern = Regex("""between (\w+) and (\w+)""")

            fun tryParse(input: String): Between? {
                val [from, to] = Pattern.matchEntire(input)?.destructured ?: return null
                return Between(from, to)
            }
        }

    }
}

fun Map<String, Location>.resolve(location: Location): XY {
    return when (location) {
        is Location.Between -> {
            val from = coordinatesFor(location.from)
            val to = coordinatesFor(location.to)
            XY.between(from, to)
        }
        is Location.Exact -> location.coordinates
        is Location.Relative -> coordinatesFor(location.to) + location.offset
    }
}

fun Map<String, Location>.coordinatesFor(place: String): XY = resolve(getValue(place))

val locations = generateSequence { readlnOrNull() }
    .map { it.split(" is ") }
    .associateBy(
        { it[0] },
        { Location.parse(it[1]) }
    )

println(locations.coordinatesFor("SHOVEL"))

println("Runtime: ${start.elapsedNow()}")