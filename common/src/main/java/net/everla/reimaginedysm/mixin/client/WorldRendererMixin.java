package net.everla.reimaginedysm.mixin.client;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.client.entity.EntityRenderCache;
import com.elfmcys.yesstevemodel.client.renderer.ModelPreviewRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LevelRenderer.class})
public class WorldRendererMixin {
    // Wrap the entire invocation: Shoulder Surfing can cancel renderEntity at HEAD.
    // A RETURN injection alone does not cover that cancellation or renderer failures.
    @WrapMethod(method = "renderEntity")
    private void ysmPhys$entityScope(Entity entity, double cameraX, double cameraY, double cameraZ, float partialTick,
                                     PoseStack poseStack, MultiBufferSource buffers, Operation<Void> original) {
        net.everla.ysmPhysLib.WorldPhysicsContext.begin(poseStack.last().pose());
        try {
            original.call(entity, cameraX, cameraY, cameraZ, partialTick, poseStack, buffers);
        } finally {
            net.everla.ysmPhysLib.WorldPhysicsContext.end();
        }
    }

    @WrapMethod(method = "renderLevel")
    private void ysmPhys$levelScope(DeltaTracker timer, boolean renderBlockOutline, Camera camera,
                                    GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f viewMatrix,
                                    Matrix4f projectionMatrix, Operation<Void> original) {
        boolean previous = ModelPreviewRenderer.isWorldRender();
        net.everla.ysmPhysLib.WorldPhysicsContext.begin(viewMatrix);
        try {
            original.call(timer, renderBlockOutline, camera, gameRenderer, lightTexture, viewMatrix, projectionMatrix);
        } finally {
            try {
                EntityRenderCache.clear();
            } finally {
                ModelPreviewRenderer.setFirstPersonMode(previous);
                net.everla.ysmPhysLib.WorldPhysicsContext.end();
            }
        }
    }

    @Inject(method = {"renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"}, at = {@At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/FogRenderer;setupColor(Lnet/minecraft/client/Camera;FLnet/minecraft/client/multiplayer/ClientLevel;IF)V")})
    private void renderLevel(DeltaTracker timer, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f viewMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (YesSteveModel.isAvailable()) {
            ModelPreviewRenderer.setFirstPersonMode(true);
            EntityRenderCache.tick(timer.getGameTimeDeltaPartialTick(false));
        }
    }

    @Inject(method = {"renderLevel(Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"}, at = {@At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;entitySolid(Lnet/minecraft/resources/ResourceLocation;)Lnet/minecraft/client/renderer/RenderType;")})
    private void renderLevelPost(DeltaTracker timer, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f viewMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
        if (YesSteveModel.isAvailable()) {
            EntityRenderCache.clear();
            ModelPreviewRenderer.setFirstPersonMode(false);
        }
    }
}
