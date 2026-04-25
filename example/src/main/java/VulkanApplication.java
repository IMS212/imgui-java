import imgui.ImGui;
import imgui.glfw.ImGuiGLFW;
import imgui.vk.ImGuiVulkan;
import imgui.vk.VkInitInfo;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VkApplicationInfo;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkCommandBufferAllocateInfo;
import org.lwjgl.vulkan.VkCommandBufferBeginInfo;
import org.lwjgl.vulkan.VkDependencyInfo;
import org.lwjgl.vulkan.VkDescriptorPoolCreateInfo;
import org.lwjgl.vulkan.VkDescriptorPoolSize;
import org.lwjgl.vulkan.VkDevice;
import org.lwjgl.vulkan.VkDeviceCreateInfo;
import org.lwjgl.vulkan.VkDeviceQueueCreateInfo;
import org.lwjgl.vulkan.VkExtent2D;
import org.lwjgl.vulkan.VkImageMemoryBarrier2;
import org.lwjgl.vulkan.VkImageViewCreateInfo;
import org.lwjgl.vulkan.VkInstance;
import org.lwjgl.vulkan.VkInstanceCreateInfo;
import org.lwjgl.vulkan.VkPhysicalDevice;
import org.lwjgl.vulkan.VkPhysicalDeviceProperties;
import org.lwjgl.vulkan.VkPhysicalDeviceVulkan13Features;
import org.lwjgl.vulkan.VkQueue;
import org.lwjgl.vulkan.VkQueueFamilyProperties;
import org.lwjgl.vulkan.VkRenderingAttachmentInfo;
import org.lwjgl.vulkan.VkRenderingInfo;
import org.lwjgl.vulkan.VkSamplerCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreCreateInfo;
import org.lwjgl.vulkan.VkSubmitInfo;
import org.lwjgl.vulkan.VkSurfaceCapabilitiesKHR;
import org.lwjgl.vulkan.VkSurfaceFormatKHR;
import org.lwjgl.vulkan.VkSwapchainCreateInfoKHR;
import org.lwjgl.vulkan.VkPresentInfoKHR;
import org.lwjgl.vulkan.VkFenceCreateInfo;
import org.lwjgl.vulkan.VkClearValue;

import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.Arrays;
import java.util.Objects;

