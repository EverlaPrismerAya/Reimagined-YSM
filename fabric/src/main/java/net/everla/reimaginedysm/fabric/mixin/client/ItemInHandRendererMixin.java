package net.everla.reimaginedysm.fabric.mixin.client;

import com.elfmcys.yesstevemodel.client.event.RenderFirstPlayerBackground;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
    private void ysm$renderBackground(float partialTick, PoseStack poseStack,
            MultiBufferSource.BufferSource buffers, LocalPlayer player, int packedLight, CallbackInfo ci) {
        // Run before item-specific transforms, including when holding an item hides the vanilla arm.
        RenderFirstPlayerBackground.resetFrame();
        RenderFirstPlayerBackground.onRenderHand(poseStack, buffers, packedLight, partialTick);
    }
}
