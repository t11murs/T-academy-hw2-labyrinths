package maze.io

import java.io.File
import maze.dto.CellType
import maze.dto.Maze
import maze.solvers.makeCells
import maze.solvers.setCell

object MazeParser {

    fun read(path: String): Maze? {
        return try {
            val file = File(path)
            if (!file.exists() || !file.isFile) return null
            val text = file.readText()
            parse(text)
        } catch (e: Exception) {
            null
        }
    }

    fun parse(text: String): Maze {
        val rawLines = text.split("\r\n", "\n", "\r").filter { it.isNotEmpty() || text.isNotEmpty() }
        val lines = rawLines.toList()
        if (lines.isEmpty()) {
            throw IllegalArgumentException("Пустое содержимое лабиринта")
        }
        return parse(lines)
    }

    fun parse(lines: List<String>): Maze {
        if (lines.isEmpty()) {
            throw IllegalArgumentException("Пустое содержимое лабиринта")
        }

        val height = lines.size
        val width = lines.maxOf { it.length }

        val cells = makeCells(width, height, CellType.WALL)

        for (y in 0 until height) {
            val row = lines[y]
            for (x in 0 until width) {
                val ch = row.getOrNull(x) ?: '#'
                val type = when (ch) {
                    ' ' -> CellType.PATH
                    '.', 'O', 'X' -> CellType.PATH
                    else -> CellType.WALL
                }
                setCell(cells, x, y, type)
            }
        }

        return Maze(cells)
    }
}
