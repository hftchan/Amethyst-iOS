/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

import java.util.HashMap;
import java.util.Map;
import org.lwjgl.system.MemoryStack;

public class SDL_DisplayMode {
    private static final Map<Long, SDL_DisplayMode> REGISTRY = new HashMap<Long, SDL_DisplayMode>();
    private static long nextToken = 0x7A000000L;
    int displayID = 1, format = 0x16362004 /* ARGB8888 */, w, h; float pixelDensity = 1f, refreshRate = 60f;
    long token;

    /** Native pointers do not exist here; "addresses" are tokens into a registry. */
    static synchronized long register(SDL_DisplayMode m) { m.token = nextToken += 16; REGISTRY.put(m.token, m); return m.token; }
    public static synchronized SDL_DisplayMode create(long address) { return REGISTRY.get(address); }
    public static SDL_DisplayMode malloc(MemoryStack stack) { return new SDL_DisplayMode(); }
    public static SDL_DisplayMode calloc(MemoryStack stack) { return new SDL_DisplayMode(); }
    public static SDL_DisplayMode malloc() { return new SDL_DisplayMode(); }
    void copyFrom(SDL_DisplayMode o) { displayID = o.displayID; format = o.format; w = o.w; h = o.h; pixelDensity = o.pixelDensity; refreshRate = o.refreshRate; }

    public int displayID() { return displayID; }
    public int format() { return format; }
    public int w() { return w; }
    public int h() { return h; }
    public float pixel_density() { return pixelDensity; }
    public float refresh_rate() { return refreshRate; }
    public int refresh_rate_numerator() { return Math.round(refreshRate); }
    public int refresh_rate_denominator() { return 1; }
}
