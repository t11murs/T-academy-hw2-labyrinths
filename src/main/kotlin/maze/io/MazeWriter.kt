package maze.io

import maze.dto.Maze
import maze.renderers.AsciiRenderer
import java.io.File

object MazeWriter {


    fun write(path: String, maze: Maze) {
        val text = AsciiRenderer.renderMaze(maze)
        File(path).writeText(text)
    }

    fun toString(maze: Maze): String = AsciiRenderer.renderMaze(maze)
}
