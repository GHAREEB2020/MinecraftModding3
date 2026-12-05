package com.example.examplemod.skill;

import com.example.examplemod.core.capability.CultivationDataProvider;
import com.example.examplemod.cultivation.data.CultivationData;
import com.example.examplemod.network.CultivationNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;

public final class SkillExecutor {
    private static final int MERIDIAN_FLOW_DURATION = 20 * 10;
    private static final float STEADY_BREATH_HEAL = 6.0F;
    private static final long STEADY_BREATH_QI = 5L;

    private SkillExecutor() {
    }

    public static void execute(ServerPlayer player, CultivationData data, String skillId) {
        Skill skill = SkillRegistry.get(skillId);
        if (skill == null) {
            fail(player, "skill.examplemod.error.unknown");
            return;
        }
        if (!data.hasSkillUnlocked(skillId) || !data.isSkillEquipped(skillId)) {
            fail(player, "skill.examplemod.error.not_equipped");
            return;
        }
        if (!skill.canUse(data.getCultivationPathId(), data.getCultivationBranchId())) {
            fail(player, "skill.examplemod.error.wrong_origin");
            return;
        }

        int remainingCooldown = data.getSkillCooldown(skillId);
        if (remainingCooldown > 0) {
            fail(player, "skill.examplemod.error.cooldown", Math.max(1, (remainingCooldown + 19) / 20));
            return;
        }
        if (data.getCurrentQi() < skill.qiCost()) {
            fail(player, "skill.examplemod.error.not_enough_qi", skill.qiCost());
            return;
        }
        if (!data.removeQi(skill.qiCost())) {
            fail(player, "skill.examplemod.error.not_enough_qi", skill.qiCost());
            return;
        }

        data.setSkillCooldown(skillId, skill.cooldownTicks());
        ServerLevel level = player.serverLevel();
        String particleId;
        String soundId;

        switch (skillId) {
            case SkillRegistry.QI_SENSE -> {
                AABB searchArea = player.getBoundingBox().inflate(skill.range());
                for (LivingEntity target : level.getEntitiesOfClass(
                        LivingEntity.class, searchArea, entity -> entity != player && entity.isAlive())) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 8, 0, true, false, true));
                    level.sendParticles(ParticleTypes.ENCHANT,
                            target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                            12, 0.35D, 0.45D, 0.35D, 0.15D);
                }
                particleId = "enchant";
                soundId = "minecraft:block.amethyst_block.chime";
            }
            case SkillRegistry.MERIDIAN_FLOW -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,
                        MERIDIAN_FLOW_DURATION, 0, true, true, true));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST,
                        MERIDIAN_FLOW_DURATION, 0, true, true, true));
                particleId = "electric_spark";
                soundId = "minecraft:block.beacon.activate";
            }
            case SkillRegistry.STEADY_BREATH -> {
                player.heal(STEADY_BREATH_HEAL);
                data.addQi(STEADY_BREATH_QI);
                particleId = "happy_villager";
                soundId = "minecraft:entity.experience_orb.pickup";
            }
            default -> {
                fail(player, "skill.examplemod.error.unknown");
                return;
            }
        }

        CultivationNetworking.sendSkillResult(player, new CultivationNetworking.SkillResultPacket(
                skillId, true, "", player.getX(), player.getY() + 1.0D, player.getZ(),
                -1, particleId, soundId
        ));
        CultivationNetworking.sendSkillSync(player);
    }

    private static void fail(ServerPlayer player, String translationKey, Object... arguments) {
        player.displayClientMessage(Component.translatable(translationKey, arguments), true);
    }
}
