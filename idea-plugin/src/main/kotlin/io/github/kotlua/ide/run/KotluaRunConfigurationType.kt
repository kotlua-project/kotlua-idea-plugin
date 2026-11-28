package io.github.kotlua.ide.run

import com.intellij.execution.configurations.SimpleConfigurationType
import com.intellij.icons.AllIcons
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.NotNullLazyValue

class KotluaRunConfigurationType : SimpleConfigurationType(
    "KotluaRunConfiguration",
    "Kotlua",
    "Run Kotlua application",
    NotNullLazyValue.createValue { AllIcons.RunConfigurations.Application },
) {
    override fun createTemplateConfiguration(project: Project): KotluaRunConfiguration =
        KotluaRunConfiguration(project, this, "Kotlua")

    override fun isDumbAware(): Boolean = true

    override fun isEditableInDumbMode(): Boolean = true

    override fun getOptionsClass() = KotluaRunConfigurationOptions::class.java
}