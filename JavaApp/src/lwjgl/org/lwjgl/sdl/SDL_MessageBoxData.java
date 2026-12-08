/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryStack;

public class SDL_MessageBoxData {
    int flags; String title = "", message = ""; SDL_MessageBoxButtonData.Buffer buttons;
    public static SDL_MessageBoxData calloc(MemoryStack stack) { return new SDL_MessageBoxData(); }
    public static SDL_MessageBoxData malloc(MemoryStack stack) { return new SDL_MessageBoxData(); }
    public SDL_MessageBoxData flags(int v) { flags = v; return this; }
    public SDL_MessageBoxData window(long w) { return this; }
    public SDL_MessageBoxData title(ByteBuffer v) { title = SDLShimUtil.str(v); return this; }
    public SDL_MessageBoxData message(ByteBuffer v) { message = SDLShimUtil.str(v); return this; }
    public SDL_MessageBoxData buttons(SDL_MessageBoxButtonData.Buffer b) { buttons = b; return this; }
}
