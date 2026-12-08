/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

public class SDL_PixelFormatDetails {
    int format; byte rbits = 8, gbits = 8, bbits = 8, abits = 8;
    public int format() { return format; }
    public byte Rbits() { return rbits; }
    public byte Gbits() { return gbits; }
    public byte Bbits() { return bbits; }
    public byte Abits() { return abits; }
    public byte bits_per_pixel() { return 32; }
    public byte bytes_per_pixel() { return 4; }
}
