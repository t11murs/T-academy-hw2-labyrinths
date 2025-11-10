package maze.cli

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.charset.StandardCharsets
import java.nio.file.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import picocli.CommandLine

class CliTest {

    private fun runApp(vararg args: String): Triple<Int, String, String> {
        val outBaos = ByteArrayOutputStream()
        val errBaos = ByteArrayOutputStream()

        val origOut: PrintStream = System.out
        val origErr: PrintStream = System.err

        try {
            System.setOut(PrintStream(outBaos, true, "UTF-8"))
            System.setErr(PrintStream(errBaos, true, "UTF-8"))

            val cmd = CommandLine(Application())
            val code = cmd.execute(*args)

            val out = outBaos.toString(StandardCharsets.UTF_8)
            val err = errBaos.toString(StandardCharsets.UTF_8)
            return Triple(code, out, err)
        } finally {
            System.setOut(origOut)
            System.setErr(origErr)
        }
    }

    @Test
    fun `GIVEN CLI WHEN --help provided THEN prints help and exits with code 0`() {
        val (code, out, err) = runApp("--help")
        assertEquals(0, code)
        assertTrue(out.contains("Usage:"), "Ожидали наличие Usage в справке")
        assertTrue(out.contains("generate") && out.contains("solve"), "Ожидали наличие сабкоманд generate/solve")
        assertTrue(err.isBlank(), "stderr должен быть пуст для --help")
    }

    @Test
    fun `GIVEN non-positive dimensions WHEN generate called THEN prints error and exits non-zero`() {
        val (code, out, err) = runApp(
            "generate",
            "--algorithm=dfs",
            "--width=0",
            "--height=-1",
        )
        assertNotEquals(0, code, "Код выхода должен быть ненулевым")
        assertTrue(err.contains("Width and height must be positive integers."), "Ожидали сообщение про размеры")
        assertTrue(out.isBlank(), "stdout должен быть пустым при ошибке")
    }

    @Test
    fun `GIVEN unknown algorithm WHEN generate called THEN prints error and exits non-zero`() {
        val (code, out, err) = runApp(
            "generate",
            "--algorithm=unknown",
            "--width=3",
            "--height=3",
        )
        assertNotEquals(0, code)
        assertTrue(err.contains("Unknown generation algorithm"), "Ожидали сообщение про неизвестный алгоритм генерации")
        assertTrue(out.isBlank(), "stdout должен быть пустым при ошибке")
    }

    @Test
    fun `GIVEN 1x1 maze WHEN generate with output THEN file created with some content`(@TempDir temp: Path) {
        val outFile = temp.resolve("maze_1x1.txt")
        val (code, out, err) = runApp(
            "generate",
            "--algorithm=dfs",
            "--width=1",
            "--height=1",
            "--output=$outFile",
        )
        assertEquals(0, code)
        assertTrue(err.isBlank(), "stderr должен быть пустым при успехе")
        assertTrue(out.isBlank(), "stdout пуст, так как писали в файл")
        assertTrue(outFile.exists(), "Файл результата должен существовать")
        assertTrue(outFile.readText().isNotBlank(), "Файл лабиринта не должен быть пустым")
    }

