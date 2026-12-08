/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import org.lwjgl.glfw.GLFW;

public final class SDLEvents {
    private SDLEvents() { }

    public static void SDL_PumpEvents() {
        SDLBridge.ensureGlfw();
        if (SDLBridge.realWindow != 0L) GLFW.glfwPollEvents();
    }

    public static boolean SDL_PollEvent(SDL_Event event) {
        SDL_Event e;
        synchronized (SDLBridge.LOCK) { e = SDLBridge.QUEUE.poll(); }
        if (e == null) return false;
        if (event != null) copy(e, event);
        return true;
    }

    private static void copy(SDL_Event s, SDL_Event d) {
        d.type = s.type; d.windowHandle = s.windowHandle;
        d.key.scancode = s.key.scancode; d.key.key = s.key.key; d.key.mod = s.key.mod; d.key.repeat = s.key.repeat; d.key.down = s.key.down;
        d.button.button = s.button.button; d.button.down = s.button.down; d.button.x = s.button.x; d.button.y = s.button.y;
        d.motion.x = s.motion.x; d.motion.y = s.motion.y; d.motion.xrel = s.motion.xrel; d.motion.yrel = s.motion.yrel;
        d.wheel.x = s.wheel.x; d.wheel.y = s.wheel.y; d.wheel.mouseX = s.wheel.mouseX; d.wheel.mouseY = s.wheel.mouseY;
        d.text.text = s.text.text;
        d.edit.text = s.edit.text; d.edit.start = s.edit.start; d.edit.length = s.edit.length;
        d.drop.data = s.drop.data;
        d.window.data1 = s.window.data1; d.window.data2 = s.window.data2;
        d.display.displayID = s.display.displayID;
    }

    public static void SDL_FlushEvents(int minType, int maxType) {
        synchronized (SDLBridge.LOCK) {
            java.util.Iterator<SDL_Event> it = SDLBridge.QUEUE.iterator();
            while (it.hasNext()) {
                int t = it.next().type;
                if (t >= minType && t <= maxType) it.remove();
            }
        }
    }

    public static void SDL_FlushEvent(int type) { SDL_FlushEvents(type, type); }

    public static boolean SDL_HasEvents(int minType, int maxType) {
        synchronized (SDLBridge.LOCK) {
            for (SDL_Event e : SDLBridge.QUEUE) if (e.type >= minType && e.type <= maxType) return true;
        }
        return false;
    }

    public static long SDL_GetWindowFromEvent(SDL_Event event) { return event.windowHandle; }
}
