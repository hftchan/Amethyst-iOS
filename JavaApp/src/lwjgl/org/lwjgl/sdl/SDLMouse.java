/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import java.nio.FloatBuffer;
import org.lwjgl.glfw.GLFW;

public final class SDLMouse {
    private SDLMouse() { }

    private static int state(FloatBuffer x, FloatBuffer y) {
        if (x != null && x.remaining() > 0) x.put(x.position(), SDLBridge.mouseX);
        if (y != null && y.remaining() > 0) y.put(y.position(), SDLBridge.mouseY);
        return SDLBridge.mouseButtons;
    }
    public static int SDL_GetMouseState(FloatBuffer x, FloatBuffer y) { return state(x, y); }
    public static int SDL_GetGlobalMouseState(FloatBuffer x, FloatBuffer y) { return state(x, y); }
    public static int SDL_GetRelativeMouseState(FloatBuffer x, FloatBuffer y) { return state(x, y); }

    public static long SDL_CreateSystemCursor(int id) { return 1L; }
    public static long SDL_GetDefaultCursor() { return 1L; }
    public static long SDL_GetCursor() { return 1L; }
    public static boolean SDL_SetCursor(long cursor) { return true; }
    public static void SDL_DestroyCursor(long cursor) { }
    public static boolean SDL_ShowCursor() { return true; }
    public static boolean SDL_HideCursor() { return true; }

    public static boolean SDL_SetWindowRelativeMouseMode(long window, boolean enabled) {
        long w = SDLBridge.ensureRealWindow(null);
        SDLBridge.relativeMouse = enabled;
        SDLBridge.haveLastMouse = false;   // avoid a huge delta when switching modes
        GLFW.glfwSetInputMode(w, GLFW.GLFW_CURSOR, enabled ? GLFW.GLFW_CURSOR_DISABLED : GLFW.GLFW_CURSOR_NORMAL);
        return true;
    }
    public static boolean SDL_GetWindowRelativeMouseMode(long window) { return SDLBridge.relativeMouse; }

    public static void SDL_WarpMouseInWindow(long window, float x, float y) {
        long w = SDLBridge.ensureRealWindow(null);
        GLFW.glfwSetCursorPos(w, x, y);
        SDLBridge.mouseX = x; SDLBridge.mouseY = y;
        SDLBridge.lastMouseX = x; SDLBridge.lastMouseY = y; SDLBridge.haveLastMouse = true;
    }
}
