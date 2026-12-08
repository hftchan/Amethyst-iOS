/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

import org.lwjgl.system.MemoryStack;

public class SDL_Rect {
    int x, y, w, h;
    public static SDL_Rect malloc(MemoryStack stack) { return new SDL_Rect(); }
    public static SDL_Rect calloc(MemoryStack stack) { return new SDL_Rect(); }
    public static SDL_Rect malloc() { return new SDL_Rect(); }
    public static Buffer malloc(int capacity, MemoryStack stack) { return new Buffer(capacity); }
    public static Buffer calloc(int capacity, MemoryStack stack) { return new Buffer(capacity); }
    public int x() { return x; }
    public int y() { return y; }
    public int w() { return w; }
    public int h() { return h; }
    public SDL_Rect x(int v) { x = v; return this; }
    public SDL_Rect y(int v) { y = v; return this; }
    public SDL_Rect w(int v) { w = v; return this; }
    public SDL_Rect h(int v) { h = v; return this; }

    public static class Buffer {
        final SDL_Rect[] items;
        Buffer(int n) { items = new SDL_Rect[Math.max(n, 1)]; for (int i = 0; i < items.length; i++) items[i] = new SDL_Rect(); }
        int pos;
        public Buffer x(int v) { items[pos].x = v; return this; }
        public Buffer y(int v) { items[pos].y = v; return this; }
        public Buffer w(int v) { items[pos].w = v; return this; }
        public Buffer h(int v) { items[pos].h = v; return this; }
        public Buffer x(int i, int v) { items[i].x = v; return this; }
        public Buffer y(int i, int v) { items[i].y = v; return this; }
        public Buffer w(int i, int v) { items[i].w = v; return this; }
        public Buffer h(int i, int v) { items[i].h = v; return this; }
        public SDL_Rect get(int i) { return items[i]; }
        public int remaining() { return items.length; }
        public int capacity() { return items.length; }
        public void close() { }
    }
}
