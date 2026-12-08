/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

public class SDL_Event implements AutoCloseable {
    int type; long windowHandle;
    final SDL_KeyboardEvent key = new SDL_KeyboardEvent();
    final SDL_MouseButtonEvent button = new SDL_MouseButtonEvent();
    final SDL_MouseMotionEvent motion = new SDL_MouseMotionEvent();
    final SDL_MouseWheelEvent wheel = new SDL_MouseWheelEvent();
    final SDL_TextInputEvent text = new SDL_TextInputEvent();
    final SDL_TextEditingEvent edit = new SDL_TextEditingEvent();
    final SDL_DropEvent drop = new SDL_DropEvent();
    final SDL_WindowEvent window = new SDL_WindowEvent();
    final SDL_DisplayEvent display = new SDL_DisplayEvent();

    public static SDL_Event malloc() { return new SDL_Event(); }
    public static SDL_Event calloc() { return new SDL_Event(); }
    public static SDL_Event malloc(org.lwjgl.system.MemoryStack stack) { return new SDL_Event(); }
    public static SDL_Event calloc(org.lwjgl.system.MemoryStack stack) { return new SDL_Event(); }

    public int type() { return type; }
    public SDL_KeyboardEvent key() { return key; }
    public SDL_MouseButtonEvent button() { return button; }
    public SDL_MouseMotionEvent motion() { return motion; }
    public SDL_MouseWheelEvent wheel() { return wheel; }
    public SDL_TextInputEvent text() { return text; }
    public SDL_TextEditingEvent edit() { return edit; }
    public SDL_DropEvent drop() { return drop; }
    public SDL_WindowEvent window() { return window; }
    public SDL_DisplayEvent display() { return display; }
    public void close() { }
    public void free() { }
}
