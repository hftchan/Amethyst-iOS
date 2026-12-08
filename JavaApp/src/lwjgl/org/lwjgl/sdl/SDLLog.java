/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

public final class SDLLog {
    private SDLLog() { }
    public static void SDL_SetLogPriorities(int priority) { }
    public static void SDL_SetLogOutputFunction(SDL_LogOutputFunctionI callback, long userdata) { }
}
