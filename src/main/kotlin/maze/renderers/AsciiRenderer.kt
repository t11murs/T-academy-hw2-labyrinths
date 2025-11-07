package maze.renderers

import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import maze.solvers.height
import maze.solvers.isPath
import maze.solvers.width

object AsciiRenderer {

    fun renderMaze(maze: Maze): String {
        val w = maze.width()
        val h = maze.height()
        val sb = StringBuilder(h * (w + 1))
        for (y in 0 until h) {
            for (x in 0 until w) {
                sb.append(if (maze.isPath(x, y)) ' ' else '#')
            }
            if (y != h - 1) sb.append('\n')
        }
        return sb.toString()
    }

    fun renderSolution(maze: Maze, start: Point, end: Point, path: Path): String {
        val w = maze.width()
        val h = maze.height()

        // Буфер символов: сначала базовый лабиринт
        val rows = Array(h) { CharArray(w) { '#'} }
        for (y in 0 until h) {
            for (x in 0 until w) {
                rows[y][x] = if (maze.isPath(x, y)) ' ' else '#'
            }
        }

        // Наносим маршрут (если есть точки)
        val pts = path.points
        if (pts != null) {
            for (p in pts) {
                if (p == null) continue
                val px = p.x
                val py = p.y
                if (py !in rows.indices) continue
                val row = rows[py]
                if (px !in row.indices) continue

                // Не затираем старт и финиш — их проставим отдельным шагом
                val isStart = (px == start.x && py == start.y)
                val isEnd = (px == end.x && py == end.y)
                if (!isStart && !isEnd) {
                    row[px] = '.'
                }
            }
        }

        // Наносим старт и финиш поверх
        if (start.y in rows.indices && start.x in rows[start.y].indices) {
            rows[start.y][start.x] = 'O'
        }
        if (end.y in rows.indices && end.x in rows[end.y].indices) {
            rows[end.y][end.x] = 'X'
        }

        // Собираем строку
        val sb = StringBuilder(h * (w + 1))
        for (y in 0 until h) {
            sb.append(rows[y])
            if (y != h - 1) sb.append('\n')
        }
        return sb.toString()
    }
}
