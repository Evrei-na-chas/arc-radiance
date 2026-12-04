package ru.arc.radiance.graphics;

import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.PointerBuffer;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;

import java.nio.IntBuffer;

/**
 * Детектит видеокарту через Vulkan (LWJGL уже идёт с Minecraft).
 * Intel = vendorID 0x8086, серия Arc определяется по имени устройства.
 */
public final class GpuDetector {
    private static String gpuName = "Unknown";
    private static boolean intelArc = false;

    public static void detect() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkInstanceCreateInfo ci = VkInstanceCreateInfo.calloc(stack);
            ci.sType(VK10.VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO);

            PointerBuffer pInstance = stack.mallocPointer(1);
            if (VK10.vkCreateInstance(ci, null, pInstance) != VK10.VK_SUCCESS) {
                return;
            }
            VkInstance instance = new VkInstance(pInstance.get(0), ci);

            try {
                IntBuffer count = stack.mallocInt(1);
                VK10.vkEnumeratePhysicalDevices(instance, count, null);
                if (count.get(0) == 0) return;

                PointerBuffer devices = stack.mallocPointer(count.get(0));
                VK10.vkEnumeratePhysicalDevices(instance, count, devices);

                for (int i = 0; i < count.get(0); i++) {
                    VkPhysicalDevice dev = new VkPhysicalDevice(devices.get(i), instance);
                    VkPhysicalDeviceProperties props = VkPhysicalDeviceProperties.malloc(stack);
                    VK10.vkGetPhysicalDeviceProperties(dev, props);

                    String name = props.deviceNameString();
                    if (i == 0 || gpuName.equals("Unknown")) {
                        gpuName = name;
                    }
                    if (props.vendorID() == 0x8086 && name.contains("Arc")) {
                        intelArc = true;
                        gpuName = name;
                    }
                }
            } finally {
                VK10.vkDestroyInstance(instance, null);
            }
        } catch (Throwable t) {
            // Vulkan недоступен — остаёмся на "Unknown"
        }
    }

    public static boolean isIntelArc() {
        return intelArc;
    }

    public static String getGpuName() {
        return gpuName;
    }
}
