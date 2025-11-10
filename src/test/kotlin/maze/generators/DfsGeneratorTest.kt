package maze.generators

import kotlin.random.Random
import kotlin.test.assertTrue
import maze.dto.CellType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class DfsGeneratorTest {
    @Test
    fun `GIVEN generator WHEN generates maze THEN has path and correct size`() {
        val gen = DfsGenerator(Random(123))
        val maze = requireNotNull(gen.generate(4, 5))
        val rows = requireNotNull(maze.cells)
        assertEquals(5, rows.size)
        val row0 = requireNotNull(rows.first())
        assertEquals(4, row0.size)
        val anyPath = rows.any { r -> r?.any { it == CellType.PATH } == true }
        assertTrue(anyPath)
    }

    @Test
    fun `GIVEN generator WHEN negative sizes THEN throws IllegalArgumentException`() {
        val gen = DfsGenerator(Random(1))
        assertThrows<IllegalArgumentException> { gen.generate(-1, 3) }
        assertThrows<IllegalArgumentException> { gen.generate(3, 0) }
    }
}
