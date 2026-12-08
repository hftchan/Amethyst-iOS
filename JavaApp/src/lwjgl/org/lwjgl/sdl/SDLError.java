/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

public final class SDLError {
    private SDLError() { }
    public static String SDL_GetError() { return SDLBridge.error; }
    public static boolean SDL_ClearError() { SDLBridge.error = ""; return true; }
}
