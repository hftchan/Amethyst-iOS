/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import java.nio.ByteBuffer;

public final class SDLSurface {
    private SDLSurface() { }
    public static SDL_Surface SDL_CreateSurfaceFrom(int width, int height, int format, ByteBuffer pixels, int pitch) {
        SDL_Surface s = new SDL_Surface();
        s.w = width; s.h = height; s.format = format; s.pixels = pixels; s.pitch = pitch;
        return s;
    }
    public static boolean SDL_AddSurfaceAlternateImage(SDL_Surface surface, SDL_Surface image) { return true; }
    public static void SDL_DestroySurface(SDL_Surface surface) { }
}
