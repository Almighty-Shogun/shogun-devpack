package ms.shogun.devpack.settings.ai.claude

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
import ms.shogun.devpack.ai.claude.ClaudePermissionMode
import ms.shogun.devpack.settings.ShogunDevPackSettings

/**
 * Application settings page for the Claude AI terminal.
 *
 * @author Almighty-Shogun
 * @since 1.0.0
 */
class ClaudeConfigurable : SearchableConfigurable {
    private var claudeEnabledCheckBox: JBCheckBox? = null
    private var additionalArgumentsTextArea: JBTextArea? = null
    private var resumeProjectSessionCheckBox: JBCheckBox? = null
    private var claudePathTextField: TextFieldWithBrowseButton? = null
    private var permissionModeComboBox: ComboBox<ClaudePermissionMode>? = null

    override fun getId(): String = "ms.shogun.devpack.settings.ai-terminal.claude"

    override fun getDisplayName(): String = message("settings.claude.display-name")

    override fun createComponent(): JComponent {
        claudeEnabledCheckBox = JBCheckBox(message("settings.ai.claude.enabled"))
        claudePathTextField = SettingsUi.executablePathTextField(
            title = message("settings.ai.claude.path.browse-title"),
            description = message("settings.ai.claude.path.browse-description")
        )
        resumeProjectSessionCheckBox = JBCheckBox(message("settings.ai.claude.resume-project-session"))
        permissionModeComboBox = ComboBox(ClaudePermissionMode.entries.toTypedArray())
        additionalArgumentsTextArea = SettingsUi.wrappingTextArea(rows = 3)

        claudeEnabledCheckBox?.addActionListener {
            updateEnabledStates()
        }

        return JPanel(GridBagLayout()).apply {
            border = JBUI.Borders.emptyTop(8)

            add(SettingsNotice.warning(message("settings.ai.restart-notice")), SettingsUi.fullWidthConstraints(row = 0))
            add(requireNotNull(claudeEnabledCheckBox), SettingsUi.fullWidthConstraints(row = 1, topInset = 14))
            add(SettingsUi.description(message("settings.ai.claude.enabled.description")), SettingsUi.fullWidthConstraints(row = 2, topInset = 2, leftInset = 8))
            add(SettingsUi.label(message("settings.ai.claude.path")), SettingsUi.fullWidthConstraints(row = 3, topInset = 12))
            add(requireNotNull(claudePathTextField), SettingsUi.fullWidthConstraints(row = 4, topInset = 4))
            add(SettingsUi.description(message("settings.ai.claude.path.description")), SettingsUi.fullWidthConstraints(row = 5, topInset = 2))
            add(SettingsUi.sectionSeparator(message("settings.ai.claude.default-settings")), SettingsUi.fullWidthConstraints(row = 6, topInset = 16))
            add(requireNotNull(resumeProjectSessionCheckBox), SettingsUi.fullWidthConstraints(row = 7, topInset = 10))
            add(SettingsUi.description(message("settings.ai.claude.resume-project-session.default-description")), SettingsUi.fullWidthConstraints(row = 8, topInset = 2, leftInset = 8))
            add(SettingsUi.label(message("settings.ai.claude.permission-mode")), SettingsUi.fullWidthConstraints(row = 9, topInset = 12))
            add(requireNotNull(permissionModeComboBox), SettingsUi.fullWidthConstraints(row = 10, topInset = 4))
            add(SettingsUi.description(message("settings.ai.claude.permission-mode.description")), SettingsUi.fullWidthConstraints(row = 11, topInset = 2))
            add(SettingsUi.label(message("settings.ai.claude.additional-arguments")), SettingsUi.fullWidthConstraints(row = 12, topInset = 12))
            add(SettingsUi.verticalScrollPane(requireNotNull(additionalArgumentsTextArea)), SettingsUi.fullWidthConstraints(row = 13, topInset = 4))
            add(SettingsUi.description(message("settings.ai.claude.additional-arguments.default-description")), SettingsUi.fullWidthConstraints(row = 14, topInset = 2))
            add(JPanel(), SettingsUi.fillerConstraints())
        }
    }

    override fun isModified(): Boolean {
        val settings = ShogunDevPackSettings.instance

        return claudeEnabledCheckBox?.isSelected != settings.claudeEnabled
            || SettingsUi.normalizedPath(claudePathTextField) != settings.claudePath
            || resumeProjectSessionCheckBox?.isSelected != settings.claudeResumeProjectSession
            || selectedPermissionMode() != ClaudePermissionMode.from(settings.claudePermissionMode)
            || SettingsUi.normalizedText(additionalArgumentsTextArea) != settings.claudeAdditionalArguments
    }

    override fun apply() {
        val settings = ShogunDevPackSettings.instance
        val restartRequired = settings.claudeEnabled != (claudeEnabledCheckBox?.isSelected == true)

        settings.claudeEnabled = claudeEnabledCheckBox?.isSelected == true
        settings.claudePath = SettingsUi.normalizedPath(claudePathTextField)
        settings.claudeResumeProjectSession = resumeProjectSessionCheckBox?.isSelected == true
        settings.claudePermissionMode = selectedPermissionMode().name
        settings.claudeAdditionalArguments = SettingsUi.normalizedText(additionalArgumentsTextArea)

        if (restartRequired) {
            SettingsUi.promptRestart()
        }
    }

    override fun reset() {
        val settings = ShogunDevPackSettings.instance

        claudeEnabledCheckBox?.isSelected = settings.claudeEnabled
        claudePathTextField?.text = settings.claudePath.orEmpty()
        resumeProjectSessionCheckBox?.isSelected = settings.claudeResumeProjectSession
        permissionModeComboBox?.selectedItem = ClaudePermissionMode.from(settings.claudePermissionMode)
        additionalArgumentsTextArea?.text = settings.claudeAdditionalArguments.orEmpty()

        updateEnabledStates()
    }

    override fun disposeUIResources() {
        additionalArgumentsTextArea = null
        resumeProjectSessionCheckBox = null
        permissionModeComboBox = null
        claudePathTextField = null
        claudeEnabledCheckBox = null
    }

    /**
     * Refreshes enabled states for all Claude settings fields.
     *
     * @author Almighty-Shogun
     * @since 1.0.0
     */
    private fun updateEnabledStates() {
        val enabled = claudeEnabledCheckBox?.isSelected == true

        claudePathTextField?.isEnabled = enabled
        resumeProjectSessionCheckBox?.isEnabled = enabled
        permissionModeComboBox?.isEnabled = enabled
        additionalArgumentsTextArea?.isEnabled = enabled
    }

    /**
     * Returns the selected Claude permission mode.
     *
     * @return Selected permission mode, or accept-edits when unset.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    private fun selectedPermissionMode(): ClaudePermissionMode =
        permissionModeComboBox?.selectedItem as? ClaudePermissionMode ?: ClaudePermissionMode.ACCEPT_EDITS

}
