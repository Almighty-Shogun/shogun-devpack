package ms.shogun.devpack.ai

import ms.shogun.devpack.ai.codex.CodexTerminalDefinition
import ms.shogun.devpack.ai.claude.ClaudeTerminalDefinition

/**
 * Shared registry for AI terminal integrations that expose tool-window shortcuts.
 *
 * @author Almighty-Shogun
 * @since 1.4.1
 */
internal object AiTerminalDefinitions {
    val all: List<AiTerminalDefinition> = listOf(
        CodexTerminalDefinition,
        ClaudeTerminalDefinition
    )
}
