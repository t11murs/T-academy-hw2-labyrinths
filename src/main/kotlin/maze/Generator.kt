package maze

import maze.dto.Maze

/** Генератор лабиринта  */
interface Generator {
    /**
     * Генерирует лабиринт.
     *
     * @param width ширина лабиринта.
     * @param height высота лабиринта.
     * @return лабиринт
     * @throws IllegalArgumentException если невозможно сгенерировать лабиринт.
     */
    fun generate(width: Int, height: Int): Maze
}
