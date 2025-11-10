package maze.cli

import java.util.concurrent.Callable
import maze.Generator
import maze.dto.Maze
import maze.generators.DfsGenerator
import maze.generators.PrimGenerator
import maze.io.MazeWriter
import picocli.CommandLine.Command
import picocli.CommandLine.Option

@Command(
    name = "generate",
    mixinStandardHelpOptions = true,
    description = [
        "Generate a maze and print it to stdout or save to a file.",
        "Examples:",
        "  app generate --algorithm=dfs  --width=10 --height=10 --output=maze1.txt",
        "  app generate --algorithm=prim --width=18 --height=10 --output=maze2.txt",
    ],
)
class GenerateCommand : Callable<Int> {

    @Option(names = ["--algorithm"], required = true, description = ["Generation algorithm: dfs | prim"])
    private var algorithm: String? = null

    @Option(names = ["--width"], required = true, description = ["Maze width (> 0)"])
    private var width: Int? = null

    @Option(names = ["--height"], required = true, description = ["Maze height (> 0)"])
    private var height: Int? = null

    @Option(names = ["--output"], description = ["Output file (if omitted, prints to stdout)"])
    private var outputPath: String? = null

    override fun call(): Int {
        return try {
            val w = width
            val h = height
            val alg = algorithm?.lowercase()

            if (w == null || h == null || w <= 0 || h <= 0) {
                System.err.println("Width and height must be positive integers.")
                2
            } else {
                val generator: Generator = when (alg) {
                    "dfs" -> DfsGenerator()
                    "prim" -> PrimGenerator()
                    else -> {
                        System.err.println("Unknown generation algorithm: $algorithm")
                        return 2
                    }
                }

                val maze: Maze = generator.generate(w, h)

                val out = outputPath
                if (out.isNullOrEmpty()) {
                    val text = MazeWriter.toString(maze)
                    println(text)
                } else {
                    MazeWriter.write(out, maze)
                }
                0
            }
        } catch (e: Exception) {
            System.err.println("Generation error: ${e.message}")
            2
        }
    }
}
