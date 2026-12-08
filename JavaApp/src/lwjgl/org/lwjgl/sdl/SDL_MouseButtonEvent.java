/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

public class SDL_MouseButtonEvent {
    byte button; boolean down; float x, y;
    public byte button() { return button; }
    public boolean down() { return down; }
    public float x() { return x; }
    public float y() { return y; }
}
