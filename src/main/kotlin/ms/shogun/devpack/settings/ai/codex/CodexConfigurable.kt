package ms.shogun.devpack.settings.ai.codex

import java.awt.GridBagLayout

import javax.swing.JPanel
import javax.swing.JComponent

import com.intellij.util.ui.JBUI
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBCheckBox
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.openapi.options.SearchableConfigurable

import ms.shogun.devpack.ShogunBundle.message
import ms.shogun.devpack.settings.ui.SettingsUi
import ms.shogun.devpack.settings.ui.SettingsNotice
import ms.shogun.devpack.ai.codex.CodexPermissionMode
import ms.shogun.devpack.settings.ShogunDevPackSettings

/**
 * Application settings page for the Codex AI terminal.
 *
 * @author Almighty-Shogun
 * @since 1.0.0
 */
class CodexConfigurable : SearchableConfigurable {
    private var codexEnabledCheckBox: JBCheckBox? = null
    private var additionalArgumentsTextArea: JBTextArea? = null
    private var resumeProjectSessionCheckBox: JBCheckBox? = null
    private var codexPathTextField: TextFieldWithBrowseButton? = null
    private var permissionModeComboBox: ComboBox<CodexPermissionMode>? = null

    override fun getId(): String = "ms.shogun.devpack.settings.ai-terminal.codex"

    override fun getDisplayName(): String = message("settings.codex.display-name")

    override fun createComponent(): JComponent {
        codexEnabledCheckBox = JBCheckBox(message("settings.ai.codex.enabled"))
        codexPathTextField = SettingsUi.executablePathTextField(
            title = message("settings.ai.codex.path.browse-title"),
            description = message("settings.ai.codex.path.browse-description")
        )
        resumeProjectSessionCheckBox = JBCheckBox(message("settings.ai.codex.resume-project-session"))
        permissionModeComboBox = ComboBox(CodexPermissionMode.entries.toTypedArray())
        additionalArgumentsTextArea = SettingsUi.wrappingTextArea(rows = 3)

        codexEnabledCheckBox?.addActionListener {
            updateEnabledStates()
        }

        return JPanel(GridBagLayout()).apply {
            border = JBUI.Borders.emptyTop(8)

            add(SettingsNotice.warning(message("settings.ai.restart-notice")), SettingsUi.fullWidthConstraints(row = 0))
            add(requireNotNull(codexEnabledCheckBox), SettingsUi.fullWidthConstraints(row = 1, topInset = 14))
            add(SettingsUi.description(message("settings.ai.codex.enabled.description")), SettingsUi.fullWidthConstraints(row = 2, topInset = 2, leftInset = 8))
            add(SettingsUi.label(message("settings.ai.codex.path")), SettingsUi.fullWidthConstraints(row = 3, topInset = 12))
            add(requireNotNull(codexPathTextField), SettingsUi.fullWidthConstraints(row = 4, topInset = 4))
            add(SettingsUi.description(message("settings.ai.codex.path.description")), SettingsUi.fullWidthConstraints(row = 5, topInset = 2))
            add(SettingsUi.sectionSeparator(message("settings.ai.codex.default-settings")), SettingsUi.fullWidthConstraints(row = 6, topInset = 16))
            add(requireNotNull(resumeProjectSessionCheckBox), SettingsUi.fullWidthConstraints(row = 7, topInset = 10))
            add(SettingsUi.description(message("settings.ai.codex.resume-project-session.default-description")), SettingsUi.fullWidthConstraints(row = 8, topInset = 2, leftInset = 8))
            add(SettingsUi.label(message("settings.ai.codex.permission-mode")), SettingsUi.fullWidthConstraints(row = 9, topInset = 12))
            add(requireNotNull(permissionModeComboBox), SettingsUi.fullWidthConstraints(row = 10, topInset = 4))
            add(SettingsUi.description(message("settings.ai.codex.permission-mode.description")), SettingsUi.fullWidthConstraints(row = 11, topInset = 2))
            add(SettingsUi.label(message("settings.ai.codex.additional-arguments")), SettingsUi.fullWidthConstraints(row = 12, topInset = 12))
            add(SettingsUi.verticalScrollPane(requireNotNull(additionalArgumentsTextArea)), SettingsUi.fullWidthConstraints(row = 13, topInset = 4))
            add(SettingsUi.description(message("settings.ai.codex.additional-arguments.default-description")), SettingsUi.fullWidthConstraints(row = 14, topInset = 2))
            add(JPanel(), SettingsUi.fillerConstraints())
        }
    }

    override fun isModified(): Boolean {
        val settings = ShogunDevPackSettings.instance

        return codexEnabledCheckBox?.isSelected != settings.codexEnabled
            || SettingsUi.normalizedPath(codexPathTextField) != settings.codexPath
            || resumeProjectSessionCheckBox?.isSelected != settings.codexResumeProjectSession
            || selectedPermissionMode() != CodexPermissionMode.from(settings.codexPermissionMode)
            || SettingsUi.normalizedText(additionalArgumentsTextArea) != settings.codexAdditionalArguments
    }

    override fun apply() {
        val settings = ShogunDevPackSettings.instance
        val restartRequired = settings.codexEnabled != (codexEnabledCheckBox?.isSelected == true)

        settings.codexEnabled = codexEnabledCheckBox?.isSelected == true
        settings.codexPath = SettingsUi.normalizedPath(codexPathTextField)
        settings.codexResumeProjectSession = resumeProjectSessionCheckBox?.isSelected == true
        settings.codexPermissionMode = selectedPermissionMode().name
        settings.codexAdditionalArguments = SettingsUi.normalizedText(additionalArgumentsTextArea)

        if (restartRequired) {
            SettingsUi.promptRestart()
        }
    }

    override fun reset() {
        val settings = ShogunDevPackSettings.instance

        codexEnabledCheckBox?.isSelected = settings.codexEnabled
        codexPathTextField?.text = settings.codexPath.orEmpty()
        resumeProjectSessionCheckBox?.isSelected = settings.codexResumeProjectSession
        permissionModeComboBox?.selectedItem = CodexPermissionMode.from(settings.codexPermissionMode)
        additionalArgumentsTextArea?.text = settings.codexAdditionalArguments.orEmpty()

        updateEnabledStates()
    }

    override fun disposeUIResources() {
        additionalArgumentsTextArea = null
        resumeProjectSessionCheckBox = null
        permissionModeComboBox = null
        codexPathTextField = null
        codexEnabledCheckBox = null
    }

    /**
     * Refreshes enabled states for all Codex settings fields.
     *
     * @author Almighty-Shogun
     * @since 1.0.0
     */
    private fun updateEnabledStates() {
        val enabled = codexEnabledCheckBox?.isSelected == true

        codexPathTextField?.isEnabled = enabled
        resumeProjectSessionCheckBox?.isEnabled = enabled
        permissionModeComboBox?.isEnabled = enabled
        additionalArgumentsTextArea?.isEnabled = enabled
    }

    /**
     * Returns the selected Codex permission mode.
     *
     * @return Selected permission mode, or workspace-write when unset.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    private fun selectedPermissionMode(): CodexPermissionMode =
        permissionModeComboBox?.selectedItem as? CodexPermissionMode ?: CodexPermissionMode.WORKSPACE_WRITE

}
