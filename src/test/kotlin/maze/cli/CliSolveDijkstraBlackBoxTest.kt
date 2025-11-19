package maze.cli

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Files
import java.nio.file.Path
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import maze.solvers.Node
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import picocli.CommandLine

class CliSolveDijkstraBlackBoxTest {

    @TempDir
    lateinit var tempDir: Path

    data class CliRunResult(
        val exitCode: Int,
        val stdout: String,
        val stderr: String,
    )

    private fun runApp(vararg args: String): CliRunResult {
        val originalOut = System.out
        val originalErr = System.err

        val outBuffer = ByteArrayOutputStream()
        val errBuffer = ByteArrayOutputStream()

        System.setOut(PrintStream(outBuffer))
        System.setErr(PrintStream(errBuffer))

        return try {
            val cmd = CommandLine(Application())
            val code = cmd.execute(*args)
            CliRunResult(
                exitCode = code,
                stdout = outBuffer.toString(Charsets.UTF_8),
                stderr = errBuffer.toString(Charsets.UTF_8),
            )
        } finally {
            System.setOut(originalOut)
            System.setErr(originalErr)
        }
    }


    private fun manhattan(a: Node, b: Node): Int = abs(a.x - b.x) + abs(a.y - b.y)

    private fun parseSolution(solutionFile: Path): Triple<Array<CharArray>, Node, Node> {
        val text = Files.readString(solutionFile)
        val lines = text.lines().filter { it.isNotEmpty() }
        assertTrue(lines.isNotEmpty(), "Файл решения пустой")

        val h = lines.size
        val w = lines.maxOf { it.length }
        val grid = Array(h) { y ->
            val row = lines[y]
            CharArray(w) { x -> row.getOrNull(x) ?: ' ' }
        }

        var start: Node? = null
        var end: Node? = null
        for (y in 0 until h) {
            for (x in 0 until w) {
                when (grid[y][x]) {
                    'O' -> start = Node(x, y)
                    'X' -> end = Node(x, y)
                }
            }
        }

        val s = assertNotNull(start, "В решении не найдена стартовая точка O")
        val e = assertNotNull(end, "В решении не найдена конечная точка X")

        return Triple(grid, s, e)
    }

    private fun shortestStepsInSolution(grid: Array<CharArray>, start: Node, end: Node): Int? {
        val h = grid.size
        val w = grid[0].size
        val dist = Array(h) { IntArray(w) { -1 } }
        val q: ArrayDeque<Node> = ArrayDeque()
        q.add(start)
        dist[start.y][start.x] = 0

        fun passable(ch: Char) = ch == 'O' || ch == '.' || ch == 'X'

        val dirs = arrayOf(
            Node(1, 0), Node(-1, 0),
            Node(0, 1), Node(0, -1),
        )

        while (q.isNotEmpty()) {
            val p = q.removeFirst()
            if (p == end) return dist[p.y][p.x]

            for (d in dirs) {
                val nx = p.x + d.x
                val ny = p.y + d.y
                if (nx !in 0 until w || ny !in 0 until h) continue
                if (!passable(grid[ny][nx])) continue
                if (dist[ny][nx] != -1) continue
                dist[ny][nx] = dist[p.y][p.x] + 1
                q.add(Node(nx, ny))
            }
        }
        return null
    }


    @Test
    fun `GIVEN simple corridor WHEN CLI solve dijkstra THEN returns optimal shortest path`() {
        val mazeLines = listOf(
            "#######",
            "#     #",
            "#######",
        )
        val mazeFile = tempDir.resolve("dijkstra_corridor_maze.txt")
        Files.write(mazeFile, mazeLines)

        val solutionFile = tempDir.resolve("dijkstra_corridor_solution.txt")

        val start = "1,1"
        val end = "5,1"

        val result = runApp(
            "solve",
            "--algorithm=dijkstra",
            "--file=$mazeFile",
            "--start=$start",
            "--end=$end",
            "--output=$solutionFile",
        )

        assertEquals(0, result.exitCode, "CLI solve dijkstra должен завершаться с кодом 0")

        val (grid, s, e) = parseSolution(solutionFile)
        val steps = shortestStepsInSolution(grid, s, e)
        val actualSteps = assertNotNull(steps, "O и X должны быть соединены по '.' в решении")

        val expected = manhattan(s, e)
        assertEquals(expected, actualSteps, "Dijkstra через CLI должен найти кратчайший путь в коридоре")
    }

    @Test
    fun `GIVEN blocked maze WHEN CLI solve dijkstra THEN solution has no path dots`() {
        val mazeLines = listOf(
            "#####",
            "# # #",
            "#####",
        )
        val mazeFile = tempDir.resolve("dijkstra_blocked_maze.txt")
        Files.write(mazeFile, mazeLines)

        val solutionFile = tempDir.resolve("dijkstra_blocked_solution.txt")

        val start = "1,1"
        val end = "3,1"

        val result = runApp(
            "solve",
            "--algorithm=dijkstra",
            "--file=$mazeFile",
            "--start=$start",
            "--end=$end",
            "--output=$solutionFile",
        )

        assertEquals(0, result.exitCode, "При отсутствии пути CLI всё равно должен завершаться с кодом 0")

        val text = Files.readString(solutionFile)
        assertTrue(!text.contains('.'), "Если пути нет, в решении не должно быть '.'")
    }

    @Test
    fun `GIVEN start on wall WHEN CLI solve dijkstra THEN prints validation error and exits with code 2`() {
        val mazeLines = listOf(
            "#####",
            "#   #",
            "#####",
        )
        val mazeFile = tempDir.resolve("dijkstra_invalid_start_maze.txt")
        Files.write(mazeFile, mazeLines)

        val start = "0,0" // стена
        val end = "1,1"   // проход

        val result = runApp(
            "solve",
            "--algorithm=dijkstra",
            "--file=$mazeFile",
            "--start=$start",
            "--end=$end",
        )

        assertEquals(2, result.exitCode, "Ожидался код 2 из-за некорректной стартовой точки")
        assertTrue(
            result.stderr.contains("Start point is invalid"),
            "stderr должен содержать сообщение о неверной стартовой точке",
        )
    }
}
