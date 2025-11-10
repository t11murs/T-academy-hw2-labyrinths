package maze.cli

import maze.Solver
import maze.dto.Maze
import maze.dto.Path
import maze.dto.Point
import maze.io.MazeParser
import maze.io.SolutionWriter
import maze.solvers.height
import maze.solvers.isPath
import maze.solvers.width
import maze.solvers.AStarSolver
import maze.solvers.DijkstraSolver
import picocli.CommandLine.Command
import picocli.CommandLine.Option
import java.util.concurrent.Callable

@Command(
    name = "solve",
    mixinStandardHelpOptions = true,
    description = [
        "Solve a maze from file and print the solution or save it to a file.",
        "Examples:",
        "  app solve --algorithm=astar    --file=maze1.txt --start=0,0 --end=9,9 --output=solution_maze1.txt",
        "  app solve --algorithm=dijkstra --file=maze2.txt --start=0,0 --end=9,9 --output=solution_maze2.txt"
    ]
)
class SolveCommand : Callable<Int> {

    @Option(names = ["--algorithm"], required = true, description = ["Solving algorithm: astar | dijkstra"])
    private var algorithm: String? = null

    @Option(names = ["--file"], required = true, description = ["Path to maze file"])
    private var filePath: String? = null

    @Option(names = ["--start"], required = true, description = ["Start point in format x,y"])
    private var startOpt: String? = null

    @Option(names = ["--end"], required = true, description = ["End point in format x,y"])
    private var endOpt: String? = null

    @Option(names = ["--output"], description = ["Output file (if omitted, prints to stdout)"])
    private var outputPath: String? = null

    override fun call(): Int {
        return try {
            val alg = algorithm?.lowercase()
            val pathToFile = filePath
            val start = parsePoint(startOpt)
            val end = parsePoint(endOpt)

            if (pathToFile.isNullOrEmpty()) {
                System.err.println("Maze file path is required (--file).")
                return 2
            }
            if (start == null || end == null) {
                System.err.println("Invalid coordinate format. Expected x,y (e.g., 3,5).")
                return 2
            }

            val maze: Maze = MazeParser.read(pathToFile)
                ?: run {
                    System.err.println("Unable to read maze from file: $pathToFile")
                    return 2
                }

            // Basic validation used by Black Box tests
            if (!inBounds(maze, start) || !maze.isPath(start.x, start.y)) {
                System.err.println("Start point is invalid: out of bounds or not a passable cell.")
                return 2
            }
            if (!inBounds(maze, end) || !maze.isPath(end.x, end.y)) {
                System.err.println("End point is invalid: out of bounds or not a passable cell.")
                return 2
            }

            val solver: Solver = when (alg) {
                "astar", "a*", "a-star" -> AStarSolver()
                "dijkstra"              -> DijkstraSolver()
                else -> {
                    System.err.println("Unknown solving algorithm: $algorithm")
                    return 2
                }
            }

            // Maze and Path are non-null. No path = empty Path(points = []).
            val result: Path = solver.solve(maze, start, end)

            val out = outputPath
            if (out.isNullOrEmpty()) {
                val text = SolutionWriter.toString(maze, start, end, result)
                println(text)
            } else {
                SolutionWriter.write(out, maze, start, end, result)
            }
            0
        } catch (e: Exception) {
            System.err.println("Solving error: ${e.message}")
            2
        }
    }

    private fun parsePoint(s: String?): Point? {
        val raw = s ?: return null
        val parts = raw.split(',')
        if (parts.size != 2) return null
        val x = parts[0].trim().toIntOrNull() ?: return null
        val y = parts[1].trim().toIntOrNull() ?: return null
        return Point(x, y)
    }

    private fun inBounds(maze: Maze, p: Point): Boolean {
        val w = maze.width()
        val h = maze.height()
        return p.x in 0 until w && p.y in 0 until h
    }
}
