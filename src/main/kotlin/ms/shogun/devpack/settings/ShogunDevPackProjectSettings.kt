package ms.shogun.devpack.settings

import com.intellij.openapi.project.Project
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.components.StoragePathMacros
import com.intellij.openapi.components.PersistentStateComponent

/**
 * Persistent project-level settings for Shogun's DevPack.
 *
 * @author Almighty-Shogun
 * @since 1.0.0
 */
@State(
    name = "ShogunDevPackProjectSettings",
    storages = [Storage(StoragePathMacros.WORKSPACE_FILE)],
)
@Service(Service.Level.PROJECT)
class ShogunDevPackProjectSettings : PersistentStateComponent<ShogunDevPackProjectSettings.State> {
    private var settingsState = State()

    var codexResumeProjectSession: Boolean
        get() = settingsState.codexResumeProjectSession
        set(value) {
            settingsState.codexResumeProjectSession = value
        }

    var codexUseApplicationSettings: Boolean
        get() = settingsState.codexUseApplicationSettings ?: !settingsState.hasLegacyCodexProjectOverrides()
        set(value) {
            settingsState.codexUseApplicationSettings = value
        }

    val codexSettingsChoiceMade: Boolean
        get() = settingsState.codexUseApplicationSettings != null || settingsState.hasLegacyCodexProjectOverrides()

    var codexPermissionMode: String?
        get() = settingsState.codexPermissionMode
        set(value) {
            settingsState.codexPermissionMode = value
        }

    var codexAllowProjectWorkWithoutApproval: Boolean
        get() = settingsState.codexAllowProjectWorkWithoutApproval
        set(value) {
            settingsState.codexAllowProjectWorkWithoutApproval = value
        }

    var codexAdditionalArguments: String?
        get() = settingsState.codexAdditionalArguments
        set(value) {
            settingsState.codexAdditionalArguments = value
        }

    var claudeResumeProjectSession: Boolean
        get() = settingsState.claudeResumeProjectSession
        set(value) {
            settingsState.claudeResumeProjectSession = value
        }

    var claudeUseApplicationSettings: Boolean
        get() = settingsState.claudeUseApplicationSettings ?: !settingsState.hasLegacyClaudeProjectOverrides()
        set(value) {
            settingsState.claudeUseApplicationSettings = value
        }

    val claudeSettingsChoiceMade: Boolean
        get() = settingsState.claudeUseApplicationSettings != null || settingsState.hasLegacyClaudeProjectOverrides()

    var claudePermissionMode: String?
        get() = settingsState.claudePermissionMode
        set(value) {
            settingsState.claudePermissionMode = value
        }

    var claudeAllowProjectWorkWithoutApproval: Boolean
        get() = settingsState.claudeAllowProjectWorkWithoutApproval
        set(value) {
            settingsState.claudeAllowProjectWorkWithoutApproval = value
        }

    var claudeAdditionalArguments: String?
        get() = settingsState.claudeAdditionalArguments
        set(value) {
            settingsState.claudeAdditionalArguments = value
        }

    override fun getState(): State = settingsState

    override fun loadState(state: State) {
        settingsState = state
    }

    /**
     * Serializable project settings values.
     *
     * @property codexUseApplicationSettings Whether Codex should use application-level startup defaults.
     * @property codexResumeProjectSession Whether Codex should resume the latest session for the project directory.
     * @property codexPermissionMode Optional project-level Codex permission mode.
     * @property codexAllowProjectWorkWithoutApproval Whether Codex should use workspace-write and on-request approvals.
     * @property codexAdditionalArguments Optional extra Codex CLI arguments for this project.
     * @property claudeUseApplicationSettings Whether Claude should use application-level startup defaults.
     * @property claudeResumeProjectSession Whether Claude should continue the latest session for the project directory.
     * @property claudePermissionMode Optional project-level Claude permission mode.
     * @property claudeAllowProjectWorkWithoutApproval Whether Claude should start in accept-edits permission mode.
     * @property claudeAdditionalArguments Optional extra Claude CLI arguments for this project.
     *
     * @author Almighty-Shogun
     * @since 1.0.0
     */
    data class State(
        var codexUseApplicationSettings: Boolean? = null,
        var codexResumeProjectSession: Boolean = true,
        var codexPermissionMode: String? = null,
        var codexAllowProjectWorkWithoutApproval: Boolean = true,
        var codexAdditionalArguments: String? = null,
        var claudeUseApplicationSettings: Boolean? = null,
        var claudeResumeProjectSession: Boolean = true,
        var claudePermissionMode: String? = null,
        var claudeAllowProjectWorkWithoutApproval: Boolean = true,
        var claudeAdditionalArguments: String? = null
    ) {
        /**
         * Checks whether legacy Codex project settings differ from their historical defaults.
         *
         * @return `true` when project-level Codex behavior should be preserved during migration.
         *
         * @author Almighty-Shogun
         * @since Unreleased
         */
        fun hasLegacyCodexProjectOverrides(): Boolean = !codexResumeProjectSession
            || !codexAllowProjectWorkWithoutApproval
            || !codexAdditionalArguments.isNullOrBlank()

        /**
         * Checks whether legacy Claude project settings differ from their historical defaults.
         *
         * @return `true` when project-level Claude behavior should be preserved during migration.
         *
         * @author Almighty-Shogun
         * @since Unreleased
         */
        fun hasLegacyClaudeProjectOverrides(): Boolean = !claudeResumeProjectSession
            || !claudeAllowProjectWorkWithoutApproval
            || !claudeAdditionalArguments.isNullOrBlank()
    }

    companion object {
        /**
         * Resolves the project settings service.
         *
         * @param project Project owning the settings.
         *
         * @return Project settings service.
         *
         * @author Almighty-Shogun
         * @since 1.0.0
         */
        fun getInstance(project: Project): ShogunDevPackProjectSettings = project.service()
    }
}
