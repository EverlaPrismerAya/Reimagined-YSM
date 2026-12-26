package net.everla.reimaginedysm.gpu;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL40;
import org.lwjgl.opengl.GL41;

import java.io.IOException;

/** Skin into the entity buffer expected by Iris without compute shaders. */
final class SkinningFeedback implements AutoCloseable {
    private static final int VERTEX_BYTES = 32;
    private final int vao;

    static int link() throws IOException {
        String vertex = "#version 410 core\n" + ShaderUtil.loadResource("/bone_data.glsl") + "\n"
                + ShaderUtil.loadResource("/bone_xform.vsh");
        int vs = ShaderUtil.compileShader(GL20.GL_VERTEX_SHADER, vertex, "bone_xform.vsh");
        int program = ShaderUtil.linkProgramWith(p -> GL30.glTransformFeedbackVaryings(p,
                new String[]{"positionColor", "uvOverlayLight", "packedNormal"}, GL30.GL_INTERLEAVED_ATTRIBS), vs);
        GL41.glProgramUniform1i(program, GL20.glGetUniformLocation(program, "boneTable"), BoneTexture.UNIT);
        return program;
    }

    private SkinningFeedback(int vbo) {
        vao = GL30.glGenVertexArrays();
        int oldVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int oldBuffer = GL11.glGetInteger(GL15.GL_ARRAY_BUFFER_BINDING);
        try {
            GL30.glBindVertexArray(vao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
            // One instance per quad. Attributes 0..3 and 4..7 hold the two halves of each corner.
            for (int i = 0; i < 8; i++) {
                long at = (i % 4) * VERTEX_BYTES + (i / 4) * (VERTEX_BYTES / 2);
                GL30.glVertexAttribIPointer(i, 4, GL11.GL_UNSIGNED_INT, 4 * VERTEX_BYTES, at);
                GL20.glEnableVertexAttribArray(i);
                GL33.glVertexAttribDivisor(i, 1);
            }
        } finally {
            GL30.glBindVertexArray(oldVao);
            GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, oldBuffer);
        }
    }

    // Leave other renderers' captures and primitive counts alone, even when paused.
    static boolean available() {
        return GL11.glGetInteger(GL40.GL_TRANSFORM_FEEDBACK_BINDING) == 0
                && !GL11.glGetBoolean(GL40.GL_TRANSFORM_FEEDBACK_BUFFER_ACTIVE)
                && !GL11.glIsEnabled(GL30.GL_RASTERIZER_DISCARD)
                && GL30.glGetIntegeri(GL30.GL_TRANSFORM_FEEDBACK_BUFFER_BINDING, 0) == 0;
    }

    static boolean transform(GpuMesh mesh, int destination, int bones) {
        if (mesh.vertexCount % 4 != 0) return false;
        if (mesh.feedback == null) mesh.feedback = new SkinningFeedback(mesh.vbo);
        int vao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int buffer = GL11.glGetInteger(GL30.GL_TRANSFORM_FEEDBACK_BUFFER_BINDING);
        try (var matrices = new BoneTexture.Binding(bones)) {
            GL30.glBindVertexArray(mesh.feedback.vao);
            GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER, 0, destination);
            GL11.glEnable(GL30.GL_RASTERIZER_DISCARD);
            GL30.glBeginTransformFeedback(GL11.GL_POINTS);
            try {
                GL33.glDrawArraysInstanced(GL11.GL_POINTS, 0, 4, mesh.vertexCount / 4);
            } finally {
                GL30.glEndTransformFeedback();
            }
        } finally {
            GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);
            GL30.glBindVertexArray(vao);
            GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER, 0, 0);
            GL15.glBindBuffer(GL30.GL_TRANSFORM_FEEDBACK_BUFFER, buffer);
        }
        return true;
    }

    @Override public void close() {
        GL30.glDeleteVertexArrays(vao);
    }
}
