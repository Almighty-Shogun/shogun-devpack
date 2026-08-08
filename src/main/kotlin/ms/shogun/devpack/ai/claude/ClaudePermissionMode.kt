package ms.shogun.devpack.ai.claude

import ms.shogun.devpack.ShogunBundle.message

/**
 * Claude Code CLI permission modes exposed in settings.
 *
 * @property arguments Command-line arguments used for this permission mode.
 * @property labelKey Resource bundle key used for display text.
 *
 * @author Almighty-Shogun
 * @since Unreleased
 */
enum class ClaudePermissionMode(val arguments: List<String>, private val labelKey: String) {
    CLAUDE_DEFAULT(
        arguments = emptyList(),
        labelKey = "settings.ai.claude.permission-mode.default"
    ),
    ACCEPT_EDITS(
        arguments = listOf("--permission-mode", "acceptEdits"),
        labelKey = "settings.ai.claude.permission-mode.accept-edits"
    ),
    AUTO(
        arguments = listOf("--permission-mode", "auto"),
        labelKey = "settings.ai.claude.permission-mode.auto"
    ),
    BYPASS_PERMISSIONS(
        arguments = listOf("--permission-mode", "bypassPermissions"),
        labelKey = "settings.ai.claude.permission-mode.bypass-permissions"
    ),
    MANUAL(
        arguments = listOf("--permission-mode", "manual"),
        labelKey = "settings.ai.claude.permission-mode.manual"
    ),
    DONT_ASK(
        arguments = listOf("--permission-mode", "dontAsk"),
        labelKey = "settings.ai.claude.permission-mode.dont-ask"
    ),
    PLAN(
        arguments = listOf("--permission-mode", "plan"),
        labelKey = "settings.ai.claude.permission-mode.plan"
    );

    override fun toString(): String = message(labelKey)

    companion object {
        /**
         * Resolves a persisted permission mode with a compatibility fallback.
         *
         * @param value Persisted enum name.
         *
         * @return Matching permission mode, or accept-edits when unknown.
         *
         * @author Almighty-Shogun
         * @since Unreleased
         */
        fun from(value: String?): ClaudePermissionMode = entries.firstOrNull { mode ->
            mode.name == value
        } ?: ACCEPT_EDITS

        /**
         * Resolves a project permission mode while preserving the previous boolean setting.
         *
         * @param value Persisted enum name.
         * @param allowProjectWorkWithoutApproval Legacy boolean setting.
         *
         * @return Matching permission mode, or the legacy-equivalent mode when unset.
         *
         * @author Almighty-Shogun
         * @since Unreleased
         */
        fun fromProject(value: String?, allowProjectWorkWithoutApproval: Boolean): ClaudePermissionMode = entries.firstOrNull { mode ->
            mode.name == value
        } ?: if (allowProjectWorkWithoutApproval) {
            ACCEPT_EDITS
        } else {
            CLAUDE_DEFAULT
        }
    }
}
