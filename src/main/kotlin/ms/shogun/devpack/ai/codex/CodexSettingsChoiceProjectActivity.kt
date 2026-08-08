package ms.shogun.devpack.ai.codex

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
import ms.shogun.devpack.settings.ai.codex.CodexProjectConfigurable

/**
 * Prompts projects to choose Codex application defaults or project-level overrides.
 *
 * @author Almighty-Shogun
 * @since Unreleased
 */
class CodexSettingsChoiceProjectActivity : ProjectActivity {
    override suspend fun execute(project: Project) {
        if (!ShogunDevPackSettings.instance.codexEnabled) {
            return
        }

        val projectSettings = ShogunDevPackProjectSettings.getInstance(project)

        if (projectSettings.codexSettingsChoiceMade) {
            return
        }

        val notification = NotificationGroupManager.getInstance()
            .getNotificationGroup(message("notification.group.id"))
            .createNotification(
                message("notification.title", message("settings.codex.display-name")),
                message("settings.ai.codex.settings-choice.message"),
                NotificationType.INFORMATION
            )
            .setIcon(PluginIcons.brandingSmall)

        notification.addAction(
            NotificationAction.createSimpleExpiring(message("settings.ai.codex.settings-choice.default")) {
                projectSettings.codexUseApplicationSettings = true
            }
        )

        notification.addAction(
            NotificationAction.createSimpleExpiring(message("settings.ai.codex.settings-choice.configure")) {
                projectSettings.codexUseApplicationSettings = false
                ShowSettingsUtil.getInstance().showSettingsDialog(project, CodexProjectConfigurable::class.java)
            }
        )

        notification.notify(project)
    }
}
