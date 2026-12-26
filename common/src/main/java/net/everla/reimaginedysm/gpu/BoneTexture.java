package net.everla.reimaginedysm.gpu;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;

import java.nio.ByteBuffer;

/** Read-only view of the native bone records for contexts without shader storage. */
final class BoneTexture implements AutoCloseable {
    static final int UNIT = 3; // Model, overlay and lightmap use 0 through 2.
    static final int TEXELS_PER_BONE = GpuPose.BONE_BYTES / (4 * Integer.BYTES);

    private int buffer;
    private int texture;

    int id() {
        return texture;
    }

    void upload(ByteBuffer data) {
        if (buffer == 0) buffer = GL15.glGenBuffers();
        int previous = GL11.glGetInteger(GL31.GL_TEXTURE_BUFFER);
        try {
            GL15.glBindBuffer(GL31.GL_TEXTURE_BUFFER, buffer);
            // Replace the data store so a queued draw can finish using the previous pose.
            GL15.glBufferData(GL31.GL_TEXTURE_BUFFER, data, GL15.GL_STREAM_DRAW);
            if (texture == 0) {
                int bound = GL11.glGetInteger(GL31.GL_TEXTURE_BINDING_BUFFER);
                try {
                    texture = GL11.glGenTextures();
                    GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER, texture);
                    GL31.glTexBuffer(GL31.GL_TEXTURE_BUFFER, GL30.GL_RGBA32UI, buffer);
                    ShaderUtil.requireBuffer(GL31.GL_TEXTURE_BUFFER, data.remaining());
                } finally {
                    GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER, bound);
                }
            }
        } finally {
            GL15.glBindBuffer(GL31.GL_TEXTURE_BUFFER, previous);
        }
    }

    /** Change only the buffer texture binding. Leave Minecraft's 2D texture cache intact. */
    static final class Binding implements AutoCloseable {
        private final int previous;

        Binding(int texture) {
            int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
            try {
                GL13.glActiveTexture(GL13.GL_TEXTURE0 + UNIT);
                previous = GL11.glGetInteger(GL31.GL_TEXTURE_BINDING_BUFFER);
                GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER, texture);
            } finally {
                GL13.glActiveTexture(active);
            }
        }

        @Override public void close() {
            int active = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
            GL13.glActiveTexture(GL13.GL_TEXTURE0 + UNIT);
            GL11.glBindTexture(GL31.GL_TEXTURE_BUFFER, previous);
            GL13.glActiveTexture(active);
        }
    }

    @Override public void close() {
        if (texture != 0) GL11.glDeleteTextures(texture);
        if (buffer != 0) GL15.glDeleteBuffers(buffer);
    }
}
