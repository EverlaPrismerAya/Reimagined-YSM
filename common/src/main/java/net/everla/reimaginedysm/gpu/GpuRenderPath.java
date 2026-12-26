package net.everla.reimaginedysm.gpu;

import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.render.built.GeoModel;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.PoseStack;
import net.everla.reimaginedysm.core.YesSteveModel;
import net.everla.reimaginedysm.mixin.client.RenderSystemAccessor;
import net.everla.ysmPhysLib.GpuPhysics;
import net.everla.ysmPhysLib.WorldPhysicsContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.*;

import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class GpuRenderPath {
    private static final float[] rootPoseScratch = new float[16];
    private static final float[] rootNormalScratch = new float[9];
    private static final float[] projScratch = new float[16];
    private static final Matrix4f projMVScratch = new Matrix4f();
    private static final Vector3f[] currentLights = new Vector3f[2];
    private static final ConcurrentHashMap<Long, GpuMesh> meshMap = new ConcurrentHashMap<>();
    // A failed allocation should not be retried for every instance on every frame.
    private static final Set<GeoModel> failedUploads = Collections.newSetFromMap(new WeakHashMap<>());
    private static final AtomicLong ref = new AtomicLong(1);
    private static final Matrix4f pivotAbsScratchMat = new Matrix4f();
    private static int[] pivotAbsPathScratch = new int[64];

    static boolean canRender(GeoModel source, float[] parameters) {
        if (source.bakedBones == null || parameters == null) return false;
        int bones = source.bakedBones.size();
        return GpuCapability.canDraw(bones) && parameters.length / 12 >= bones
                && (!GpuCapability.usesBufferTexture() || !failedUploads.contains(source));
    }

    static void markUploadFailed(GeoModel source, Throwable failure) {
        failedUploads.add(source);
        YesSteveModel.LOGGER.error("Could not prepare the OpenGL 4.1 model, using CPU rendering", failure);
    }

    public static boolean tryRender(
            GeoModel model,
            PoseStack.Pose pose,
            float[] boneParams,
            float[] stateBuffer,
            int textureIndex,
            int renderPartMask,
            int packedLight,
            int packedOverlay,
            float r, float g, float b, float a,
            ResourceLocation textureLocation
    ) {
        GeoModel source = model.renderSource == null ? model : model.renderSource;
        if (!canRender(source, boneParams) || !BoneSkinShader.ensureCompiled()) return false;
        boolean texture = GpuCapability.usesBufferTexture();

        Matrix4f rootPose = pose.pose();
        Matrix3f rootNormal = pose.normal();
        Matrix4f projMat = RenderSystem.getProjectionMatrix();
        Matrix4f mvMat = RenderSystem.getModelViewMatrix();

        projMat.mul(mvMat, projMVScratch);
        projMVScratch.get(projScratch);

        GpuMesh mesh;
        int drawBones;
        try {
            mesh = getOrBuildMesh(model);
            if (mesh == null) return false;
            updatePivotAbsStateBuffer(model, boneParams, stateBuffer);
            drawBones = prepareBones(model, boneParams, rootPose, rootNormal, packedLight, false);
        } catch (RuntimeException | LinkageError failure) {
            if (!texture) throw failure;
            markUploadFailed(source, failure);
            BufferUploader.invalidate();
            return false;
        }

        RenderSystem.disableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();

        Minecraft mc = Minecraft.getInstance();
        AbstractTexture modelTex = mc.getTextureManager().getTexture(textureLocation);
        int modelTexId = modelTex.getId();

        GlStateManager._activeTexture(GL13.GL_TEXTURE0 + 2);
        mc.gameRenderer.lightTexture().turnOnLightLayer();

        GlStateManager._activeTexture(GL13.GL_TEXTURE0 + 1);
        mc.gameRenderer.overlayTexture().setupOverlayColor();
        GlStateManager._bindTexture(RenderSystem.getShaderTexture(1)); // overlayTexture里的texture没getter，固定bind 1

        GlStateManager._activeTexture(GL13.GL_TEXTURE0);
        GlStateManager._bindTexture(modelTexId);

        try (var binding = texture ? new BoneTexture.Binding(drawBones) : null) {
            if (!texture) GL43.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER, BoneSkinShader.ssbo, drawBones);
            draw(mesh, model.isTranslucentTexture(textureIndex), renderPartMask, packedOverlay, r, g, b, a);
        } finally {
            if (!texture) {
                GL43.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER, BoneSkinShader.ssbo, 0);
                GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER, 0);
            }
            GlStateManager._glUseProgram(0);
            BufferUploader.invalidate();
            GlStateManager._glBindVertexArray(0);
            mc.gameRenderer.lightTexture().turnOffLightLayer();
        }
        return true;
    }

    private static void draw(GpuMesh mesh, boolean translucent, int renderPartMask, int packedOverlay,
                             float r, float g, float b, float a) {
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        float[] fogColor = RenderSystem.getShaderFogColor();
        int fogShape = RenderSystem.getShaderFogShape().getIndex();

        GlStateManager._glUseProgram(BoneSkinShader.program());
        if (BoneSkinShader.locProj() >= 0) GL20.glUniformMatrix4fv(BoneSkinShader.locProj(), false, projScratch);
        if (BoneSkinShader.locColor() >= 0) GL20.glUniform4f(BoneSkinShader.locColor(), r, g, b, a);
        if (BoneSkinShader.locOverlay() >= 0) GL20.glUniform1i(BoneSkinShader.locOverlay(), packedOverlay);
        if (BoneSkinShader.locFogStart() >= 0) GL20.glUniform1f(BoneSkinShader.locFogStart(), fogStart);
        if (BoneSkinShader.locFogEnd() >= 0) GL20.glUniform1f(BoneSkinShader.locFogEnd(), fogEnd);

        if (BoneSkinShader.locFogColor() >= 0)
            GL20.glUniform4f(BoneSkinShader.locFogColor(), fogColor[0], fogColor[1], fogColor[2], fogColor[3]);

        if (BoneSkinShader.locFogShape() >= 0) GL20.glUniform1i(BoneSkinShader.locFogShape(), fogShape);

        refreshLights();

        if (BoneSkinShader.locLight0() >= 0)
            GL20.glUniform3f(BoneSkinShader.locLight0(), currentLights[0].x, currentLights[0].y, currentLights[0].z);
        if (BoneSkinShader.locLight1() >= 0)
            GL20.glUniform3f(BoneSkinShader.locLight1(), currentLights[1].x, currentLights[1].y, currentLights[1].z);

        GlStateManager._glBindVertexArray(mesh.vao);

        int offsetBytes = mesh.indexOffsetBytes(renderPartMask);
        int drawCount = mesh.indexDrawCount(renderPartMask);
        if (drawCount > 0) {
            if (BoneSkinShader.locAlphaMode() >= 0) GL20.glUniform1i(BoneSkinShader.locAlphaMode(), 1);
            RenderMetrics.add("ordinaryDraws",1);GL11.glDrawElements(GL11.GL_TRIANGLES, drawCount, GL11.GL_UNSIGNED_INT, offsetBytes);

            if (translucent) {
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                if (BoneSkinShader.locAlphaMode() >= 0) GL20.glUniform1i(BoneSkinShader.locAlphaMode(), 2);
                RenderMetrics.add("ordinaryDraws",1);GL11.glDrawElements(GL11.GL_TRIANGLES, drawCount, GL11.GL_UNSIGNED_INT, offsetBytes);
                RenderSystem.disableBlend();
            }
        }
    }

    /** Returns a texture name on GL 4.1 or a storage buffer name on GL 4.3. */
    public static int prepareBones(GeoModel model, float[] parameters, Matrix4f root, Matrix3f normal,
                                   int light, boolean local) {
        boolean world = WorldPhysicsContext.allows(false) && !ModelPreviewRenderer.isPreview()
                && !ModelPreviewRenderer.isExtraPlayer();
        if (world && GpuCapability.supportsCompute()) {
            int physics = GpuPhysics.render(parameters, root, light);
            if (physics != 0) return physics;
        }
        GeoModel source = model.renderSource == null ? model : model.renderSource;
        GpuMesh mesh = getOrBuildMesh(source);
        var pose = mesh.pose(parameters, local);
        if (!pose.prepared(parameters, root, normal, light)) {
            var cpu = net.everla.ysmPhysLib.PlayerPhysics.hideEndpoints(source, parameters);
            pose.boneBuffer.clear();
            if (local) {
                GeoModel.nComputeBoneMatricesLocal(mesh.pointer, cpu, light, pose.boneBuffer);
            } else {
                GeoModel.nComputeBoneMatrices(mesh.pointer, root.get(rootPoseScratch), normal.get(rootNormalScratch),
                        cpu, light, pose.boneBuffer);
            }
            updateBoneVisibility(source.bakedBones, cpu, pose.boneBuffer);
            pose.boneBuffer.position(0).limit(mesh.boneCount * GpuPose.BONE_BYTES);
            pose.uploadBones();
            pose.preparedNow(parameters, root, normal, light);
            RenderMetrics.add("bonePreparations", 1);
        }
        return pose.drawBinding();
    }

    public static void updateBoneVisibility(List<GeoModel.BakedBone> bones, float[] params, ByteBuffer buffer) {
        // Native matrices do not account for the hide-self flag. Recompute visibility
        // from this draw's parameters, including ancestors, without hiding siblings.
        for (int i = 0; i < bones.size(); i++) {
            boolean hidden = params[i * 12 + 9] != 0.0f;
            for (int ancestor = i; ancestor != -1 && !hidden; ancestor = bones.get(ancestor).parentIdx) {
                int offset = ancestor * 12;
                hidden = params[offset + 6] == 0.0f || params[offset + 7] == 0.0f
                        || params[offset + 8] == 0.0f
                        || (ancestor != i && params[offset + 10] != 0.0f);
            }
            buffer.putInt(i * GpuPose.BONE_BYTES + 132, hidden ? 1 : 0);
        }
    }

    private static void refreshLights() {
        Vector3f[] arr = RenderSystemAccessor.ysm$getShaderLightDirections();
        currentLights[0] = (arr != null && arr.length > 0 && arr[0] != null) ? arr[0] : new Vector3f(0.2f, 1.0f, -0.7f).normalize();
        currentLights[1] = (arr != null && arr.length > 1 && arr[1] != null) ? arr[1] : new Vector3f(-0.2f, 1.0f, 0.7f).normalize();
    }

    public static void disposeMesh(GeoModel model) {
        failedUploads.remove(model);
        if (model.renderSource == null) GpuPhysics.disposeModel(model);
        if (model.gpuMeshHandle == 0) return;
        GpuMesh mesh = meshMap.remove(model.gpuMeshHandle);
        if (mesh != null) mesh.dispose();
        model.gpuMeshHandle = 0;
    }

    public static void tick() {
        if (meshMap.isEmpty()) return;
        RenderSystem.assertOnRenderThread();
        boolean clear = Minecraft.getInstance().level == null;
        for (GpuMesh mesh : meshMap.values()) mesh.cleanupPoses(clear);
    }

    public static void shutdown() {
        for (GpuMesh mesh : meshMap.values()) mesh.dispose();
        meshMap.clear();
        failedUploads.clear();
    }

    public static GpuMesh getOrBuildMesh(GeoModel model) {
        if(model.gpuMeshHandle!=0&&decodeMeshRef(model.gpuMeshHandle)==null)model.gpuMeshHandle=0;
        if (model.gpuMeshHandle == 0) {
            GpuMesh mesh = GpuMeshBuilder.build(model);
            if (mesh == null) return null;
            model.gpuMeshHandle = encodeMeshRef(mesh);
        }
        return decodeMeshRef(model.gpuMeshHandle);
    }

    private static long encodeMeshRef(GpuMesh mesh) {
        long ref = GpuRenderPath.ref.getAndIncrement();
        meshMap.put(ref, mesh);
        return ref;
    }

    private static GpuMesh decodeMeshRef(long ref) {
        return meshMap.get(ref);
    }

    private static void updatePivotAbsStateBuffer(GeoModel model, float[] boneParams, float[] stateBuffer) {
        if (stateBuffer == null || boneParams == null) return;
        if (model.bakedBones == null || model.bakedBones.isEmpty()) return;

        int boneCount = model.bakedBones.size();

        for (int i = 0; i < boneCount; i++) {
            int pOffset = i * 12;
            if (pOffset + 11 >= boneParams.length) break;

            float unk3 = boneParams[pOffset + 11];
            if (unk3 != 1.0f) continue;

            int sOffset = i * 4;
            if (sOffset + 2 >= stateBuffer.length) continue;

            computeOnePivotAbs(i, model.bakedBones, boneParams, stateBuffer, sOffset);
        }
    }

    private static void computeOnePivotAbs(int targetIdx, List<GeoModel.BakedBone> bones, float[] boneParams, float[] stateBuffer, int stateOffset) {
        int depth = 0;
        int idx = targetIdx;

        while (idx != -1) {
            if (depth >= pivotAbsPathScratch.length) {
                int[] newPath = new int[pivotAbsPathScratch.length * 2];
                System.arraycopy(pivotAbsPathScratch, 0, newPath, 0, pivotAbsPathScratch.length);
                pivotAbsPathScratch = newPath;
            }

            pivotAbsPathScratch[depth++] = idx;
            idx = bones.get(idx).parentIdx;
        }

        Matrix4f localMat = pivotAbsScratchMat.identity();
        boolean isVisible = true;

        for (int p = depth - 1; p >= 0; p--) {
            int boneIdx = pivotAbsPathScratch[p];
            GeoModel.BakedBone bone = bones.get(boneIdx);

            int pOffset = boneIdx * 12;
            if (pOffset + 11 >= boneParams.length) return;

            float animRx = boneParams[pOffset];
            float animRy = boneParams[pOffset + 1];
            float animRz = boneParams[pOffset + 2];
            float animTx = boneParams[pOffset + 3];
            float animTy = boneParams[pOffset + 4];
            float animTz = boneParams[pOffset + 5];
            float animSx = boneParams[pOffset + 6];
            float animSy = boneParams[pOffset + 7];
            float animSz = boneParams[pOffset + 8];

            if (animSx == 0.0f && animSy == 0.0f && animSz == 0.0f) {
                isVisible = false;
            }

            if (!isVisible) {
                return;
            }

            localMat.translate((bone.pivotX - animTx) * 0.0625f, (bone.pivotY + animTy) * 0.0625f, (bone.pivotZ + animTz) * 0.0625f);

            localMat.rotateZ(animRz);
            localMat.rotateY(animRy);
            localMat.rotateX(animRx);

            if (animSx != 1.0f || animSy != 1.0f || animSz != 1.0f) {
                localMat.scale(animSx, animSy, animSz);
            }

            if (boneIdx == targetIdx) {
                stateBuffer[stateOffset] = -localMat.m30() * 16.0f;
                stateBuffer[stateOffset + 1] = localMat.m31() * 16.0f;
                stateBuffer[stateOffset + 2] = localMat.m32() * 16.0f;
                return;
            }

            localMat.translate(-bone.pivotX / 16.0f, -bone.pivotY / 16.0f, -bone.pivotZ / 16.0f);
        }
    }
}
