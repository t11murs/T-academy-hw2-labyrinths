package maze.renderers

import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import maze.solvers.height
import maze.solvers.isPath
import maze.solvers.width

object AsciiRenderer {

    /** Рисует лабиринт С РАМКОЙ (как было раньше). */
    fun renderMaze(maze: Maze): String {
        val w = maze.width()
        val h = maze.height()
        val outW = w + 2
        val outH = h + 2
        val rows = Array(outH) { CharArray(outW) { '#'} }

        // внутреннее поле сдвигаем на +1
        for (y in 0 until h) {
            for (x in 0 until w) {
                rows[y + 1][x + 1] = if (maze.isPath(x, y)) ' ' else '#'
            }
        }

        val sb = StringBuilder(outH * (outW + 1))
        for (y in 0 until outH) {
            sb.append(rows[y])
            if (y != outH - 1) sb.append('\n')
        }
        return sb.toString()
    }

    /** Рисует РЕШЕНИЕ БЕЗ РАМКИ (чтобы не было «доп. стен»). */
    fun renderSolution(maze: Maze, start: Point, end: Point, path: Path): String {
        val w = maze.width()
        val h = maze.height()
        val rows = Array(h) { CharArray(w) { '#'} }

        // без рамки — сразу в [y][x]
        for (y in 0 until h) {
            for (x in 0 until w) {
                rows[y][x] = if (maze.isPath(x, y)) ' ' else '#'
            }
        }

        // путь (не затираем старт/финиш)
        path.points?.forEach { p ->
            if (p != null && p.y in rows.indices && p.x in 0 until w) {
                val isStart = (p.x == start.x && p.y == start.y)
                val isEnd   = (p.x == end.x   && p.y == end.y)
                if (!isStart && !isEnd) rows[p.y][p.x] = '.'
            }
        }

        // старт и финиш
        if (start.y in rows.indices && start.x in 0 until w) rows[start.y][start.x] = 'O'
        if (end.y   in rows.indices && end.x   in 0 until w) rows[end.y][end.x]     = 'X'

        val sb = StringBuilder(h * (w + 1))
        for (y in 0 until h) {
            sb.append(rows[y])
            if (y != h - 1) sb.append('\n')
        }
        return sb.toString()
    }
}
