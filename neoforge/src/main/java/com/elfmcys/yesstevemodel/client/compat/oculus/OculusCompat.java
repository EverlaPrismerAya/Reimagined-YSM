package com.elfmcys.yesstevemodel.client.compat.oculus;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.client.texture.OuterFileTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.irisshaders.iris.api.v0.IrisApi;
import net.irisshaders.iris.vertices.IrisVertexFormats;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.fml.ModList;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import net.everla.reimaginedysm.compat.oculus.ShadersTextureType;

import java.util.function.LongSupplier;

public class OculusCompat {

    private static final String MOD_ID = "iris";

    private static LongSupplier currentFrameSupplier;

    private static VertexFormat vertexFormat;

    private static boolean IS_LOADED = false;

    private static long lastFrameId = -1;

    private static boolean pbrActive = false;

    public static void init() {
        ModList.get().getModContainerById(MOD_ID).ifPresent(modContainer -> {
            try {
                vertexFormat = IrisVertexFormats.ENTITY;
                currentFrameSupplier = OculusCompat::getOrUpdateFrame;
                PBRTextureLoaderV2.register();
                currentFrameSupplier.getAsLong();
                isPBRActive();
                IS_LOADED = true;
            } catch (Throwable th) {
                YesSteveModel.LOGGER.error("Failed to setup oculus compat", th);
                vertexFormat = null;
                currentFrameSupplier = null;
                IS_LOADED = false;
            }
        });
    }

    public static boolean isLoaded() {
        return IS_LOADED;
    }

    public static boolean isPBRActive() {
        return IS_LOADED && IrisApi.getInstance().isRenderingShadowPass();
    }

    public static boolean isShaderPackInUse() {
        return IS_LOADED && IrisApi.getInstance().isShaderPackInUse();
    }

    public static boolean isRenderingShadowPass() {
        return IS_LOADED && IrisApi.getInstance().isRenderingShadowPass();
    }

    private static long getOrUpdateFrame() {
        return ((short) net.irisshaders.iris.uniforms.CapturedRenderingState.INSTANCE.getCurrentRenderedEntity()) | (((short) net.irisshaders.iris.uniforms.CapturedRenderingState.INSTANCE.getCurrentRenderedBlockEntity()) << 16) | ((long) ((short) net.irisshaders.iris.uniforms.CapturedRenderingState.INSTANCE.getCurrentRenderedItem()) << 32);
    }

    public static void updatePBRState() {
        if (IS_LOADED) {
            lastFrameId = currentFrameSupplier.getAsLong();
            pbrActive = IrisApi.getInstance().isRenderingShadowPass();
        }
    }

    private static class PBRTextureLoaderV2 implements net.irisshaders.iris.pbr.loader.PBRTextureLoader<OuterFileTexture> {

        private static final PBRTextureLoaderV2 INSTANCE = new PBRTextureLoaderV2();

        private PBRTextureLoaderV2() {
        }

        public void load(OuterFileTexture texture, ResourceManager resourceManager, net.irisshaders.iris.pbr.loader.PBRTextureLoader.PBRTextureConsumer pBRTextureConsumer) {
            AbstractTexture abstractTexture = texture.getSuffixTextures().get(ShadersTextureType.NORMAL);
            if (abstractTexture != null) {
                pBRTextureConsumer.acceptNormalTexture(abstractTexture);
            }
            AbstractTexture abstractTexture2 = texture.getSuffixTextures().get(ShadersTextureType.SPECULAR);
            if (abstractTexture2 != null) {
                pBRTextureConsumer.acceptSpecularTexture(abstractTexture2);
            }
        }

        public static void register() {
            net.irisshaders.iris.pbr.loader.PBRTextureLoaderRegistry.INSTANCE.register(OuterFileTexture.class, INSTANCE);
        }
    }
}