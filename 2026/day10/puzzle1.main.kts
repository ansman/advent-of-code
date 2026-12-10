#!/usr/bin/env kotlinr
import kotlin.time.TimeSource

val start = TimeSource.Monotonic.markNow()
var debug = false

fun readGrid() = generateSequence { readlnOrNull() }
    .takeWhile { it.isNotBlank() }.toList()
    .ifEmpty { null }

data class XY(val x: Int, val y: Int) {
    operator fun plus(other: XY) = XY(x + other.x, y + other.y)

    companion object {
        val Left = XY(-1, 0)
        val Right = XY(1, 0)
        val Top = XY(0, -1)
        val Bottom = XY(0, 1)
    }
}

fun List<String>.coordinates() = indices.asSequence().flatMap { y -> get(0).indices.asSequence().map { x -> XY(x, y) } }
operator fun List<String>.get(xy: XY): Char = if (xy.y in indices && xy.x in this[0].indices) this[xy.y][xy.x] else '#'

fun List<String>.find(char: Char): List<XY> = coordinates().filter { this[it] == char }.toList()
fun List<String>.findRobots(): List<XY> = find('@')
fun List<String>.findShelters(): List<XY> = find('S')

fun isShelterUsed(mask: Int, index: Int) = ((1 shl index) and mask) != 0
fun useShelter(mask: Int, index: Int) = (1 shl index) or mask

fun List<String>.solve(): Int {
    val robots = findRobots()
    val shelters = findShelters()
    val directions = arrayOf(XY.Left, XY.Right, XY.Top, XY.Bottom)
    val seen = mutableSetOf<XY>()

    fun runBfs(robotIndex: Int, shelterIndex: Int, usedSheltersMask: Int): Int {
        val unavailableLocations = buildSet {
            addAll(robots.drop(robotIndex + 1))
            shelters.forEachIndexed { i, shelter ->
                if (isShelterUsed(usedSheltersMask, i)) {
                    add(shelter)
                }
            }
        }

        data class PendingLocation(val xy: XY, val stepCount: Int)

        val queue = ArrayDeque<PendingLocation>(listOf(PendingLocation(robots[robotIndex], stepCount = 0)))
        seen.clear()
        seen.add(robots[robotIndex])
        val target = shelters[shelterIndex]

        while (queue.isNotEmpty()) {
            (val xy, val stepCount) = queue.removeFirst()
            if (xy == target) {
                return stepCount
            }

            directions.forEach { delta ->
                val next = xy + delta
                if (next in unavailableLocations) return@forEach
                val c = get(next)
                if (c == '#') return@forEach
                if (seen.add(next)) {
                    queue.add(PendingLocation(next, stepCount + 1))
                }
            }
        }
        return Int.MAX_VALUE
    }

    fun stepsNeeded(usedSheltersMask: Int = 0, memo: MutableMap<Int, Int> = mutableMapOf()): Int =
        memo.getOrPut(usedSheltersMask) {
            val usedShelterCount = usedSheltersMask.countOneBits()
            if (usedShelterCount == shelters.size) {
                return@getOrPut 0
            }

            var best = Int.MAX_VALUE
            repeat(shelters.size) { shelterIndex ->
                if (!isShelterUsed(usedSheltersMask, shelterIndex)) {
                    val updatedSheltersMask = useShelter(usedSheltersMask, shelterIndex)
                    val steps = runBfs(
                        robotIndex = usedShelterCount,
                        shelterIndex = shelterIndex,
                        usedSheltersMask = usedSheltersMask,
                    )
                    if (steps == Int.MAX_VALUE) {
                        return@repeat
                    }
                    val remainingSteps = stepsNeeded(updatedSheltersMask, memo)
                    if (remainingSteps < Int.MAX_VALUE) {
                        best = minOf(best, steps + remainingSteps)
                    }
                }
            }
            return@getOrPut best
        }

    return stepsNeeded()
}

generateSequence { readGrid() }
    .map { it.solve() }
    .fold(1L) { acc, s -> acc * s }
    .let { println(it) }

println("Runtime: ${start.elapsedNow()}")