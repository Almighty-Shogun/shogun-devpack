package ms.shogun.devpack.projectView

import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowManager

/**
 * Shared helpers for interacting with the Project View tool window.
 *
 * @author Almighty-Shogun
 * @since 1.1.0
 */
object ProjectViewToolWindow {
    private const val PROJECT_TOOL_WINDOW_ID = "Project"

    /**
     * Hides the Project View tool window when it is currently visible.
     *
     * @param project Current IntelliJ project.
     *
     * @return `true` when the Project View was visible and hidden.
     *
     * @author Almighty-Shogun
     * @since 1.1.0
     */
    fun hideIfVisible(project: Project): Boolean {
        val toolWindow = ToolWindowManager
            .getInstance(project)
            .getToolWindow(PROJECT_TOOL_WINDOW_ID)
            ?: return false

        if (!toolWindow.isVisible) {
            return false
        }

        toolWindow.hide()

        return true
    }

    /**
     * Shows the Project View tool window when it is currently hidden.
     *
     * @param project Current IntelliJ project.
     *
     * @return `true` when the Project View was hidden and shown.
     *
     * @author Almighty-Shogun
     * @since Unreleased
     */
    fun showIfHidden(project: Project): Boolean {
        val toolWindow = ToolWindowManager
            .getInstance(project)
            .getToolWindow(PROJECT_TOOL_WINDOW_ID)
            ?: return false

        if (toolWindow.isVisible) {
            return false
        }

        toolWindow.show()

        return true
    }
}
