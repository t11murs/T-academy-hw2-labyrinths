package maze.generators

import kotlin.random.Random
import maze.Generator
import maze.dto.CellType
import maze.dto.Maze
import maze.solvers.makeCells
import maze.solvers.setCell

class PrimGenerator(
    private val rng: Random = Random.Default,
) : Generator {

    override fun generate(width: Int, height: Int): Maze {
        require(width > 0 && height > 0) {
            "Не может быть отрицательных длин сторон у лабиринта"
        }

        val cells = makeCells(width, height, CellType.WALL)

        fun isCamera(x: Int, y: Int): Boolean {
            if (x !in 0 until width || y !in 0 until height) return false
            if (x == 0 || y == 0 || x == width - 1 || y == height - 1) return true
            return (x % 2 == 0) && (y % 2 == 0)
        }

        fun inField(x: Int, y: Int): Boolean =
            x in 0 until width && y in 0 until height

        data class Edge(val fx: Int, val fy: Int, val tx: Int, val ty: Int)

        // Старт (0, 0)
        val sx = 0
        val sy = 0
        setCell(cells, sx, sy, CellType.PATH)

        val frontier = ArrayList<Edge>()
        val dirsBase = arrayOf(0 to -1, 1 to 0, 0 to 1, -1 to 0)

        fun pushFrontier(x: Int, y: Int) {
            val dirs = dirsBase.copyOf().also { it.shuffle(rng) }
            for ((dx, dy) in dirs) {
                val nx = x + 2 * dx
                val ny = y + 2 * dy
                if (isCamera(nx, ny)) {
                    frontier.add(Edge(x, y, nx, ny))
                }
            }
        }

        pushFrontier(sx, sy)

        fun isWall(x: Int, y: Int): Boolean {
            val row = cells.getOrNull(y) ?: return false
            return row.getOrNull(x) == CellType.WALL
        }

        while (frontier.isNotEmpty()) {
            val i = rng.nextInt(frontier.size)
            val e = frontier.removeAt(i)

            if (!isWall(e.tx, e.ty)) continue

            // пробиваем стену между from и to
            val wx = (e.fx + e.tx) / 2
            val wy = (e.fy + e.ty) / 2
            if (inField(wx, wy)) setCell(cells, wx, wy, CellType.PATH)

            setCell(cells, e.tx, e.ty, CellType.PATH)
            pushFrontier(e.tx, e.ty)
        }

        return Maze(cells)
    }
}
