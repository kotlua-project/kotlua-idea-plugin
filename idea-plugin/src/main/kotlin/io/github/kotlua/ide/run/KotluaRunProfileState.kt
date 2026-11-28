package io.github.kotlua.ide.run

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.KillableColoredProcessHandler
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.util.execution.ParametersListUtil
import io.github.kotlua.gradle.model.LuaExecutableResolver
import java.io.File

class KotluaRunProfileState(
    environment: ExecutionEnvironment,
    private val options: KotluaRunConfigurationOptions,
) : CommandLineState(environment) {

    override fun startProcess(): ProcessHandler {
        val projectPath = options.externalProjectPath?.takeIf { it.isNotBlank() }
            ?: throw ExecutionException("Gradle project path is not specified")
        val rootPath = options.rootProjectPath?.takeIf { it.isNotBlank() } ?: projectPath

        val workDir = File(
            options.workingDirectory?.takeIf { it.isNotBlank() }
                ?: LuaExecutableResolver.defaultOutputPathOf(projectPath),
        )
        if (!workDir.isDirectory) {
            throw ExecutionException("Lua output directory not found: ${workDir.absolutePath}")
        }

        val entry = options.entryFile?.takeIf { it.isNotBlank() } ?: LuaExecutableResolver.DEFAULT_ENTRY_FILE_NAME
        val scriptFile = workDir.resolve(entry)
        val workDirPath = workDir.canonicalFile.toPath()
        if (!scriptFile.canonicalFile.toPath().startsWith(workDirPath)) {
            throw ExecutionException("Lua entry file '$entry' must resolve inside ${workDir.absolutePath}")
        }
        if (!scriptFile.isFile) {
            throw ExecutionException("Lua entry file '$entry' not found in ${workDir.absolutePath}")
        }

        val executable = options.luaExecutable?.takeIf { it.isNotBlank() }
            ?: LuaExecutableResolver.findLuaExecutable(projectPath, rootPath)
            ?: throw ExecutionException(
                "Lua interpreter not found in binaries/ or PATH. " +
                        "Install Lua 5.1 / LuaJIT on PATH, put it into 'binaries/', or specify it in the Run Configuration.",
            )

        val commandLine = GeneralCommandLine(executable, entry)
            .withWorkDirectory(workDir)
            .withParameters(ParametersListUtil.parse(options.programArguments.orEmpty()))
            .withCharset(Charsets.UTF_8)

        return KillableColoredProcessHandler(commandLine).also {
            ProcessTerminatedListener.attach(it)
        }
    }

}