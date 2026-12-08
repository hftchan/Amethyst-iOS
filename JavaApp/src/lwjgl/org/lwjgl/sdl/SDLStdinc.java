/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import java.nio.IntBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryUtil;

public final class SDLStdinc {
    private SDLStdinc() { }
    public static void SDL_free(IntBuffer mem) { if (mem != null) MemoryUtil.memFree(mem); }
    public static void SDL_free(PointerBuffer mem) { if (mem != null) mem.free(); }  // CustomBuffer.free(): present in LWJGL 3.3.3 and 3.4.1 (memFree(PointerBuffer) is not in 3.4.1)
    public static void SDL_free(long mem) { }
}
