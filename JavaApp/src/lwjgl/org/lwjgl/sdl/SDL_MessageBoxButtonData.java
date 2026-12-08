/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.Struct;

public class SDL_MessageBoxButtonData extends Struct<SDL_MessageBoxButtonData> {
    int flags, buttonID; String text = "";
    SDL_MessageBoxButtonData() { super(1L, null); }
    @Override protected SDL_MessageBoxButtonData create(long address, ByteBuffer container) { return new SDL_MessageBoxButtonData(); }
    @Override public int sizeof() { return 16; }
    public static Buffer calloc(int n, MemoryStack stack) { return new Buffer(n); }
    public SDL_MessageBoxButtonData flags(int v) { flags = v; return this; }
    public SDL_MessageBoxButtonData buttonID(int v) { buttonID = v; return this; }
    public SDL_MessageBoxButtonData text(ByteBuffer v) {
        if (v != null) { ByteBuffer d = v.duplicate(); byte[] b = new byte[d.remaining()]; d.get(b); int n = b.length; while (n > 0 && b[n - 1] == 0) n--; text = new String(b, 0, n, java.nio.charset.Charset.forName("UTF-8")); }
        return this;
    }
    public static class Buffer {
        final SDL_MessageBoxButtonData[] items;
        Buffer(int n) { items = new SDL_MessageBoxButtonData[Math.max(n, 1)]; for (int i = 0; i < items.length; i++) items[i] = new SDL_MessageBoxButtonData(); }
        public Struct get(int i) { return items[i]; }
        public int remaining() { return items.length; }
    }
}
