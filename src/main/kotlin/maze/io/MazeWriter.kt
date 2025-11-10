package maze.io

import java.io.File
import maze.dto.Maze
import maze.renderers.AsciiRenderer

object MazeWriter {

    fun write(path: String, maze: Maze) {
        val text = AsciiRenderer.renderMaze(maze)
        File(path).writeText(text)
    }

    fun toString(maze: Maze): String = AsciiRenderer.renderMaze(maze)
}
