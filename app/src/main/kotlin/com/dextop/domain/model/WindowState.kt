package com.dextop.domain.model

/**
 * Represents the state of a desktop window.
 */
enum class WindowState {
    /**
     * Window is in normal state, user can interact with it.
     */
    NORMAL,

    /**
     * Window is minimized (hidden but still exists).
     */
    MINIMIZED,

    /**
     * Window is maximized (fills the entire screen except taskbar).
     */
    MAXIMIZED,

    /**
     * Window is in the process of being closed.
     */
    CLOSING
}
