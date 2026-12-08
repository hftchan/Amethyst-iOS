/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

public final class SDLMisc {
    private SDLMisc() { }
    public static boolean SDL_OpenURL(CharSequence url) {
        System.out.println("[SDL] SDL_OpenURL requested (not supported on iOS bridge): " + url);
        return true;
    }
}
