fun readValue() = readln().substringAfter(':').trim()

val letters = StringBuilder(readValue())
val start = readValue().toInt() - 1
val end = start + readValue().toInt()

var step = 1
while (letters.length < end) {
    // Step N copies positions N through 2N - 1 in reverse order.
    for (position in (2 * step - 1) downTo step) {
        letters.append(letters[position - 1])
    }
    step++
}

println(letters.substring(start, end))
