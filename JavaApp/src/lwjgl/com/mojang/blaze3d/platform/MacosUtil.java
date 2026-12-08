/*
 * Amethyst-iOS fork: no-op replacement for Minecraft's com.mojang.blaze3d.platform.MacosUtil.
 * Minecraft 26.3 calls macOS Objective-C runtime helpers (via JNA) when it creates the window.
 * On iOS the JNA native dispatch library cannot be loaded (unsigned), which crashed Window.<init>.
 * This jar is first on the launch classpath, so this class shadows the one in client.jar.
 */
package com.mojang.blaze3d.platform;

public final class MacosUtil {
    public static final boolean IS_MACOS = false;

    private MacosUtil() { }

    public static void disableCloseWindowMenuItem() { }

    public static void setFullscreenMenuVisibility(boolean visible) { }

    public static void setCtrlClickEmulatesRightClick(boolean enabled) { }
}
