package net.everla.reimaginedysm.gpu;

import com.elfmcys.yesstevemodel.geckolib3.geo.GroupEffectRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.render.built.GeoBone;
import com.elfmcys.yesstevemodel.geckolib3.geo.render.built.GeoModel;
import com.elfmcys.yesstevemodel.resource.models.GeometryDescription;
import com.mojang.blaze3d.systems.RenderSystem;
import net.everla.reimaginedysm.core.NativeLibLoader;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;

import static org.lwjgl.opengl.CGL.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.*;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.opengl.GL30.*;
import static org.lwjgl.opengl.GL31.*;
import static org.lwjgl.opengl.GL33.*;
import static org.lwjgl.opengl.GL40.*;

/** Pixel and resource checks that use the packaged native mesh builder and skinning shader. */
public final class VerifySkinning {
    // LWJGL's CGL bindings only name the 3.2 and legacy profiles.
    private static final int GL_4_1_CORE = 0x4100;

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    static void noError(String where) {
        int error = glGetError();
        check(error == GL_NO_ERROR, where + " GL error: 0x" + Integer.toHexString(error));
    }

    public static void main(String[] args) throws Exception {
        try (var stack = MemoryStack.stackPush()) {
            var format = stack.mallocPointer(1);
            var context = stack.mallocPointer(1);
            var attributes = stack.ints(kCGLPFAOpenGLProfile, GL_4_1_CORE,
                    kCGLPFAAccelerated, kCGLPFAAllowOfflineRenderers, 0);
            check(CGLChoosePixelFormat(attributes, format, stack.mallocInt(1)) == 0 && format.get(0) != 0, "No GL 4.1 pixel format");
            try {
                check(CGLCreateContext(format.get(0), 0, context) == 0, "Cannot create CGL context");
            } finally {
                CGLReleasePixelFormat(format.get(0));
            }
            try {
                check(CGLSetCurrentContext(context.get(0)) == 0, "Cannot activate CGL context");
                GL.createCapabilities();
                System.out.println("GL " + glGetString(GL_VERSION) + " on " + glGetString(GL_RENDERER));
                RenderSystem.initRenderThread();
                NativeLibLoader.init();
                check(NativeLibLoader.isLoaded(), "Native library unavailable");
                check(GpuCapability.usesBufferTexture() && !GpuCapability.supportsCompute(), GpuCapability.getReason());
                check(BoneSkinShader.ensureCompiled(), "Cannot compile skinning program");
                noError("program link");
                run();
                System.out.println("OK");
            } finally {
                GL.setCapabilities(null);
                CGLSetCurrentContext(0);
                CGLReleaseContext(context.get(0));
            }
        }
    }

    private static void checkFeedbackState() {
        int object = glGenTransformFeedbacks();
        glBindTransformFeedback(GL_TRANSFORM_FEEDBACK, object);
        check(!SkinningFeedback.available(), "would reuse another renderer's feedback object");
        glBindTransformFeedback(GL_TRANSFORM_FEEDBACK, 0);
        glDeleteTransformFeedbacks(object);

        int buffer = glGenBuffers();
        glBindBuffer(GL_TRANSFORM_FEEDBACK_BUFFER, buffer);
        glBufferData(GL_TRANSFORM_FEEDBACK_BUFFER, 192, GL_DYNAMIC_READ);
        glBindBufferRange(GL_TRANSFORM_FEEDBACK_BUFFER, 0, buffer, 16, 176);
        check(!SkinningFeedback.available(), "would overwrite an indexed buffer");
        check(glGetIntegeri(GL_TRANSFORM_FEEDBACK_BUFFER_BINDING, 0) == buffer, "lost indexed buffer");
        check(glGetIntegeri(GL_TRANSFORM_FEEDBACK_BUFFER_START, 0) == 16, "lost buffer range");
        glBindBufferBase(GL_TRANSFORM_FEEDBACK_BUFFER, 0, 0);
        glDeleteBuffers(buffer);

        glEnable(GL_RASTERIZER_DISCARD);
        check(!SkinningFeedback.available(), "would interrupt rasterizer discard");
        glDisable(GL_RASTERIZER_DISCARD);
        check(SkinningFeedback.available(), "feedback unavailable");
        noError("feedback state");
    }

