package io.github.kotlua.gradle.model

import java.io.File

object LuaExecutableResolver {

    const val DEFAULT_ENTRY_FILE_NAME = "main.lua"
    const val GRADLE_LINK_TASK_NAME = "kotlinLuaIrLink"
    val WINDOWS_EXTENSIONS = listOf(".exe", ".bat", ".cmd")

    fun defaultOutputPathOf(projectPath: String): String =
        "$projectPath/build/lua/generated"

    fun findLuaExecutable(projectPath: String, rootPath: String): String? {
        val osName = System.getProperty("os.name").lowercase()
        val isWindows = osName.startsWith("windows")
        val osSubdir = when {
            isWindows -> "windows"
            osName.startsWith("mac") -> "macos"
            else -> "linux"
        }

        val binaryDirs = listOf(File(projectPath, "binaries"), File(rootPath, "binaries")).distinct()
        for (baseDir in binaryDirs) {
            if (!baseDir.isDirectory) continue
            for (dir in listOf(baseDir.resolve(osSubdir), baseDir)) {
                findLuaInBinaryDir(dir, isWindows)?.let { return it.absolutePath }
            }
        }

        val pathEnv = System.getenv("PATH").orEmpty()
        val pathNames = listOf("lua5.1", "lua51", "luajit", "lua")
        val extensions = if (isWindows) WINDOWS_EXTENSIONS else listOf("")

        for (rawEntry in pathEnv.split(File.pathSeparator)) {
            val dirPath = rawEntry.trim().trim('"')
            if (dirPath.isBlank()) continue
            val dir = File(dirPath)
            if (!dir.isDirectory) continue

            for (name in pathNames) {
                for (ext in extensions) {
                    val file = File(dir, "$name$ext")
                    if (file.isFile && (isWindows || file.canExecute())) {
                        return file.absolutePath
                    }
                }
            }
        }

        return null
    }

    fun findLuaInBinaryDir(dir: File, isWindows: Boolean): File? {
        if (!dir.isDirectory) return null
        val files = dir.listFiles()?.filter { it.isFile } ?: return null

        return files
            .mapNotNull { file ->
                val base = if (isWindows) {
                    val lower = file.name.lowercase()
                    val ext = WINDOWS_EXTENSIONS.firstOrNull { lower.endsWith(it) } ?: return@mapNotNull null
                    file.name.dropLast(ext.length)
                } else {
                    if (!file.canExecute()) return@mapNotNull null
                    file.name
                }
                val priority = when (val lower = base.lowercase()) {
                    "lua5.1" -> 0
                    "lua51" -> 1
                    "luajit" -> 2
                    "lua" -> 3
                    else -> if (lower.startsWith("luajit-") && !lower.endsWith(".so") && !lower.contains(".so.") && !lower.endsWith(".dylib") && !lower.endsWith(".lua")) 2 else null
                } ?: return@mapNotNull null
                file to priority
            }
            .sortedWith(compareBy({ it.second }, { it.first.name }))
            .firstOrNull()
            ?.first
    }

}