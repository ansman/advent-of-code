#!/usr/bin/env kotlinr
import java.math.BigInteger
import java.math.BigInteger.ONE
import java.math.BigInteger.ZERO
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()

data class XY(val x: BigInteger, val y: BigInteger) {
    operator fun minus(other: XY) = XY(x - other.x, y - other.y)
    operator fun times(scale: BigInteger) = XY(x * scale, y * scale)
    operator fun div(scale: BigInteger): XY {
        check(x % scale == ZERO && y % scale == ZERO) { "Expected whole coordinates" }
        return XY(x / scale, y / scale)
    }

    override fun toString(): String = "$x,$y"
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
                return Exact(XY(x.toBigInteger(), y.toBigInteger()))
            }
        }
    }

    data class Relative(val to: String, val offset: XY) : Location() {
        companion object {
            private val Pattern = Regex("""\+?(-?\d+),\+?(-?\d+) from (\w+)""")

            fun tryParse(input: String): Relative? {
                val [x, y, to] = Pattern.matchEntire(input)?.destructured ?: return null
                return Relative(to, XY(x.toBigInteger(), y.toBigInteger()))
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

class Equation(val terms: Map<String, BigInteger>, val offset: XY) {
    fun eliminate(place: String, clue: Equation): Equation {
        val coefficient = terms[place] ?: return this
        val other = clue.terms.getValue(place)

        // Scale both equations so subtracting cancels this place exactly.
        val gcd = coefficient.gcd(other)
        val scale = other / gcd
        val clueScale = coefficient / gcd
        val remaining = (terms.keys + clue.terms.keys).associateWith { name ->
            (terms[name] ?: ZERO) * scale - (clue.terms[name] ?: ZERO) * clueScale
        }.filterValues { it != ZERO }
        return Equation(remaining, offset * scale - clue.offset * clueScale)
    }
}

fun Location.equation(place: String): Equation {
    fun sum(offset: XY, vararg references: String): Equation {
        val terms = mutableMapOf(place to maxOf(1, references.size).toBigInteger())
        for (name in references) {
            terms[name] = (terms[name] ?: ZERO) - ONE
        }
        return Equation(terms.filterValues { it != ZERO }, offset)
    }
    return when (this) {
        is Location.Exact -> sum(coordinates)
        is Location.Relative -> sum(offset, to)
        is Location.Between -> sum(XY(ZERO, ZERO), from, to)
    }
}

fun Map<String, List<Location>>.coordinatesFor(target: String): XY? {
    val clues = flatMap { [place, locations] ->
        locations.map { it.equation(place) }
    }.toMutableList()

    while (clues.isNotEmpty()) {
        val clue = clues.minBy { it.terms.size }
        clues.remove(clue)
        if (clue.terms.isEmpty()) {
            check(clue.offset == XY(ZERO, ZERO)) { "Contradictory clues" }
            continue
        }
        val place = clue.terms.keys.firstOrNull { it != target }
            ?: return clue.offset / clue.terms.getValue(target)
        clues.replaceAll { it.eliminate(place, clue) }
    }
    return null
}

val locations = generateSequence { readlnOrNull() }
    .map { it.split(" is ") }
    .groupBy(
        keySelector = { it[0] },
        valueTransform = { Location.parse(it[1]) },
    )

println(locations.coordinatesFor("X"))
println("Runtime: ${start.elapsedNow()}")
