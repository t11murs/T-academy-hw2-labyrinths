package maze.solvers

import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point

fun makeCells(width: Int, height: Int, fill: CellType = CellType.WALL): Array<Array<CellType?>?> {
    val rows = arrayOfNulls<Array<CellType?>>(height)
    for (y in 0 until height) {
        rows[y] = Array(width) { fill }
    }
    return rows
}

fun Maze.width(): Int {
    val rows = this.cells ?: throw IllegalArgumentException("Maze.cells имеет значение null")
    if (rows.isEmpty()) throw IllegalArgumentException("Лабиринт имеет нулевую длину")
    val row0 = rows[0] ?: throw IllegalArgumentException("Первая строка лабиринта null")
    return row0.size
}

fun Maze.height(): Int {
    val rows = this.cells ?: throw IllegalArgumentException("Maze.cells is null")
    return rows.size
}

// проверяем проходима ли клетка (дорога ли это)
fun Maze.isPath(x: Int, y: Int): Boolean {
    val rows = this.cells ?: return false
    if (y !in rows.indices) return false
    val row = rows[y] ?: return false
    if (x !in row.indices) return false
    return row[x] == CellType.PATH
}

fun setCell(cells: Array<Array<CellType?>?>, x: Int, y: Int, type: CellType) {
    val row = cells.getOrNull(y) ?: return
    if (x in row.indices) row[x] = type
}

data class Node(val x: Int, val y: Int)

fun validateInputs(maze: Maze?, start: Point?, end: Point?): String? {
    if (maze == null) return "maze == null"

    val width = try {
        maze.width()
    } catch (e: Exception) {
        return e.message ?: "maze.width() error"
    }

    val height = try {
        maze.height()
    } catch (e: Exception) {
        return e.message ?: "maze.height() error"
    }

    if (start == null) return "start == null"
    if (end == null) return "end == null"

    if (start.x !in 0 until width || start.y !in 0 until height) {
        return "start вне границ лабиринта"
    }
    if (end.x !in 0 until width || end.y !in 0 until height) {
        return "end вне границ лабиринта"
    }

    if (!maze.isPath(start.x, start.y)) return "Стартовая клетка непроходима (не PATH)"
    if (!maze.isPath(end.x, end.y)) return "Финишная клетка непроходима (не PATH)"

    return null
}

fun neighbors(maze: Maze, x: Int, y: Int): List<Node> {
    val out = ArrayList<Node>(4)
    val candidates = arrayOf(
        Node(x, y - 1), // up
        Node(x + 1, y), // right
        Node(x, y + 1), // down
        Node(x - 1, y), // left
    )
    for (n in candidates) {
        if (maze.isPath(n.x, n.y)) out.add(n)
    }
    return out
}

fun emptyPath(): Path = Path(emptyArray())

fun reconstructPath(parents: Map<Node, Node>, start: Node, goal: Node): Path {
    val seq = ArrayDeque<Point>()
    var cur: Node? = goal
    while (cur != null) {
        seq.addFirst(Point(cur.x, cur.y))
        cur = parents[cur]
    }
    if (seq.isEmpty() || seq.first() != Point(start.x, start.y)) return emptyPath()

    val arr = arrayOfNulls<Point>(seq.size)
    var i = 0
    for (p in seq) {
        arr[i++] = p
    }
    return Path(arr)
}
