/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * SDLBridge holds all shared state and translates GLFW callbacks (fed by Amethyst's native
 * input bridge) into SDL3 events, and SDL calls into GLFW-shim calls.
 */
package org.lwjgl.sdl;

import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWCursorPosCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallback;
import org.lwjgl.glfw.GLFWKeyCallback;
import org.lwjgl.glfw.GLFWMouseButtonCallback;
import org.lwjgl.glfw.GLFWScrollCallback;
import org.lwjgl.glfw.GLFWWindowCloseCallback;
import org.lwjgl.glfw.GLFWWindowFocusCallback;
import org.lwjgl.glfw.GLFWWindowSizeCallback;
import org.lwjgl.system.MemoryUtil;

final class SDLBridge {
    private SDLBridge() { }

    // SDL3 event type ids (SDL_events.h)
    static final int EVENT_QUIT = 0x100;
    static final int EVENT_WINDOW_RESIZED = 0x206;
    static final int EVENT_WINDOW_PIXEL_SIZE_CHANGED = 0x207;
    static final int EVENT_WINDOW_FOCUS_GAINED = 0x20E;
    static final int EVENT_WINDOW_FOCUS_LOST = 0x20F;
    static final int EVENT_WINDOW_CLOSE_REQUESTED = 0x210;
    static final int EVENT_KEY_DOWN = 0x300;
    static final int EVENT_KEY_UP = 0x301;
    static final int EVENT_TEXT_INPUT = 0x303;
    static final int EVENT_MOUSE_MOTION = 0x400;
    static final int EVENT_MOUSE_BUTTON_DOWN = 0x401;
    static final int EVENT_MOUSE_BUTTON_UP = 0x402;
    static final int EVENT_MOUSE_WHEEL = 0x403;

    // SDL_WindowFlags
    static final long WINDOW_OPENGL = 0x2L, WINDOW_HIDDEN = 0x8L, WINDOW_RESIZABLE = 0x20L,
        WINDOW_INPUT_FOCUS = 0x200L, WINDOW_MOUSE_FOCUS = 0x400L, WINDOW_HIGH_PIXEL_DENSITY = 0x2000L;

    static final int DISPLAY_ID = 1;
    static final int PIXELFORMAT_ARGB8888 = 0x16362004;

    static final Object LOCK = new Object();
    static final ArrayDeque<SDL_Event> QUEUE = new ArrayDeque<SDL_Event>();
    static final Map<Integer, Integer> GL_ATTRS = new HashMap<Integer, Integer>();
    static final Set<Long> FAKE_WINDOWS = new HashSet<Long>();
    static final long START_NS = System.nanoTime();

    static String error = "";
    static boolean glfwReady;
    static long realWindow;          // the single GLFW window Amethyst provides
    static long nextFakeWindow = 0x5D100000L;
    static boolean textInput;
    static short modState;
    static float mouseX, mouseY, lastMouseX, lastMouseY;
    static boolean haveLastMouse;
    static int mouseButtons;
    static ByteBuffer keyboardState;   // 512 bytes indexed by SDL scancode
    static boolean relativeMouse;

    // keep native callback objects alive
    private static GLFWKeyCallback keyCb;
    private static GLFWCharCallback charCb;
    private static GLFWMouseButtonCallback buttonCb;
    private static GLFWCursorPosCallback cursorCb;
    private static GLFWScrollCallback scrollCb;
    private static GLFWWindowSizeCallback sizeCb;
    private static GLFWFramebufferSizeCallback fbCb;
    private static GLFWWindowFocusCallback focusCb;
    private static GLFWWindowCloseCallback closeCb;

    static void ensureGlfw() {
        if (!glfwReady) {
            GLFW.glfwInit();
            glfwReady = true;
        }
        if (keyboardState == null) keyboardState = MemoryUtil.memCalloc(512);
    }

