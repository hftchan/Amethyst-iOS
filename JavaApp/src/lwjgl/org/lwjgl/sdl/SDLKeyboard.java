/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import java.nio.ByteBuffer;

public final class SDLKeyboard {
    private SDLKeyboard() { }

    public static ByteBuffer SDL_GetKeyboardState() { SDLBridge.ensureGlfw(); return SDLBridge.keyboardState; }
    public static short SDL_GetModState() { return SDLBridge.modState; }
    public static int SDL_GetKeyFromScancode(int scancode, short modstate, boolean keyEvent) { return SDLKeymap.scancodeToKeycode(scancode); }
    public static int SDL_GetScancodeFromKey(int key, short[] modstate) { return SDLKeymap.keycodeToScancode(key); }
    public static String SDL_GetKeyName(int key) { return SDLKeymap.keyName(key); }
    public static boolean SDL_StartTextInput(long window) { SDLBridge.textInput = true; return true; }
    public static boolean SDL_StopTextInput(long window) { SDLBridge.textInput = false; return true; }
    public static boolean SDL_TextInputActive(long window) { return SDLBridge.textInput; }
    public static boolean SDL_ClearComposition(long window) { return true; }
    public static boolean SDL_SetTextInputArea(long window, SDL_Rect.Buffer rect, int cursor) { return true; }
    public static boolean SDL_HasKeyboard() { return true; }
}
