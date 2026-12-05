package com.example.examplemod.client;

import com.example.examplemod.ExampleMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;
import java.util.UUID;
import com.example.examplemod.network.CultivationNetworking;
import com.example.examplemod.skill.SkillRegistry;

public final class CultivationClientEvents {
    public static final KeyMapping OPEN_PROFILE = new KeyMapping(
            "key.examplemod.open_profile",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "key.categories.examplemod"
    );
    public static final KeyMapping OPEN_HUD_EDITOR = new KeyMapping(
            "key.examplemod.open_hud_editor",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_H,
            "key.categories.examplemod"
    );
    public static final KeyMapping SKILL_QI_SENSE = new KeyMapping(
            "key.examplemod.skill.qi_sense", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R, "key.categories.examplemod");
    public static final KeyMapping SKILL_MERIDIAN_FLOW = new KeyMapping(
            "key.examplemod.skill.meridian_flow", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G, "key.categories.examplemod");
    public static final KeyMapping SKILL_STEADY_BREATH = new KeyMapping(
            "key.examplemod.skill.steady_breath", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V, "key.categories.examplemod");

    private CultivationClientEvents() {
    }

    private static UUID observedPlayer;

    @Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(OPEN_PROFILE);
            event.register(OPEN_HUD_EDITOR);
            event.register(SKILL_QI_SENSE);
            event.register(SKILL_MERIDIAN_FLOW);
            event.register(SKILL_STEADY_BREATH);
        }
    }

    @Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT)
    public static final class ForgeBusEvents {
        private ForgeBusEvents() {
        }

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) {
                return;
            }

            Minecraft minecraft = Minecraft.getInstance();
            SkillClientData.tickCooldowns();
            if (minecraft.player != null && !minecraft.player.getUUID().equals(observedPlayer)) {
                observedPlayer = minecraft.player.getUUID();
                CultivationClientData.requestLatest();
            } else if (minecraft.player == null) {
                observedPlayer = null;
            }

            boolean qiSensePressed = SKILL_QI_SENSE.consumeClick();
            boolean meridianFlowPressed = SKILL_MERIDIAN_FLOW.consumeClick();
            boolean steadyBreathPressed = SKILL_STEADY_BREATH.consumeClick();
            if (minecraft.player != null && minecraft.screen == null) {
                if (qiSensePressed) sendSkillActivation(SkillRegistry.QI_SENSE);
                if (meridianFlowPressed) sendSkillActivation(SkillRegistry.MERIDIAN_FLOW);
                if (steadyBreathPressed) sendSkillActivation(SkillRegistry.STEADY_BREATH);
            }

            if (OPEN_PROFILE.consumeClick() && minecraft.player != null && minecraft.screen == null) {
                minecraft.setScreen(new CultivationScreen());
            }
            if (OPEN_HUD_EDITOR.consumeClick() && minecraft.player != null && minecraft.screen == null) {
                minecraft.setScreen(new CultivationHudScreen());
            }
        }

        private static void sendSkillActivation(String skillId) {
            CultivationNetworking.activateSkill(skillId);
        }
    }
}
