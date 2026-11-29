package com.elfmcys.yesstevemodel.neoforge;

import net.everla.reimaginedysm.core.RuntimePolicy;

import net.everla.reimaginedysm.core.YesSteveModel;
import com.elfmcys.yesstevemodel.client.ClientModelManager;
import com.elfmcys.yesstevemodel.client.compat.acceleratedrendering.AcceleratedRenderingCompat;
import com.elfmcys.yesstevemodel.client.compat.bettercombat.BetterCombatCompat;
import com.elfmcys.yesstevemodel.client.compat.carryon.CarryOnCompat;
import com.elfmcys.yesstevemodel.client.compat.cosmeticarmorreworked.CosmeticArmorCompat;
import com.elfmcys.yesstevemodel.client.compat.create.CreateCompat;
import com.elfmcys.yesstevemodel.client.compat.curios.CuriosCompat;
import com.elfmcys.yesstevemodel.client.compat.elytraslot.ElytraSlotCompat;
import com.elfmcys.yesstevemodel.client.compat.firstperson.FirstPersonCompat;
import com.elfmcys.yesstevemodel.client.compat.gun.swarfare.SWarfareCompat;
import com.elfmcys.yesstevemodel.client.compat.gun.tacz.TacCompat;
import com.elfmcys.yesstevemodel.client.compat.immersiveaircraft.ImmersiveAirCraftCompat;
import com.elfmcys.yesstevemodel.client.compat.immersivemelodies.ImmersiveMelodiesCompat;
import com.elfmcys.yesstevemodel.client.compat.ironsspellbooks.SpellbooksCompat;
import com.elfmcys.yesstevemodel.client.compat.oculus.OculusCompat;
import com.elfmcys.yesstevemodel.client.compat.optifine.OptiFineDetector;
import com.elfmcys.yesstevemodel.client.compat.parcool.ParcoolCompat;
import com.elfmcys.yesstevemodel.client.compat.playeranimator.PlayerAnimatorCompat;
import com.elfmcys.yesstevemodel.client.compat.realcamera.RealCameraCompat;
import com.elfmcys.yesstevemodel.client.compat.sbackpack.SBackpackCompat;
import com.elfmcys.yesstevemodel.client.compat.simplehats.SimpleHatsHelper;
import com.elfmcys.yesstevemodel.client.compat.simpleplanes.SimplePlanesCompat;
import com.elfmcys.yesstevemodel.client.compat.slashblade.SlashBladeCompat;
import com.elfmcys.yesstevemodel.client.compat.swem.SWEMCompat;
import com.elfmcys.yesstevemodel.client.compat.touhoulittlemaid.TouhouLittleMaidCompat;
import com.elfmcys.yesstevemodel.client.renderer.AnimationDebugOverlay;
import com.elfmcys.yesstevemodel.client.renderer.ExtraPlayerOverlay;
import com.elfmcys.yesstevemodel.client.renderer.ModelSyncStateOverlay;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.ModLoadingIssue;

import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.LoadingModList;
import org.apache.commons.lang3.tuple.Pair;
import net.everla.reimaginedysm.api.client.HudOverlay;

import java.util.Optional;

@EventBusSubscriber(modid = YesSteveModel.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ForgeClientSetupHooks {

    private ForgeClientSetupHooks() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        event.enqueueWork(() -> {
            CuriosCompat.init();
            if (net.neoforged.fml.ModList.get().isLoaded("curios")
                    && (net.neoforged.fml.ModList.get().isLoaded("goety")
                    || net.neoforged.fml.ModList.get().isLoaded("goety_revelation")
                    || net.neoforged.fml.ModList.get().isLoaded("starfantasy_goety")
                    || net.neoforged.fml.ModList.get().isLoaded("esoteric_spell")
                    || net.neoforged.fml.ModList.get().isLoaded("fantasy_ending"))) {
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(
                        net.everla.reimaginedysm.compat.goety.GoetyAccessoryLayer.class);
            }
            FirstPersonCompat.init();
            RealCameraCompat.init();
            PlayerAnimatorCompat.init();
            BetterCombatCompat.init();
            OculusCompat.init();
            AcceleratedRenderingCompat.init();
            OptiFineDetector.init();
            CosmeticArmorCompat.init();
            ElytraSlotCompat.init();
            TacCompat.init();
            SWarfareCompat.init();
            TouhouLittleMaidCompat.init();
            CarryOnCompat.init();
            ParcoolCompat.init();
            SlashBladeCompat.init();
            SWEMCompat.init();
            CreateCompat.init();
            SBackpackCompat.init();
            SimpleHatsHelper.init();
            ImmersiveMelodiesCompat.init();
            SpellbooksCompat.init();
            SimplePlanesCompat.init();
            ImmersiveAirCraftCompat.init();
            showInCompatibleMod(SBackpackCompat.getInCompatibleInfo());
            showInCompatibleMod(ParcoolCompat.getInCompatibleInfo());
            showInCompatibleMod("epicfight", "Epic Fight");

            ClientModelManager.loadDefaultModel();
        });
    }

    @SubscribeEvent
    public static void onRegisterGuiOverlays(RegisterGuiLayersEvent event) {
        if (RuntimePolicy.isDisabled()) {
            return;
        }
        if (!YesSteveModel.isAvailable()) {
            return;
        }
        HudOverlay debugOverlay = AnimationDebugOverlay.createOverlay();
        HudOverlay loadingOverlay = new ExtraPlayerOverlay();
        HudOverlay syncOverlay = new ModelSyncStateOverlay();
        event.registerAbove(VanillaGuiLayers.DEBUG_OVERLAY, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID,"ysm_debug_info"), (gfx, timer) -> {
            var mc = net.minecraft.client.Minecraft.getInstance();
            debugOverlay.render(gfx,mc.font,timer.getGameTimeDeltaPartialTick(true),mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
        });
        event.registerAbove(VanillaGuiLayers.DEBUG_OVERLAY, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID,"ysm_extra_player"), (gfx, timer) -> {
            var mc = net.minecraft.client.Minecraft.getInstance();
            loadingOverlay.render(gfx,mc.font,timer.getGameTimeDeltaPartialTick(true),mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
        });
        event.registerAbove(VanillaGuiLayers.DEBUG_OVERLAY, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(YesSteveModel.MOD_ID,"ysm_loading_state"), (gfx, timer) -> {
            var mc = net.minecraft.client.Minecraft.getInstance();
            syncOverlay.render(gfx,mc.font,timer.getGameTimeDeltaPartialTick(true),mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
        });
    }

    private static void showInCompatibleMod(Optional<Pair<String, String>> optional) {
        optional.ifPresent(pair -> ModLoader.addLoadingIssue(ModLoadingIssue.warning("error.yes_steve_model.incompatible_mod_version", pair.getKey(), pair.getValue())));
    }

    private static void showInCompatibleMod(String str, String str2) {
        if (LoadingModList.get().getModFileById(str) != null) {
            ModLoader.addLoadingIssue(ModLoadingIssue.warning("error.yes_steve_model.incompatible_mod", str2));
        }
    }
}