import static org.lwjgl.glfw.GLFW.GLFW_CLIENT_API;
import static org.lwjgl.glfw.GLFW.GLFW_FALSE;
import static org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE;
import static org.lwjgl.glfw.GLFW.GLFW_NO_API;
import static org.lwjgl.glfw.GLFW.GLFW_PRESS;
import static org.lwjgl.glfw.GLFW.GLFW_TRUE;
import static org.lwjgl.glfw.GLFW.GLFW_VISIBLE;
import static org.lwjgl.glfw.GLFW.glfwCreateWindow;
import static org.lwjgl.glfw.GLFW.glfwDefaultWindowHints;
import static org.lwjgl.glfw.GLFW.glfwDestroyWindow;
import static org.lwjgl.glfw.GLFW.glfwGetFramebufferSize;
import static org.lwjgl.glfw.GLFW.glfwGetPrimaryMonitor;
import static org.lwjgl.glfw.GLFW.glfwGetVideoMode;
import static org.lwjgl.glfw.GLFW.glfwGetWindowSize;
import static org.lwjgl.glfw.GLFW.glfwInit;
import static org.lwjgl.glfw.GLFW.glfwMaximizeWindow;
import static org.lwjgl.glfw.GLFW.glfwPollEvents;
import static org.lwjgl.glfw.GLFW.glfwSetErrorCallback;
import static org.lwjgl.glfw.GLFW.glfwSetFramebufferSizeCallback;
import static org.lwjgl.glfw.GLFW.glfwSetKeyCallback;
import static org.lwjgl.glfw.GLFW.glfwSetWindowPos;
import static org.lwjgl.glfw.GLFW.glfwSetWindowShouldClose;
import static org.lwjgl.glfw.GLFW.glfwShowWindow;
import static org.lwjgl.glfw.GLFW.glfwTerminate;
import static org.lwjgl.glfw.GLFW.glfwWaitEvents;
import static org.lwjgl.glfw.GLFW.glfwWindowHint;
import static org.lwjgl.glfw.GLFW.glfwWindowShouldClose;
import static org.lwjgl.glfw.GLFWVulkan.glfwCreateWindowSurface;
import static org.lwjgl.glfw.GLFWVulkan.glfwGetRequiredInstanceExtensions;
import static org.lwjgl.glfw.GLFWVulkan.glfwVulkanSupported;
import static org.lwjgl.system.MemoryStack.stackPush;
import static org.lwjgl.system.MemoryUtil.NULL;
import static org.lwjgl.vulkan.KHRSurface.VK_COLOR_SPACE_SRGB_NONLINEAR_KHR;
import static org.lwjgl.vulkan.KHRSurface.VK_PRESENT_MODE_FIFO_KHR;
import static org.lwjgl.vulkan.KHRSurface.vkDestroySurfaceKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceCapabilitiesKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfacePresentModesKHR;
import static org.lwjgl.vulkan.KHRSurface.vkGetPhysicalDeviceSurfaceSupportKHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_ERROR_OUT_OF_DATE_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_IMAGE_LAYOUT_PRESENT_SRC_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_KHR_SWAPCHAIN_EXTENSION_NAME;
import static org.lwjgl.vulkan.KHRSwapchain.VK_STRUCTURE_TYPE_SWAPCHAIN_CREATE_INFO_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.VK_SUBOPTIMAL_KHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkAcquireNextImageKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkCreateSwapchainKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkDestroySwapchainKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkGetSwapchainImagesKHR;
import static org.lwjgl.vulkan.KHRSwapchain.vkQueuePresentKHR;
import static org.lwjgl.vulkan.VK10.VK_FORMAT_B8G8R8A8_UNORM;
import static org.lwjgl.vulkan.VK13.VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT;
import static org.lwjgl.vulkan.VK13.VK_API_VERSION_1_3;
import static org.lwjgl.vulkan.VK13.VK_ATTACHMENT_LOAD_OP_CLEAR;
import static org.lwjgl.vulkan.VK13.VK_ATTACHMENT_STORE_OP_STORE;
import static org.lwjgl.vulkan.VK13.VK_COMMAND_BUFFER_LEVEL_PRIMARY;
import static org.lwjgl.vulkan.VK13.VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT;
import static org.lwjgl.vulkan.VK13.VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_POOL_CREATE_FREE_DESCRIPTOR_SET_BIT;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_INPUT_ATTACHMENT;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_SAMPLED_IMAGE;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_SAMPLER;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_STORAGE_BUFFER;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_STORAGE_IMAGE;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_STORAGE_TEXEL_BUFFER;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER;
import static org.lwjgl.vulkan.VK13.VK_DESCRIPTOR_TYPE_UNIFORM_TEXEL_BUFFER;
import static org.lwjgl.vulkan.VK13.VK_FENCE_CREATE_SIGNALED_BIT;
import static org.lwjgl.vulkan.VK13.VK_FORMAT_B8G8R8A8_SRGB;
import static org.lwjgl.vulkan.VK13.VK_FORMAT_UNDEFINED;
import static org.lwjgl.vulkan.VK13.VK_IMAGE_ASPECT_COLOR_BIT;
import static org.lwjgl.vulkan.VK13.VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL;
import static org.lwjgl.vulkan.VK13.VK_IMAGE_LAYOUT_UNDEFINED;
import static org.lwjgl.vulkan.VK13.VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT;
import static org.lwjgl.vulkan.VK13.VK_IMAGE_VIEW_TYPE_2D;
import static org.lwjgl.vulkan.VK13.VK_NULL_HANDLE;
import static org.lwjgl.vulkan.VK13.VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT;
import static org.lwjgl.vulkan.VK13.VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT;
import static org.lwjgl.vulkan.VK13.VK_PIPELINE_STAGE_2_NONE;
import static org.lwjgl.vulkan.VK13.VK_QUEUE_FAMILY_IGNORED;
import static org.lwjgl.vulkan.VK13.VK_QUEUE_GRAPHICS_BIT;
import static org.lwjgl.vulkan.VK13.VK_SAMPLE_COUNT_1_BIT;
import static org.lwjgl.vulkan.VK13.VK_SAMPLER_ADDRESS_MODE_REPEAT;
import static org.lwjgl.vulkan.VK13.VK_SAMPLER_MIPMAP_MODE_LINEAR;
import static org.lwjgl.vulkan.VK13.VK_SHARING_MODE_EXCLUSIVE;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_APPLICATION_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_DEPENDENCY_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_DESCRIPTOR_POOL_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_FENCE_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER_2;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_3_FEATURES;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_RENDERING_ATTACHMENT_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_RENDERING_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_SAMPLER_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO;
import static org.lwjgl.vulkan.VK13.VK_STRUCTURE_TYPE_SUBMIT_INFO;
import static org.lwjgl.vulkan.VK13.VK_SUCCESS;
import static org.lwjgl.vulkan.VK13.VK_TRUE;
import static org.lwjgl.vulkan.VK13.vkAllocateCommandBuffers;
import static org.lwjgl.vulkan.VK13.vkBeginCommandBuffer;
import static org.lwjgl.vulkan.VK13.vkCmdBeginRendering;
import static org.lwjgl.vulkan.VK13.vkCmdEndRendering;
import static org.lwjgl.vulkan.VK13.vkCmdPipelineBarrier2;
import static org.lwjgl.vulkan.VK13.vkCreateCommandPool;
import static org.lwjgl.vulkan.VK13.vkCreateDescriptorPool;
import static org.lwjgl.vulkan.VK13.vkCreateDevice;
import static org.lwjgl.vulkan.VK13.vkCreateFence;
import static org.lwjgl.vulkan.VK13.vkCreateImageView;
import static org.lwjgl.vulkan.VK13.vkCreateInstance;
import static org.lwjgl.vulkan.VK13.vkCreateSampler;
import static org.lwjgl.vulkan.VK13.vkCreateSemaphore;
import static org.lwjgl.vulkan.VK13.vkDestroyCommandPool;
import static org.lwjgl.vulkan.VK13.vkDestroyDescriptorPool;
import static org.lwjgl.vulkan.VK13.vkDestroyDevice;
import static org.lwjgl.vulkan.VK13.vkDestroyFence;
import static org.lwjgl.vulkan.VK13.vkDestroyImageView;
import static org.lwjgl.vulkan.VK13.vkDestroyInstance;
import static org.lwjgl.vulkan.VK13.vkDestroySampler;
import static org.lwjgl.vulkan.VK13.vkDestroySemaphore;
import static org.lwjgl.vulkan.VK13.vkDeviceWaitIdle;
import static org.lwjgl.vulkan.VK13.vkEndCommandBuffer;
import static org.lwjgl.vulkan.VK13.vkEnumeratePhysicalDevices;
import static org.lwjgl.vulkan.VK13.vkGetDeviceQueue;
import static org.lwjgl.vulkan.VK13.vkGetPhysicalDeviceProperties;
import static org.lwjgl.vulkan.VK13.vkGetPhysicalDeviceQueueFamilyProperties;
import static org.lwjgl.vulkan.VK13.vkQueueSubmit;
import static org.lwjgl.vulkan.VK13.vkResetCommandBuffer;
import static org.lwjgl.vulkan.VK13.vkResetFences;
import static org.lwjgl.vulkan.VK13.vkWaitForFences;

