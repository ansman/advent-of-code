import java.util.PriorityQueue

// Double the coordinates so neighboring rooms share the same edge midpoints.
data class Door(val x: Long, val y: Long) {
    operator fun plus(offset: Door) = Door(x + offset.x, y + offset.y)
    fun onBoundary(size: Long) = x == 0L || x == size || y == 0L || y == size
}

data class Path(val from: Door, val to: Door, val cells: Long)
data class Room(val size: Long, val paths: List<Path>)

// Count floor cells so joining paths across a doorway is just addition.
val doors = listOf(Door(0, 1), Door(2, 1), Door(1, 0), Door(1, 2))
val floorPaths = doors.flatMap { from ->
    doors.filter { it != from }.map { to -> Path(from, to, 1) }
}
val tiles = mapOf('.' to Room(2, floorPaths), '#' to Room(2, emptyList()))

fun assemble(grid: List<String>, rooms: Map<Char, Room>): Room {
    val tileSize = rooms.values.first().size
    val size = grid.size * tileSize
    val edges = buildList {
        for ((y, row) in grid.withIndex()) {
            for ((x, name) in row.withIndex()) {
                val offset = Door(x * tileSize, y * tileSize)
                for ((from, to, cells) in rooms.getValue(name).paths) {
                    add(Path(from + offset, to + offset, cells))
                }
            }
        }
    }.groupBy { it.from }

    // Dijkstra from each outer door. Only paths to other outer doors
    // can be used when this room is placed in a larger grid.
    val paths = mutableListOf<Path>()
    for (start in edges.keys) {
        if (!start.onBoundary(size)) continue
        val queue = PriorityQueue(compareBy<Path> { it.cells })
        val visited = mutableSetOf<Door>()
        queue.add(Path(start, start, 0))
        while (queue.isNotEmpty()) {
            val path = queue.remove()
            if (!visited.add(path.to)) continue
            if (path.to != start && path.to.onBoundary(size)) paths.add(path)

            for (edge in edges.getValue(path.to)) {
                if (edge.to !in visited) {
                    queue.add(Path(start, edge.to, path.cells + edge.cells))
                }
            }
        }
    }
    return Room(size, paths)
}

data class Definition(val recursive: List<String>, val mundane: List<String>)

val blocks = generateSequence(::readlnOrNull).joinToString("\n").trim().split(Regex("\n{2,}"))
val definitions = blocks.chunked(3).associate { (header, recursive, mundane) ->
    header.substringAfter('"').first() to Definition(recursive.lines(), mundane.lines())
}

var rooms = definitions.mapValues { (_, room) -> assemble(room.mundane, tiles) }
repeat(8) {
    rooms = definitions.mapValues { (_, room) -> assemble(room.recursive, rooms) }
}

// The initial recursive T surrounds the eight expansions.
val workshop = assemble(definitions.getValue('T').recursive, rooms)
val cells = workshop.paths.filter { it.from.x == 0L && it.to.x == workshop.size }.minOf { it.cells }
println(cells - 1) // The starting cell takes no step.
