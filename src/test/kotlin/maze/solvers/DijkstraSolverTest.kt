package maze.solvers

import maze.Solver
import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.math.abs

class DijkstraSolverTest {

    private val solver: Solver = DijkstraSolver()

    private fun mazeFromAscii(lines: List<String>): Maze {
        val h = lines.size
        val w = if (h == 0) 0 else lines[0].length
        val cells = makeCells(w, h, CellType.WALL)
        for (y in 0 until h) {
            val row = lines[y]
            for (x in row.indices) {
                val t = if (row[x] == ' ') CellType.PATH else CellType.WALL
                setCell(cells, x, y, t)
            }
        }
        return Maze(cells)
    }

    private fun gridDistance(a: Point, b: Point): Int = abs(a.x - b.x) + abs(a.y - b.y)

    private fun assertValidPath(maze: Maze, path: Path, start: Point, end: Point) {
        val pts = path.points
        assertNotNull(pts, "Path.points равен null"); if (pts == null) return
        val n = pts.size
        assertTrue(n > 0, "Путь пустой")
        val first = pts.getOrNull(0)
        val last = pts.getOrNull(n - 1)
        assertNotNull(first, "Первая точка пути равна null"); if (first == null) return
        assertNotNull(last, "Последняя точка пути равна null"); if (last == null) return
        assertEquals(start, first, "Первая точка должна совпадать со стартом")
        assertEquals(end, last, "Последняя точка должна совпадать с финишем")

        for (i in 0 until n) {
            val p = pts[i]
            assertNotNull(p, "Обнаружена null-точка в пути на позиции $i"); if (p == null) return
            assertTrue(maze.isPath(p.x, p.y), "Путь проходит через стену в точке $p")
            if (i > 0) {
                val q = pts[i - 1]
                assertNotNull(q, "Обнаружена null-точка в пути на позиции ${i - 1}"); if (q == null) return
                val dx = abs(p.x - q.x)
                val dy = abs(p.y - q.y)
                assertEquals(1, dx + dy, "Шаг должен быть ортогональным: из $q в $p")
            }
        }
    }


    @Test
    fun `GIVEN start equals end WHEN solve THEN returns single-point path`() {
        val m = mazeFromAscii(listOf(
            "#####",
            "#   #",
            "#####"
        ))
        val s = Point(1, 1)
        val e = Point(1, 1)

        val path = solver.solve(m, s, e)
        assertNotNull(path, "Путь равен null"); if (path == null) return
        val pts = path.points
        assertNotNull(pts, "Path.points равен null"); if (pts == null) return
        assertEquals(1, pts.size, "Ожидался маршрут из одной точки")
        val only = pts[0]
        assertNotNull(only, "Единственная точка пути равна null"); if (only == null) return
        assertEquals(s, only, "Единственная точка должна совпадать со стартом/финишем")
    }

    @Test
    fun `GIVEN simple corridor WHEN solve THEN returns optimal shortest path`() {
        val m = mazeFromAscii(listOf(
            "#######",
            "#     #",
            "#######"
        ))
        val s = Point(1, 1)
        val e = Point(5, 1)
        val expLen = gridDistance(s, e) + 1

        val path = solver.solve(m, s, e)
        assertNotNull(path, "Путь равен null"); if (path == null) return
        assertValidPath(m, path, s, e)
        val pts = path.points
        assertNotNull(pts, "Path.points равен null"); if (pts == null) return
        assertEquals(expLen, pts.size, "Длина пути должна быть кратчайшей")
    }

    @Test
    fun `GIVEN maze with dead-ends WHEN solve THEN returns reasonable optimal path`() {
        val m = mazeFromAscii(listOf(
            "#########",
            "#   #   #",
            "### # ###",
            "#     # #",
            "#####   #",
            "#########"
        ))
        val s = Point(1, 1)
        val e = Point(7, 4)

        val path = solver.solve(m, s, e)
        assertNotNull(path, "Путь равен null"); if (path == null) return
        assertValidPath(m, path, s, e)
        val pts = path.points
        assertNotNull(pts, "Path.points равен null"); if (pts == null) return
        val steps = pts.size - 1
        val md = gridDistance(s, e)
        assertTrue(steps >= md, "Число шагов не может быть меньше манхэттенского расстояния")
        assertTrue(steps <= 2 * md, "Путь подозрительно длинный: $steps при md=$md")
    }

