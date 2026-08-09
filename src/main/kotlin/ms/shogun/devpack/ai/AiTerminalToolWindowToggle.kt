package ms.shogun.devpack.ai

import java.util.Collections
import java.util.WeakHashMap

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowManager

import ms.shogun.devpack.utils.hasFocusInside
import ms.shogun.devpack.settings.ShogunDevPackSettings
import ms.shogun.devpack.projectView.ProjectViewToolWindow

/**
 * Toggles AI terminal tool windows from actions and terminal-owned shortcuts.
 *
 * @author Almighty-Shogun
 * @since Unreleased
 */
internal object AiTerminalToolWindowToggle {
    private val hiddenProjectViewToolWindows = Collections.synchronizedMap(WeakHashMap<Project, MutableSet<String>>())

    /**
     * Toggles the AI tool window between focused and hidden states.
     *
     * @param project Current IntelliJ project.
     * @param definition AI terminal metadata used to find the target tool window.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    fun toggle(project: Project, definition: AiTerminalDefinition) {
        if (!definition.isEnabled()) {
            return
        }

        val toolWindow = ToolWindowManager.getInstance(project).getToolWindow(definition.toolWindowId) ?: return

        if (toolWindow.isVisible && isActiveToolWindow(toolWindow)) {
            toolWindow.hide(null)
            showProjectView(project, definition)
        } else {
            hideProjectView(project, definition)
            toolWindow.activate(null, true)
        }
    }

    /**
     * Checks whether the target tool window is active or currently owns keyboard focus.
     *
     * @param toolWindow AI terminal tool window.
     *
     * @return Whether toggling should close the visible tool window.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    private fun isActiveToolWindow(toolWindow: ToolWindow): Boolean = toolWindow.isActive || hasFocusInside(toolWindow.component)

    /**
     * Hides the Project View when the corresponding miscellaneous setting is enabled.
     *
     * @param project Current IntelliJ project.
     * @param definition AI terminal metadata used to track which terminal hid the Project View.
     *
     * @author Almighty-Shogun
     * @since 1.1.0
     */
    private fun hideProjectView(project: Project, definition: AiTerminalDefinition): Boolean {
        if (!ShogunDevPackSettings.instance.autoHideProjectViewOnAiToggle) {
            return false
        }

        val hidden = ProjectViewToolWindow.hideIfVisible(project)

        if (hidden || hiddenProjectViewToolWindows.containsKey(project)) {
            hiddenProjectViewToolWindows
                .getOrPut(project) {
                    mutableSetOf()
                }
                .add(definition.toolWindowId)
        }

        return hidden
    }

    /**
     * Shows the Project View when the corresponding miscellaneous setting is enabled.
     *
     * @param project Current IntelliJ project.
     * @param definition AI terminal metadata used to track which terminal hid the Project View.
     *
     * @author Almighty-Shogun
     * @since 1.4.0
     */
    private fun showProjectView(project: Project, definition: AiTerminalDefinition) {
        if (!ShogunDevPackSettings.instance.autoHideProjectViewOnAiToggle) {
            return
        }

        val toolWindowIds = hiddenProjectViewToolWindows[project] ?: return

        toolWindowIds.remove(definition.toolWindowId)

        if (!hasVisibleToolWindow(project, toolWindowIds)) {
            ProjectViewToolWindow.showIfHidden(project)
            hiddenProjectViewToolWindows.remove(project)

            return
        }

        if (toolWindowIds.isEmpty()) {
            hiddenProjectViewToolWindows.remove(project)
        }
    }

    /**
     * Checks whether one of the AI terminals that hid Project View is still visible.
     *
     * @param project Current IntelliJ project.
     * @param toolWindowIds AI terminal tool-window ids that participated in hiding Project View.
     *
     * @return Whether at least one tracked AI terminal is still visible.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    private fun hasVisibleToolWindow(project: Project, toolWindowIds: Set<String>): Boolean {
        val toolWindowManager = ToolWindowManager.getInstance(project)

        return toolWindowIds.any { toolWindowId ->
            toolWindowManager.getToolWindow(toolWindowId)?.isVisible == true
        }
    }
}
