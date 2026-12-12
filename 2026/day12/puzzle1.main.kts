#!/usr/bin/env kotlinr
import java.util.PriorityQueue
import kotlin.collections.ArrayDeque
import kotlin.time.TimeSource

val startTime = TimeSource.Monotonic.markNow()
var debug = false

val expansions = 8
val levels = expansions + 1
val startRoom = "T"

data class XY(val x: Int, val y: Int) {
    operator fun plus(other: XY): XY = XY(x + other.x, y + other.y)
    override fun toString(): String = "$x,$y"

    companion object {
        val Up = XY(0, -1)
        val Down = XY(0, 1)
        val Left = XY(-1, 0)
        val Right = XY(1, 0)
        val Directions = listOf(Up, Down, Left, Right)
    }
}

enum class Side(val direction: XY) {
    Top(XY.Up), Bottom(XY.Down), Left(XY.Left), Right(XY.Right);

    val opposite: Side
        get() = when (this) {
            Top -> Bottom
            Bottom -> Top
            Left -> Right
            Right -> Left
        }
}

fun List<String>.distance(from: XY, to: XY): Int {
    data class Step(val xy: XY, val steps: Int)

    val seen = mutableSetOf(from)
    val queue = ArrayDeque<Step>(listOf(Step(from, 0)))
    while (queue.isNotEmpty()) {
        (val xy, val steps) = queue.removeFirst()
        fun tryEnqueue(direction: XY) {
            val next = xy + direction
            if (getOrNull(next.y)?.getOrNull(next.x) == '.' && seen.add(next)) {
                queue.add(Step(next, steps + 1))
            }
        }

        if (xy == to) {
            return steps
        }
        for (direction in XY.Directions) {
            tryEnqueue(direction)
        }
    }
    return Int.MAX_VALUE
}

data class Room(
    val name: String,
    val recursive: List<String>,
    val mundane: List<String>,
) {
    private val entrances = Side.entries.associateWith { side ->
        when (side) {
            Side.Left -> XY(0, mundane.indices.single { mundane[it].first() == '.' })
            Side.Right -> XY(mundane[0].lastIndex, mundane.indices.single { mundane[it].last() == '.' })
            Side.Top -> XY(mundane.indices.single { mundane.first()[it] == '.' }, 0)
            Side.Bottom -> XY(mundane.indices.single { mundane.last()[it] == '.' }, mundane.lastIndex)
        }
    }

    val distances = buildMap {
        for (side1 in Side.entries) {
            for (side2 in Side.entries) {
                val pair = side1 to side2
                if (side1 != side2 && pair !in this) {
                    val distance = mundane.distance(entrances.getValue(side1), entrances.getValue(side2))
                    if (distance != Int.MAX_VALUE) {
                        this[pair] = distance.toLong()
                        this[side2 to side1] = distance.toLong()
                    }
                }
            }
        }
    }

    fun openingsAtLevel(level: Int): Long =
        if (level == 0) {
            1L
        } else {
            openingsAtLevel(level - 1) * recursive.size
        }
}

data class Opening(val side: Side, val index: Long)
data class Key(val room: String, val level: Int, val entrance: Opening)
data class State(val position: XY, val entrance: Opening)

fun Map<String, Room>.distances(
    key: Key,
    memo: MutableMap<Key, Map<Opening, Long>>,
): Map<Opening, Long> =
    memo.getOrPut(key) {
        val room = getValue(key.room)
        if (key.level == 0) {
            room.distances
                .filter { it.key.first == key.entrance.side }
                .mapKeys { [key, _] -> Opening(key.second, 0) }
        } else {
            val grid = room.recursive
            val openingsPerChild = room.openingsAtLevel(key.level - 1)

            // Split the parent index into a child position and an index on that child.
            val offset = (key.entrance.index / openingsPerChild).toInt()
            val startPosition = when (key.entrance.side) {
                Side.Top -> XY(offset, 0)
                Side.Bottom -> XY(offset, grid.lastIndex)
                Side.Left -> XY(0, offset)
                Side.Right -> XY(grid.lastIndex, offset)
            }
            val start = State(
                position = startPosition,
                entrance = key.entrance.copy(index = key.entrance.index % openingsPerChild),
            )
            val queue = PriorityQueue(compareBy<Pair<State, Long>> { it.second })
            val best = mutableMapOf(start to 0L)
            val exits = mutableMapOf<Opening, Long>()
            queue.add(start to 0L)

            while (queue.isNotEmpty()) {
                val [state, distance] = queue.remove()
                if (distance != best[state]) continue

                val (position, entrance) = state
                val child = Key(grid[position.y][position.x].toString(), key.level - 1, entrance)
                for ([exit, cost] in distances(child, memo)) {
                    val next = position + exit.side.direction
                    val exitDistance = distance + cost
                    if (next.x !in grid.indices || next.y !in grid.indices) {
                        val childIndex = when (exit.side) {
                            Side.Top, Side.Bottom -> position.x
                            Side.Left, Side.Right -> position.y
                        }
                        val parentExit = Opening(exit.side, childIndex * openingsPerChild + exit.index)
                        if (parentExit == key.entrance) continue
                        exits[parentExit] = minOf(exits[parentExit] ?: Long.MAX_VALUE, exitDistance)
                    } else {
                        // Only crossing into a neighboring child costs another step.
                        val nextState = State(next, Opening(exit.side.opposite, exit.index))
                        val nextDistance = exitDistance + 1
                        if (nextDistance < (best[nextState] ?: Long.MAX_VALUE)) {
                            best[nextState] = nextDistance
                            queue.add(nextState to nextDistance)
                        }
                    }
                }
            }
            exits.ifEmpty { emptyMap() }
        }
    }

fun readRoom(): Room? {
    val name = readlnOrNull()?.removeSurrounding("Room \"", "\":") ?: return null
    val _ = readln() // Blank line after the room name
    val recursive = generateSequence { readlnOrNull() }.takeWhile { it.isNotEmpty() }.toList()
    val mundane = generateSequence { readlnOrNull() }.takeWhile { it.isNotEmpty() }.toList()
    val _ = readlnOrNull()
    return Room(name = name, recursive = recursive, mundane = mundane)
}

val rooms = generateSequence { readRoom() }
    .associateBy { it.name }

val memo = mutableMapOf<Key, Map<Opening, Long>>()
val leftMemo = mutableMapOf<Pair<String, Int>, List<Opening>>()

fun Room.connectedLeftOpenings(level: Int): List<Opening> =
    leftMemo.getOrPut(name to level) {
        // An entrance that reaches no other door in its child is also a dead end in the parent.
        val candidates = if (level == 0) {
            listOf(Opening(Side.Left, 0))
        } else {
            val openingsPerChild = openingsAtLevel(level - 1)
            recursive.flatMapIndexed { y, row ->
                val child = rooms.getValue(row.first().toString())
                child.connectedLeftOpenings(level - 1).map { opening ->
                    opening.copy(index = y * openingsPerChild + opening.index)
                }
            }
        }
        candidates.filter { rooms.distances(Key(name, level, it), memo).isNotEmpty() }
    }

rooms.getValue(startRoom).connectedLeftOpenings(levels)
    .asSequence()
    .map { rooms.distances(Key(startRoom, levels, it), memo) }
    .flatMap { it.entries }
    .filter { it.key.side == Side.Right }
    .minOf { it.value }
    .let { println(it) }

println("Runtime: ${startTime.elapsedNow()}")
