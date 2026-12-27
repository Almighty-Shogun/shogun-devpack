package ms.shogun.devpack.ai

import java.awt.Component
import java.awt.event.KeyEvent
import java.awt.KeyEventDispatcher
import java.awt.KeyboardFocusManager

import com.intellij.openapi.Disposable
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.application.ApplicationManager

import org.jetbrains.plugins.terminal.ShellTerminalWidget

import ms.shogun.devpack.utils.hasFocusInside

/**
 * Forwards Escape to the active AI terminal before the IDE can treat it as editor focus navigation.
 *
 * @author Almighty-Shogun
 * @since 1.2.1
 */
internal object AiTerminalEscapeKeyForwarder {
    private const val ESCAPE_CHARACTER = "\u001B"

    /**
     * Installs an Escape key dispatcher for the lifetime of a terminal session.
     *
     * @param widget Terminal widget that should receive Escape.
     * @param sessionDisposable Disposable that removes the dispatcher when the session ends.
     * @param activeSession Resolver for the currently active AI terminal session.
     *
     * @author Almighty-Shogun
     * @since 1.2.1
     */
    fun install(widget: ShellTerminalWidget, sessionDisposable: Disposable, activeSession: () -> ShellTerminalWidget?) {
        val component = widget.component
        val focusManager = KeyboardFocusManager.getCurrentKeyboardFocusManager()

        val dispatcher = KeyEventDispatcher { event ->
            if (!shouldForward(event, widget, component, activeSession)) {
                return@KeyEventDispatcher false
            }

            event.consume()
            sendEscape(widget)

            true
        }

        focusManager.addKeyEventDispatcher(dispatcher)

        Disposer.register(sessionDisposable) {
            focusManager.removeKeyEventDispatcher(dispatcher)
        }
    }

    /**
     * Checks whether a key event should be intercepted and sent to this terminal.
     *
     * @param event Key event to inspect.
     * @param widget Terminal widget that installed the dispatcher.
     * @param component Root Swing component for the terminal.
     * @param activeSession Resolver for the currently active AI terminal session.
     *
     * @return Whether Escape should be forwarded to the terminal process.
     *
     * @author Almighty-Shogun
     * @since 1.2.1
     */
    private fun shouldForward(
        event: KeyEvent,
        widget: ShellTerminalWidget,
        component: Component,
        activeSession: () -> ShellTerminalWidget?
    ): Boolean = event.isPlainEscapePress()
        && activeSession() === widget
        && hasFocusInside(component)

    /**
     * Checks whether the event is an unmodified Escape key press.
     *
     * @return Whether the key event represents plain Escape.
     *
     * @author Almighty-Shogun
     * @since 1.2.1
     */
    private fun KeyEvent.isPlainEscapePress(): Boolean = id == KeyEvent.KEY_PRESSED
        && keyCode == KeyEvent.VK_ESCAPE
        && modifiersEx == 0
        && !isConsumed

    /**
     * Writes a raw Escape character to the terminal process outside the key event dispatch path.
     *
     * @param widget Terminal widget receiving the Escape character.
     *
     * @author Almighty-Shogun
     * @since 1.2.1
     */
    private fun sendEscape(widget: ShellTerminalWidget) = ApplicationManager.getApplication().executeOnPooledThread {
        try {
            widget.executeWithTtyConnector { ttyConnector ->
                if (ttyConnector.isConnected) {
                    ttyConnector.write(ESCAPE_CHARACTER)
                }
            }
        } catch (_: Throwable) {
            // Forwarding is best effort.
        }
    }
}