    @Test
    fun `GIVEN missing file WHEN solve called THEN prints error and exits non-zero`() {
        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=/definitely/missing/maze.txt",
            "--start=0,0",
            "--end=1,1",
        )
        assertNotEquals(0, code)
        assertTrue(err.contains("Unable to read maze from file"), "Ожидали сообщение про невозможность чтения файла")
        assertTrue(out.isBlank(), "stdout должен быть пустым при ошибке")
    }

    @Test
    fun `GIVEN out of bounds start WHEN solve called THEN prints error and exits non-zero`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("maze.txt")
        mazeFile.writeText(
            """
            ${"   "}
            ${"   "}
            ${"   "}
            """.trimIndent(),
        )

        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=$mazeFile",
            "--start=100,100",
            "--end=1,1",
        )
        assertNotEquals(0, code)
        // SolveCommand -> "Start point is invalid: out of bounds or not a passable cell."
        assertTrue(err.contains("Start point is invalid"), "Ожидали сообщение о некорректной стартовой точке")
        assertTrue(out.isBlank(), "stdout должен быть пустым при ошибке")
    }

    @Test
    fun `GIVEN unknown algorithm WHEN solve called THEN prints error and exits non-zero`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("maze.txt")
        mazeFile.writeText(
            """
            ${"   "}
            ${"   "}
            ${"   "}
            """.trimIndent(),
        )

        val (code, out, err) = runApp(
            "solve",
            "--algorithm=unknown",
            "--file=$mazeFile",
            "--start=0,0",
            "--end=2,2",
        )
        assertNotEquals(0, code)

        assertTrue(err.contains("Unknown solving algorithm"), "Ожидали сообщение про неизвестный алгоритм решения")
        assertTrue(out.isBlank(), "stdout должен быть пустым при ошибке")
    }

    @Test
    fun `GIVEN invalid start format WHEN solve called THEN prints human error and exits non-zero`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("maze.txt")
        mazeFile.writeText(
            """
            ${"   "}
            ${"   "}
            ${"   "}
            """.trimIndent(),
        )

        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=$mazeFile",
            "--start=abc",
            "--end=1,1",
        )
        assertNotEquals(0, code)
        assertTrue(out.isBlank(), "stdout должен быть пустым при ошибке")
    }

    @Test
    fun `GIVEN simple open corridor WHEN astar solve with output THEN file contains O and X`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("maze_open.txt")
        mazeFile.writeText("     ")

        val outFile = temp.resolve("solution.txt")

        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=$mazeFile",
            "--start=0,0",
            "--end=4,0",
            "--output=$outFile",
        )
        assertEquals(0, code, "Ожидали успешное решение A*")
        assertTrue(err.isBlank(), "stderr должен быть пустым при успехе")
        assertTrue(out.isBlank(), "stdout пуст, так как пишем в файл")

        assertTrue(outFile.exists(), "Файл решения должен существовать")
        val solutionText = outFile.readText()
        assertTrue(solutionText.contains('O'), "Ожидали 'O' (старт) в выводе решения")
        assertTrue(solutionText.contains('X'), "Ожидали 'X' (финиш) в выводе решения")
    }

    @Test
    fun `GIVEN generate WHEN --help THEN prints usage and options`() {
        val (code, out, err) = runApp("generate", "--help")
        assertEquals(0, code)
        assertTrue(out.contains("Usage:"), "Ожидали Usage")
        assertTrue(out.contains("--algorithm"), "Должна быть опция --algorithm")
        assertTrue(out.contains("--width") && out.contains("--height"), "Должны быть width/height")
        assertTrue(err.isBlank())
    }

    @Test
    fun `GIVEN solve WHEN --help THEN prints usage and options`() {
        val (code, out, err) = runApp("solve", "--help")
        assertEquals(0, code)
        assertTrue(out.contains("Usage:"), "Ожидали Usage")
        assertTrue(out.contains("--algorithm"), "Должна быть опция --algorithm")
        assertTrue(out.contains("--file"), "Должна быть опция --file")
        assertTrue(out.contains("--start") && out.contains("--end"), "Должны быть start/end")
        assertTrue(err.isBlank())
    }

    @Test
    fun `GIVEN invalid end format WHEN solve THEN human error and non-zero`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("m.txt").also {
            it.writeText(
                """
                ${"   "}
                ${"   "}
                ${"   "}
                """.trimIndent(),
            )
        }
        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=$mazeFile",
            "--start=0,0",
            "--end=x,y",
        )
        assertNotEquals(0, code)
        assertTrue(out.isBlank())
    }

    @Test
    fun `GIVEN end out of bounds WHEN solve THEN human error and non-zero`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("m.txt").also {
            it.writeText(
                """
                ${"   "}
                ${"   "}
                ${"   "}
                """.trimIndent(),
            )
        }
        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=$mazeFile",
            "--start=0,0",
            "--end=100,100",
        )
        assertNotEquals(0, code)
        assertTrue(out.isBlank())
    }

    @Test
    fun `GIVEN end not PATH WHEN solve THEN human error and non-zero`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("m.txt").also {
            it.writeText(
                """
                ###
                # #
                ###
                """.trimIndent(),
            )
        }
        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=$mazeFile",
            "--start=1,1",
            "--end=0,0",
        )
        assertNotEquals(0, code)
        assertTrue(
            err.contains("End point is invalid") || err.contains("непроходима"),
            "Ожидали сообщение о непроходимом end",
        )
        assertTrue(out.isBlank())
    }

    @Test
    fun `GIVEN solve without file WHEN called THEN non-zero and error`() {
        val (code, _, err) = runApp("solve", "--algorithm=astar", "--start=0,0", "--end=1,1")
        assertNotEquals(0, code)
        assertTrue(
            err.contains("Missing required option") ||
                err.contains("Maze file path is required"),
            "Ожидали подсказку про --file",
        )
    }

    @Test
    fun `GIVEN generate without algorithm WHEN called THEN non-zero and picocli error`() {
        val (code, _, err) = runApp("generate", "--width=3", "--height=3")
        assertNotEquals(0, code)
        assertTrue(
            err.contains("Missing required option") || err.contains("--algorithm"),
            "Ожидали ошибку об обязательной опции --algorithm",
        )
    }

    @Test
    fun `GIVEN boxed start WHEN solve THEN returns no path but exits 0 and prints O,X only`(@TempDir temp: Path) {
        val mazeFile = temp.resolve("boxed.txt")
        mazeFile.writeText(
            """
            #####
            # # #
            #####
            """.trimIndent(),
        )
        val outFile = temp.resolve("solution.txt")
        val (code, out, err) = runApp(
            "solve",
            "--algorithm=astar",
            "--file=$mazeFile",
            "--start=1,1",
            "--end=3,1",
            "--output=$outFile",
        )
        assertEquals(0, code)
        assertTrue(err.isBlank())
        assertTrue(out.isBlank())
        assertTrue(outFile.exists())

        val text = outFile.readText()
        assertTrue(text.contains('O'), "Старт должен быть отмечен")
        assertTrue(text.contains('X'), "Финиш должен быть отмечен")
        assertFalse(text.contains('.'), "Точек пути быть не должно при отсутствии маршрута")
    }
}
