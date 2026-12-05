package com.example.examplemod.network;

import com.example.examplemod.ExampleMod;
import com.example.examplemod.core.capability.CultivationDataProvider;
import com.example.examplemod.cultivation.data.CultivationData;
import com.example.examplemod.skill.SkillExecutor;
import com.example.examplemod.skill.SkillRegistry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class CultivationNetworking {
    private static final String PROTOCOL_VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "cultivation"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private CultivationNetworking() {
    }

    public static void register() {
        CHANNEL.registerMessage(
                0,
                RequestDataPacket.class,
                RequestDataPacket::encode,
                RequestDataPacket::decode,
                RequestDataPacket::handle
        );
        CHANNEL.registerMessage(
                1,
                SyncDataPacket.class,
                SyncDataPacket::encode,
                SyncDataPacket::decode,
                SyncDataPacket::handle
        );
        CHANNEL.registerMessage(
                2,
                ChoosePathPacket.class,
                ChoosePathPacket::encode,
                ChoosePathPacket::decode,
                ChoosePathPacket::handle
        );
        CHANNEL.registerMessage(
                3,
                ActivateSkillPacket.class,
                ActivateSkillPacket::encode,
                ActivateSkillPacket::decode,
                ActivateSkillPacket::handle
        );
        CHANNEL.registerMessage(
                4,
                SkillResultPacket.class,
                SkillResultPacket::encode,
                SkillResultPacket::decode,
                SkillResultPacket::handle
        );
        CHANNEL.registerMessage(
                5,
                SyncSkillsPacket.class,
                SyncSkillsPacket::encode,
                SyncSkillsPacket::decode,
                SyncSkillsPacket::handle
        );
    }

    public static void requestCultivationData() {
        CHANNEL.sendToServer(new RequestDataPacket());
    }

    public static void chooseCultivationPath(String pathId, String branchId) {
        CHANNEL.sendToServer(new ChoosePathPacket(pathId, branchId));
    }

    public static void activateSkill(String skillId) {
        CHANNEL.sendToServer(new ActivateSkillPacket(skillId, 0.0D, 0.0D, 0.0D, -1));
    }

    public static void sendCultivationData(ServerPlayer player, CultivationData data) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncDataPacket(
                data.getCurrentRealm().getId(),
                data.getCurrentRealm().getTier(),
                data.getRealmStage(),
                data.getCurrentQi(),
                data.getMaxQi(),
                data.getTotalQiGained(),
                data.getCultivationProgress(),
                data.getSpiritRootId(),
                data.getPhysiqueId(),
                data.getCultivationPathId(),
                data.getCultivationBranchId(),
                data.isInBreakthrough(),
                data.getBreakthroughCooldownTicks()
        ));
    }

    private static class ChoosePathPacket {
        private final String pathId;
        private final String branchId;

        private ChoosePathPacket(String pathId, String branchId) {
            this.pathId = pathId;
            this.branchId = branchId;
        }

        private static void encode(ChoosePathPacket packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.pathId, 32);
            buffer.writeUtf(packet.branchId, 32);
        }

        private static ChoosePathPacket decode(FriendlyByteBuf buffer) {
            return new ChoosePathPacket(buffer.readUtf(32), buffer.readUtf(32));
        }

        private static void handle(ChoosePathPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;
                player.getCapability(CultivationDataProvider.CAP).ifPresent(data -> {
                    if (!data.chooseCultivationPath(packet.pathId, packet.branchId)) {
                        player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                                "A cultivation path has already been chosen or the selection is invalid."));
                    }
                    sendCultivationData(player, data);
                });
            });
            context.setPacketHandled(true);
        }
    }

    private static class RequestDataPacket {
        private static void encode(RequestDataPacket packet, FriendlyByteBuf buffer) {
        }

        private static RequestDataPacket decode(FriendlyByteBuf buffer) {
            return new RequestDataPacket();
        }

        private static void handle(RequestDataPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) {
                    player.getCapability(CultivationDataProvider.CAP)
                            .ifPresent(data -> {
                                SkillRegistry.prepareForTesting(data);
                                sendCultivationData(player, data);
                                sendSkillSync(player);
                            });
                }
            });
            context.setPacketHandled(true);
        }
    }

    public static class SyncDataPacket {
        private final String realmId;
        private final int realmTier;
        private final int stage;
        private final long currentQi;
        private final long maxQi;
        private final long totalQiGained;
        private final long cultivationProgress;
        private final String spiritRootId;
        private final String physiqueId;
        private final String cultivationPathId;
        private final String cultivationBranchId;
        private final boolean inBreakthrough;
        private final int breakthroughCooldownTicks;

        private SyncDataPacket(String realmId, int realmTier, int stage, long currentQi, long maxQi,
                               long totalQiGained, long cultivationProgress, String spiritRootId, String physiqueId,
                               String cultivationPathId, String cultivationBranchId,
                               boolean inBreakthrough, int breakthroughCooldownTicks) {
            this.realmId = realmId;
            this.realmTier = realmTier;
            this.stage = stage;
            this.currentQi = currentQi;
            this.maxQi = maxQi;
            this.totalQiGained = totalQiGained;
            this.cultivationProgress = cultivationProgress;
            this.spiritRootId = spiritRootId;
            this.physiqueId = physiqueId;
            this.cultivationPathId = cultivationPathId;
            this.cultivationBranchId = cultivationBranchId;
            this.inBreakthrough = inBreakthrough;
            this.breakthroughCooldownTicks = breakthroughCooldownTicks;
        }

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(realmId);
            buffer.writeInt(realmTier);
            buffer.writeInt(stage);
            buffer.writeLong(currentQi);
            buffer.writeLong(maxQi);
            buffer.writeLong(totalQiGained);
            buffer.writeLong(cultivationProgress);
            buffer.writeUtf(spiritRootId);
            buffer.writeUtf(physiqueId);
            buffer.writeUtf(cultivationPathId);
            buffer.writeUtf(cultivationBranchId);
            buffer.writeBoolean(inBreakthrough);
            buffer.writeInt(breakthroughCooldownTicks);
        }

        public static SyncDataPacket decode(FriendlyByteBuf buffer) {
            return new SyncDataPacket(
                    buffer.readUtf(),
                    buffer.readInt(),
                    buffer.readInt(),
                    buffer.readLong(),
                    buffer.readLong(),
                    buffer.readLong(),
                    buffer.readLong(),
                    buffer.readUtf(),
                    buffer.readUtf(),
                    buffer.readUtf(32),
                    buffer.readUtf(32),
                    buffer.readBoolean(),
                    buffer.readInt()
            );
        }

        public static void handle(SyncDataPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> SkillPacketHandlers.handleSyncData(packet));
            context.setPacketHandled(true);
        }

        public String realmId() {
            return realmId;
        }

        public int realmTier() {
            return realmTier;
        }

        public int stage() {
            return stage;
        }

        public long currentQi() {
            return currentQi;
        }

        public long maxQi() {
            return maxQi;
        }

        public long totalQiGained() {
            return totalQiGained;
        }

        public long cultivationProgress() {
            return cultivationProgress;
        }

        public String spiritRootId() {
            return spiritRootId;
        }

        public String physiqueId() {
            return physiqueId;
        }

        public String cultivationPathId() { return cultivationPathId; }

        public String cultivationBranchId() { return cultivationBranchId; }

        public boolean inBreakthrough() {
            return inBreakthrough;
        }

        public int breakthroughCooldownTicks() {
            return breakthroughCooldownTicks;
        }
    }

    // ===== SKILL NETWORKING PACKETS =====

    /**
     * Client → Server: Request to activate a skill.
     * Sent when player presses a skill hotkey.
     */
    public static class ActivateSkillPacket {
        private final String skillId;
        private final double targetX;
        private final double targetY;
        private final double targetZ;
        private final int targetEntityId; // -1 if no entity target

        public ActivateSkillPacket(String skillId, double targetX, double targetY, double targetZ, int targetEntityId) {
            this.skillId = skillId;
            this.targetX = targetX;
            this.targetY = targetY;
            this.targetZ = targetZ;
            this.targetEntityId = targetEntityId;
        }

        public static void encode(ActivateSkillPacket packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.skillId, 64);
            buffer.writeDouble(packet.targetX);
            buffer.writeDouble(packet.targetY);
            buffer.writeDouble(packet.targetZ);
            buffer.writeInt(packet.targetEntityId);
        }

        public static ActivateSkillPacket decode(FriendlyByteBuf buffer) {
            return new ActivateSkillPacket(
                    buffer.readUtf(64),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readInt()
            );
        }

        public static void handle(ActivateSkillPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null) return;

                player.getCapability(CultivationDataProvider.CAP).ifPresent(data -> {
                    // Target data is intentionally ignored for these self/area prototype skills.
                    SkillExecutor.execute(player, data, packet.skillId);
                });
            });
            context.setPacketHandled(true);
        }

        public String skillId() { return skillId; }
        public double targetX() { return targetX; }
        public double targetY() { return targetY; }
        public double targetZ() { return targetZ; }
        public int targetEntityId() { return targetEntityId; }
    }

    /**
     * Server → Client: Result of skill activation for visual/audio effects.
     * Sent to all tracking players (including caster).
     */
    public static class SkillResultPacket {
        private final String skillId;
        private final boolean success;
        private final String failReason; // empty if success
        private final double x;
        private final double y;
        private final double z;
        private final int targetEntityId; // -1 if none
        private final String particleId;
        private final String soundId;

        public SkillResultPacket(String skillId, boolean success, String failReason,
                                  double x, double y, double z, int targetEntityId,
                                  String particleId, String soundId) {
            this.skillId = skillId;
            this.success = success;
            this.failReason = failReason;
            this.x = x;
            this.y = y;
            this.z = z;
            this.targetEntityId = targetEntityId;
            this.particleId = particleId;
            this.soundId = soundId;
        }

        public static void encode(SkillResultPacket packet, FriendlyByteBuf buffer) {
            buffer.writeUtf(packet.skillId, 64);
            buffer.writeBoolean(packet.success);
            buffer.writeUtf(packet.failReason, 128);
            buffer.writeDouble(packet.x);
            buffer.writeDouble(packet.y);
            buffer.writeDouble(packet.z);
            buffer.writeInt(packet.targetEntityId);
            buffer.writeUtf(packet.particleId, 64);
            buffer.writeUtf(packet.soundId, 64);
        }

        public static SkillResultPacket decode(FriendlyByteBuf buffer) {
            return new SkillResultPacket(
                    buffer.readUtf(64),
                    buffer.readBoolean(),
                    buffer.readUtf(128),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readDouble(),
                    buffer.readInt(),
                    buffer.readUtf(64),
                    buffer.readUtf(64)
            );
        }

        public String skillId() { return skillId; }
        public boolean success() { return success; }
        public String failReason() { return failReason; }
        public double x() { return x; }
        public double y() { return y; }
        public double z() { return z; }
        public int targetEntityId() { return targetEntityId; }
        public String particleId() { return particleId; }
        public String soundId() { return soundId; }

        public static void handle(SkillResultPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> SkillPacketHandlers.handleSkillResult(packet));
            context.setPacketHandled(true);
        }
    }

    /**
     * Server → Client: Full skill state sync (cooldowns, unlocked, equipped).
     * Sent on join, resync, and after skill changes.
     */
    public static class SyncSkillsPacket {
        private final Map<String, Integer> cooldowns;
        private final List<String> unlockedSkills;
        private final String[] equippedSkills;

        public SyncSkillsPacket(Map<String, Integer> cooldowns, List<String> unlockedSkills, String[] equippedSkills) {
            this.cooldowns = new HashMap<>(cooldowns);
            this.unlockedSkills = new ArrayList<>(unlockedSkills);
            this.equippedSkills = equippedSkills.clone();
        }

        public static void encode(SyncSkillsPacket packet, FriendlyByteBuf buffer) {
            // Cooldowns
            buffer.writeVarInt(packet.cooldowns.size());
            for (Map.Entry<String, Integer> entry : packet.cooldowns.entrySet()) {
                buffer.writeUtf(entry.getKey(), 64);
                buffer.writeVarInt(entry.getValue());
            }
            // Unlocked skills
            buffer.writeVarInt(packet.unlockedSkills.size());
            for (String skillId : packet.unlockedSkills) {
                buffer.writeUtf(skillId, 64);
            }
            // Equipped skills (6 slots)
            for (int i = 0; i < 6; i++) {
                String skillId = packet.equippedSkills[i];
                buffer.writeBoolean(skillId != null);
                if (skillId != null) {
                    buffer.writeUtf(skillId, 64);
                }
            }
        }

        public static SyncSkillsPacket decode(FriendlyByteBuf buffer) {
            Map<String, Integer> cooldowns = new HashMap<>();
            int cdCount = buffer.readVarInt();
            for (int i = 0; i < cdCount; i++) {
                String skillId = buffer.readUtf(64);
                int ticks = buffer.readVarInt();
                cooldowns.put(skillId, ticks);
            }

            List<String> unlockedSkills = new ArrayList<>();
            int unlockCount = buffer.readVarInt();
            for (int i = 0; i < unlockCount; i++) {
                unlockedSkills.add(buffer.readUtf(64));
            }

            String[] equippedSkills = new String[6];
            for (int i = 0; i < 6; i++) {
                if (buffer.readBoolean()) {
                    equippedSkills[i] = buffer.readUtf(64);
                }
            }

            return new SyncSkillsPacket(cooldowns, unlockedSkills, equippedSkills);
        }

        public Map<String, Integer> cooldowns() { return cooldowns; }
        public List<String> unlockedSkills() { return unlockedSkills; }
        public String[] equippedSkills() { return equippedSkills; }

        public static void handle(SyncSkillsPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> SkillPacketHandlers.handleSkillSync(packet));
            context.setPacketHandled(true);
        }
    }

    /**
     * Send skill sync packet to a specific player.
     */
    public static void sendSkillSync(ServerPlayer player) {
        player.getCapability(CultivationDataProvider.CAP).ifPresent(data -> {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SyncSkillsPacket(
                    data.getSkillCooldowns(),
                    data.getUnlockedSkills(),
                    data.getEquippedSkills()
            ));
        });
    }

    /**
     * Send skill result to all tracking players (including caster).
     */
    public static void sendSkillResult(ServerPlayer caster, SkillResultPacket packet) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> caster), packet);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> caster), packet);
    }
}
