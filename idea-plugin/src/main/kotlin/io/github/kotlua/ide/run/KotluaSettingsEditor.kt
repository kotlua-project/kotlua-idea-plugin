package io.github.kotlua.ide.run

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.RawCommandLineEditor
import com.intellij.ui.components.JBTextField
import com.intellij.ui.dsl.builder.AlignX
import com.intellij.ui.dsl.builder.panel
import io.github.kotlua.gradle.model.LuaExecutableResolver
import javax.swing.JComponent

class KotluaSettingsEditor(
    private val project: Project,
) : SettingsEditor<KotluaRunConfiguration>() {

    private val entryFileField = JBTextField()
    private val argumentsField = RawCommandLineEditor()
    private val workingDirField = TextFieldWithBrowseButton().apply {
        addBrowseFolderListener(
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
                .withTitle("Select Working Directory"),
        )
    }
    private val luaExecutableField = TextFieldWithBrowseButton().apply {
        (textField as? JBTextField)?.emptyText?.text = "Auto-detect (binaries/ or PATH)"
        addBrowseFolderListener(
            project,
            FileChooserDescriptorFactory.createSingleFileNoJarsDescriptor()
                .withTitle("Select Lua Executable"),
        )
    }

    override fun createEditor(): JComponent = panel {
        row("Entry file:") {
            cell(entryFileField).align(AlignX.FILL)
        }
        row("Program arguments:") {
            cell(argumentsField).align(AlignX.FILL)
        }
        row("Working directory:") {
            cell(workingDirField).align(AlignX.FILL)
        }
        row("Lua interpreter:") {
            cell(luaExecutableField).align(AlignX.FILL)
        }
    }

    override fun resetEditorFrom(s: KotluaRunConfiguration) {
        val opts = s.options
        entryFileField.text = opts.entryFile ?: LuaExecutableResolver.DEFAULT_ENTRY_FILE_NAME
        argumentsField.text = opts.programArguments.orEmpty()
        workingDirField.text = opts.workingDirectory.orEmpty()
        luaExecutableField.text = opts.luaExecutable.orEmpty()
    }

    override fun applyEditorTo(s: KotluaRunConfiguration) {
        val opts = s.options
        opts.entryFile = entryFileField.text.trim().ifEmpty { LuaExecutableResolver.DEFAULT_ENTRY_FILE_NAME }
        opts.programArguments = argumentsField.text.trim().ifEmpty { null }
        opts.workingDirectory = workingDirField.text.trim().ifEmpty { null }
        opts.luaExecutable = luaExecutableField.text.trim().ifEmpty { null }
    }
}