package maze.generators

import kotlin.random.Random
import maze.Generator
import maze.dto.CellType
import maze.dto.Maze
import maze.solvers.makeCells
import maze.solvers.setCell

class PrimGenerator(
    private val rng: Random = Random.Default
) : Generator {

    override fun generate(width: Int, height: Int): Maze {
        require(width > 0 && height > 0) {
            "Не может быть отрицательных длин сторон у лабиринта"
        }

        val cells = makeCells(width, height, CellType.WALL)
        val visited = Array(height) { BooleanArray(width) { false } }

        // Edge - ребро между двумя соседними клетками
        // fx, fy - координаты уже посещённой клетки
        // tx, ty - координаты соседней клетки
        data class Edge(val fx: Int, val fy: Int, val tx: Int, val ty: Int)

        fun inBounds(x: Int, y: Int) = x in 0 until width && y in 0 until height

        val sx = rng.nextInt(width)
        val sy = rng.nextInt(height)

        visited[sy][sx] = true
        setCell(cells, sx, sy, CellType.PATH)
        val frontier = ArrayList<Edge>()
        val dirsBase = arrayOf(0 to -1, 1 to 0, 0 to 1, -1 to 0)

        fun pushFrontier(x: Int, y: Int) {
            val dirs = dirsBase.copyOf().also { it.shuffle(rng) }
            for ((dx, dy) in dirs) {
                val nx = sx + dx
                val ny = sy + dy
                if (inBounds(nx, ny) && !visited[ny][nx]) {
                    frontier.add(Edge(x, y, nx, ny))
                }
            }
        }

        pushFrontier(sx, sy)

        while(frontier.isNotEmpty()){
            val i = rng.nextInt(frontier.size)
            val e = frontier.removeAt(i)
            if(visited[e.ty][e.tx]) continue

            visited[e.ty][e.tx] = true
            setCell(cells, e.tx, e.ty, CellType.PATH)
            pushFrontier(e.tx, e.ty)
        }

        return Maze(cells)
    }

}
