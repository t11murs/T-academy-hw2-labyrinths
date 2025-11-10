package maze.generators

import kotlin.random.Random
import maze.Generator
import maze.dto.CellType
import maze.dto.Maze
import maze.solvers.makeCells
import maze.solvers.setCell

class DfsGenerator(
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

        data class Cam(val x: Int, val y: Int)

        // Старт строго из (0, 0)
        val sx = 0
        val sy = 0
        setCell(cells, sx, sy, CellType.PATH)

        val stack = ArrayDeque<Cam>()
        stack.add(Cam(sx, sy))

        val dirsBase = arrayOf(0 to -1, 1 to 0, 0 to 1, -1 to 0)

        fun isWall(x: Int, y: Int): Boolean {
            val row = cells.getOrNull(y) ?: return false
            return row.getOrNull(x) == CellType.WALL
        }

        while (stack.isNotEmpty()) {
            val cur = stack.last()
            val dirs = dirsBase.copyOf().also { it.shuffle(rng) }

            var moved = false
            for ((dx, dy) in dirs) {
                val nx = cur.x + 2 * dx
                val ny = cur.y + 2 * dy
                if (!isCamera(nx, ny)) continue
                if (!isWall(nx, ny)) continue

                // пробиваем промежуточную стену
                val wx = cur.x + dx
                val wy = cur.y + dy
                if (inField(wx, wy)) setCell(cells, wx, wy, CellType.PATH)

                // открываем целевую камеру
                setCell(cells, nx, ny, CellType.PATH)
                stack.add(Cam(nx, ny))
                moved = true
                break
            }

            if (!moved) stack.removeLast()
        }

        return Maze(cells)
    }
}
