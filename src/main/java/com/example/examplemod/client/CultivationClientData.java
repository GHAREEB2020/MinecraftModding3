package com.example.examplemod.client;

import com.example.examplemod.network.CultivationNetworking;

public final class CultivationClientData {
    private static volatile Snapshot snapshot;

    private CultivationClientData() {
    }

    public static void requestLatest() {
        snapshot = null;
        CultivationNetworking.requestCultivationData();
    }

    public static void accept(CultivationNetworking.SyncDataPacket packet) {
        snapshot = new Snapshot(
                packet.realmId(),
                packet.realmTier(),
                packet.stage(),
                packet.currentQi(),
                packet.maxQi(),
                packet.totalQiGained(),
                packet.cultivationProgress(),
                packet.spiritRootId(),
                packet.physiqueId(),
                packet.cultivationPathId(),
                packet.cultivationBranchId(),
                packet.inBreakthrough(),
                packet.breakthroughCooldownTicks()
        );
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player != null) {
            if (packet.cultivationPathId().isEmpty()) {
                if (!(minecraft.screen instanceof CultivationPathScreen)) {
                    minecraft.setScreen(new CultivationPathScreen());
                }
            } else if (minecraft.screen instanceof CultivationPathScreen) {
                minecraft.setScreen(null);
            }
        }
    }

    public static Snapshot getSnapshot() {
        return snapshot;
    }

    public record Snapshot(
            String realmId,
            int realmTier,
            int stage,
            long currentQi,
            long maxQi,
            long totalQiGained,
            long cultivationProgress,
            String spiritRootId,
            String physiqueId,
            String cultivationPathId,
            String cultivationBranchId,
            boolean inBreakthrough,
            int breakthroughCooldownTicks
    ) {
    }
}
