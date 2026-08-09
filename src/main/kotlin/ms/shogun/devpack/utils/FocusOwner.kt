package ms.shogun.devpack.utils

import java.awt.Component
import java.awt.KeyboardFocusManager

import javax.swing.SwingUtilities

/**
 * Checks whether keyboard focus is currently inside a component hierarchy.
 *
 * @param component Root component to inspect.
 *
 * @return Whether the current focus owner is the component or one of its children.
 *
 * @author Almighty-Shogun
 * @since Unreleased
 */
fun hasFocusInside(component: Component): Boolean {
    val focusOwner = KeyboardFocusManager
        .getCurrentKeyboardFocusManager()
        .focusOwner
        ?: return false

    return focusOwner === component || SwingUtilities.isDescendingFrom(focusOwner, component)
}
