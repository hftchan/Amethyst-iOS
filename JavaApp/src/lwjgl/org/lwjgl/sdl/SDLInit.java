/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

public final class SDLInit {
    private SDLInit() { }
    public static boolean SDL_Init(int flags) { SDLBridge.ensureGlfw(); return true; }
    public static boolean SDL_InitSubSystem(int flags) { SDLBridge.ensureGlfw(); return true; }
    public static void SDL_QuitSubSystem(int flags) { }
    public static int SDL_WasInit(int flags) { return SDLBridge.glfwReady ? flags : 0; }
    public static void SDL_Quit() { }
    public static boolean SDL_SetAppMetadataProperty(CharSequence name, CharSequence value) { return true; }
    public static boolean SDL_SetAppMetadata(CharSequence n, CharSequence v, CharSequence i) { return true; }
}
