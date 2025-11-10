package maze.io

import java.io.File
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import maze.renderers.AsciiRenderer

object SolutionWriter {

    fun write(path: String, maze: Maze, start: Point, end: Point, solution: Path?) {
        val text = toString(maze, start, end, solution)
        File(path).writeText(text)
    }

    fun toString(maze: Maze, start: Point, end: Point, solution: Path?): String {
        val nonNullPath = solution ?: Path(emptyArray())
        return AsciiRenderer.renderSolution(maze, start, end, nonNullPath)
    }
}
