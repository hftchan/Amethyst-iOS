/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * SDLVideo maps windows, displays and the OpenGL context onto Amethyst's single GLFW window.
 *
 * Amethyst owns exactly one drawable. Minecraft's RenderPearl backend also creates hidden
 * utility/test windows and contexts to probe GL support; those are aliased to the real
 * window/context (SDL_GL_CreateContext always returns the real context handle and
 * SDL_GL_DestroyContext never destroys it).
 */
package org.lwjgl.sdl;

import java.nio.IntBuffer;

import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.FunctionProvider;
import org.lwjgl.system.MemoryUtil;

public final class SDLVideo {
    private SDLVideo() { }

    // ---- windows ----------------------------------------------------------------------------

    public static long SDL_CreateWindow(CharSequence title, int w, int h, long flags) {
        if ((flags & SDLBridge.WINDOW_HIDDEN) != 0L) {
            // Probe / utility window: never gets its own drawable.
            return SDLBridge.newFakeWindow();
        }
        return SDLBridge.ensureRealWindow(title);
    }

    public static void SDL_DestroyWindow(long window) {
        // The real window lives for the whole session; fake windows own nothing.
        synchronized (SDLBridge.LOCK) { SDLBridge.FAKE_WINDOWS.remove(window); }
    }

    public static long SDL_GetWindowFlags(long window) {
        long f = SDLBridge.WINDOW_OPENGL | SDLBridge.WINDOW_RESIZABLE | SDLBridge.WINDOW_INPUT_FOCUS
            | SDLBridge.WINDOW_MOUSE_FOCUS | SDLBridge.WINDOW_HIGH_PIXEL_DENSITY;
        if (SDLBridge.isFake(window)) f |= SDLBridge.WINDOW_HIDDEN;
        return f;
    }

    public static boolean SDL_SetWindowTitle(long window, CharSequence title) {
        if (SDLBridge.realWindow != 0L && title != null) GLFW.glfwSetWindowTitle(SDLBridge.realWindow, title);
        return true;
    }

    public static boolean SDL_SetWindowIcon(long window, SDL_Surface icon) { return true; }
    public static boolean SDL_SetWindowBordered(long window, boolean bordered) { return true; }
    public static boolean SDL_SetWindowFullscreen(long window, boolean fullscreen) { return true; }
    public static boolean SDL_SetWindowFullscreenMode(long window, SDL_DisplayMode mode) { return true; }
    public static SDL_DisplayMode SDL_GetWindowFullscreenMode(long window) { return null; }
    public static boolean SDL_RestoreWindow(long window) { return true; }
    public static boolean SDL_SyncWindow(long window) { return true; }
    public static boolean SDL_SetWindowMinimumSize(long window, int w, int h) { return true; }
    public static boolean SDL_SetWindowMaximumSize(long window, int w, int h) { return true; }
    public static boolean SDL_SetWindowMouseGrab(long window, boolean grabbed) { return true; }
    public static boolean SDL_SetWindowPosition(long window, int x, int y) { return true; }
    // The drawable always fills the iOS screen; requested sizes are ignored like in the GLFW shim.
    public static boolean SDL_SetWindowSize(long window, int w, int h) { return true; }
    public static float SDL_GetWindowPixelDensity(long window) { return 1.0f; }

    public static boolean SDL_GetWindowPosition(long window, IntBuffer x, IntBuffer y) {
        if (x != null && x.remaining() > 0) x.put(x.position(), 0);
        if (y != null && y.remaining() > 0) y.put(y.position(), 0);
        return true;
    }

    public static boolean SDL_GetWindowSizeInPixels(long window, IntBuffer w, IntBuffer h) {
        if (w != null && w.remaining() > 0) w.put(w.position(), Math.max(GLFW.mGLFWWindowWidth, 1));
        if (h != null && h.remaining() > 0) h.put(h.position(), Math.max(GLFW.mGLFWWindowHeight, 1));
        return true;
    }

    public static boolean SDL_GetWindowSize(long window, IntBuffer w, IntBuffer h) {
        return SDL_GetWindowSizeInPixels(window, w, h);
    }

    // ---- displays ---------------------------------------------------------------------------