    @Test
    fun `GIVEN multiple shortest routes WHEN solve THEN returns some shortest path`() {
        val m = mazeFromAscii(listOf(
            "#########",
            "#       #",
            "### # ###",
            "#       #",
            "#########"
        ))
        val s = Point(1, 1)
        val e = Point(7, 3)

        val path = solver.solve(m, s, e)
        assertNotNull(path, "Путь равен null"); if (path == null) return
        assertValidPath(m, path, s, e)
        val pts = path.points
        assertNotNull(pts, "Path.points равен null"); if (pts == null) return

        val steps = pts.size - 1
        val md = kotlin.math.abs(s.x - e.x) + kotlin.math.abs(s.y - e.y)
        // Должен быть один из кратчайших путей (ровно манхэттенская длина)
        assertEquals(md, steps, "Ожидался один из кратчайших маршрутов при двух равных альтернативах")
    }

    @Test
    fun `GIVEN blocked maze WHEN solve THEN returns empty path`() {
        val m = mazeFromAscii(listOf(
            "#####",
            "# # #",
            "#####"
        ))
        val s = Point(1, 1)
        val e = Point(3, 1)

        val path = solver.solve(m, s, e)
        val pts = path?.points ?: emptyArray()
        assertEquals(0, pts.size, "Путь должен отсутствовать")
    }

    @Test
    fun `GIVEN start on wall WHEN solve THEN returns empty path`() {
        val m = mazeFromAscii(listOf(
            "#####",
            "#   #",
            "#####"
        ))
        val s = Point(0, 0) // стена
        val e = Point(1, 1) // путь

        val path = solver.solve(m, s, e)
        val pts = path?.points ?: emptyArray()
        assertEquals(0, pts.size, "При старте на стене путь должен быть пустым")
    }

    @Test
    fun `GIVEN end on wall WHEN solve THEN returns empty path`() {
        val m = mazeFromAscii(listOf(
            "#####",
            "#   #",
            "#####"
        ))
        val s = Point(1, 1)
        val e = Point(0, 0) // стена

        val path = solver.solve(m, s, e)
        val pts = path?.points ?: emptyArray()
        assertEquals(0, pts.size, "При финише на стене путь должен быть пустым")
    }

    @Test
    fun `GIVEN out of bounds WHEN solve THEN returns empty path`() {
        val m = mazeFromAscii(listOf(
            "#####",
            "#   #",
            "#####"
        ))
        val s = Point(-1, 1) // вне
        val e = Point(10, 1) // вне

        val path = solver.solve(m, s, e)
        val pts = path?.points ?: emptyArray()
        assertEquals(0, pts.size, "При координатах вне границ путь должен быть пустым")
    }

    @Test
    fun `GIVEN 1x1 PATH WHEN solve THEN trivial single point`() {
        val cells = makeCells(1, 1, CellType.PATH)
        val m = Maze(cells)
        val s = Point(0, 0)
        val e = Point(0, 0)

        val path = solver.solve(m, s, e)
        assertNotNull(path, "Путь равен null"); if (path == null) return
        val pts = path.points
        assertNotNull(pts, "Path.points равен null"); if (pts == null) return
        assertEquals(1, pts.size, "Для 1x1 должен быть путь из одной точки")
        val only = pts[0]
        assertNotNull(only, "Единственная точка пути равна null"); if (only == null) return
        assertEquals(Point(0, 0), only, "Точка должна быть (0,0)")
    }

    @Test
    fun `GIVEN long corridor with detours WHEN solve THEN returns shortest length`() {
        val m = mazeFromAscii(listOf(
            "#################",
            "#   #   #   #   #",
            "#   #   #   #   #",
            "#               #",
            "#   #   #   #   #",
            "#   #   #   #   #",
            "#################"
        ))
        val s = Point(1, 3)
        val e = Point(15, 3)

        val path = solver.solve(m, s, e)
        assertNotNull(path, "Путь равен null"); if (path == null) return
        assertValidPath(m, path, s, e)
        val pts = path.points
        assertNotNull(pts, "Path.points равен null"); if (pts == null) return
        val steps = pts.size - 1
        assertEquals(gridDistance(s, e), steps, "Должен быть ровно кратчайший путь по коридору")
    }
}
