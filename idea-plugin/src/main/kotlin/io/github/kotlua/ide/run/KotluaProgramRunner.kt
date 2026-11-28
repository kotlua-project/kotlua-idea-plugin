package io.github.kotlua.ide.run

import com.intellij.execution.configurations.RunProfile
import com.intellij.execution.configurations.RunProfileState
import com.intellij.execution.configurations.RunnerSettings
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.execution.runners.GenericProgramRunner
import com.intellij.execution.runners.RunContentBuilder
import com.intellij.execution.ui.RunContentDescriptor
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileDocumentManager
import java.util.concurrent.atomic.AtomicReference

class KotluaProgramRunner : GenericProgramRunner<RunnerSettings>() {

    override fun getRunnerId(): String = "KotluaProgramRunner"

    override fun canRun(executorId: String, profile: RunProfile): Boolean =
        executorId == DefaultRunExecutor.EXECUTOR_ID && profile is KotluaRunConfiguration

    override fun doExecute(
        state: RunProfileState,
        environment: ExecutionEnvironment,
    ): RunContentDescriptor? {
        ApplicationManager.getApplication().invokeAndWait {
            FileDocumentManager.getInstance().saveAllDocuments()
        }

        val executionResult = state.execute(environment.executor, this) ?: return null
        val descriptor = AtomicReference<RunContentDescriptor?>()
        ApplicationManager.getApplication().invokeAndWait {
            descriptor.set(
                RunContentBuilder(executionResult, environment)
                    .showRunContent(environment.contentToReuse),
            )
        }
        return descriptor.get()
    }
}