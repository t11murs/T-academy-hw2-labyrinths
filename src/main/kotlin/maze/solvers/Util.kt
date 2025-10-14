package maze.solvers

import maze.dto.CellType
import maze.dto.Maze

fun makeCells(width: Int, height: Int, fill: CellType = CellType.WALL): Array<Array<CellType?>?> {
    val rows = arrayOfNulls<Array<CellType?>>(height)
    for( y in 0 until height){
        rows[y] = Array<CellType?>(width){fill}
    }
    return rows
}

fun Maze.width(): Int{
    val rows = this.cells ?: throw IllegalArgumentException("Maze.cells имеет значение null")
    if(rows.isEmpty()) throw IllegalArgumentException("Лабиринт имеет нулевую длину")
    val row0 = rows[0] ?: throw IllegalArgumentException("Первая строка лабиринта null")
    return row0.size
}

fun Maze.height(): Int {
    val rows = this.cells ?: throw IllegalArgumentException("Maze.cells is null")
    return rows.size
}

// проверяем проходима ли клетка (Дорога ли это)1
fun Maze.isPath(x: Int, y: Int): Boolean {
    val rows = this.cells ?: return false
    if(y !in rows.indices) return false
    val row = rows[y] ?: return false
    if(x !in row.indices) return false
    return row[x] == CellType.PATH
}

fun setCell(cells: Array<Array<CellType?>?>, x : Int, y: Int, type: CellType) {
    val row = cells.getOrNull(y) ?: return
    val r = row
    if(x in r.indices) r[x] = type
}

data class Node(val x: Int, val y: Int)


fun validateInputs(){
    TODO()
}

fun reconstructPath(){
    TODO()
}
