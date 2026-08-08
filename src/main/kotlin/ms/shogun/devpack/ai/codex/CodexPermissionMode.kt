package ms.shogun.devpack.ai.codex

import ms.shogun.devpack.ShogunBundle.message

/**
 * Codex CLI permission modes exposed in settings.
 *
 * @property arguments Command-line arguments used for this permission mode.
 * @property labelKey Resource bundle key used for display text.
 *
 * @author Almighty-Shogun
 * @since Unreleased
 */
enum class CodexPermissionMode(val arguments: List<String>, private val labelKey: String) {
    CODEX_DEFAULT(
        arguments = emptyList(),
        labelKey = "settings.ai.codex.permission-mode.default"
    ),
    READ_ONLY(
        arguments = listOf("--sandbox", "read-only", "--ask-for-approval", "untrusted"),
        labelKey = "settings.ai.codex.permission-mode.read-only"
    ),
    WORKSPACE_WRITE(
        arguments = listOf("--sandbox", "workspace-write", "--ask-for-approval", "on-request"),
        labelKey = "settings.ai.codex.permission-mode.workspace-write"
    ),
    WORKSPACE_WRITE_NO_APPROVALS(
        arguments = listOf("--sandbox", "workspace-write", "--ask-for-approval", "never"),
        labelKey = "settings.ai.codex.permission-mode.workspace-write-no-approvals"
    ),
    DANGER_FULL_ACCESS(
        arguments = listOf("--dangerously-bypass-approvals-and-sandbox"),
        labelKey = "settings.ai.codex.permission-mode.danger-full-access"
    );

    override fun toString(): String = message(labelKey)

    companion object {
        /**
         * Resolves a persisted permission mode with a safe fallback.
         *
         * @param value Persisted enum name.
         *
         * @return Matching permission mode, or workspace write when unknown.
         *
         * @author Almighty-Shogun
         * @since Unreleased
         */
        fun from(value: String?): CodexPermissionMode = entries.firstOrNull { mode ->
            mode.name == value
        } ?: WORKSPACE_WRITE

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
        fun fromProject(value: String?, allowProjectWorkWithoutApproval: Boolean): CodexPermissionMode = entries.firstOrNull { mode ->
            mode.name == value
        } ?: if (allowProjectWorkWithoutApproval) {
            WORKSPACE_WRITE
        } else {
            CODEX_DEFAULT
        }
    }
}
