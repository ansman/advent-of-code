import kotlin.math.sqrt

fun readValue() = readln().substringAfter(':').trim()

val seed = readValue()
val start = readValue().toLong() + 100_000_000_000_000L
val length = readValue().toInt()

fun appendedThrough(step: Long) = step * (step + 1) / 2

tailrec fun letterAt(position: Long): Char {
    if (position <= seed.length) return seed[position.toInt() - 1]

    val offset = position - seed.length
    // The first step with N(N + 1)/2 >= offset is floor(sqrt(2 * offset)) or one higher.
    var step = sqrt(2.0 * offset).toLong()
    if (appendedThrough(step) < offset) step++

    // The last letter of step N came from position N, the one before it from N + 1, etc.
    val distanceFromEnd = appendedThrough(step) - offset
    return letterAt(step + distanceFromEnd)
}

println(CharArray(length) { letterAt(start + it) }.concatToString())
