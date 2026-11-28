package io.github.kotlua.ide.run

import com.intellij.execution.Executor
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.LocatableConfigurationBase
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.RunProfileState
import com.intellij.execution.configurations.RuntimeConfigurationError
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project

class KotluaRunConfiguration(
    project: Project,
    factory: ConfigurationFactory,
    name: String,
) : LocatableConfigurationBase<KotluaRunConfigurationOptions>(project, factory, name) {

    public override fun getOptions(): KotluaRunConfigurationOptions =
        super.getOptions() as KotluaRunConfigurationOptions

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> =
        KotluaSettingsEditor(project)

    override fun checkConfiguration() {
        if (options.externalProjectPath.isNullOrBlank()) {
            throw RuntimeConfigurationError("Gradle project path is not specified")
        }
        if (options.entryFile.isNullOrBlank()) {
            throw RuntimeConfigurationError("Lua entry file must not be empty")
        }
    }

    override fun getState(
        executor: Executor,
        environment: ExecutionEnvironment,
    ): RunProfileState = KotluaRunProfileState(environment, options)
}