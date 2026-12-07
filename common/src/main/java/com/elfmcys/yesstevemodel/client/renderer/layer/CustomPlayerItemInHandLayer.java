package com.elfmcys.yesstevemodel.client.renderer.layer;

import net.everla.reimaginedysm.compat.slashblade.SlashBladeRenderer;
import net.everla.reimaginedysm.compat.slashblade.SlashBladeCompat;
import net.everla.reimaginedysm.compat.gun.swarfare.SWarfareCompat;
import com.elfmcys.yesstevemodel.client.entity.CustomPlayerEntity;
import com.elfmcys.yesstevemodel.geckolib3.geo.GeoLayerRenderer;
import com.elfmcys.yesstevemodel.geckolib3.geo.animated.AnimatedGeoModel;
import net.everla.reimaginedysm.compat.gun.tacz.TacCompat;
import com.elfmcys.yesstevemodel.geckolib3.util.RenderUtils;
import com.elfmcys.yesstevemodel.util.accessors.BufferSourceAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import com.mojang.math.Axis;

public class CustomPlayerItemInHandLayer extends GeoLayerRenderer<CustomPlayerEntity> {

    private final ItemInHandRenderer itemRenderer;

    public CustomPlayerItemInHandLayer(ItemInHandRenderer itemInHandRenderer) {
        this.itemRenderer = itemInHandRenderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLightIn, CustomPlayerEntity entityLivingBaseIn, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        LivingEntity entity = entityLivingBaseIn.getEntity();
        AnimatedGeoModel animatedGeoModel = entityLivingBaseIn.getCurrentModel();
        if (animatedGeoModel == null) {
            return;
        }
        ItemStack offhandItem = entity.getOffhandItem();
        ItemStack mainHandItem = entity.getMainHandItem();
        HumanoidArm mainArm = entity.getMainArm();
        HumanoidArm offArm = mainArm.getOpposite();
        if (!offhandItem.isEmpty() || !mainHandItem.isEmpty()) {
            poseStack.pushPose();
            try {
                boolean useExtraPlayer = entityLivingBaseIn.isRenderLayersFirst();
                if (!(mainArm == HumanoidArm.RIGHT ? animatedGeoModel.rightHandBones() : animatedGeoModel.leftHandBones()).isEmpty()) {
                    if (SlashBladeCompat.isSlashBladeItem(mainHandItem)) {
                        SlashBladeRenderer.renderOnEntity(entity, animatedGeoModel, poseStack, bufferSource, packedLightIn, mainHandItem, partialTick);
                    } else {
                        TacCompat.handleGunSound(entity, mainHandItem);
                        try {
                            renderItem(animatedGeoModel, entity, mainHandItem, mainArm == HumanoidArm.RIGHT ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, mainArm, poseStack, bufferSource, packedLightIn);
                            if (useExtraPlayer && !mainHandItem.isEmpty() && (bufferSource instanceof BufferSourceAccessor)) {
                                ((BufferSourceAccessor) bufferSource).initialize();
                            }
                        } finally {
                            TacCompat.handleItemSound(mainHandItem);
                        }
                    }
                }
                if (!(offArm == HumanoidArm.RIGHT ? animatedGeoModel.rightHandBones() : animatedGeoModel.leftHandBones()).isEmpty()) {
                    if (SlashBladeCompat.isSlashBladeItem(offhandItem)) {
                        SlashBladeRenderer.renderRightWaist(animatedGeoModel, poseStack, bufferSource, packedLightIn, offhandItem);
                    } else {
                        if (!SWarfareCompat.isGunItem(offhandItem)) {
                            renderItem(animatedGeoModel, entity, offhandItem, offArm == HumanoidArm.RIGHT ? ItemDisplayContext.THIRD_PERSON_RIGHT_HAND : ItemDisplayContext.THIRD_PERSON_LEFT_HAND, offArm, poseStack, bufferSource, packedLightIn);
                        }
                        if (useExtraPlayer && !offhandItem.isEmpty() && (bufferSource instanceof BufferSourceAccessor)) {
                            ((BufferSourceAccessor) bufferSource).initialize();
                        }
                    }
                }
            } finally {
                poseStack.popPose();
            }
            TacCompat.applyItemTransform(offhandItem, animatedGeoModel, entity, poseStack, bufferSource, packedLightIn, partialTick);
            SWarfareCompat.applyGunTransform(offhandItem, animatedGeoModel, entity, poseStack, packedLightIn, partialTick);
        }
    }

    public void renderItem(AnimatedGeoModel model, LivingEntity livingEntity, ItemStack itemStack, ItemDisplayContext itemDisplayContext, HumanoidArm humanoidArm, PoseStack poseStack, MultiBufferSource multiBufferSource, int i) {
        if (!itemStack.isEmpty()) {
            boolean isLeftHand = humanoidArm == HumanoidArm.LEFT;
            poseStack.pushPose();
            try {
                if (!applyItemBoneTransform(humanoidArm, poseStack, model)) {
                    poseStack.translate(0.0d, -0.0625d, -0.1d);
                    poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
                    if (SWarfareCompat.isGunItem(itemStack)) {
                        poseStack.translate(0.1d, 0.0d, 0.0d);
                        poseStack.scale(1.25f, 1.25f, 1.25f);
                    }
                    this.itemRenderer.renderItem(livingEntity, itemStack, itemDisplayContext, isLeftHand, poseStack, multiBufferSource, i);
                }
            } finally {
                poseStack.popPose();
            }
            (isLeftHand ? model.rightHandChain() : model.leftHandChains()).forEach(list -> {
                poseStack.pushPose();
                try {
                    if (!RenderUtils.prepMatrixForLocator(poseStack, list)) {
                        poseStack.translate(0.0d, -0.0625d, -0.1d);
                        poseStack.mulPose(Axis.XP.rotationDegrees(-90.0f));
                        if (SWarfareCompat.isGunItem(itemStack)) {
                            poseStack.scale(1.25f, 1.25f, 1.25f);
                        }
                        this.itemRenderer.renderItem(livingEntity, itemStack, itemDisplayContext, isLeftHand, poseStack, multiBufferSource, i);
                    }
                } finally {
                    poseStack.popPose();
                }
            });
        }
    }

    public boolean applyItemBoneTransform(HumanoidArm humanoidArm, PoseStack poseStack, AnimatedGeoModel model) {
        if (humanoidArm == HumanoidArm.LEFT) {
            return RenderUtils.prepMatrixForLocator(poseStack, model.leftHandBones());
        }
        return RenderUtils.prepMatrixForLocator(poseStack, model.rightHandBones());
    }
}
