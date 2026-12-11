#!/usr/bin/env kotlinr
import java.math.BigInteger
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

sealed interface Expression {
    data class AddTo(val value: BigInteger) : Expression
    data class SubtractFrom(val value: BigInteger) : Expression
}

sealed interface Predicate {
    data class LessThan(val value: BigInteger) : Predicate
    data class GreaterThan(val value: BigInteger) : Predicate
}

data class Operation(
    val expression: Expression,
    val predicate: Predicate?,
) {
    companion object {
        private val Number = Regex("""-?\d+""")
        private val Pattern = Regex("""acc = (acc|$Number) ([+-]) (acc|$Number)(?: if acc ([<>]) ($Number))?""")

        fun parse(input: String): Operation {
            val match = requireNotNull(Pattern.matchEntire(input)) { "Invalid operation: $input" }
            val [lhs, operator, rhs, predicateOperator, predicateConstant] = match.destructured
            return Operation(
                expression = when (operator) {
                    "-" -> Expression.SubtractFrom(lhs.toBigInteger())
                    "+" -> Expression.AddTo(rhs.toBigInteger())
                    else -> throw IllegalArgumentException("Invalid operation: $operator")
                },
                predicate = when (predicateOperator) {
                    "<" -> Predicate.LessThan(predicateConstant.toBigInteger())
                    ">" -> Predicate.GreaterThan(predicateConstant.toBigInteger())
                    "" -> null
                    else -> throw IllegalArgumentException("Invalid operation: $input")
                },
            )
        }
    }
}

typealias TargetLocationIds = ClosedRange<BigInteger>

fun TargetLocationId(value: Long) = value.toBigInteger()..value.toBigInteger()

fun TargetLocationIds.applyReverse(operation: Operation): TargetLocationIds =
    when (operation.expression) {
        is Expression.AddTo -> (start - operation.expression.value)..(endInclusive - operation.expression.value)
        is Expression.SubtractFrom -> (operation.expression.value - endInclusive)..(operation.expression.value - start)
    }

fun TargetLocationIds.passingValues(predicate: Predicate): TargetLocationIds =
    when (predicate) {
        is Predicate.GreaterThan -> start.coerceAtLeast(predicate.value + BigInteger.ONE)..endInclusive
        is Predicate.LessThan -> start..endInclusive.coerceAtMost(predicate.value - BigInteger.ONE)
    }

fun TargetLocationIds.failingValues(predicate: Predicate): TargetLocationIds =
    when (predicate) {
        is Predicate.GreaterThan -> start..endInclusive.coerceAtMost(predicate.value)
        is Predicate.LessThan -> start.coerceAtLeast(predicate.value)..endInclusive
    }

fun List<TargetLocationIds>.merge() = buildList<TargetLocationIds>(size) {
    this@merge.forEach { range ->
        if (isNotEmpty() && first().endInclusive + BigInteger.ONE == range.start) {
            val prev = removeLast()
            add(prev.start..range.endInclusive)
        } else {
            add(range)
        }
    }
}

fun Operation.solve(ranges: List<TargetLocationIds>): List<TargetLocationIds> =
    ranges
    .flatMap { range ->
        if (predicate == null) {
            listOf(range.applyReverse(this))
        } else {
            listOf(range.applyReverse(this).passingValues(predicate), range.failingValues(predicate))
        }
    }
    .filter { !it.isEmpty() }
    .sortedBy { it.start }
    .merge()

generateSequence { readlnOrNull() }
    .map { Operation.parse(it) }
    .toList()
    .foldRight(listOf(TargetLocationId(2026))) { operation, ranges ->
        operation.solve(ranges)
    }
    .sumOf { it.endInclusive - it.start + BigInteger.ONE }
    .let { println(it) }

println("Runtime: ${start.elapsedNow()}")