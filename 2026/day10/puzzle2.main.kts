#!/usr/bin/env kotlinr
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque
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

val directions = arrayOf(XY.Left, XY.Right, XY.Top, XY.Bottom)

fun List<String>.coordinates() = indices.asSequence().flatMap { y -> get(0).indices.asSequence().map { x -> XY(x, y) } }
operator fun List<String>.get(xy: XY): Char = if (xy.y in indices && xy.x in this[0].indices) this[xy.y][xy.x] else '#'

fun List<String>.find(char: Char): Set<XY> = coordinates().filter { this[it] == char }.toSet()
fun List<String>.findRobots(): Set<XY> = find('@')
fun List<String>.findShelters(): Set<XY> = find('S')

fun isShelterUsed(mask: Int, index: Int) = ((1 shl index) and mask) != 0
fun useShelter(mask: Int, index: Int) = (1 shl index) or mask

context(grid: List<String>)
fun XY.stepsToClosestShelter(): Int {
    val seen = mutableSetOf(this)
    val queue = ArrayDeque(listOf(this to 0))
    while (queue.isNotEmpty()) {
        val [next, steps] = queue.removeFirst()

        fun tryEnqueue(direction: XY) {
            val n = next + direction
            if (grid[n] == '#') {
                return
            }
            if (seen.add(n)) {
                queue.add(n to steps + 1)
            }
        }

        if (grid[next] == 'S') {
            return steps
        }

        for (direction in directions) {
            tryEnqueue(direction)
        }
    }
    error("$this cannot reach a shelter")
}

fun List<String>.solve(): Int {
    val robots = findRobots()
    val shelters = findShelters()
    val seen = mutableSetOf<Set<XY>>()

    fun Set<XY>.move(direction: XY): Set<XY>? {
        val moved = buildSet<XY>(size) {
            for (robot in this@move) {
                add((robot + direction).takeUnless { get(it) == '#' } ?: robot)
            }
        }
        return moved.takeIf { it.size == size }
    }

    val bestCaseMemo = mutableMapOf<XY, Int>()
    fun Set<XY>.bestCase(): Int = maxOf { bestCaseMemo.getOrPut(it) { it.stepsToClosestShelter() } }

    data class PendingLocation(val robots: Set<XY>, val stepCount: Int) {
        val bestCase = stepCount + this.robots.bestCase()
    }

    val queue = PriorityQueue<PendingLocation>( compareBy { it.bestCase })
    queue.add(PendingLocation(robots, stepCount = 0))
    seen.clear()

    while (queue.isNotEmpty()) {
        val location = queue.remove()
        if (!seen.add(location.robots)) continue
        if (location.robots == shelters) {
            return location.stepCount
        }

        directions.forEach { direction ->
            val next = location.robots.move(direction) ?: return@forEach
            if (next !in seen) {
                queue.add(PendingLocation(next, location.stepCount + 1))
            }
        }
    }
    error("Could not reach destination")
}

generateSequence { readGrid() }
    .map { it.solve() }
    .fold(1L) { acc, s -> acc * s }
    .let { println(it) }

println("Runtime: ${start.elapsedNow()}")