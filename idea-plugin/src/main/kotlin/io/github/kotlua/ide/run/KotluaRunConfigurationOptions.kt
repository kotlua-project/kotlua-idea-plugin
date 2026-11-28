package io.github.kotlua.ide.run

import com.intellij.execution.configurations.LocatableRunConfigurationOptions
import io.github.kotlua.gradle.model.LuaExecutableResolver

class KotluaRunConfigurationOptions : LocatableRunConfigurationOptions() {
    var externalProjectPath: String? by string()
    var rootProjectPath: String? by string()
    var workingDirectory: String? by string()
    var entryFile: String? by string(LuaExecutableResolver.DEFAULT_ENTRY_FILE_NAME)
    var programArguments: String? by string()
    var luaExecutable: String? by string()
}