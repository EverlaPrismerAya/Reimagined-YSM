package net.everla.reimaginedysm.gpu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.everla.reimaginedysm.core.NativeLibLoader;
import net.everla.reimaginedysm.core.YesSteveModel;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;

public final class GpuCapability {
    private enum Backend { CPU, BUFFER_TEXTURE, SHADER_STORAGE }

    private record Support(Backend backend, int maxBones, String reason) {}

    // The native mesh stores the zero-based bone index as an unsigned short.
    private static final int MAX_BONES = 1 << Short.SIZE;
    private static volatile Support support;

    private GpuCapability() {}

    public static boolean isAvailable() {
        return current().backend != Backend.CPU;
    }

    /** Compute passes also need writable shader storage, unlike ordinary skinning. */
    public static boolean supportsCompute() {
        return current().backend == Backend.SHADER_STORAGE;
    }

    static boolean usesBufferTexture() {
        return current().backend == Backend.BUFFER_TEXTURE;
    }

    static boolean canDraw(int bones) {
        return bones > 0 && bones <= current().maxBones;
    }

    public static String getReason() {
        return current().reason;
    }

    private static Support current() {
        if (support == null) check();
        return support;
    }

    public static synchronized void check() {
        if (support != null) return;
        support = detect();
        YesSteveModel.LOGGER.info("Model skinning: {} ({})", support.backend, support.reason);
    }

    private static Support disabled(String reason) {
        return new Support(Backend.CPU, 0, reason);
    }

    private static Support detect() {
        if (System.getProperty("REIMAGINED_YSM_DISABLE_GPU") != null) {
            return disabled("GPU renderer disabled");
        }
        if (!NativeLibLoader.isLoaded()) return disabled("native ysm-core not loaded");

        try {
            RenderSystem.assertOnRenderThreadOrInit();
            var caps = GL.getCapabilities();
            String version = GL11.glGetString(GL11.GL_VERSION);
            if (version == null) return disabled("GL version not available");
            String device = "GL " + version + ", " + GL11.glGetString(GL11.GL_RENDERER);
            // The storage and compute shaders use GLSL 4.30 even on drivers exposing individual extensions.
            if (caps.OpenGL43) return new Support(Backend.SHADER_STORAGE, MAX_BONES, device);
            if (!caps.OpenGL41) return disabled("OpenGL 4.1 required, got " + version);
            if (GL11.glGetInteger(GL20.GL_MAX_VERTEX_TEXTURE_IMAGE_UNITS) < 1) {
                return disabled("vertex texture fetch unavailable");
            }
            int maxBones = GL11.glGetInteger(GL31.GL_MAX_TEXTURE_BUFFER_SIZE) / BoneTexture.TEXELS_PER_BONE;
            if (maxBones < 1) return disabled("buffer textures unavailable");
            return new Support(Backend.BUFFER_TEXTURE, Math.min(maxBones, MAX_BONES), device);
        } catch (RuntimeException | LinkageError failure) {
            return disabled("GL capabilities not available: " + failure.getMessage());
        }
    }
}