    /** Creates (once) the real Amethyst GLFW window and wires up event translation. */
    static long ensureRealWindow(CharSequence title) {
        synchronized (LOCK) {
            ensureGlfw();
            if (realWindow == 0L) {
                realWindow = GLFW.glfwCreateWindow(GLFW.mGLFWWindowWidth, GLFW.mGLFWWindowHeight, title == null ? "Minecraft" : title, 0L, 0L);
                installCallbacks(realWindow);
            }
            return realWindow;
        }
    }

    static boolean isFake(long window) { synchronized (LOCK) { return FAKE_WINDOWS.contains(window); } }

    static long newFakeWindow() {
        synchronized (LOCK) {
            long id = nextFakeWindow += 8;
            FAKE_WINDOWS.add(id);
            return id;
        }
    }

    /** Maps any SDL window handle onto the real GLFW window. */
    static long real(long window) {
        return realWindow != 0L ? realWindow : window;
    }

    static void push(SDL_Event e) {
        synchronized (LOCK) { QUEUE.add(e); }
    }

    private static SDL_Event ev(int type) {
        SDL_Event e = new SDL_Event();
        e.type = type;
        e.windowHandle = realWindow;
        return e;
    }

    private static void installCallbacks(long win) {
        keyCb = GLFWKeyCallback.create(new org.lwjgl.glfw.GLFWKeyCallbackI() {
            public void invoke(long w, int key, int scancode, int action, int mods) { onKey(key, action, mods); }
        });
        GLFW.glfwSetKeyCallback(win, keyCb);

        charCb = GLFWCharCallback.create(new org.lwjgl.glfw.GLFWCharCallbackI() {
            public void invoke(long w, int cp) { onChar(cp); }
        });
        GLFW.glfwSetCharCallback(win, charCb);

        buttonCb = GLFWMouseButtonCallback.create(new org.lwjgl.glfw.GLFWMouseButtonCallbackI() {
            public void invoke(long w, int button, int action, int mods) { onMouseButton(button, action, mods); }
        });
        GLFW.glfwSetMouseButtonCallback(win, buttonCb);

        cursorCb = GLFWCursorPosCallback.create(new org.lwjgl.glfw.GLFWCursorPosCallbackI() {
            public void invoke(long w, double x, double y) { onCursor((float) x, (float) y); }
        });
        GLFW.glfwSetCursorPosCallback(win, cursorCb);

        scrollCb = GLFWScrollCallback.create(new org.lwjgl.glfw.GLFWScrollCallbackI() {
            public void invoke(long w, double xo, double yo) { onScroll((float) xo, (float) yo); }
        });
        GLFW.glfwSetScrollCallback(win, scrollCb);

        sizeCb = GLFWWindowSizeCallback.create(new org.lwjgl.glfw.GLFWWindowSizeCallbackI() {
            public void invoke(long w, int width, int height) { onSize(width, height, false); }
        });
        GLFW.glfwSetWindowSizeCallback(win, sizeCb);

        fbCb = GLFWFramebufferSizeCallback.create(new org.lwjgl.glfw.GLFWFramebufferSizeCallbackI() {
            public void invoke(long w, int width, int height) { onSize(width, height, true); }
        });
        GLFW.glfwSetFramebufferSizeCallback(win, fbCb);

        focusCb = GLFWWindowFocusCallback.create(new org.lwjgl.glfw.GLFWWindowFocusCallbackI() {
            public void invoke(long w, boolean focused) { push(ev(focused ? EVENT_WINDOW_FOCUS_GAINED : EVENT_WINDOW_FOCUS_LOST)); }
        });
        GLFW.glfwSetWindowFocusCallback(win, focusCb);

        closeCb = GLFWWindowCloseCallback.create(new org.lwjgl.glfw.GLFWWindowCloseCallbackI() {
            public void invoke(long w) { push(ev(EVENT_WINDOW_CLOSE_REQUESTED)); }
        });
        GLFW.glfwSetWindowCloseCallback(win, closeCb);
    }

    // ---- GLFW -> SDL translation ----------------------------------------------------------