    public static IntBuffer SDL_GetDisplays() {
        IntBuffer b = MemoryUtil.memAllocInt(2);
        b.put(0, SDLBridge.DISPLAY_ID);
        b.put(1, 0);
        b.limit(1);
        return b;
    }

    public static int SDL_GetPrimaryDisplay() { return SDLBridge.DISPLAY_ID; }
    public static int SDL_GetDisplayForWindow(long window) { return SDLBridge.DISPLAY_ID; }
    public static String SDL_GetDisplayName(int displayID) { return "iPhone Display"; }
    public static String SDL_GetCurrentVideoDriver() { return "uikit"; }

    public static boolean SDL_GetDisplayBounds(int displayID, SDL_Rect rect) {
        rect.x = 0; rect.y = 0;
        rect.w = Math.max(GLFW.mGLFWWindowWidth, 1);
        rect.h = Math.max(GLFW.mGLFWWindowHeight, 1);
        return true;
    }

    public static SDL_DisplayMode SDL_GetCurrentDisplayMode(int displayID) {
        SDL_DisplayMode m = new SDL_DisplayMode();
        SDLBridge.currentMode(m);
        return m;
    }

    public static SDL_DisplayMode SDL_GetDesktopDisplayMode(int displayID) { return SDL_GetCurrentDisplayMode(displayID); }

    public static PointerBuffer SDL_GetFullscreenDisplayModes(int displayID) {
        SDL_DisplayMode m = new SDL_DisplayMode();
        SDLBridge.currentMode(m);
        long token = SDL_DisplayMode.register(m);
        PointerBuffer pb = MemoryUtil.memAllocPointer(2);
        pb.put(0, token);
        pb.put(1, 0L);
        pb.limit(1);
        return pb;
    }

    public static boolean SDL_GetClosestFullscreenDisplayMode(int displayID, int w, int h, float refreshRate, boolean includeHighDensity, SDL_DisplayMode closest) {
        SDLBridge.currentMode(closest);
        return true;
    }

    // ---- OpenGL -----------------------------------------------------------------------------

    public static boolean SDL_GL_LoadLibrary(CharSequence path) { return true; }
    public static void SDL_GL_UnloadLibrary() { }

    public static boolean SDL_GL_SetAttribute(int attr, int value) {
        synchronized (SDLBridge.LOCK) { SDLBridge.GL_ATTRS.put(attr, value); }
        return true;
    }

    public static boolean SDL_GL_GetAttribute(int attr, IntBuffer value) {
        int v;
        synchronized (SDLBridge.LOCK) {
            Integer stored = SDLBridge.GL_ATTRS.get(attr);
            // 17 = CONTEXT_MAJOR_VERSION, 18 = CONTEXT_MINOR_VERSION
            v = stored != null ? stored.intValue() : (attr == 17 || attr == 18 ? 3 : 0);
        }
        if (value != null && value.remaining() > 0) value.put(value.position(), v);
        return true;
    }

    public static long SDL_GL_GetProcAddress(CharSequence procName) {
        FunctionProvider fp = GL.getFunctionProvider();
        return fp == null ? 0L : fp.getFunctionAddress(procName);
    }

    /** Always returns the single real context; hidden/test windows share it. */
    public static long SDL_GL_CreateContext(long window) {
        return SDLBridge.ensureRealWindow(null);
    }

    public static boolean SDL_GL_DestroyContext(long context) { return true; }

    public static boolean SDL_GL_MakeCurrent(long window, long context) {
        if (context != 0L) GLFW.glfwMakeContextCurrent(SDLBridge.ensureRealWindow(null));
        return true;
    }

    public static long SDL_GL_GetCurrentContext() { return GLFW.glfwGetCurrentContext(); }
    public static long SDL_GL_GetCurrentWindow() { return SDLBridge.realWindow; }

    public static boolean SDL_GL_SetSwapInterval(int interval) {
        GLFW.glfwSwapInterval(interval);
        return true;
    }

    public static boolean SDL_GL_SwapWindow(long window) {
        GLFW.glfwSwapBuffers(SDLBridge.ensureRealWindow(null));
        return true;
    }
}