    private static void checkFeedback() {
        checkFeedbackState();
        var model = fixture(2);
        var bone = model.bakedBones.getLast();
        var second = new GeoModel.BakedCube();
        second.cullable = true;
        var face = new GeoModel.BakedQuad();
        System.arraycopy(bone.cubes.getFirst().quads.getFirst().positions, 0, face.positions, 0, 12);
        face.normal[0] = -1;
        for (int i = 0; i < 4; i++) {
            face.positions[i * 3 + 2] = .25f;
            face.uvs[i * 2] = .5f;
            face.uvs[i * 2 + 1] = i * .25f;
        }
        second.quads.add(face);
        bone.cubes.add(second);
        var mesh = GpuRenderPath.getOrBuildMesh(model);
        check(mesh.vertexCount == 8, "expected two quads");
        float[] params = parameters(mesh.boneCount);
        int bones = pose(model, params, .5f);
        var instance = mesh.pose(params);
        instance.ensureXformBuffers(mesh);
        int output = instance.xformVbo();
        int vao = glGetInteger(GL_VERTEX_ARRAY_BINDING);
        int sentinel = glGenBuffers();
        glBindBuffer(GL_TRANSFORM_FEEDBACK_BUFFER, sentinel);
        check(BoneXformCompute.ensureCompiled(), "feedback program");
        glUseProgram(BoneXformCompute.program());
        glUniform4f(BoneXformCompute.locColor(), 1, .5f, 0, 1);
        glUniform1i(BoneXformCompute.locOverlay(), 0x10002);

        // The second quad crosses the culling plane as the view moves.
        ByteBuffer data = ByteBuffer.allocateDirect(8 * 36).order(ByteOrder.nativeOrder());
        for (int pass = 0; pass < 2; pass++) {
            Matrix4f view = new Matrix4f().translate(0, 0, pass == 0 ? -.5f : .5f);
            glUniformMatrix4fv(BoneXformCompute.locModelView(), false, view.get(new float[16]));
            check(SkinningFeedback.transform(mesh, output, bones), "feedback dispatch");
            check(!glIsEnabled(GL_RASTERIZER_DISCARD), "rasterizer still disabled");
            check(glGetInteger(GL_VERTEX_ARRAY_BINDING) == vao, "VAO binding changed");
            check(glGetInteger(GL_TRANSFORM_FEEDBACK_BUFFER_BINDING) == sentinel, "feedback binding changed");
            check(glGetIntegeri(GL_TRANSFORM_FEEDBACK_BUFFER_BINDING, 0) == 0, "feedback target leaked");
            glBindBuffer(GL_ARRAY_BUFFER, output);
            glGetBufferSubData(GL_ARRAY_BUFFER, 0, data);
            for (int i = 0; i < 8; i++) {
                int o = i * 36;
                boolean culled = i >= 4 && pass == 1;
                float x = data.getFloat(o), y = data.getFloat(o + 4), z = data.getFloat(o + 8);
                if (culled) {
                    check(x == 2 && y == 2 && z == 2, "back face visible");
                } else {
                    check(Math.abs(x - .5f) == .25f && Math.abs(y) == .25f && z == (i < 4 ? 0 : .25f),
                            "position at corner " + i);
                }
                check(data.getInt(o + 12) == 0xff0080ff, "color");
                check(data.getFloat(o + 16) == (i < 4 ? 0 : .5f), "u");
                check(data.getFloat(o + 20) == (i < 4 ? 0 : (i - 4) * .25f), "v");
                check(data.getInt(o + 24) == 0x10002 && data.getInt(o + 28) == 0x300020, "overlay/light");
                check(data.getInt(o + 32) == (i < 4 || culled ? 0x7f0000 : 0x81), "packed normal");
            }
        }
        glUseProgram(0);
        glBindVertexArray(0);
        glDeleteBuffers(sentinel);
        GpuRenderPath.disposeMesh(model);
        check(!glIsBuffer(output) && !glIsVertexArray(vao), "feedback leak");
        noError("entity transform");
    }

