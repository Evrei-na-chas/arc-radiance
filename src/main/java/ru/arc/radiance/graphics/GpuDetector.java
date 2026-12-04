package ru.arc.radiance.graphics;

import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK10;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import ru.arc.radiance.ArcRadianceClient;

import java.nio.IntBuffer;

/**
 * Детект видеокарты.
 * Основной путь — GL_RENDERER из текущего OpenGL-контекста (то же GPU,
 * что рендерит игру). Резервный — перебор устройств через Vulkan.
 * Intel Arc: имя содержит "Intel" и "Arc".
 */
public final class GpuDetector {
    private static String gpuName = "Unknown";
    private static boolean intelArc = false;
    private static boolean detected = false;

    /** Вызывать с клиентского тика — контекст GL гарантированно готов. */
    public static void detectOnce() {
        if (detected) return;
        detected = true;

        detectOpenGl();
        if ("Unknown".equals(gpuName)) {
            detectVulkan();
        }

        ArcRadianceClient.LOGGER.info("[Arc Radiance] GPU: {}, Intel Arc: {}", gpuName, intelArc);
    }

    private static void detectOpenGl() {
        try {
            String renderer = GL11.glGetString(GL11.GL_RENDERER);
            if (renderer != null && !renderer.isBlank()) {
                gpuName = renderer.trim();
                String r = gpuName.toLowerCase();
                intelArc = r.contains("intel") && r.contains("arc");
            }
        } catch (Throwable t) {
            ArcRadianceClient.LOGGER.warn("[Arc Radiance] OpenGL-детект не сработал: {}", t.toString());
        }
    }

    private static void detectVulkan() {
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
                    if (i == 0 || "Unknown".equals(gpuName)) {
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
            ArcRadianceClient.LOGGER.warn("[Arc Radiance] Vulkan-детект не сработал: {}", t.toString());
        }
    }

    public static boolean isIntelArc() {
        return intelArc;
    }

    public static String getGpuName() {
        return gpuName;
    }
}
