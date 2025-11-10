package maze.cli

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.File
import java.io.IOException
import org.slf4j.LoggerFactory
import picocli.CommandLine
import picocli.CommandLine.Command
import picocli.CommandLine.Option
import picocli.CommandLine.Parameters

@Command(
    name = "maze.cli.Application Example",
    version = ["Example 1.0"],
    mixinStandardHelpOptions = true,
    subcommands = [
        GenerateCommand::class,
        SolveCommand::class
    ]
)
class Application : Runnable {

    companion object {
        private val LOGGER = LoggerFactory.getLogger(Application::class.java)
        private val YAML_READER = ObjectMapper(YAMLFactory()).findAndRegisterModules().reader()
    }

    @Option(
        names = ["-s", "--font-size"],
        description = ["Font size"],
    )
    private var fontSize = 12

    @Parameters(
        paramLabel = "<word>",
        defaultValue = "Hello, picocli",
        description = ["Words to be translated into ASCII art."],
    )
    private var words: List<String> = listOf()

    @Option(
        names = ["-c", "--config"],
        description = ["Path to config file (YAML or JSON)"],
    )
    private var configPath: File? = null

    override fun run() {
        val config = loadConfig()
        LOGGER.info("Config content: $config")
        CommandLine(this).usage(System.out)
    }

    private fun loadConfig(): AppConfig {
        if (configPath == null) return AppConfig(fontSize, words)

        return try {
            YAML_READER.readValue(configPath, AppConfig::class.java)
        } catch (e: IOException) {
            throw IOException("Failed to read config file: ${configPath?.absolutePath}", e)
        }
    }

    data class AppConfig(
        val fontSize: Int,
        val words: List<String>,
    )
}

fun main(args: Array<String>) {
    CommandLine(Application()).execute(*args)
}
