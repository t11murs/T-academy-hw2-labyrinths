package maze

import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import maze.dto.CellType
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import maze.solvers.Node
import maze.solvers.emptyPath
import maze.solvers.height
import maze.solvers.isPath
import maze.solvers.makeCells
import maze.solvers.neighbors
import maze.solvers.reconstructPath
import maze.solvers.setCell
import maze.solvers.validateInputs
import maze.solvers.width
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class UtilTest {

    private fun mazeFromAscii(lines: List<String>): Maze {
        val h = lines.size
        val w = if (h == 0) 0 else lines[0].length
        val cells = makeCells(w, h, CellType.WALL)
        for (y in 0 until h) {
            val row = lines[y]
            for (x in 0 until w) {
                val ch = row[x]
                val type = when (ch) {
                    '#', 'O', 'X' -> CellType.WALL
                    ' ', '.', '*' -> CellType.PATH
                    else -> CellType.WALL
                }
                setCell(cells, x, y, type)
            }
        }
        return Maze(cells)
    }

    @Test
    fun `GIVEN dimensions WHEN makeCells THEN creates grid of given size and fill`() {
        val cells = makeCells(4, 3, CellType.PATH)
        assertEquals(3, cells.size)
        assertEquals(4, cells[0]?.size)
        assertTrue(cells.all { row -> row?.all { it == CellType.PATH } == true })
    }

    @Test
    fun `GIVEN empty cells WHEN width called THEN throws IllegalArgumentException`() {
        val m = Maze(arrayOf())
        val ex = assertThrows<IllegalArgumentException> { m.width() }
        assertTrue(ex.message?.contains("нулевую длину") == true)
    }

    @Test
    fun `GIVEN null first row WHEN width called THEN throws IllegalArgumentException`() {
        val m = Maze(arrayOf(null))
        val ex = assertThrows<IllegalArgumentException> { m.width() }
        assertTrue(ex.message?.contains("Первая строка лабиринта null") == true)
    }

    @Test
    fun `GIVEN null cells WHEN height called THEN throws IllegalArgumentException`() {
        val m = Maze(null)
        val ex = assertThrows<IllegalArgumentException> { m.height() }
        assertTrue(ex.message?.contains("Maze") == true)
    }

    @Test
    fun `GIVEN rectangular maze WHEN width and height called THEN return correct sizes`() {
        val m = mazeFromAscii(
            listOf(
                "####",
                "#  #",
                "####",
            ),
        )
        assertEquals(4, m.width())
        assertEquals(3, m.height())
    }

    @Test
    fun `GIVEN maze WHEN isPath on PATH inside bounds THEN returns true`() {
        val m = mazeFromAscii(
            listOf(
                "#####",
                "#   #",
                "#####",
            ),
        )
        assertTrue(m.isPath(1, 1))
        assertTrue(m.isPath(2, 1))
        assertTrue(m.isPath(3, 1))
    }

    @Test
    fun `GIVEN maze WHEN isPath on wall or out of bounds THEN returns false`() {
        val m = mazeFromAscii(
            listOf(
                "#####",
                "#   #",
                "#####",
            ),
        )
        assertFalse(m.isPath(0, 0)) // стена
        assertFalse(m.isPath(5, 1)) // вне X
        assertFalse(m.isPath(2, -1)) // вне Y
    }

    @Test
    fun `GIVEN cells WHEN setCell in bounds THEN writes value`() {
        val cells = makeCells(3, 2, CellType.WALL)
        setCell(cells, 1, 0, CellType.PATH)
        assertEquals(CellType.PATH, cells[0]?.get(1))
    }

    @Test
    fun `GIVEN cells WHEN setCell out of bounds THEN ignores safely`() {
        val cells = makeCells(3, 2, CellType.WALL)
        setCell(cells, -1, 0, CellType.PATH)
        setCell(cells, 3, 0, CellType.PATH)
        setCell(cells, 1, -1, CellType.PATH)
        setCell(cells, 1, 2, CellType.PATH)
        // ничего не сломали
        assertEquals(CellType.WALL, cells[1]?.get(2))
    }

    @Test
    fun `GIVEN nulls WHEN validateInputs THEN returns error messages`() {
        val m = mazeFromAscii(listOf("###", "# #", "###"))
        assertNotNull(validateInputs(null, Point(1, 1), Point(1, 1)))
        assertNotNull(validateInputs(m, null, Point(1, 1)))
        assertNotNull(validateInputs(m, Point(1, 1), null))
    }

    @Test
    fun `GIVEN out of bounds points WHEN validateInputs THEN returns error`() {
        val m = mazeFromAscii(listOf("###", "# #", "###"))
        assertNotNull(validateInputs(m, Point(-1, 1), Point(1, 1)))
        assertNotNull(validateInputs(m, Point(1, 1), Point(3, 1)))
    }

    @Test
    fun `GIVEN walls at start or end WHEN validateInputs THEN returns error`() {
        val m = mazeFromAscii(
            listOf(
                "#####",
                "# # #",
                "#####",
            ),
        )
        assertTrue(validateInputs(m, Point(2, 1), Point(1, 1))?.contains("непроходима") == true)

        assertTrue(validateInputs(m, Point(1, 1), Point(2, 1))?.contains("непроходима") == true)
    }

    @Test
    fun `GIVEN passable start and end WHEN validateInputs THEN returns null`() {
        val m = mazeFromAscii(
            listOf(
                "#####",
                "#   #",
                "#####",
            ),
        )
        assertNull(validateInputs(m, Point(1, 1), Point(3, 1)))
    }

    @Test
    fun `GIVEN passable cell WHEN neighbors THEN returns only orthogonal PATH neighbors`() {
        val m = mazeFromAscii(
            listOf(
                "#####",
                "# # #",
                "#   #",
                "#####",
            ),
        )
        val ns = neighbors(m, 2, 2).toSet()
        assertTrue(ns.contains(Node(3, 2)))
        assertTrue(ns.contains(Node(1, 2)))
        assertEquals(2, ns.size)
    }

    @Test
    fun `GIVEN wall or oob WHEN neighbors THEN returns empty list`() {
        val m = mazeFromAscii(
            listOf(
                "###",
                "# #",
                "###",
            ),
        )
        assertTrue(neighbors(m, 0, 0).isEmpty()) // стена
        assertTrue(neighbors(m, -1, 0).isEmpty()) // вне границ
    }

    @Test
    fun `GIVEN parents chain WHEN reconstructPath THEN returns correct path start-to-goal`() {
        val start = Node(0, 0)
        val goal = Node(2, 0)
        val parents = hashMapOf(
            Node(1, 0) to Node(0, 0),
            Node(2, 0) to Node(1, 0),
        )
        val path: Path = reconstructPath(parents, start, goal)
        val pts = path.points
        assertNotNull(pts)
        assertEquals(3, pts.size)
        assertEquals(Point(0, 0), pts.get(0))
        assertEquals(Point(1, 0), pts.get(1))
        assertEquals(Point(2, 0), pts.get(2))
    }

    @Test
    fun `GIVEN broken parents WHEN reconstructPath THEN returns emptyPath`() {
        val start = Node(0, 0)
        val goal = Node(2, 0)
        val parents = hashMapOf(
            Node(2, 0) to Node(1, 0), // отсутствует (1,0)->(0,0)
        )
        val p = reconstructPath(parents, start, goal)
        assertEquals(0, p.points?.size ?: 0)
    }

    @Test
    fun `GIVEN start equals goal WHEN reconstructPath THEN returns single-point path`() {
        val s = Node(1, 1)
        val parents = emptyMap<Node, Node>()
        val p = reconstructPath(parents, s, s)
        assertEquals(1, p.points?.size)
        assertEquals(Point(1, 1), p.points?.get(0))
    }

    @Test
    fun `GIVEN util WHEN emptyPath THEN path has zero length`() {
        val p = emptyPath()
        assertNotNull(p.points)
        assertEquals(0, p.points.size)
    }

    @Test
    fun `GIVEN 1x1 PATH maze WHEN neighbors THEN empty and validateInputs ok`() {
        val cells = makeCells(1, 1, CellType.PATH)
        val m = Maze(cells)
        assertEquals(1, m.width())
        assertEquals(1, m.height())
        assertTrue(m.isPath(0, 0))
        assertTrue(neighbors(m, 0, 0).isEmpty())
        assertNull(validateInputs(m, Point(0, 0), Point(0, 0)))
    }
}
