/*
 * Amethyst-iOS fork: pure-Java replacement for the LWJGL SDL3 binding (org.lwjgl.sdl.*).
 * See SDLBridge.java for how SDL calls are mapped onto Amethyst's GLFW bridge.
 */
package org.lwjgl.sdl;

import java.nio.LongBuffer;
import org.lwjgl.PointerBuffer;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkPhysicalDevice;

/** Vulkan is not bridged: loading reports failure so Minecraft falls back to its OpenGL backend. */
public final class SDLVulkan {
    private SDLVulkan() { }
    public static boolean SDL_Vulkan_LoadLibrary(CharSequence path) { SDLBridge.error = "Vulkan is not available through the Amethyst SDL bridge"; return false; }
    public static void SDL_Vulkan_UnloadLibrary() { }
    public static long SDL_Vulkan_GetVkGetInstanceProcAddr() { return 0L; }
    public static PointerBuffer SDL_Vulkan_GetInstanceExtensions() { return null; }
    public static boolean SDL_Vulkan_CreateSurface(long window, VkInstance instance, VkAllocationCallbacks allocator, LongBuffer surface) { return false; }
    public static boolean SDL_Vulkan_GetPresentationSupport(VkInstance instance, VkPhysicalDevice device, int queueFamilyIndex) { return false; }
}