    static short toSdlMods(int glfwMods) {
        int m = 0;
        if ((glfwMods & 1) != 0) m |= 0x0001;   // shift -> LSHIFT
        if ((glfwMods & 2) != 0) m |= 0x0040;   // control -> LCTRL
        if ((glfwMods & 4) != 0) m |= 0x0100;   // alt -> LALT
        if ((glfwMods & 8) != 0) m |= 0x0400;   // super -> LGUI
        if ((glfwMods & 16) != 0) m |= 0x2000;  // caps lock
        if ((glfwMods & 32) != 0) m |= 0x1000;  // num lock
        return (short) m;
    }

    static void onKey(int glfwKey, int action, int mods) {
        int sc = SDLKeymap.glfwToScancode(glfwKey);
        if (sc == 0) return;
        boolean down = action != 0;
        modState = toSdlMods(mods);
        if (keyboardState != null && sc < 512) keyboardState.put(sc, (byte) (down ? 1 : 0));
        SDL_Event e = ev(down ? EVENT_KEY_DOWN : EVENT_KEY_UP);
        e.key.scancode = sc;
        e.key.key = SDLKeymap.scancodeToKeycode(sc);
        e.key.mod = modState;
        e.key.down = down;
        e.key.repeat = action == 2;
        push(e);
    }

    static void onChar(int codepoint) {
        if (!textInput || codepoint < 32 || codepoint == 127) return;
        SDL_Event e = ev(EVENT_TEXT_INPUT);
        e.text.text = new String(Character.toChars(codepoint));
        push(e);
    }

    static void onMouseButton(int glfwButton, int action, int mods) {
        int sdlButton = glfwButton == 0 ? 1 : glfwButton == 1 ? 3 : glfwButton == 2 ? 2 : glfwButton + 1;
        boolean down = action != 0;
        modState = toSdlMods(mods);
        if (down) mouseButtons |= 1 << (sdlButton - 1); else mouseButtons &= ~(1 << (sdlButton - 1));
        SDL_Event e = ev(down ? EVENT_MOUSE_BUTTON_DOWN : EVENT_MOUSE_BUTTON_UP);
        e.button.button = (byte) sdlButton;
        e.button.down = down;
        e.button.x = mouseX;
        e.button.y = mouseY;
        push(e);
    }

    static void onCursor(float x, float y) {
        float dx = haveLastMouse ? x - lastMouseX : 0f;
        float dy = haveLastMouse ? y - lastMouseY : 0f;
        lastMouseX = x; lastMouseY = y; haveLastMouse = true;
        mouseX = x; mouseY = y;
        SDL_Event e = ev(EVENT_MOUSE_MOTION);
        e.motion.x = x; e.motion.y = y; e.motion.xrel = dx; e.motion.yrel = dy;
        push(e);
    }

    static void onScroll(float xo, float yo) {
        SDL_Event e = ev(EVENT_MOUSE_WHEEL);
        e.wheel.x = xo; e.wheel.y = yo; e.wheel.mouseX = mouseX; e.wheel.mouseY = mouseY;
        push(e);
    }

    static void onSize(int w, int h, boolean pixelSize) {
        SDL_Event e = ev(pixelSize ? EVENT_WINDOW_PIXEL_SIZE_CHANGED : EVENT_WINDOW_RESIZED);
        e.window.data1 = w; e.window.data2 = h;
        push(e);
    }

    // ---- helpers ----------------------------------------------------------------------------

    static void currentMode(SDL_DisplayMode m) {
        m.displayID = DISPLAY_ID;
        m.format = PIXELFORMAT_ARGB8888;
        m.w = Math.max(GLFW.mGLFWWindowWidth, 1);
        m.h = Math.max(GLFW.mGLFWWindowHeight, 1);
        m.pixelDensity = 1f;
        float hz = 60f;
        try {
            org.lwjgl.glfw.GLFWVidMode vm = GLFW.glfwGetVideoMode(0L);
            if (vm != null && vm.refreshRate() > 0) hz = vm.refreshRate();
        } catch (Throwable ignored) { }
        m.refreshRate = hz;
    }
}
