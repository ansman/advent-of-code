#!/usr/bin/env kotlinr

fun canPrint(barcode: String, period: Int): Boolean {
    // Every known color printed by the same instruction must agree.
    for (slot in 0 until period) {
        var color = '?'
        for (index in slot until barcode.length step period) {
            val next = barcode[index]
            if (next == '?') continue
            if (color != '?' && color != next) return false
            color = next
        }
    }
    return true
}

val barcode = System.`in`.bufferedReader().readText().filterNot { it.isWhitespace() }
println((1..barcode.length).first { period -> canPrint(barcode, period) })
