package ms.shogun.devpack.ai.claude

import com.intellij.openapi.project.Project
import com.intellij.notification.NotificationType
import com.intellij.notification.NotificationAction
import com.intellij.openapi.startup.ProjectActivity
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.notification.NotificationGroupManager

import ms.shogun.devpack.PluginIcons
import ms.shogun.devpack.ShogunBundle.message
import ms.shogun.devpack.settings.ShogunDevPackSettings
import ms.shogun.devpack.settings.ShogunDevPackProjectSettings
import ms.shogun.devpack.settings.ai.claude.ClaudeProjectConfigurable

/**
 * Prompts projects to choose Claude application defaults or project-level overrides.
 *
 * @author Almighty-Shogun
 * @since Unreleased
 */
class ClaudeSettingsChoiceProjectActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        if (!ShogunDevPackSettings.instance.claudeEnabled) {
            return
        }

        val projectSettings = ShogunDevPackProjectSettings.getInstance(project)

        if (projectSettings.claudeSettingsChoiceMade) {
            return
        }

        val notification = NotificationGroupManager.getInstance()
            .getNotificationGroup(message("notification.group.id"))
            .createNotification(
                message("notification.title", message("settings.claude.display-name")),
                message("settings.ai.claude.settings-choice.message"),
                NotificationType.INFORMATION
            )
            .setIcon(PluginIcons.brandingSmall)

        notification.addAction(
            NotificationAction.createSimpleExpiring(message("settings.ai.claude.settings-choice.default")) {
                projectSettings.claudeUseApplicationSettings = true
            }
        )

        notification.addAction(
            NotificationAction.createSimpleExpiring(message("settings.ai.claude.settings-choice.configure")) {
                projectSettings.claudeUseApplicationSettings = false
                ShowSettingsUtil.getInstance().showSettingsDialog(project, ClaudeProjectConfigurable::class.java)
            }
        )

        notification.notify(project)
    }
}
