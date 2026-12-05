package com.example.examplemod.network;

import com.example.examplemod.network.CultivationNetworking.SkillResultPacket;
import com.example.examplemod.network.CultivationNetworking.SyncDataPacket;
import com.example.examplemod.network.CultivationNetworking.SyncSkillsPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * Packet handlers that delegate to client-side implementation.
 * This class is loaded on both client and server, but the actual
 * client-only logic runs only on the client via DistExecutor.
 * Avoids @OnlyIn class references in common networking code.
 */
public final class SkillPacketHandlers {

    private SkillPacketHandlers() {}

    public static void handleSyncData(SyncDataPacket packet) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            com.example.examplemod.client.CultivationClientData.accept(packet);
        });
    }

    /**
     * Handle SkillResultPacket on client (spawns particles, plays sounds).
     * Does nothing on server.
     */
    public static void handleSkillResult(SkillResultPacket packet) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            com.example.examplemod.client.SkillClientHandler.onSkillResult(packet);
        });
    }

    /**
     * Handle SyncSkillsPacket on client (updates skill data cache).
     * Does nothing on server.
     */
    public static void handleSkillSync(SyncSkillsPacket packet) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            com.example.examplemod.client.SkillClientHandler.onSkillSync(packet);
        });
    }
}
