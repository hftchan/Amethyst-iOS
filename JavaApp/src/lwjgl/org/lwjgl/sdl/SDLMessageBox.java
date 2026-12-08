/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import java.nio.IntBuffer;

public final class SDLMessageBox {
    private SDLMessageBox() { }
    public static boolean SDL_ShowMessageBox(SDL_MessageBoxData data, IntBuffer buttonid) {
        System.err.println("[SDL MessageBox] " + data.title + ": " + data.message);
        if (buttonid != null && buttonid.remaining() > 0) buttonid.put(buttonid.position(), 0);
        return true;
    }
    public static boolean SDL_ShowSimpleMessageBox(int flags, CharSequence title, CharSequence message, long window) {
        System.err.println("[SDL MessageBox] " + title + ": " + message);
        return true;
    }
}
