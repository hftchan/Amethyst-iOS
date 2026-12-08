/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import org.lwjgl.glfw.GLFW;

public final class SDLClipboard {
    private SDLClipboard() { }
    public static String SDL_GetClipboardText() {
        try {
            long win = SDLBridge.ensureRealWindow(null);
            String s = GLFW.glfwGetClipboardString(win);
            return s == null ? "" : s;
        } catch (Throwable t) { return ""; }
    }
    public static boolean SDL_SetClipboardText(CharSequence text) {
        try {
            long win = SDLBridge.ensureRealWindow(null);
            GLFW.glfwSetClipboardString(win, text);
            return true;
        } catch (Throwable t) { return false; }
    }
    public static boolean SDL_HasClipboardText() { return true; }
}
