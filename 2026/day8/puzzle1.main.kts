#!/usr/bin/env kotlinr
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

val seed = readln().removePrefix("Seed: ")
val passwordStart = readln().removePrefix("Password start: ").toInt()
val passwordLength = readln().removePrefix("Password length: ").toInt()
var step = 1
var password = StringBuilder(seed)
if (debug) println(password)
while (password.length < passwordStart + passwordLength) {
    password.append(password.subSequence(step - 1, step * 2 - 1).reversed())
    if (debug) println(password)
    ++step
}

println(password.substring(passwordStart - 1, passwordStart - 1 + passwordLength))

println("Runtime: ${start.elapsedNow()}")