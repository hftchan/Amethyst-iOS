/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

public class SDL_KeyboardEvent {
    int scancode, key; short mod; boolean repeat, down;
    public int scancode() { return scancode; }
    public int key() { return key; }
    public short mod() { return mod; }
    public boolean repeat() { return repeat; }
    public boolean down() { return down; }
}
