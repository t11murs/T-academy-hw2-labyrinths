package maze.solvers

import maze.Solver
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import java.util.PriorityQueue
import kotlin.math.abs

/**
 * Решатель лабиринта алгоритмом A* с манхэттенской эвристикой.
 * Движение по 4-связности; стоимость шага = 1.
 * Эвристика h(n) = |x| + |y|
 * Если путь не найден Path длины 0.
 */
class AStarSolver : Solver {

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

        // gScore: известная стоимость кратчайшего пути от старта до узла
        val gScore = HashMap<Node, Int>(64)
        gScore[s] = 0

        // Для восстановления пути
        val parent = HashMap<Node, Node>(64)

        // Очередь по f = g + h; при равенстве - по g
        data class Item(val node: Node, val f: Int, val g: Int)
        val open = PriorityQueue<Item>(compareBy<Item> { it.f }.thenBy { it.g })

        fun h(a: Node, b: Node): Int = abs(a.x - b.x) + abs(a.y - b.y)

        open.add(Item(s, f = h(s, g), g = 0))
        val closed = HashSet<Node>(64)

        while (open.isNotEmpty()) {
            val cur = open.poll().node
            if (cur == g) {
                return reconstructPath(parent, s, g)
            }
            if (!closed.add(cur)) continue

            val curG = gScore[cur] ?: continue
            for (n in neighbors(maze, cur.x, cur.y)) {
                if (n in closed) continue
                val tentativeG = curG + 1
                val old = gScore[n]
                if (old == null || tentativeG < old) {
                    gScore[n] = tentativeG
                    parent[n] = cur
                    val f = tentativeG + h(n, g)
                    open.add(Item(n, f, tentativeG))
                }
            }
        }

        return emptyPath()
    }
}