public abstract class VulkanApplication {
    protected ImGuiVulkan imGuiVulkan;
    protected long handle;
    protected final Color colorBg = new Color(.5f, .5f, .5f, 1);

    private VkInstance instance;
    private long surface;
    private VkPhysicalDevice physicalDevice;
    private VkDevice device;
    private VkQueue queue;
    private int queueFamily;
    private Swapchain swapchain;
    private long commandPool;
    private VkCommandBuffer[] commandBuffers = new VkCommandBuffer[0];
    private long[] imageAvailableSemaphores = new long[0];
    private long[] renderFinishedSemaphores = new long[0];
    private long[] renderFences = new long[0];
    private long descriptorPool;
    private long sampler;
    private int frameIndex;
    private boolean framebufferResized;

    protected void configure(final Configuration config) {
    }

    protected void preRun() {
    }

    protected void postRun() {
    }

    public abstract void process();

    public static void launch(final VulkanApplication app) {
        final Configuration config = new Configuration();
        app.configure(config);
        app.init(config);
        app.preRun();
        app.run();
        app.postRun();
        app.dispose();
    }

    protected void init(final Configuration config) {
        initWindow(config);
        initVulkan();
        initImGui(config);
        imGuiVulkan = new ImGuiVulkan(new VkInitInfo(instance, physicalDevice, device, queue, queueFamily, swapchain.minImageCount, swapchain.images.length,
            descriptorPool, swapchain.surfaceFormat.colorFormat, VK_FORMAT_UNDEFINED, VK_NULL_HANDLE, sampler));
        ImGuiGLFW.init(handle);
        ImGuiGLFW.installCallbacks(handle);
    }

