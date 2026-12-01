#!/usr/bin/env kotlin

generateSequence { readlnOrNull() }
    .map { it.toLong() }
    .groupingBy { it }
    .eachCount()
    .entries
    .sortedByDescending { it.value }
    .take(3)
    .fold(1L) { acc, entry -> acc * entry.key }
    .let { println(it) }