    private static void checkSamplers() {
        int sampler = glGenSamplers();
        glBindSampler(3, sampler);
        glBindSampler(5, sampler);
        glActiveTexture(GL_TEXTURE0);
        try (var saved = GroupEffectRenderer.coordinate()) {
            noError("group state capture");
            glBindSampler(3, 0);
            glBindSampler(5, 0);
        }
        check(glGetInteger(GL_ACTIVE_TEXTURE) == GL_TEXTURE0, "group active texture");
        for (int unit : new int[]{3, 5}) {
            glActiveTexture(GL_TEXTURE0 + unit);
            check(sampler == glGetInteger(GL_SAMPLER_BINDING), "sampler changed on unit " + unit);
        }
        glDeleteSamplers(sampler);
        noError("group state restore");
    }

    private static void checkMixedModel() {
        var model = fixture(2);
        var bone = model.bakedBones.getLast();
        bone.extraCullingGroup = 0;
        var translucent = new GeoModel.BakedQuad();
        translucent.isTranslucent = true;
        translucent.normal[2] = 1;
        var faces = bone.cubes.getFirst().quads;
        System.arraycopy(faces.getFirst().positions, 0, translucent.positions, 0, 12);
        faces.add(translucent);
        model.hasGroupStyles = true;
        var slices = model.renderPartition().texture(0, GpuCapability.supportsCompute());
        check(slices.ordinaryFaces() == 1 && slices.effectFaces() == 1, "partition lost a face");
        var base = GpuRenderPath.getOrBuildMesh(slices.ordinary());
        var effect = GpuRenderPath.getOrBuildMesh(slices.effects());
        check(base.indexCount == 6 && effect.indexCount == 6, "wrong index ranges");
        check(base.groups == null && effect.groups == null, "allocated compute resources");
        model.freeNativeCache();
        check(!glIsVertexArray(base.vao) && !glIsVertexArray(effect.vao), "view leak");
        noError("mixed model");
    }

    static GeoModel fixture(int count) {
        var geometry = new GeometryDescription("test", 1, 1, 1, 1, new double[3]);
        var model = new GeoModel(new GeoBone[0], new String[35][0], new boolean[3], geometry, new boolean[1]);
        model.bakedBones = new ArrayList<>();
        for (int i = 0; i < count; ++i) {
            var bone = new GeoModel.BakedBone();
            bone.partMask = 3;
            model.bakedBones.add(bone);
        }
        var quad = new GeoModel.BakedQuad();
        float[] vertices = {-.25f, -.25f, 0, .25f, -.25f, 0, .25f, .25f, 0, -.25f, .25f, 0};
        System.arraycopy(vertices, 0, quad.positions, 0, vertices.length);
        quad.normal[2] = 1;
        var cube = new GeoModel.BakedCube();
        cube.quads.add(quad);
        model.bakedBones.getLast().cubes.add(cube);
        model.bakedBones.getLast().parentIdx = 0;
        return model;
    }

