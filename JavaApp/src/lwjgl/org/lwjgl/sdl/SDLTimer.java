/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

public final class SDLTimer {
    private SDLTimer() { }
    public static long SDL_GetTicksNS() { return System.nanoTime() - SDLBridge.START_NS; }
    public static long SDL_GetTicks() { return SDL_GetTicksNS() / 1000000L; }
    public static void SDL_DelayNS(long ns) { try { Thread.sleep(ns / 1000000L, (int) (ns % 1000000L)); } catch (InterruptedException ignored) { } }
    public static void SDL_Delay(int ms) { try { Thread.sleep(ms); } catch (InterruptedException ignored) { } }
}
