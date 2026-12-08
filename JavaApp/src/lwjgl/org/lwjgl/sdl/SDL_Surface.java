/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

public class SDL_Surface {
    int w, h, format, pitch; java.nio.ByteBuffer pixels;
    public int w() { return w; }
    public int h() { return h; }
    public int format() { return format; }
    public int pitch() { return pitch; }
    public java.nio.ByteBuffer pixels(int size) { return pixels; }
}
