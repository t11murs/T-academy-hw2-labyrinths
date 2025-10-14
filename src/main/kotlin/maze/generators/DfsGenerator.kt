package maze.generators

import kotlin.random.Random
import maze.Generator
import maze.dto.CellType
import maze.dto.Maze
import maze.solvers.makeCells
import maze.solvers.setCell

class DfsGenerator(
    private val rng: Random = Random.Default
) : Generator {

    override fun generate(width: Int, height: Int): Maze {
        require(width > 0 && height > 0) {
            "Не может быть отрицательных длин сторон у лабиринта"
        }

        val cells = makeCells(width, height, CellType.WALL)
        val visited = Array(height) { BooleanArray(width) { false } }

        data class Point(val x: Int, val y: Int)

        fun inBounds(x: Int, y: Int) = x in 0 until width && y in 0 until height

        var sx = rng.nextInt(width)
        var sy = rng.nextInt(height)
        visited[sy][sx] = true
        setCell(cells, sx, sy, CellType.PATH)

        val stack = ArrayDeque<Point>()
        stack.add(Point(sx, sy))
        var dirsBase = arrayOf(0 to -1, 1 to 0, 0 to 1, -1 to 0)

        while(stack.isNotEmpty()){
            val cur = stack.last()
            val dirs = dirsBase.copyOf().also{it.shuffle(rng)}

            var moved = false
            for((dx, dy) in dirsBase){
                val nx = cur.x + dx
                val ny = cur.y + dy
                if(!inBounds(nx, ny))continue
                if(visited[ny][nx])continue

                visited[ny][nx] = true
                setCell(cells, nx, ny, CellType.PATH)
                stack.add(Point(nx, ny))
                moved = true
                break
            }
            if(!moved)stack.removeLast()
        }

        return Maze(cells)
    }
}
