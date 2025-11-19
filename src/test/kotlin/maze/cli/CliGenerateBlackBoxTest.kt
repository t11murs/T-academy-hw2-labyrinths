package maze.cli

import java.io.ByteArrayOutputStream
import java.io.PrintStream
import java.nio.file.Path
import maze.dto.CellType
import maze.io.MazeParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import picocli.CommandLine

class CliGenerateBlackBoxTest {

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

    @Test
    fun `GIVEN CLI generate dfs WHEN 4x5 with output file THEN maze has path and logical size`() {
        val mazeFile = tempDir.resolve("dfs_maze.txt")

        val result = runApp(
            "generate",
            "--algorithm=dfs",
            "--width=4",
            "--height=5",
            "--output=$mazeFile",
        )

        assertEquals(0, result.exitCode)

        val maze = requireNotNull(MazeParser.read(mazeFile.toString()))
        val rows = requireNotNull(maze.cells)

        val physicalHeight = rows.size
        val physicalWidth = requireNotNull(rows.first()).size

        // Учёт рамки из стен по одной клетке с каждой стороны
        val logicalHeight = physicalHeight - 2
        val logicalWidth = physicalWidth - 2

        assertEquals(5, logicalHeight)
        assertEquals(4, logicalWidth)

        val anyPath = rows.any { r -> r?.any { it == CellType.PATH } == true }
        assertTrue(anyPath)
    }

    @Test
    fun `GIVEN CLI generate prim WHEN 6x3 with output file THEN maze has path and logical size`() {
        val mazeFile = tempDir.resolve("prim_maze.txt")

        val result = runApp(
            "generate",
            "--algorithm=prim",
            "--width=6",
            "--height=3",
            "--output=$mazeFile",
        )

        assertEquals(0, result.exitCode)

        val maze = requireNotNull(MazeParser.read(mazeFile.toString()))
        val rows = requireNotNull(maze.cells)

        val physicalHeight = rows.size
        val physicalWidth = requireNotNull(rows.first()).size

        val logicalHeight = physicalHeight - 2
        val logicalWidth = physicalWidth - 2

        assertEquals(3, logicalHeight)
        assertEquals(6, logicalWidth)

        val anyPath = rows.any { r -> r?.any { it == CellType.PATH } == true }
        assertTrue(anyPath)
    }

    @Test
    fun `GIVEN CLI generate WHEN negative sizes THEN prints error and exits with code 2`() {
        val result = runApp(
            "generate",
            "--algorithm=dfs",
            "--width=-1",
            "--height=3",
        )

        assertEquals(2, result.exitCode)
        assertTrue(
            result.stderr.contains("Width and height must be positive integers."),
            "stderr должен содержать сообщение о некорректных размерах",
        )
    }
}
