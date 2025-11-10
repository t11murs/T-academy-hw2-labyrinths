package maze.generators

import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import maze.dto.CellType
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class PrimGeneratorTest {
    @Test
    fun `GIVEN generator WHEN generates maze THEN has path and correct size`() {
        val gen = PrimGenerator(Random(321))
        val maze = requireNotNull(gen.generate(6, 3))
        val rows = requireNotNull(maze.cells)
        assertEquals(3, rows.size)
        val row0 = requireNotNull(rows.first())
        assertEquals(6, row0.size)
        val anyPath = rows.any { r -> r?.any { it == CellType.PATH } == true }
        assertTrue(anyPath)
    }

    @Test
    fun `GIVEN generator WHEN negative sizes THEN throws IllegalArgumentException`() {
        val gen = PrimGenerator(Random(1))
        assertThrows<IllegalArgumentException> { gen.generate(0, 3) }
        assertThrows<IllegalArgumentException> { gen.generate(2, -5) }
    }
}