    protected void initWindow(final Configuration config) {
        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) {
            throw new IllegalStateException("Unable to initialize GLFW");
        }
        if (!glfwVulkanSupported()) {
            throw new IllegalStateException("GLFW failed to find the Vulkan loader");
        }

        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_CLIENT_API, GLFW_NO_API);
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        handle = glfwCreateWindow(config.getWidth(), config.getHeight(), config.getTitle(), NULL, NULL);
        if (handle == NULL) {
            throw new RuntimeException("Failed to create the GLFW window");
        }

        try (MemoryStack stack = stackPush()) {
            final IntBuffer pWidth = stack.mallocInt(1);
            final IntBuffer pHeight = stack.mallocInt(1);
            glfwGetWindowSize(handle, pWidth, pHeight);
            final GLFWVidMode vidMode = Objects.requireNonNull(glfwGetVideoMode(glfwGetPrimaryMonitor()));
            glfwSetWindowPos(handle, (vidMode.width() - pWidth.get(0)) / 2, (vidMode.height() - pHeight.get(0)) / 2);
        }

        glfwSetKeyCallback(handle, (window, key, scancode, action, mods) -> {
            if (key == GLFW_KEY_ESCAPE && action == GLFW_PRESS) {
                glfwSetWindowShouldClose(window, true);
            }
        });
        glfwSetFramebufferSizeCallback(handle, (window, width, height) -> framebufferResized = true);
        if (config.isFullScreen()) {
            glfwMaximizeWindow(handle);
        } else {
            glfwShowWindow(handle);
        }
    }

    protected void initImGui(final Configuration config) {


    }

    protected void preProcess() {
    }

    protected void postProcess() {
    }

    protected void run() {
        while (!glfwWindowShouldClose(handle)) {
            runFrame();
        }
        vkDeviceWaitIdle(device);
    }

    protected void runFrame() {
        glfwPollEvents();
        startFrame();
        preProcess();
        process();
        postProcess();
        endFrame();
    }

    protected void startFrame() {
        imGuiVulkan.newFrame();
        ImGuiGLFW.newFrame();
        ImGui.newFrame();
    }

    protected void endFrame() {
        ImGui.render();
        drawFrame();
    }

    protected void dispose() {
        if (device != null) {
            vkDeviceWaitIdle(device);
        }
        if (imGuiVulkan != null) {
            imGuiVulkan.shutdown();
        }
        ImGuiGLFW.shutdown();
        ImGui.destroyContext();
        destroyVulkan();
        Callbacks.glfwFreeCallbacks(handle);
        glfwDestroyWindow(handle);
        glfwTerminate();
        Objects.requireNonNull(glfwSetErrorCallback(null)).free();
    }

    private void initVulkan() {
        instance = createInstance();
        surface = createSurface();
        pickPhysicalDevice();
        createDevice();
        createDescriptorPool();
        createSampler();
        createSwapchain();
        createCommandPool();
        createCommandBuffers();
        createSyncObjects();
    }

    private VkInstance createInstance() {
        try (MemoryStack stack = stackPush()) {
            final PointerBuffer requiredExtensions = glfwGetRequiredInstanceExtensions();
            if (requiredExtensions == null) {
                throw new IllegalStateException("Failed to find GLFW Vulkan instance extensions");
            }

            final VkApplicationInfo appInfo = VkApplicationInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_APPLICATION_INFO)
                .pApplicationName(stack.UTF8("imgui-java example"))
                .applicationVersion(1)
                .pEngineName(stack.UTF8("imgui-java"))
                .engineVersion(1)
                .apiVersion(VK_API_VERSION_1_3);

            final VkInstanceCreateInfo createInfo = VkInstanceCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO)
                .pApplicationInfo(appInfo)
                .ppEnabledExtensionNames(requiredExtensions);

            final PointerBuffer pInstance = stack.mallocPointer(1);
            check(vkCreateInstance(createInfo, null, pInstance), "Failed to create Vulkan instance");
            return new VkInstance(pInstance.get(0), createInfo);
        }
    }

    private long createSurface() {
        try (MemoryStack stack = stackPush()) {
            final LongBuffer pSurface = stack.mallocLong(1);
            check(glfwCreateWindowSurface(instance, handle, null, pSurface), "Failed to create Vulkan surface");
            return pSurface.get(0);
        }
    }

    private void pickPhysicalDevice() {
        try (MemoryStack stack = stackPush()) {
            final IntBuffer pCount = stack.mallocInt(1);
            check(vkEnumeratePhysicalDevices(instance, pCount, null), "Failed to enumerate physical devices");
            if (pCount.get(0) == 0) {
                throw new IllegalStateException("No Vulkan physical devices found");
            }

            final PointerBuffer pDevices = stack.mallocPointer(pCount.get(0));
            check(vkEnumeratePhysicalDevices(instance, pCount, pDevices), "Failed to enumerate physical devices");
            for (int i = 0; i < pDevices.capacity(); i++) {
                final VkPhysicalDevice candidate = new VkPhysicalDevice(pDevices.get(i), instance);
                final int candidateQueueFamily = findQueueFamily(candidate);
                if (candidateQueueFamily >= 0 && supportsVulkan13(candidate)) {
                    physicalDevice = candidate;
                    queueFamily = candidateQueueFamily;
                    return;
                }
            }
        }
        throw new IllegalStateException("No Vulkan 1.3 device with graphics and present support was found");
    }

    private boolean supportsVulkan13(final VkPhysicalDevice candidate) {
        try (MemoryStack stack = stackPush()) {
            final VkPhysicalDeviceProperties properties = VkPhysicalDeviceProperties.malloc(stack);
            vkGetPhysicalDeviceProperties(candidate, properties);
            return properties.apiVersion() >= VK_API_VERSION_1_3;
        }
    }

    private int findQueueFamily(final VkPhysicalDevice candidate) {
        try (MemoryStack stack = stackPush()) {
            final IntBuffer pCount = stack.mallocInt(1);
            vkGetPhysicalDeviceQueueFamilyProperties(candidate, pCount, null);
            final VkQueueFamilyProperties.Buffer queueFamilies = VkQueueFamilyProperties.malloc(pCount.get(0), stack);
            vkGetPhysicalDeviceQueueFamilyProperties(candidate, pCount, queueFamilies);
            final IntBuffer pPresentSupport = stack.mallocInt(1);
            for (int i = 0; i < queueFamilies.capacity(); i++) {
                vkGetPhysicalDeviceSurfaceSupportKHR(candidate, i, surface, pPresentSupport);
                if ((queueFamilies.get(i).queueFlags() & VK_QUEUE_GRAPHICS_BIT) != 0 && pPresentSupport.get(0) == VK_TRUE) {
                    return i;
                }
            }
        }
        return -1;
    }

    private void createDevice() {
        try (MemoryStack stack = stackPush()) {
            final VkDeviceQueueCreateInfo.Buffer queueInfo = VkDeviceQueueCreateInfo.calloc(1, stack)
                .sType(VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO)
                .queueFamilyIndex(queueFamily)
                .pQueuePriorities(stack.floats(1.0f));

            final VkPhysicalDeviceVulkan13Features vulkan13Features = VkPhysicalDeviceVulkan13Features.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_PHYSICAL_DEVICE_VULKAN_1_3_FEATURES)
                .dynamicRendering(true)
                .synchronization2(true);

            final VkDeviceCreateInfo createInfo = VkDeviceCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO)
                .pNext(vulkan13Features.address())
                .pQueueCreateInfos(queueInfo)
                .ppEnabledExtensionNames(stack.pointers(stack.UTF8(VK_KHR_SWAPCHAIN_EXTENSION_NAME)));

            final PointerBuffer pDevice = stack.mallocPointer(1);
            check(vkCreateDevice(physicalDevice, createInfo, null, pDevice), "Failed to create Vulkan device");
            device = new VkDevice(pDevice.get(0), physicalDevice, createInfo);

            final PointerBuffer pQueue = stack.mallocPointer(1);
            vkGetDeviceQueue(device, queueFamily, 0, pQueue);
            queue = new VkQueue(pQueue.get(0), device);
        }
    }

    private void createDescriptorPool() {
        try (MemoryStack stack = stackPush()) {
            final VkDescriptorPoolSize.Buffer poolSizes = VkDescriptorPoolSize.calloc(9, stack);
            poolSizes.get(0).type(VK_DESCRIPTOR_TYPE_SAMPLER).descriptorCount(1000);
            poolSizes.get(1).type(VK_DESCRIPTOR_TYPE_COMBINED_IMAGE_SAMPLER).descriptorCount(1000);
            poolSizes.get(2).type(VK_DESCRIPTOR_TYPE_SAMPLED_IMAGE).descriptorCount(1000);
            poolSizes.get(3).type(VK_DESCRIPTOR_TYPE_STORAGE_IMAGE).descriptorCount(1000);
            poolSizes.get(4).type(VK_DESCRIPTOR_TYPE_UNIFORM_TEXEL_BUFFER).descriptorCount(1000);
            poolSizes.get(5).type(VK_DESCRIPTOR_TYPE_STORAGE_TEXEL_BUFFER).descriptorCount(1000);
            poolSizes.get(6).type(VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER).descriptorCount(1000);
            poolSizes.get(7).type(VK_DESCRIPTOR_TYPE_STORAGE_BUFFER).descriptorCount(1000);
            poolSizes.get(8).type(VK_DESCRIPTOR_TYPE_INPUT_ATTACHMENT).descriptorCount(1000);

            final VkDescriptorPoolCreateInfo createInfo = VkDescriptorPoolCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DESCRIPTOR_POOL_CREATE_INFO)
                .flags(VK_DESCRIPTOR_POOL_CREATE_FREE_DESCRIPTOR_SET_BIT)
                .maxSets(1000)
                .pPoolSizes(poolSizes);

            final LongBuffer pDescriptorPool = stack.mallocLong(1);
            check(vkCreateDescriptorPool(device, createInfo, null, pDescriptorPool), "Failed to create descriptor pool");
            descriptorPool = pDescriptorPool.get(0);
        }
    }

    private void createSampler() {
        try (MemoryStack stack = stackPush()) {
            final VkSamplerCreateInfo createInfo = VkSamplerCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_SAMPLER_CREATE_INFO)
                .magFilter(org.lwjgl.vulkan.VK13.VK_FILTER_LINEAR)
                .minFilter(org.lwjgl.vulkan.VK13.VK_FILTER_LINEAR)
                .mipmapMode(VK_SAMPLER_MIPMAP_MODE_LINEAR)
                .addressModeU(VK_SAMPLER_ADDRESS_MODE_REPEAT)
                .addressModeV(VK_SAMPLER_ADDRESS_MODE_REPEAT)
                .addressModeW(VK_SAMPLER_ADDRESS_MODE_REPEAT)
                .minLod(0.0f)
                .maxLod(1.0f);

            final LongBuffer pSampler = stack.mallocLong(1);
            check(vkCreateSampler(device, createInfo, null, pSampler), "Failed to create sampler");
            sampler = pSampler.get(0);
        }
    }

    private void createSwapchain() {
        try (MemoryStack stack = stackPush()) {
            final VkSurfaceCapabilitiesKHR capabilities = VkSurfaceCapabilitiesKHR.malloc(stack);
            check(vkGetPhysicalDeviceSurfaceCapabilitiesKHR(physicalDevice, surface, capabilities), "Failed to read surface capabilities");

            final SurfaceFormat surfaceFormat = chooseSurfaceFormat(stack);
            final VkExtent2D extent = chooseExtent(stack, capabilities);
            int imageCount = capabilities.minImageCount() + 1;
            if (capabilities.maxImageCount() > 0 && imageCount > capabilities.maxImageCount()) {
                imageCount = capabilities.maxImageCount();
            }

            final VkSwapchainCreateInfoKHR createInfo = VkSwapchainCreateInfoKHR.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_SWAPCHAIN_CREATE_INFO_KHR)
                .surface(surface)
                .minImageCount(imageCount)
                .imageFormat(surfaceFormat.colorFormat)
                .imageColorSpace(surfaceFormat.colorSpace)
                .imageExtent(extent)
                .imageArrayLayers(1)
                .imageUsage(VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT)
                .imageSharingMode(VK_SHARING_MODE_EXCLUSIVE)
                .preTransform(capabilities.currentTransform())
                .compositeAlpha(org.lwjgl.vulkan.KHRSurface.VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR)
                .presentMode(VK_PRESENT_MODE_FIFO_KHR)
                .clipped(true)
                .oldSwapchain(VK_NULL_HANDLE);

            final LongBuffer pSwapchain = stack.mallocLong(1);
            check(vkCreateSwapchainKHR(device, createInfo, null, pSwapchain), "Failed to create swapchain");
            final long swapchainHandle = pSwapchain.get(0);

            final IntBuffer pImageCount = stack.mallocInt(1);
            check(vkGetSwapchainImagesKHR(device, swapchainHandle, pImageCount, null), "Failed to query swapchain images");
            final LongBuffer pImages = stack.mallocLong(pImageCount.get(0));
            check(vkGetSwapchainImagesKHR(device, swapchainHandle, pImageCount, pImages), "Failed to get swapchain images");

            final long[] images = new long[pImageCount.get(0)];
            pImages.get(images);
            final long[] imageViews = new long[images.length];
            for (int i = 0; i < images.length; i++) {
                imageViews[i] = createImageView(images[i], surfaceFormat.colorFormat);
            }
            swapchain = new Swapchain(swapchainHandle, images, imageViews, extent.width(), extent.height(), imageCount, surfaceFormat);
        }
    }

    private SurfaceFormat chooseSurfaceFormat(final MemoryStack stack) {
        final IntBuffer pCount = stack.mallocInt(1);
        check(vkGetPhysicalDeviceSurfaceFormatsKHR(physicalDevice, surface, pCount, null), "Failed to query surface formats");
        final VkSurfaceFormatKHR.Buffer formats = VkSurfaceFormatKHR.malloc(pCount.get(0), stack);
        check(vkGetPhysicalDeviceSurfaceFormatsKHR(physicalDevice, surface, pCount, formats), "Failed to get surface formats");
        for (int i = 0; i < formats.capacity(); i++) {
            final VkSurfaceFormatKHR format = formats.get(i);
            if (format.format() == VK_FORMAT_B8G8R8A8_UNORM) {
                return new SurfaceFormat(format.format(), format.colorSpace());
            }
        }
        return new SurfaceFormat(formats.get(0).format(), formats.get(0).colorSpace());
    }

    private VkExtent2D chooseExtent(final MemoryStack stack, final VkSurfaceCapabilitiesKHR capabilities) {
        if (capabilities.currentExtent().width() != 0xFFFFFFFF) {
            return VkExtent2D.malloc(stack).set(capabilities.currentExtent());
        }

        final IntBuffer pWidth = stack.mallocInt(1);
        final IntBuffer pHeight = stack.mallocInt(1);
        glfwGetFramebufferSize(handle, pWidth, pHeight);
        final int width = Math.max(capabilities.minImageExtent().width(), Math.min(capabilities.maxImageExtent().width(), pWidth.get(0)));
        final int height = Math.max(capabilities.minImageExtent().height(), Math.min(capabilities.maxImageExtent().height(), pHeight.get(0)));
        return VkExtent2D.malloc(stack).set(width, height);
    }

    private long createImageView(final long image, final int format) {
        try (MemoryStack stack = stackPush()) {
            final VkImageViewCreateInfo createInfo = VkImageViewCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_IMAGE_VIEW_CREATE_INFO)
                .image(image)
                .viewType(VK_IMAGE_VIEW_TYPE_2D)
                .format(format);
            createInfo.components()
                .r(org.lwjgl.vulkan.VK13.VK_COMPONENT_SWIZZLE_IDENTITY)
                .g(org.lwjgl.vulkan.VK13.VK_COMPONENT_SWIZZLE_IDENTITY)
                .b(org.lwjgl.vulkan.VK13.VK_COMPONENT_SWIZZLE_IDENTITY)
                .a(org.lwjgl.vulkan.VK13.VK_COMPONENT_SWIZZLE_IDENTITY);
            createInfo.subresourceRange()
                .aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
                .baseMipLevel(0)
                .levelCount(1)
                .baseArrayLayer(0)
                .layerCount(1);

            final LongBuffer pImageView = stack.mallocLong(1);
            check(vkCreateImageView(device, createInfo, null, pImageView), "Failed to create swapchain image view");
            return pImageView.get(0);
        }
    }

    private void createCommandPool() {
        try (MemoryStack stack = stackPush()) {
            final LongBuffer pCommandPool = stack.mallocLong(1);
            check(vkCreateCommandPool(device, org.lwjgl.vulkan.VkCommandPoolCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_COMMAND_POOL_CREATE_INFO)
                .flags(VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT)
                .queueFamilyIndex(queueFamily), null, pCommandPool), "Failed to create command pool");
            commandPool = pCommandPool.get(0);
        }
    }

    private void createCommandBuffers() {
        try (MemoryStack stack = stackPush()) {
            final VkCommandBufferAllocateInfo allocInfo = VkCommandBufferAllocateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_ALLOCATE_INFO)
                .commandPool(commandPool)
                .level(VK_COMMAND_BUFFER_LEVEL_PRIMARY)
                .commandBufferCount(swapchain.images.length);

            final PointerBuffer pCommandBuffers = stack.mallocPointer(swapchain.images.length);
            check(vkAllocateCommandBuffers(device, allocInfo, pCommandBuffers), "Failed to allocate command buffers");
            commandBuffers = new VkCommandBuffer[swapchain.images.length];
            for (int i = 0; i < commandBuffers.length; i++) {
                commandBuffers[i] = new VkCommandBuffer(pCommandBuffers.get(i), device);
            }
        }
    }

    private void createSyncObjects() {
        try (MemoryStack stack = stackPush()) {
            final VkSemaphoreCreateInfo semaphoreInfo = VkSemaphoreCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_SEMAPHORE_CREATE_INFO);
            final VkFenceCreateInfo fenceInfo = VkFenceCreateInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_FENCE_CREATE_INFO)
                .flags(VK_FENCE_CREATE_SIGNALED_BIT);

            imageAvailableSemaphores = new long[swapchain.images.length];
            renderFinishedSemaphores = new long[swapchain.images.length];
            renderFences = new long[swapchain.images.length];
            final LongBuffer pHandle = stack.mallocLong(1);
            for (int i = 0; i < swapchain.images.length; i++) {
                check(vkCreateSemaphore(device, semaphoreInfo, null, pHandle), "Failed to create image-available semaphore");
                imageAvailableSemaphores[i] = pHandle.get(0);
                check(vkCreateSemaphore(device, semaphoreInfo, null, pHandle), "Failed to create render-finished semaphore");
                renderFinishedSemaphores[i] = pHandle.get(0);
                check(vkCreateFence(device, fenceInfo, null, pHandle), "Failed to create render fence");
                renderFences[i] = pHandle.get(0);
            }
        }
    }

    private void drawFrame() {
        if (swapchain.width == 0 || swapchain.height == 0) {
            return;
        }

        final int syncIndex = frameIndex % renderFences.length;
        check(vkWaitForFences(device, renderFences[syncIndex], true, Long.MAX_VALUE), "Failed to wait for render fence");

        try (MemoryStack stack = stackPush()) {
            final IntBuffer pImageIndex = stack.mallocInt(1);
            int result = vkAcquireNextImageKHR(device, swapchain.handle, Long.MAX_VALUE, imageAvailableSemaphores[syncIndex], VK_NULL_HANDLE, pImageIndex);
            if (result == VK_ERROR_OUT_OF_DATE_KHR) {
                recreateSwapchain();
                return;
            }
            if (result != VK_SUCCESS && result != VK_SUBOPTIMAL_KHR) {
                throw new IllegalStateException("Failed to acquire swapchain image: " + result);
            }

            check(vkResetFences(device, renderFences[syncIndex]), "Failed to reset render fence");
            final int imageIndex = pImageIndex.get(0);
            final VkCommandBuffer commandBuffer = commandBuffers[imageIndex];
            check(vkResetCommandBuffer(commandBuffer, 0), "Failed to reset command buffer");
            recordCommandBuffer(commandBuffer, imageIndex);

            final IntBuffer waitStages = stack.ints(VK_PIPELINE_STAGE_COLOR_ATTACHMENT_OUTPUT_BIT);
            final VkSubmitInfo.Buffer submitInfo = VkSubmitInfo.calloc(1, stack)
                .sType(VK_STRUCTURE_TYPE_SUBMIT_INFO)
                .pWaitSemaphores(stack.longs(imageAvailableSemaphores[syncIndex]))
                .pWaitDstStageMask(waitStages)
                .pCommandBuffers(stack.pointers(commandBuffer.address()))
                .pSignalSemaphores(stack.longs(renderFinishedSemaphores[syncIndex]));
            check(vkQueueSubmit(queue, submitInfo, renderFences[syncIndex]), "Failed to submit draw command buffer");

            final VkPresentInfoKHR presentInfo = VkPresentInfoKHR.calloc(stack)
                .sType(org.lwjgl.vulkan.KHRSwapchain.VK_STRUCTURE_TYPE_PRESENT_INFO_KHR)
                .pWaitSemaphores(stack.longs(renderFinishedSemaphores[syncIndex]))
                .swapchainCount(1)
                .pSwapchains(stack.longs(swapchain.handle))
                .pImageIndices(stack.ints(imageIndex));
            result = vkQueuePresentKHR(queue, presentInfo);
            if (result == VK_ERROR_OUT_OF_DATE_KHR || result == VK_SUBOPTIMAL_KHR || framebufferResized) {
                framebufferResized = false;
                recreateSwapchain();
            } else if (result != VK_SUCCESS) {
                throw new IllegalStateException("Failed to present swapchain image: " + result);
            }
            frameIndex++;
        }
    }

    private void recordCommandBuffer(final VkCommandBuffer commandBuffer, final int imageIndex) {
        try (MemoryStack stack = stackPush()) {
            final VkCommandBufferBeginInfo beginInfo = VkCommandBufferBeginInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_COMMAND_BUFFER_BEGIN_INFO)
                .flags(VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT);
            check(vkBeginCommandBuffer(commandBuffer, beginInfo), "Failed to begin command buffer");

            transitionImage(commandBuffer, swapchain.images[imageIndex], swapchain.imageLayouts[imageIndex], VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL);

            final VkClearValue clearValue = VkClearValue.calloc(stack);
            clearValue.color().float32(0, colorBg.getRed());
            clearValue.color().float32(1, colorBg.getGreen());
            clearValue.color().float32(2, colorBg.getBlue());
            clearValue.color().float32(3, colorBg.getAlpha());

            final VkRenderingAttachmentInfo.Buffer colorAttachment = VkRenderingAttachmentInfo.calloc(1, stack)
                .sType(VK_STRUCTURE_TYPE_RENDERING_ATTACHMENT_INFO)
                .imageView(swapchain.imageViews[imageIndex])
                .imageLayout(VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL)
                .loadOp(VK_ATTACHMENT_LOAD_OP_CLEAR)
                .storeOp(VK_ATTACHMENT_STORE_OP_STORE)
                .clearValue(clearValue);

            final VkRenderingInfo renderingInfo = VkRenderingInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_RENDERING_INFO)
                .layerCount(1)
                .pColorAttachments(colorAttachment);
            renderingInfo.renderArea().offset().set(0, 0);
            renderingInfo.renderArea().extent().set(swapchain.width, swapchain.height);

            vkCmdBeginRendering(commandBuffer, renderingInfo);
            imGuiVulkan.renderDrawData(ImGui.getDrawData(), commandBuffer);
            vkCmdEndRendering(commandBuffer);

            ImGui.updatePlatformWindows();
            ImGui.renderPlatformWindowsDefault();

            transitionImage(commandBuffer, swapchain.images[imageIndex], VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL, VK_IMAGE_LAYOUT_PRESENT_SRC_KHR);
            swapchain.imageLayouts[imageIndex] = VK_IMAGE_LAYOUT_PRESENT_SRC_KHR;

            check(vkEndCommandBuffer(commandBuffer), "Failed to end command buffer");
        }
    }

    private void transitionImage(final VkCommandBuffer commandBuffer, final long image, final int oldLayout, final int newLayout) {
        try (MemoryStack stack = stackPush()) {
            final boolean fromColorAttachment = oldLayout == VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL;
            final boolean toPresent = newLayout == VK_IMAGE_LAYOUT_PRESENT_SRC_KHR;
            final VkImageMemoryBarrier2.Buffer barrier = VkImageMemoryBarrier2.calloc(1, stack)
                .sType(VK_STRUCTURE_TYPE_IMAGE_MEMORY_BARRIER_2)
                .srcStageMask(fromColorAttachment ? VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT : VK_PIPELINE_STAGE_2_NONE)
                .srcAccessMask(fromColorAttachment ? VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT : 0)
                .dstStageMask(toPresent ? VK_PIPELINE_STAGE_2_NONE : VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT)
                .dstAccessMask(toPresent ? 0 : VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT)
                .oldLayout(oldLayout)
                .newLayout(newLayout)
                .srcQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .dstQueueFamilyIndex(VK_QUEUE_FAMILY_IGNORED)
                .image(image);
            barrier.subresourceRange()
                .aspectMask(VK_IMAGE_ASPECT_COLOR_BIT)
                .baseMipLevel(0)
                .levelCount(1)
                .baseArrayLayer(0)
                .layerCount(1);

            final VkDependencyInfo dependencyInfo = VkDependencyInfo.calloc(stack)
                .sType(VK_STRUCTURE_TYPE_DEPENDENCY_INFO)
                .pImageMemoryBarriers(barrier);
            vkCmdPipelineBarrier2(commandBuffer, dependencyInfo);
        }
    }

    private void recreateSwapchain() {
        waitForUsableFramebuffer();
        vkDeviceWaitIdle(device);
        destroyFrameResources();
        destroySwapchain();
        createSwapchain();
        createCommandPool();
        createCommandBuffers();
        createSyncObjects();
        frameIndex = 0;
    }

    private void waitForUsableFramebuffer() {
        try (MemoryStack stack = stackPush()) {
            final IntBuffer pWidth = stack.mallocInt(1);
            final IntBuffer pHeight = stack.mallocInt(1);
            do {
                glfwGetFramebufferSize(handle, pWidth, pHeight);
                if (pWidth.get(0) != 0 && pHeight.get(0) != 0) {
                    return;
                }
                glfwWaitEvents();
            } while (true);
        }
    }

    private void destroyVulkan() {
        destroyFrameResources();
        destroySwapchain();
        if (sampler != VK_NULL_HANDLE) {
            vkDestroySampler(device, sampler, null);
        }
        if (descriptorPool != VK_NULL_HANDLE) {
            vkDestroyDescriptorPool(device, descriptorPool, null);
        }
        if (device != null) {
            vkDestroyDevice(device, null);
        }
        if (surface != VK_NULL_HANDLE) {
            vkDestroySurfaceKHR(instance, surface, null);
        }
        if (instance != null) {
            vkDestroyInstance(instance, null);
        }
    }

    private void destroyFrameResources() {
        if (device == null) {
            return;
        }
        for (long fence : renderFences) {
            vkDestroyFence(device, fence, null);
        }
        for (long semaphore : renderFinishedSemaphores) {
            vkDestroySemaphore(device, semaphore, null);
        }
        for (long semaphore : imageAvailableSemaphores) {
            vkDestroySemaphore(device, semaphore, null);
        }
        renderFences = new long[0];
        renderFinishedSemaphores = new long[0];
        imageAvailableSemaphores = new long[0];
        commandBuffers = new VkCommandBuffer[0];
        if (commandPool != VK_NULL_HANDLE) {
            vkDestroyCommandPool(device, commandPool, null);
            commandPool = VK_NULL_HANDLE;
        }
    }

    private void destroySwapchain() {
        if (swapchain == null) {
            return;
        }
        for (long imageView : swapchain.imageViews) {
            vkDestroyImageView(device, imageView, null);
        }
        vkDestroySwapchainKHR(device, swapchain.handle, null);
        swapchain = null;
    }

    private static void check(final int result, final String message) {
        if (result != VK_SUCCESS) {
            throw new IllegalStateException(message + ": " + result);
        }
    }

    public final long getHandle() {
        return handle;
    }

    public final Color getColorBg() {
        return colorBg;
    }

    public static final class Configuration {
        private String title = "ImGui Java Application";
        private int width = 1280;
        private int height = 768;
        private boolean fullScreen;

        public String getTitle() {
            return title;
        }

        public void setTitle(final String title) {
            this.title = title;
        }

        public int getWidth() {
            return width;
        }

        public void setWidth(final int width) {
            this.width = width;
        }

        public int getHeight() {
            return height;
        }

        public void setHeight(final int height) {
            this.height = height;
        }

        public boolean isFullScreen() {
            return fullScreen;
        }

        public void setFullScreen(final boolean fullScreen) {
            this.fullScreen = fullScreen;
        }
    }

    public static final class Color {
        public final float[] data = new float[4];

        public Color(final float red, final float green, final float blue, final float alpha) {
            data[0] = red;
            data[1] = green;
            data[2] = blue;
            data[3] = alpha;
        }

        public float getRed() {
            return data[0];
        }

        public float getGreen() {
            return data[1];
        }

        public float getBlue() {
            return data[2];
        }

        public float getAlpha() {
            return data[3];
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            final Color color = (Color) o;
            return Arrays.equals(data, color.data);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(data);
        }
    }

    private static final class SurfaceFormat {
        private final int colorFormat;
        private final int colorSpace;

        private SurfaceFormat(final int colorFormat, final int colorSpace) {
            this.colorFormat = colorFormat;
            this.colorSpace = colorSpace;
        }
    }

    private static final class Swapchain {
        private final long handle;
        private final long[] images;
        private final long[] imageViews;
        private final int[] imageLayouts;
        private final int width;
        private final int height;
        private final int minImageCount;
        private final SurfaceFormat surfaceFormat;

        private Swapchain(final long handle, final long[] images, final long[] imageViews, final int width, final int height, final int minImageCount,
                          final SurfaceFormat surfaceFormat) {
            this.handle = handle;
            this.images = images;
            this.imageViews = imageViews;
            this.imageLayouts = new int[images.length];
            this.width = width;
            this.height = height;
            this.minImageCount = minImageCount;
            this.surfaceFormat = surfaceFormat;
            Arrays.fill(imageLayouts, VK_IMAGE_LAYOUT_UNDEFINED);
        }
    }
}
