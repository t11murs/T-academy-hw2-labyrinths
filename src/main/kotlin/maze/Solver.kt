package maze

import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point

/** Решатель лабиринта  */
interface Solver {
    /**
     * Решение лабиринта. Если путь не найден, то возвращается путь с длиной 0.
     *
     * @param maze лабиринт.
     * @param start начальная точка.
     * @param end конечная точка.
     * @return путь в лабиринте.
     */
    fun solve(maze: Maze, start: Point?, end: Point?): Path
}
