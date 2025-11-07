package maze.solvers

import maze.Solver
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import java.util.PriorityQueue

/**
 * Решатель лабиринта алгоритмом Дейкстры.
 * Все шаги имеют стоимость 1, движение по 4-связности (вверх/вниз/влево/вправо).
 * Если путь не найден возвращается Path с длиной 0.
 */
class DijkstraSolver : Solver {

    override fun solve(maze: Maze?, start: Point?, end: Point?): Path? {
        // Валидация входных данных
        val err = validateInputs(maze, start, end)
        if (err != null) return emptyPath()
        maze ?: return emptyPath()
        start ?: return emptyPath()
        end ?: return emptyPath()

        // Тривиальный случай
        if (start.x == end.x && start.y == end.y) {
            return Path(arrayOf(Point(start.x, start.y)))
        }

        val s = Node(start.x, start.y)
        val g = Node(end.x, end.y)

        // dist: минимальная известная стоимость от s до клетки
        val dist = HashMap<Node, Int>(64)
        dist[s] = 0

        // Для восстановления пути
        val parent = HashMap<Node, Node>(64)

        // Очередь с приоритетом по dist
        data class Item(val node: Node, val d: Int)
        val pq = PriorityQueue<Item>(compareBy { it.d })
        pq.add(Item(s, 0))

        val visited = HashSet<Node>(64)

        while (pq.isNotEmpty()) {
            val (u, du) = pq.poll()

            val best = dist[u]
            if (best == null || du > best) continue
            if (!visited.add(u)) continue

            if (u == g) {
                return reconstructPath(parent, s, g)
            }

            val nd = du + 1 // стоимость шага по клетке
            for (v in neighbors(maze, u.x, u.y)) {
                if (v in visited) continue
                val old = dist[v]
                if (old == null || nd < old) {
                    dist[v] = nd
                    parent[v] = u
                    pq.add(Item(v, nd))
                }
            }
        }

        return emptyPath()
    }
}
