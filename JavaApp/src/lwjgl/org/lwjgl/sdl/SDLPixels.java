/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

public final class SDLPixels {
    private SDLPixels() { }
    public static SDL_PixelFormatDetails SDL_GetPixelFormatDetails(int format) {
        SDL_PixelFormatDetails d = new SDL_PixelFormatDetails();
        d.format = format;
        return d;
    }
}
