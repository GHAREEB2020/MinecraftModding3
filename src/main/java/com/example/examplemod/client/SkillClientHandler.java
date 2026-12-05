package com.example.examplemod.client;

import com.example.examplemod.network.CultivationNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.List;

/**
 * Client-side handler for skill network packets.
 * Spawns particles and plays sounds when skill results are received.
 */
@OnlyIn(Dist.CLIENT)
public final class SkillClientHandler {

    private SkillClientHandler() {}

    /**
     * Handle skill activation result from server.
     * Spawns particles and plays sounds at the target location.
     */
    public static void onSkillResult(CultivationNetworking.SkillResultPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null) return;

        // Play sound if specified
        if (packet.soundId() != null && !packet.soundId().isEmpty()) {
            SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(
                    net.minecraft.resources.ResourceLocation.tryParse(packet.soundId()));
            if (sound != null) {
                level.playLocalSound(packet.x(), packet.y(), packet.z(),
                        sound, SoundSource.PLAYERS, 1.0f, 1.0f, false);
            }
        }

        // Spawn particles if specified
        if (packet.particleId() != null && !packet.particleId().isEmpty()) {
            spawnSkillParticles(level, packet.skillId(), packet.particleId(),
                    packet.x(), packet.y(), packet.z());
        }

        // If failed, could show a client-side message (optional)
        if (!packet.success() && packet.failReason() != null && !packet.failReason().isEmpty()) {
            // Could send a chat message or action bar message here
            // minecraft.gui.setOverlayMessage(...)
        }
    }

    /**
     * Handle full skill state sync from server.
     * Updates client-side skill data cache.
     */
    public static void onSkillSync(CultivationNetworking.SyncSkillsPacket packet) {
        // Store in client-side cache for UI rendering
        SkillClientData.setSkillData(
                packet.cooldowns(),
                packet.unlockedSkills(),
                packet.equippedSkills()
        );
    }

    /**
     * Spawn particles at the given location based on particle ID.
     * Uses vanilla particle types mapped by string identifiers.
     */
    private static void spawnParticles(ClientLevel level, String particleId, double x, double y, double z) {
        ParticleOptions particle = getParticleByName(particleId);
        if (particle == null) return;

        // Spawn a burst of particles
        for (int i = 0; i < 20; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 0.5;
            double offsetY = (level.random.nextDouble() - 0.5) * 0.5;
            double offsetZ = (level.random.nextDouble() - 0.5) * 0.5;
            level.addParticle(particle, x + offsetX, y + offsetY, z + offsetZ, 0, 0, 0);
        }
    }

    private static void spawnSkillParticles(ClientLevel level, String skillId, String particleId,
                                            double x, double y, double z) {
        ParticleOptions particle = getParticleByName(particleId);
        switch (skillId) {
            case "qi_sense" -> {
                // Three expanding-looking rings echo the spatial-sense reference without copying it.
                for (int ring = 0; ring < 3; ring++) {
                    double radius = 0.45D + ring * 0.32D;
                    for (int point = 0; point < 16; point++) {
                        double angle = (Math.PI * 2.0D * point) / 16.0D;
                        level.addParticle(particle,
                                x + Math.cos(angle) * radius,
                                y - 0.45D + ring * 0.22D,
                                z + Math.sin(angle) * radius,
                                0.0D, 0.015D, 0.0D);
                    }
                }
            }
            case "meridian_flow" -> {
                // A rising jade-like spiral around the cultivator.
                ParticleOptions spiralParticle = ParticleTypes.HAPPY_VILLAGER;
                for (int point = 0; point < 30; point++) {
                    double progress = point / 30.0D;
                    double angle = progress * Math.PI * 6.0D;
                    double radius = 0.25D + progress * 0.45D;
                    level.addParticle(spiralParticle,
                            x + Math.cos(angle) * radius,
                            y - 0.8D + progress * 1.6D,
                            z + Math.sin(angle) * radius,
                            0.0D, 0.025D, 0.0D);
                }
            }
            case "steady_breath" -> {
                // Quiet ascending motes and a low ring for the meditation/healing skill.
                for (int point = 0; point < 24; point++) {
                    double angle = (Math.PI * 2.0D * point) / 24.0D;
                    level.addParticle(ParticleTypes.HAPPY_VILLAGER,
                            x + Math.cos(angle) * 0.75D,
                            y - 0.8D + (point % 4) * 0.12D,
                            z + Math.sin(angle) * 0.75D,
                            0.0D, 0.035D, 0.0D);
                }
            }
            default -> spawnParticles(level, particleId, x, y, z);
        }
    }

    /**
     * Helper to get a particle type by name (vanilla particles).
     * Returns the default options for common particle types.
     * Note: Some particle types require options (DUST, BLOCK_CRACK, FALLING_DUST)
     * and are not included here. Use simple particle types only.
     */
    public static ParticleOptions getParticleByName(String name) {
        return switch (name.toLowerCase()) {
            case "end_rod" -> ParticleTypes.END_ROD;
            case "enchant" -> ParticleTypes.ENCHANT;
            case "electric_spark" -> ParticleTypes.ELECTRIC_SPARK;
            case "flame" -> ParticleTypes.FLAME;
            case "soul_fire_flame" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "ash" -> ParticleTypes.ASH;
            case "snowflake" -> ParticleTypes.SNOWFLAKE;
            case "bubble" -> ParticleTypes.BUBBLE;
            case "splash" -> ParticleTypes.SPLASH;
            case "cloud" -> ParticleTypes.CLOUD;
            case "poof" -> ParticleTypes.POOF;
            case "sweep_attack" -> ParticleTypes.SWEEP_ATTACK;
            case "happy_villager" -> ParticleTypes.HAPPY_VILLAGER;
            case "totem_of_undying" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "soul" -> ParticleTypes.SOUL;
            case "sculk_soul" -> ParticleTypes.SCULK_SOUL;
            case "crit" -> ParticleTypes.CRIT;
            default -> ParticleTypes.END_ROD;
        };
    }
}
