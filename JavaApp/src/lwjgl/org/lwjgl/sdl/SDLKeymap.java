/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

final class SDLKeymap {
    private SDLKeymap() { }
    private static final int[] GLFW_TO_SC = new int[350];
    private static final String[] NAMES = new String[512];

    static {
        for (int i = 0; i < 26; i++) GLFW_TO_SC[65 + i] = 4 + i;          // A-Z
        for (int i = 0; i < 9; i++) GLFW_TO_SC[49 + i] = 30 + i;          // 1-9
        GLFW_TO_SC[48] = 39;                                              // 0
        GLFW_TO_SC[257] = 40; GLFW_TO_SC[256] = 41; GLFW_TO_SC[259] = 42; GLFW_TO_SC[258] = 43; GLFW_TO_SC[32] = 44;
        GLFW_TO_SC[45] = 45; GLFW_TO_SC[61] = 46; GLFW_TO_SC[91] = 47; GLFW_TO_SC[93] = 48; GLFW_TO_SC[92] = 49;
        GLFW_TO_SC[59] = 51; GLFW_TO_SC[39] = 52; GLFW_TO_SC[96] = 53; GLFW_TO_SC[44] = 54; GLFW_TO_SC[46] = 55; GLFW_TO_SC[47] = 56;
        GLFW_TO_SC[280] = 57;                                             // caps lock
        for (int i = 0; i < 12; i++) GLFW_TO_SC[290 + i] = 58 + i;        // F1-F12
        GLFW_TO_SC[283] = 70; GLFW_TO_SC[281] = 71; GLFW_TO_SC[284] = 72; GLFW_TO_SC[260] = 73; GLFW_TO_SC[268] = 74;
        GLFW_TO_SC[266] = 75; GLFW_TO_SC[261] = 76; GLFW_TO_SC[269] = 77; GLFW_TO_SC[267] = 78;
        GLFW_TO_SC[262] = 79; GLFW_TO_SC[263] = 80; GLFW_TO_SC[264] = 81; GLFW_TO_SC[265] = 82;
        GLFW_TO_SC[282] = 83; GLFW_TO_SC[331] = 84; GLFW_TO_SC[332] = 85; GLFW_TO_SC[333] = 86; GLFW_TO_SC[334] = 87; GLFW_TO_SC[335] = 88;
        for (int i = 1; i <= 9; i++) GLFW_TO_SC[320 + i] = 88 + i;        // KP 1-9
        GLFW_TO_SC[320] = 98; GLFW_TO_SC[330] = 99; GLFW_TO_SC[348] = 101; GLFW_TO_SC[336] = 103;
        for (int i = 0; i < 12; i++) GLFW_TO_SC[302 + i] = 104 + i;       // F13-F24
        GLFW_TO_SC[341] = 224; GLFW_TO_SC[340] = 225; GLFW_TO_SC[342] = 226; GLFW_TO_SC[343] = 227;
        GLFW_TO_SC[345] = 228; GLFW_TO_SC[344] = 229; GLFW_TO_SC[346] = 230; GLFW_TO_SC[347] = 231;

        String[] special = {"Return", "Escape", "Backspace", "Tab", "Space"};
        for (int i = 0; i < special.length; i++) NAMES[40 + i] = special[i];
        NAMES[57] = "CapsLock";
        for (int i = 0; i < 12; i++) NAMES[58 + i] = "F" + (i + 1);
        NAMES[70] = "PrintScreen"; NAMES[71] = "ScrollLock"; NAMES[72] = "Pause"; NAMES[73] = "Insert"; NAMES[74] = "Home";
        NAMES[75] = "PageUp"; NAMES[76] = "Delete"; NAMES[77] = "End"; NAMES[78] = "PageDown";
        NAMES[79] = "Right"; NAMES[80] = "Left"; NAMES[81] = "Down"; NAMES[82] = "Up"; NAMES[83] = "Numlock";
        NAMES[84] = "Keypad /"; NAMES[85] = "Keypad *"; NAMES[86] = "Keypad -"; NAMES[87] = "Keypad +"; NAMES[88] = "Keypad Enter";
        for (int i = 1; i <= 9; i++) NAMES[88 + i] = "Keypad " + i;
        NAMES[98] = "Keypad 0"; NAMES[99] = "Keypad ."; NAMES[101] = "Application";
        for (int i = 0; i < 12; i++) NAMES[104 + i] = "F" + (13 + i);
        NAMES[224] = "Left Ctrl"; NAMES[225] = "Left Shift"; NAMES[226] = "Left Alt"; NAMES[227] = "Left GUI";
        NAMES[228] = "Right Ctrl"; NAMES[229] = "Right Shift"; NAMES[230] = "Right Alt"; NAMES[231] = "Right GUI";
    }

    static int glfwToScancode(int glfwKey) {
        return glfwKey >= 0 && glfwKey < GLFW_TO_SC.length ? GLFW_TO_SC[glfwKey] : 0;
    }

    /** SDL keycode for a scancode on a US layout. Non-printable keys use SDLK_SCANCODE_MASK (1<<30). */
    static int scancodeToKeycode(int sc) {
        if (sc >= 4 && sc <= 29) return 'a' + (sc - 4);
        if (sc >= 30 && sc <= 38) return '1' + (sc - 30);
        switch (sc) {
            case 39: return '0';
            case 40: return '\r';
            case 41: return 27;
            case 42: return '\b';
            case 43: return '\t';
            case 44: return ' ';
            case 45: return '-'; case 46: return '='; case 47: return '['; case 48: return ']'; case 49: return '\\';
            case 51: return ';'; case 52: return '\''; case 53: return '`'; case 54: return ','; case 55: return '.'; case 56: return '/';
            case 76: return 127;
            default: return sc | 0x40000000;
        }
    }

    static String keyName(int keycode) {
        if ((keycode & 0x40000000) != 0) {
            int sc = keycode & ~0x40000000;
            return sc >= 0 && sc < NAMES.length && NAMES[sc] != null ? NAMES[sc] : "";
        }
        switch (keycode) {
            case '\r': return "Return"; case 27: return "Escape"; case '\b': return "Backspace"; case '\t': return "Tab";
            case ' ': return "Space"; case 127: return "Delete";
            default: return keycode > 32 && keycode < 127 ? String.valueOf(Character.toUpperCase((char) keycode)) : "";
        }
    }

    static int keycodeToScancode(int keycode) {
        if ((keycode & 0x40000000) != 0) return keycode & ~0x40000000;
        for (int sc = 4; sc < 512; sc++) if (scancodeToKeycode(sc) == keycode) return sc;
        return 0;
    }
}
