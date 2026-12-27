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
 * Handles Ctrl+C interrupts in AI terminals without stealing copy from selected terminal text.
 *
 * @author Almighty-Shogun
 * @since 1.4.1
 */
internal object AiTerminalInterruptHandler {
    private const val INTERRUPT_CHARACTER = "\u0003"
    private const val RESTART_DELAY_MILLIS = 1000L

    /**
     * Installs a Ctrl+C handler for the lifetime of a terminal session.
     *
     * @param widget Terminal widget that should receive Ctrl+C.
     * @param sessionDisposable Disposable that removes the dispatcher when the session ends.
     * @param activeSession Resolver for the currently active AI terminal session.
     * @param interruptStarted Callback invoked on the EDT before Ctrl+C is sent to the terminal process.
     * @param restartSession Callback that replaces this terminal session.
     *
     * @author Almighty-Shogun
     * @since 1.4.1
     */
    fun install(
        widget: ShellTerminalWidget,
        sessionDisposable: Disposable,
        activeSession: () -> ShellTerminalWidget?,
        interruptStarted: () -> Unit,
        restartSession: () -> Unit
    ) {
        val component = widget.component
        val focusManager = KeyboardFocusManager.getCurrentKeyboardFocusManager()

        val dispatcher = KeyEventDispatcher { event ->
            if (!shouldInterrupt(event, widget, component, activeSession)) {
                return@KeyEventDispatcher false
            }

            if (widget.hasSelectedText()) {
                return@KeyEventDispatcher false
            }

            event.consume()
            interruptStarted()
            sendInterruptAndRestart(widget, restartSession)

            true
        }

        focusManager.addKeyEventDispatcher(dispatcher)

        Disposer.register(sessionDisposable) {
            focusManager.removeKeyEventDispatcher(dispatcher)
        }
    }

    /**
     * Checks whether a key event should be treated as an AI terminal interrupt.
     *
     * @param event Key event to inspect.
     * @param widget Terminal widget that installed the dispatcher.
     * @param component Root Swing component for the terminal.
     * @param activeSession Resolver for the currently active AI terminal session.
     *
     * @return Whether Ctrl+C should be handled by this AI terminal session.
     *
     * @author Almighty-Shogun
     * @since 1.4.1
     */
    private fun shouldInterrupt(
        event: KeyEvent,
        widget: ShellTerminalWidget,
        component: Component,
        activeSession: () -> ShellTerminalWidget?,
    ): Boolean = event.id == KeyEvent.KEY_PRESSED
        && event.keyCode == KeyEvent.VK_C
        && event.modifiersEx == KeyEvent.CTRL_DOWN_MASK
        && !event.isConsumed
        && activeSession() === widget
        && hasFocusInside(component)

    /**
     * Checks whether the terminal has selected text that should still use regular copy behavior.
     *
     * @return Whether selected terminal text exists.
     *
     * @author Almighty-Shogun
     * @since 1.4.1
     */
    private fun ShellTerminalWidget.hasSelectedText(): Boolean = !runCatching {
        selectedText
    }.getOrNull().isNullOrEmpty()

    /**
     * Sends Ctrl+C to the terminal process and then replaces the AI session.
     *
     * @param widget Terminal widget receiving the interrupt.
     * @param restartSession Callback that replaces this terminal session.
     *
     * @author Almighty-Shogun
     * @since 1.4.1
     */
    private fun sendInterruptAndRestart(widget: ShellTerminalWidget, restartSession: () -> Unit) = ApplicationManager.getApplication()
        .executeOnPooledThread {
            try {
                widget.executeWithTtyConnector { ttyConnector ->
                    if (ttyConnector.isConnected) {
                        ttyConnector.write(INTERRUPT_CHARACTER)
                    }
                }
            } catch (_: Throwable) {
                // The session restarts even when the interrupt cannot be sent.
            }

            Thread.sleep(RESTART_DELAY_MILLIS)
            restartSession()
        }
}
