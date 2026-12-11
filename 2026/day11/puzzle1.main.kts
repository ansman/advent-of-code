#!/usr/bin/env kotlinr
import java.math.BigInteger
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

sealed interface Expression {
    fun resolve(acc: BigInteger): BigInteger

    companion object {
        fun parse(input: String) = when (input) {
            "acc" -> Accumulator
            else -> Constant(input.toBigInteger())
        }
    }

    data object Accumulator : Expression {
        override fun resolve(acc: BigInteger): BigInteger = acc
    }

    data class Constant(val constant: BigInteger) : Expression {
        override fun resolve(acc: BigInteger): BigInteger = constant
    }
}

typealias Predicate = (BigInteger) -> Boolean

data class Operation(
    val lhs: Expression,
    val operator: (BigInteger, BigInteger) -> BigInteger,
    val rhs: Expression,
    val predicate: Predicate = { true },
) {
    fun evaluate(acc: BigInteger): BigInteger =
        if (predicate(acc)) {
            operator(lhs.resolve(acc), rhs.resolve(acc))
        } else {
            acc
        }

    companion object {
        private val Number = Regex("""-?\d+""")
        private val Pattern = Regex("""acc = (acc|$Number) ([+-]) (acc|$Number)(?: if acc ([<>]) ($Number))?""")

        fun parse(input: String): Operation {
            val match = requireNotNull(Pattern.matchEntire(input)) { "Invalid operation: $input" }
            val [lhs, operator, rhs, predicateOperator, predicateConstant] = match.destructured
            return Operation(
                lhs = Expression.parse(lhs),
                operator = when (operator) {
                    "-" -> BigInteger::minus
                    "+" -> BigInteger::plus
                    else -> throw IllegalArgumentException("Invalid operation: $operator")
                },
                rhs = Expression.parse(rhs),
                predicate = when (predicateOperator) {
                    "<" -> { acc -> acc < predicateConstant.toBigInteger() }
                    ">" -> { acc -> acc > predicateConstant.toBigInteger() }
                    "" -> { _ -> true }
                    else -> throw IllegalArgumentException("Invalid operation: $input")
                },
            )
        }
    }
}

generateSequence { readlnOrNull() }
    .onEach { if (debug) println(it) }
    .map { Operation.parse(it) }
    .fold(BigInteger.valueOf(2026)) { acc, operation ->
        operation.evaluate(acc).also {
            if (debug) {
                println(it)
            }
        }
    }
    .let { println(it) }

println("Runtime: ${start.elapsedNow()}")