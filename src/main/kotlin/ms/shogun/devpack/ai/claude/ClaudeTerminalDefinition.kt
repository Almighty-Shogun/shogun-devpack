package ms.shogun.devpack.ai.claude

import java.awt.event.KeyEvent

import com.intellij.openapi.project.Project
import com.intellij.util.execution.ParametersListUtil

import ms.shogun.devpack.ai.AiTerminalDefinition
import ms.shogun.devpack.ai.AiTerminalShellCommand
import ms.shogun.devpack.settings.ShogunDevPackSettings
import ms.shogun.devpack.settings.ShogunDevPackProjectSettings

/**
 * Claude Code CLI terminal integration metadata and startup command builder.
 *
 * @author Almighty-Shogun
 * @since 1.0.0
 */
object ClaudeTerminalDefinition : AiTerminalDefinition {
    override val command = "claude"
    override val toolWindowId = "Claude"
    override val emptyTextMessageKey = "ai.claude.empty-text"
    override val closeSessionMessageKey = "ai.claude.close-session"
    override val toggleKeyCode = KeyEvent.VK_NUMPAD3
    override val toggleKeyCharacter = '3'

    override fun isEnabled(): Boolean = ShogunDevPackSettings.instance.claudeEnabled

    override fun resolvedCommand(): String = ShogunDevPackSettings.instance.claudePath ?: command

    override fun startupCommand(project: Project): List<String> {
        val executable = resolvedCommand()
        val startupSettings = startupSettings(project)
        val startupArguments = startupArguments(startupSettings)

        if (startupSettings.resumeProjectSession) {
            return AiTerminalShellCommand.fallbackStartupCommand(
                resumeCommand = listOf(executable, "--continue") + startupArguments,
                freshCommand = listOf(executable) + startupArguments,
            )
        }

        return listOf(executable) + startupArguments
    }

    override fun startupArguments(projectSettings: ShogunDevPackProjectSettings): List<String> = startupArguments(
        ClaudeStartupSettings(
            resumeProjectSession = projectSettings.claudeResumeProjectSession,
            permissionMode = ClaudePermissionMode.fromProject(
                value = projectSettings.claudePermissionMode,
                allowProjectWorkWithoutApproval = projectSettings.claudeAllowProjectWorkWithoutApproval,
            ),
            additionalArguments = projectSettings.claudeAdditionalArguments,
        )
    )

    private fun startupArguments(settings: ClaudeStartupSettings): List<String> {
        val arguments = mutableListOf<String>()

        arguments += settings.permissionMode.arguments
        arguments += ParametersListUtil.parse(settings.additionalArguments.orEmpty())

        return arguments
    }

    private fun startupSettings(project: Project): ClaudeStartupSettings {
        val applicationSettings = ShogunDevPackSettings.instance
        val projectSettings = ShogunDevPackProjectSettings.getInstance(project)

        if (projectSettings.claudeUseApplicationSettings) {
            return ClaudeStartupSettings(
                resumeProjectSession = applicationSettings.claudeResumeProjectSession,
                permissionMode = ClaudePermissionMode.from(applicationSettings.claudePermissionMode),
                additionalArguments = applicationSettings.claudeAdditionalArguments,
            )
        }

        return ClaudeStartupSettings(
            resumeProjectSession = projectSettings.claudeResumeProjectSession,
            permissionMode = ClaudePermissionMode.fromProject(
                value = projectSettings.claudePermissionMode,
                allowProjectWorkWithoutApproval = projectSettings.claudeAllowProjectWorkWithoutApproval,
            ),
            additionalArguments = projectSettings.claudeAdditionalArguments,
        )
    }

    private data class ClaudeStartupSettings(
        val resumeProjectSession: Boolean,
        val permissionMode: ClaudePermissionMode,
        val additionalArguments: String?
    )
}
