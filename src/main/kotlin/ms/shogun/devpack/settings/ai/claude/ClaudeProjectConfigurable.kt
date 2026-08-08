package ms.shogun.devpack.settings.ai.claude

import java.awt.GridBagLayout

import javax.swing.JPanel
import javax.swing.JComponent

import com.intellij.util.ui.JBUI
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBTextArea
import com.intellij.ui.components.JBCheckBox

import ms.shogun.devpack.ShogunBundle.message
import ms.shogun.devpack.settings.ui.SettingsUi
import ms.shogun.devpack.ai.claude.ClaudePermissionMode
import ms.shogun.devpack.settings.BaseProjectConfigurable
import ms.shogun.devpack.settings.ShogunDevPackProjectSettings

/**
 * Project settings page for Claude behavior.
 *
 * @param project Project owning the configurable.
 *
 * @author Almighty-Shogun
 * @since 1.0.0
 */
class ClaudeProjectConfigurable(project: Project) : BaseProjectConfigurable(project) {
    private var additionalArgumentsTextArea: JBTextArea? = null
    private var resumeProjectSessionCheckBox: JBCheckBox? = null
    private var useApplicationSettingsCheckBox: JBCheckBox? = null
    private var permissionModeComboBox: ComboBox<ClaudePermissionMode>? = null

    override fun getId(): String = "ms.shogun.devpack.project.settings.claude"

    override fun getDisplayName(): String = message("settings.project.display-name")

    override fun createComponent(): JComponent {
        useApplicationSettingsCheckBox = JBCheckBox(message("settings.ai.claude.use-application-settings"))
        resumeProjectSessionCheckBox = JBCheckBox(message("settings.ai.claude.resume-project-session"))
        permissionModeComboBox = ComboBox(ClaudePermissionMode.entries.toTypedArray())
        additionalArgumentsTextArea = SettingsUi.wrappingTextArea(rows = 3)

        useApplicationSettingsCheckBox?.addActionListener {
            updateProjectSettingsEnabledState()
        }

        return JPanel(GridBagLayout()).apply {
            border = JBUI.Borders.emptyTop(8)

            add(requireNotNull(useApplicationSettingsCheckBox), SettingsUi.fullWidthConstraints(row = 0))
            add(SettingsUi.description(message("settings.ai.claude.use-application-settings.description")), SettingsUi.fullWidthConstraints(row = 1, topInset = 2, leftInset = 8))
            add(SettingsUi.sectionSeparator(message("settings.ai.claude.project-settings")), SettingsUi.fullWidthConstraints(row = 2, topInset = 16))
            add(requireNotNull(resumeProjectSessionCheckBox), SettingsUi.fullWidthConstraints(row = 3, topInset = 10))
            add(SettingsUi.description(message("settings.ai.claude.resume-project-session.description")), SettingsUi.fullWidthConstraints(row = 4, topInset = 2, leftInset = 8))
            add(SettingsUi.label(message("settings.ai.claude.permission-mode")), SettingsUi.fullWidthConstraints(row = 5, topInset = 12))
            add(requireNotNull(permissionModeComboBox), SettingsUi.fullWidthConstraints(row = 6, topInset = 4))
            add(SettingsUi.description(message("settings.ai.claude.permission-mode.project-description")), SettingsUi.fullWidthConstraints(row = 7, topInset = 2))
            add(SettingsUi.label(message("settings.ai.claude.additional-arguments")), SettingsUi.fullWidthConstraints(row = 8, topInset = 12))
            add(SettingsUi.verticalScrollPane(requireNotNull(additionalArgumentsTextArea)), SettingsUi.fullWidthConstraints(row = 9, topInset = 4))
            add(SettingsUi.description(message("settings.ai.claude.additional-arguments.description")), SettingsUi.fullWidthConstraints(row = 10, topInset = 2))
            add(JPanel(), SettingsUi.fillerConstraints())
        }
    }

    override fun isModified(): Boolean {
        val settings = ShogunDevPackProjectSettings.getInstance(project)

        return isApplicationSettingsSelectionModified(settings)
            || resumeProjectSessionCheckBox?.isSelected != settings.claudeResumeProjectSession
            || selectedPermissionMode() != selectedStoredPermissionMode(settings)
            || SettingsUi.normalizedText(additionalArgumentsTextArea) != settings.claudeAdditionalArguments
    }

    override fun apply() {
        val settings = ShogunDevPackProjectSettings.getInstance(project)

        settings.claudeUseApplicationSettings = useApplicationSettingsCheckBox?.isSelected == true
        settings.claudeResumeProjectSession = resumeProjectSessionCheckBox?.isSelected == true
        settings.claudePermissionMode = selectedPermissionMode().name
        settings.claudeAllowProjectWorkWithoutApproval = selectedPermissionMode() == ClaudePermissionMode.ACCEPT_EDITS
        settings.claudeAdditionalArguments = SettingsUi.normalizedText(additionalArgumentsTextArea)
    }

    override fun reset() {
        val settings = ShogunDevPackProjectSettings.getInstance(project)

        useApplicationSettingsCheckBox?.isSelected = settings.claudeUseApplicationSettings
        resumeProjectSessionCheckBox?.isSelected = settings.claudeResumeProjectSession
        permissionModeComboBox?.selectedItem = selectedStoredPermissionMode(settings)
        additionalArgumentsTextArea?.text = settings.claudeAdditionalArguments.orEmpty()

        updateProjectSettingsEnabledState()
    }

    override fun disposeUIResources() {
        additionalArgumentsTextArea = null
        useApplicationSettingsCheckBox = null
        resumeProjectSessionCheckBox = null
        permissionModeComboBox = null
    }

    /**
     * Refreshes project override field enabled states.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    private fun updateProjectSettingsEnabledState() {
        val enabled = useApplicationSettingsCheckBox?.isSelected != true

        permissionModeComboBox?.isEnabled = enabled
        additionalArgumentsTextArea?.isEnabled = enabled
        resumeProjectSessionCheckBox?.isEnabled = enabled
    }

    /**
     * Checks whether the application-defaults selection should be persisted.
     *
     * @param settings Project settings.
     *
     * @return `true` when the selection changed or should be marked as chosen.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    private fun isApplicationSettingsSelectionModified(settings: ShogunDevPackProjectSettings): Boolean {
        val selected = useApplicationSettingsCheckBox?.isSelected == true

        return selected != settings.claudeUseApplicationSettings || selected && !settings.claudeSettingsChoiceMade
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

    /**
     * Resolves the stored project permission mode with legacy setting fallback.
     *
     * @param settings Project settings.
     *
     * @return Stored permission mode.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    private fun selectedStoredPermissionMode(settings: ShogunDevPackProjectSettings): ClaudePermissionMode =
        ClaudePermissionMode.fromProject(
            value = settings.claudePermissionMode,
            allowProjectWorkWithoutApproval = settings.claudeAllowProjectWorkWithoutApproval,
        )
}
