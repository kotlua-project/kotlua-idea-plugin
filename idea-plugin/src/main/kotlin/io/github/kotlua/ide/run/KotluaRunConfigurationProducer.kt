package io.github.kotlua.ide.run

import com.intellij.execution.BeforeRunTaskProvider
import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationTypeUtil
import com.intellij.openapi.externalSystem.service.execution.ExternalSystemBeforeRunTask
import com.intellij.openapi.externalSystem.util.ExternalSystemApiUtil
import com.intellij.openapi.util.Ref
import com.intellij.psi.PsiElement
import com.intellij.psi.util.parentsOfType
import io.github.kotlua.gradle.model.LuaExecutableResolver
import io.github.kotlua.ide.platform.LuaIdePlatformKind
import org.jetbrains.kotlin.idea.base.codeInsight.KotlinMainFunctionDetector
import org.jetbrains.kotlin.idea.base.codeInsight.tooling.tooling
import org.jetbrains.kotlin.idea.base.facet.isTestModule
import org.jetbrains.kotlin.idea.base.facet.platform.platform
import org.jetbrains.kotlin.idea.base.util.module
import org.jetbrains.kotlin.platform.idePlatformKind
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.plugins.gradle.execution.GradleBeforeRunTaskProvider
import org.jetbrains.plugins.gradle.util.GradleConstants

class KotluaRunConfigurationProducer : LazyRunConfigurationProducer<KotluaRunConfiguration>() {

    override fun getConfigurationFactory(): ConfigurationFactory =
        ConfigurationTypeUtil
            .findConfigurationType(KotluaRunConfigurationType::class.java)
            .configurationFactories
            .first()

    override fun setupConfigurationFromContext(
        configuration: KotluaRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>,
    ): Boolean {
        val target = resolveTarget(context) ?: return false

        sourceElement.set(target.function.nameIdentifier ?: target.function)
        configuration.name = target.moduleName

        configuration.options.apply {
            externalProjectPath = target.externalProjectPath
            rootProjectPath = target.rootProjectPath
            workingDirectory = LuaExecutableResolver.defaultOutputPathOf(target.externalProjectPath)
            if (entryFile.isNullOrBlank()) {
                entryFile = LuaExecutableResolver.DEFAULT_ENTRY_FILE_NAME
            }
        }

        attachGradleLinkTask(configuration, target.externalProjectPath)
        return true
    }

    override fun isConfigurationFromContext(
        configuration: KotluaRunConfiguration,
        context: ConfigurationContext,
    ): Boolean {
        val target = resolveTarget(context) ?: return false
        return configuration.options.externalProjectPath == target.externalProjectPath
    }

    private fun attachGradleLinkTask(
        configuration: KotluaRunConfiguration,
        externalProjectPath: String,
    ) {
        val provider = BeforeRunTaskProvider.getProvider(configuration.project, GradleBeforeRunTaskProvider.ID)
        val existingTask = configuration.beforeRunTasks
            .filterIsInstance<ExternalSystemBeforeRunTask>()
            .firstOrNull { it.providerId == GradleBeforeRunTaskProvider.ID }

        val task = existingTask
            ?: provider?.createTask(configuration)
            ?: return

        task.isEnabled = true
        task.taskExecutionSettings.externalProjectPath = externalProjectPath
        task.taskExecutionSettings.taskNames = listOf(LuaExecutableResolver.GRADLE_LINK_TASK_NAME)

        if (existingTask == null) {
            configuration.beforeRunTasks = configuration.beforeRunTasks + task
        }
    }

    private fun resolveTarget(context: ConfigurationContext): LuaMainTarget? {
        val location = context.psiLocation ?: return null
        val detector = KotlinMainFunctionDetector.getInstanceDumbAware(location.project)

        val function = location
            .parentsOfType<KtNamedFunction>(withSelf = true)
            .firstOrNull { detector.isMain(it) }
            ?: return null

        val module = function.containingKtFile.module ?: return null
        if (module.isTestModule) return null

        val platformKind = module.platform.idePlatformKind
        if (platformKind !is LuaIdePlatformKind) return null
        if (!platformKind.tooling.acceptsAsEntryPoint(function)) return null

        if (!ExternalSystemApiUtil.isExternalSystemAwareModule(GradleConstants.SYSTEM_ID, module)) {
            return null
        }
        val externalProjectPath = ExternalSystemApiUtil.getExternalProjectPath(module) ?: return null
        val rootProjectPath = ExternalSystemApiUtil.getExternalRootProjectPath(module) ?: externalProjectPath

        return LuaMainTarget(
            function = function,
            moduleName = module.name,
            externalProjectPath = externalProjectPath,
            rootProjectPath = rootProjectPath,
        )
    }

    private data class LuaMainTarget(
        val function: KtNamedFunction,
        val moduleName: String,
        val externalProjectPath: String,
        val rootProjectPath: String,
    )
}