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
            parseText(text)
        } catch (e: Exception) {
            null
        }
    }

    // приватный парсер текста
    private fun parseText(text: String): Maze {
        val lines = text
            .split("\r\n", "\n", "\r")
            .filter { it.isNotEmpty() }   // text.isNotEmpty() больше не проверяем

        if (lines.isEmpty()) {
            throw IllegalArgumentException("Пустое содержимое лабиринта")
        }

        return parseLines(lines)
    }

    // приватный парсер списка строк (переименован, чтобы не путался с parse(text))
    private fun parseLines(lines: List<String>): Maze {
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
                    ' ', '.', 'O', 'X' -> CellType.PATH
                    else -> CellType.WALL
                }
                setCell(cells, x, y, type)
            }
        }

        return Maze(cells)
    }
}
