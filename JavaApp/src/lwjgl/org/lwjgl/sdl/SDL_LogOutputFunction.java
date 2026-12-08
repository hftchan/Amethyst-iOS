/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

public class SDL_LogOutputFunction implements SDL_LogOutputFunctionI {
    private final SDL_LogOutputFunctionI delegate;
    private SDL_LogOutputFunction(SDL_LogOutputFunctionI d) { delegate = d; }
    public static SDL_LogOutputFunction create(SDL_LogOutputFunctionI d) { return new SDL_LogOutputFunction(d); }
    public void invoke(long userdata, int category, int priority, long message) { delegate.invoke(userdata, category, priority, message); }
    public long address() { return 0L; }
    public void free() { }
}
