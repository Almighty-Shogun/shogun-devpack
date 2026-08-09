package ms.shogun.devpack.ai.codex

import java.awt.event.KeyEvent

import com.intellij.openapi.project.Project
import com.intellij.util.execution.ParametersListUtil

import ms.shogun.devpack.ai.AiTerminalDefinition
import ms.shogun.devpack.ai.AiTerminalShellCommand
import ms.shogun.devpack.settings.ShogunDevPackSettings
import ms.shogun.devpack.settings.ShogunDevPackProjectSettings

/**
 * Codex CLI terminal integration metadata and startup command builder.
 *
 * @author Almighty-Shogun
 * @since 1.0.0
 */
object CodexTerminalDefinition : AiTerminalDefinition {
    override val command = "codex"
    override val toolWindowId = "Codex"
    override val emptyTextMessageKey = "ai.codex.empty-text"
    override val closeSessionMessageKey = "ai.codex.close-session"
    override val toggleKeyCode = KeyEvent.VK_NUMPAD1
    override val toggleKeyCharacter = '1'

    override fun isEnabled(): Boolean = ShogunDevPackSettings.instance.codexEnabled

    override fun resolvedCommand(): String = ShogunDevPackSettings.instance.codexPath ?: command

    override fun startupCommand(project: Project): List<String> {
        val executable = resolvedCommand()
        val startupSettings = startupSettings(project)
        val startupArguments = startupArguments(startupSettings)

        if (startupSettings.resumeProjectSession) {
            return AiTerminalShellCommand.fallbackStartupCommand(
                resumeCommand = listOf(executable, "resume", "--last") + startupArguments,
                freshCommand = listOf(executable) + startupArguments,
            )
        }

        return listOf(executable) + startupArguments
    }

    override fun startupArguments(projectSettings: ShogunDevPackProjectSettings): List<String> = startupArguments(
        CodexStartupSettings(
            resumeProjectSession = projectSettings.codexResumeProjectSession,
            permissionMode = CodexPermissionMode.fromProject(
                value = projectSettings.codexPermissionMode,
                allowProjectWorkWithoutApproval = projectSettings.codexAllowProjectWorkWithoutApproval,
            ),
            additionalArguments = projectSettings.codexAdditionalArguments,
        )
    )

    private fun startupArguments(settings: CodexStartupSettings): List<String> {
        val arguments = mutableListOf<String>()

        arguments += settings.permissionMode.arguments
        arguments += ParametersListUtil.parse(settings.additionalArguments.orEmpty())

        return arguments
    }

    private fun startupSettings(project: Project): CodexStartupSettings {
        val applicationSettings = ShogunDevPackSettings.instance
        val projectSettings = ShogunDevPackProjectSettings.getInstance(project)

        if (projectSettings.codexUseApplicationSettings) {
            return CodexStartupSettings(
                resumeProjectSession = applicationSettings.codexResumeProjectSession,
                permissionMode = CodexPermissionMode.from(applicationSettings.codexPermissionMode),
                additionalArguments = applicationSettings.codexAdditionalArguments,
            )
        }

        return CodexStartupSettings(
            resumeProjectSession = projectSettings.codexResumeProjectSession,
            permissionMode = CodexPermissionMode.fromProject(
                value = projectSettings.codexPermissionMode,
                allowProjectWorkWithoutApproval = projectSettings.codexAllowProjectWorkWithoutApproval,
            ),
            additionalArguments = projectSettings.codexAdditionalArguments,
        )
    }

    private data class CodexStartupSettings(
        val resumeProjectSession: Boolean,
        val permissionMode: CodexPermissionMode,
        val additionalArguments: String?
    )
}