    private static void texture(int unit, int size, ByteBuffer pixels) {
        glActiveTexture(GL_TEXTURE0 + unit);
        glBindTexture(GL_TEXTURE_2D, glGenTextures());
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
        glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, size, size, 0, GL_RGBA, GL_UNSIGNED_BYTE, pixels);
    }

    private static float[] parameters(int bones) {
        float[] values = new float[bones * 12];
        for (int i = 0; i < bones; i++) Arrays.fill(values, i * 12 + 6, i * 12 + 9, 1);
        return values;
    }

    private static int pose(GeoModel model, float[] params, float x) {
        return GpuRenderPath.prepareBones(model, params, new Matrix4f().translate(x, 0, 0),
                new Matrix3f(), 0x300020, false);
    }

    private static void draw(GpuMesh mesh, int texture, int center, int alphaMode, int opacity, boolean fog) {
        draw(mesh, texture, center, alphaMode, (fog ? 0xff000000 : 0x3cb4dc00) | opacity, fog, "base");
    }

    private static void draw(GpuMesh mesh, int texture, int center, int alphaMode, int color, boolean fog, String label) {
        glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);
        glUniform1i(BoneSkinShader.locAlphaMode(), alphaMode);
        glUniform1f(BoneSkinShader.locFogStart(), fog ? 0 : 8);
        glUniform1f(BoneSkinShader.locFogEnd(), fog ? .1f : 16);
        try (var bound = new BoneTexture.Binding(texture)) {
            check(glGetInteger(GL_ACTIVE_TEXTURE) == GL_TEXTURE4, "draw changed active unit");
            glDrawElements(GL_TRIANGLES, mesh.indexCount, GL_UNSIGNED_INT, 0L);
        }
        check(glGetInteger(GL_ACTIVE_TEXTURE) == GL_TEXTURE4, "unbind changed active unit");
        ByteBuffer out = ByteBuffer.allocateDirect(64 * 64 * 4);
        glReadPixels(0, 0, 64, 64, GL_RGBA, GL_UNSIGNED_BYTE, out);
        noError("draw and read");
        for (int y = 0; y < 64; ++y) {
            for (int x = 0; x < 64; ++x) {
                boolean lit = center >= 0 && x >= center - 8 && x < center + 8 && y >= 24 && y < 40;
                int actual = out.getInt((y * 64 + x) * 4);
                if (actual != (lit ? color : 0)) {
                    throw new AssertionError(label + " pixel at " + x + "," + y + " expected "
                            + Integer.toHexString(lit ? color : 0) + " got " + Integer.toHexString(actual));
                }
            }
        }
        System.out.println("Verified " + label + " at x=" + center + ", alpha mode " + alphaMode + ", fog " + fog);
    }

    static void run() {
        glBindFramebuffer(GL_FRAMEBUFFER, glGenFramebuffers());
        attach(GL_COLOR_ATTACHMENT0, GL_RGBA8);
        attach(GL_DEPTH_ATTACHMENT, GL_DEPTH_COMPONENT24);
        check(glCheckFramebufferStatus(GL_FRAMEBUFFER) == GL_FRAMEBUFFER_COMPLETE, "framebuffer");
        glViewport(0, 0, 64, 64);
        glEnable(GL_DEPTH_TEST);
        glDisable(GL_DITHER);
        glClearColor(0, 0, 0, 0);

        checkSkinning();
        checkFeedback();
        checkMixedModel();
        checkSamplers();
    }

    private static void attach(int attachment, int format) {
        int buffer = glGenRenderbuffers();
        glBindRenderbuffer(GL_RENDERBUFFER, buffer);
        glRenderbufferStorage(GL_RENDERBUFFER, format, 64, 64);
        glFramebufferRenderbuffer(GL_FRAMEBUFFER, attachment, GL_RENDERBUFFER, buffer);
    }

    private static void checkSkinning() {
        int max = Math.min(65536, glGetInteger(GL_MAX_TEXTURE_BUFFER_SIZE) / 9);
        System.out.println("Texture limit " + glGetInteger(GL_MAX_TEXTURE_BUFFER_SIZE) + " texels, usable bones " + max);
        check(GpuCapability.canDraw(max) && !GpuCapability.canDraw(max + 1) && !GpuCapability.canDraw(0), "bone limits");
        var model = fixture(513);
        var mesh = GpuRenderPath.getOrBuildMesh(model);
        check(mesh.vertexCount == 4 && mesh.indexCount == 6, "Unexpected native mesh");
        noError("mesh");
        float[] a = parameters(mesh.boneCount);
        check(!GpuRenderPath.canRender(model, new float[a.length - 1]), "truncated pose");
        float[] b = a.clone();
        glBindVertexArray(mesh.vao);
        glUseProgram(BoneSkinShader.program());
        glUniformMatrix4fv(BoneSkinShader.locProj(), false, new Matrix4f().get(new float[16]));
        glUniform4f(BoneSkinShader.locColor(), 1, 1, 1, 1);
        glUniform4f(BoneSkinShader.locFogColor(), 1, 0, 0, 1);
        glUniform3f(BoneSkinShader.locLight0(), 0, 0, 1);
        glUniform3f(BoneSkinShader.locLight1(), 0, 0, 1);
        var white = ByteBuffer.allocateDirect(4).putInt(0, 0xffffffff);
        texture(0, 1, white);
        texture(1, 1, white);
        texture(2, 16, ByteBuffer.allocateDirect(1024).putInt((3 * 16 + 2) * 4, 0x3cb4dcff));
        int sentinel = glGenTextures(), other = glGenTextures(), previous = glGenBuffers();
        glActiveTexture(GL_TEXTURE3);
        glBindTexture(GL_TEXTURE_BUFFER, sentinel);
        glActiveTexture(GL_TEXTURE4);
        glBindTexture(GL_TEXTURE_BUFFER, other);
        glBindBuffer(GL_TEXTURE_BUFFER, previous);
        noError("initial setup");
        int left = pose(model, a, -.5f);
        int right = pose(model, b, .5f);
        check(left != right && glIsTexture(left) && glIsTexture(right), "separate textures");
        check(glGetInteger(GL_TEXTURE_BUFFER) == previous && glGetInteger(GL_TEXTURE_BINDING_BUFFER) == other,
                "upload binding restoration");
        noError("upload");
        draw(mesh, left, 16, 1, 255, false);
        draw(mesh, right, 48, 1, 255, false);
        // Hide descendants of the root in one pose. The other pose still uses the same VBO.
        a[10] = 1;
        check(pose(model, a, -.5f) == left, "changed texture ID");
        draw(mesh, left, -1, 1, 255, false);
        draw(mesh, right, 48, 1, 255, false);
        a[10] = 0;
        pose(model, a, 0);
        draw(mesh, left, 32, 1, 255, false);
        // A nearer depth value should reject all fragments.
        glClearDepth(.25);
        draw(mesh, right, -1, 1, 255, false);
        glClearDepth(1);
        draw(mesh, right, 48, 1, 255, true);
        draw(mesh, left, -1, 2, 255, false);
        texture(1, 2, ByteBuffer.allocateDirect(16).putInt(12, 0xff000000));
        glActiveTexture(GL_TEXTURE4);
        glUniform1i(BoneSkinShader.locOverlay(), 0x10001);
        draw(mesh, left, 32, 1, 0x3c0000ff, false, "overlay");
        glUniform1i(BoneSkinShader.locOverlay(), 0);
        texture(1, 1, white);
        glActiveTexture(GL_TEXTURE4);
        GpuRenderPath.prepareBones(model, a, new Matrix4f(), new Matrix3f().rotationY((float) Math.PI), 0x300020, false);
        draw(mesh, left, 32, 1, 0x184858ff, false, "normal matrix");
        // Hide only the last bone, then show it again with a translucent texture.
        a[512 * 12 + 9] = 1;
        pose(model, a, 0);
        draw(mesh, left, -1, 1, 255, false);
        a[512 * 12 + 9] = 0;
        pose(model, a, 0);
        texture(0, 1, white.putInt(0, 0xffffff80));
        glActiveTexture(GL_TEXTURE4);
        draw(mesh, right, -1, 1, 128, false);
        draw(mesh, left, 32, 2, 128, false);
        glActiveTexture(GL_TEXTURE3);
        check(glGetInteger(GL_TEXTURE_BINDING_BUFFER) == sentinel, "draw binding restoration");
        glUseProgram(0);
        glBindVertexArray(0);
        mesh.cleanupPoses(true);
        check(!glIsTexture(left) && !glIsTexture(right), "pose leak");
        int rebuilt = pose(model, a, 0);
        check(glIsTexture(rebuilt), "pose recreation");
        GpuRenderPath.disposeMesh(model);
        glDeleteTextures(sentinel);
        glDeleteTextures(other);
        glDeleteBuffers(previous);
        noError("dispose");
        check(!glIsTexture(rebuilt) && !glIsVertexArray(mesh.vao), "mesh leak");
    }
}
