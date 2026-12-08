/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * Minecraft 26.3+ talks SDL3; on iOS there is no native SDL, so these classes translate the
 * subset of SDL3 that Minecraft uses onto Amethyst's existing GLFW bridge (see SDLBridge).
 */
package org.lwjgl.sdl;

import java.nio.ByteBuffer;

final class SDLShimUtil {
    private SDLShimUtil() { }
    static String str(ByteBuffer v) {
        if (v == null) return "";
        ByteBuffer d = v.duplicate(); byte[] b = new byte[d.remaining()]; d.get(b);
        int n = b.length; while (n > 0 && b[n - 1] == 0) n--;
        return new String(b, 0, n, java.nio.charset.Charset.forName("UTF-8"));
    }
}
