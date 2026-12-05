package com.example.examplemod.core.capability;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.cultivation.data.CultivationPath;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.UUID;

public class CapabilityEvents {
    private static final ResourceLocation CULTIVATION_KEY = ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "cultivation");
    private static final UUID PATH_HEALTH_MODIFIER = UUID.fromString("a8230cd4-d510-4cc5-8dde-fb7a97347101");
    private static final UUID PATH_ATTACK_MODIFIER = UUID.fromString("a8230cd4-d510-4cc5-8dde-fb7a97347102");
    private static final UUID PATH_SPEED_MODIFIER = UUID.fromString("a8230cd4-d510-4cc5-8dde-fb7a97347103");
    private static final String APPLIED_PATH_TAG = ExampleMod.MODID + ":applied_path";

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<net.minecraft.world.entity.Entity> event) {
        if (event.getObject() instanceof Player) {
            CultivationDataProvider provider = new CultivationDataProvider();
            event.addCapability(CULTIVATION_KEY, provider);
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) {
            return;
        }

        Player original = event.getOriginal();
        Player cloned = event.getEntity();

        original.reviveCaps();
        try {
            original.getCapability(CultivationDataProvider.CAP).ifPresent(oldData -> {
                CompoundTag nbt = oldData.serializeNBT();
                cloned.getCapability(CultivationDataProvider.CAP).ifPresent(newData -> {
                    newData.deserializeNBT(nbt);
                });
            });
        } finally {
            original.invalidateCaps();
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        player.getCapability(CultivationDataProvider.CAP).ifPresent(data -> {
            data.reduceSkillCooldowns(1);

            String pathId = data.getCultivationPathId();
            String branchId = data.getCultivationBranchId();
            String appliedKey = pathId + ":" + branchId;
            if (!player.getPersistentData().getString(APPLIED_PATH_TAG).equals(appliedKey)) {
                AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
                AttributeInstance attack = player.getAttribute(Attributes.ATTACK_DAMAGE);
                AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
                if (health != null) health.removeModifier(PATH_HEALTH_MODIFIER);
                if (attack != null) attack.removeModifier(PATH_ATTACK_MODIFIER);
                if (speed != null) speed.removeModifier(PATH_SPEED_MODIFIER);

                CultivationPath path = CultivationPath.byId(pathId);
                if (path != null) {
                    double extraHealth = path.bonusHealth() + CultivationPath.branchBonusHealth(branchId);
                    double extraAttack = path.bonusAttack() + CultivationPath.branchBonusAttack(branchId);
                    double extraSpeed = CultivationPath.branchBonusSpeed(branchId);
                    if (health != null && extraHealth > 0) {
                        health.addTransientModifier(new AttributeModifier(PATH_HEALTH_MODIFIER,
                                "Cultivation origin vitality", extraHealth, AttributeModifier.Operation.ADDITION));
                    }
                    if (attack != null && extraAttack > 0) {
                        attack.addTransientModifier(new AttributeModifier(PATH_ATTACK_MODIFIER,
                                "Cultivation origin might", extraAttack, AttributeModifier.Operation.MULTIPLY_BASE));
                    }
                    if (speed != null && extraSpeed > 0) {
                        speed.addTransientModifier(new AttributeModifier(PATH_SPEED_MODIFIER,
                                "Cultivation branch agility", extraSpeed, AttributeModifier.Operation.MULTIPLY_BASE));
                    }
                }
                player.getPersistentData().putString(APPLIED_PATH_TAG, appliedKey);
            }

            CultivationPath path = CultivationPath.byId(pathId);
            if (path != null && player.tickCount % 100 == 0 && isPracticing(player, path)) {
                data.addQi(10L);
            }
        });
    }

    private static boolean isPracticing(ServerPlayer player, CultivationPath path) {
        double movement = player.getDeltaMovement().horizontalDistanceSqr();
        boolean still = movement < 0.0001D;
        return switch (path) {
            case HUMAN -> player.isCrouching() && player.onGround() && still;
            case SPIRIT_BEAST -> player.onGround() && movement > 0.0025D;
            case CELESTIAL_SPIRIT -> player.level().canSeeSky(player.blockPosition()) && still;
            case DEMON -> player.isCrouching() && player.getHealth() <= player.getMaxHealth() * 0.60F;
            case DRAGON -> player.isSprinting() && !player.onGround();
        };
    }
}
