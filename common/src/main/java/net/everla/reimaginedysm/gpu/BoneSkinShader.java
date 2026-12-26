package net.everla.reimaginedysm.gpu;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.util.log.ChatLogger;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL41;

public final class BoneSkinShader {
    public static final int ssbo = 0;
    private static int program = 0;
    private static int locProj = -1;
    private static int locColor = -1;
    private static int locOverlay = -1;
    private static int locFogStart = -1;
    private static int locFogEnd = -1;
    private static int locFogColor = -1;
    private static int locFogShape = -1;
    private static int locLight0 = -1;
    private static int locLight1 = -1;
    private static int locAlphaMode = -1;
    private static boolean failed = false;

    public static synchronized boolean ensureCompiled() {
        if (program != 0) return true;
        if (failed) return false;
        RenderSystem.assertOnRenderThreadOrInit();

        try {
            boolean texture = GpuCapability.usesBufferTexture();
            String version = texture ? "#version 410 core\n" : "#version 430 core\n";
            String vertex = version + ShaderUtil.loadResource("/bone_data.glsl") + "\n"
                    + ShaderUtil.loadResource("/bone_skin.vsh");
            String fragment = version + ShaderUtil.loadResource("/bone_skin.fsh");
            int vs = ShaderUtil.compileShader(GL20.GL_VERTEX_SHADER, vertex, "bone_skin.vsh");
            int fs;
            try {
                fs = ShaderUtil.compileShader(GL20.GL_FRAGMENT_SHADER, fragment, "bone_skin.fsh");
            } catch (RuntimeException failure) {
                GL20.glDeleteShader(vs);
                throw failure;
            }
            int prog = ShaderUtil.linkProgramWith(p -> {
                GL20.glBindAttribLocation(p, 0, "a_position");
                GL20.glBindAttribLocation(p, 1, "a_uv");
                GL20.glBindAttribLocation(p, 2, "a_normal");
                GL20.glBindAttribLocation(p, 3, "a_boneId");
                GL20.glBindAttribLocation(p, 4, "a_cullable");
            }, vs, fs);

            locProj = GL20.glGetUniformLocation(prog, "u_proj");
            locColor = GL20.glGetUniformLocation(prog, "u_color");
            locOverlay = GL20.glGetUniformLocation(prog, "u_packedOverlay");
            locFogStart = GL20.glGetUniformLocation(prog, "u_fogStart");
            locFogEnd = GL20.glGetUniformLocation(prog, "u_fogEnd");
            locFogColor = GL20.glGetUniformLocation(prog, "u_fogColor");
            locFogShape = GL20.glGetUniformLocation(prog, "u_fogShape");
            locLight0 = GL20.glGetUniformLocation(prog, "u_light0");
            locLight1 = GL20.glGetUniformLocation(prog, "u_light1");
            locAlphaMode = GL20.glGetUniformLocation(prog, "u_alphaMode");

            GL41.glProgramUniform1i(prog, GL20.glGetUniformLocation(prog, "Sampler0"), 0);
            GL41.glProgramUniform1i(prog, GL20.glGetUniformLocation(prog, "Sampler1"), 1);
            GL41.glProgramUniform1i(prog, GL20.glGetUniformLocation(prog, "Sampler2"), 2);
            if (texture) {
                GL41.glProgramUniform1i(prog, GL20.glGetUniformLocation(prog, "boneTable"), BoneTexture.UNIT);
            }

            program = prog;
            return true;
        } catch (Exception | LinkageError failure) {
            failed = true;
            YesSteveModel.LOGGER.error("Failed to compile the skinning shader", failure);
            if (Minecraft.getInstance() != null) {
                ChatLogger.INSTANCE.logFormatted("Failed to compile shader program, please check the log");
            }
            return false;
        }
    }

    public static int program() {
        return program;
    }

    public static int locProj() {
        return locProj;
    }

    public static int locColor() {
        return locColor;
    }

    public static int locOverlay() {
        return locOverlay;
    }

    public static int locFogStart() {
        return locFogStart;
    }

    public static int locFogEnd() {
        return locFogEnd;
    }

    public static int locFogColor() {
        return locFogColor;
    }

    public static int locFogShape() {
        return locFogShape;
    }

    public static int locLight0() {
        return locLight0;
    }

    public static int locLight1() {
        return locLight1;
    }

    public static int locAlphaMode() {
        return locAlphaMode;
    }

}
