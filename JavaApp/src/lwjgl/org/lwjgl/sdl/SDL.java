/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import java.nio.ByteBuffer;
import org.lwjgl.system.SharedLibrary;

public final class SDL {
    private SDL() { }

    private static final SharedLibrary LIBRARY = new SharedLibrary() {
        public String getName() { return "SDL3 (Amethyst GLFW bridge)"; }
        public String getPath() { return ""; }
        public long getFunctionAddress(ByteBuffer functionName) { return 0L; }
        public long getFunctionAddress(CharSequence functionName) { return 0L; }
        public long address() { return 0L; }
        public void free() { }
    };

    public static SharedLibrary getLibrary() { return LIBRARY; }
}
