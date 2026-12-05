package com.example.examplemod.teacher;

import com.example.examplemod.ExampleMod;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TeacherNetworking {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, "teachers"),
            () -> VERSION, VERSION::equals, VERSION::equals);

    private TeacherNetworking() {}

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(TeacherNetworking::register);
    }

    private static void register() {
        CHANNEL.registerMessage(0, TeacherActionPacket.class, TeacherActionPacket::encode,
                TeacherActionPacket::decode, TeacherActionPacket::handle);
        CHANNEL.registerMessage(1, TeacherStatePacket.class, TeacherStatePacket::encode,
                TeacherStatePacket::decode, TeacherStatePacket::handle);
    }

    public static void requestTeacherState(int entityId, String teacherId) {
        CHANNEL.sendToServer(new TeacherActionPacket(entityId, teacherId, 0));
    }

    public static void requestTrial(int entityId, String teacherId) {
        CHANNEL.sendToServer(new TeacherActionPacket(entityId, teacherId, 1));
    }

    public static void syncState(ServerPlayer player, TeacherArchetype teacher) {
        boolean disciple = TeacherProgress.isDisciple(player, teacher.id());
        boolean qualified = teacher.prerequisitesMet(player);
        boolean active = TeacherProgress.isTrialActive(player, teacher.id());
        int state = disciple ? 3
                : TeacherProgress.hasAnyMentor(player) ? 4
                : !TeacherProgress.trialId(player).isEmpty() && !active ? 5
                : active ? 2 : qualified ? 1 : 0;
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new TeacherStatePacket(teacher.id(), state, TeacherProgress.progress(player), teacher.examTarget()));
    }

    private static final class TeacherActionPacket {
        private final int entityId;
        private final String teacherId;
        private final int action;

        private TeacherActionPacket(int entityId, String teacherId, int action) {
            this.entityId = entityId;
            this.teacherId = teacherId;
            this.action = action;
        }

        private static void encode(TeacherActionPacket packet, FriendlyByteBuf buffer) {
            buffer.writeVarInt(packet.entityId);
            buffer.writeUtf(packet.teacherId, 32);
            buffer.writeVarInt(packet.action);
        }

        private static TeacherActionPacket decode(FriendlyByteBuf buffer) {
            return new TeacherActionPacket(buffer.readVarInt(), buffer.readUtf(32), buffer.readVarInt());
        }

        private static void handle(TeacherActionPacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player == null || packet.action < 0 || packet.action > 1) return;
                Entity entity = player.serverLevel().getEntity(packet.entityId);
                if (!(entity instanceof Villager villager) || player.distanceToSqr(villager) > 64.0D) return;
                TeacherArchetype teacher = TeacherArchetype.fromName(villager);
                if (teacher == null || !teacher.id().equals(packet.teacherId)) return;

                if (packet.action == 1) {
                    if (teacher.prerequisitesMet(player)
                            && !TeacherProgress.hasAnyMentor(player)
                            && TeacherProgress.trialId(player).isEmpty()) {
                        TeacherProgress.beginTrial(player, teacher);
                        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                                "message.examplemod.teacher.trial_started", teacher.displayName()));
                    }
                }
                syncState(player, teacher);
            });
            context.setPacketHandled(true);
        }
    }

    public static final class TeacherStatePacket {
        private final String teacherId;
        private final int state;
        private final int progress;
        private final int target;

        private TeacherStatePacket(String teacherId, int state, int progress, int target) {
            this.teacherId = teacherId;
            this.state = state;
            this.progress = progress;
            this.target = target;
        }

        private void encode(FriendlyByteBuf buffer) {
            buffer.writeUtf(teacherId, 32);
            buffer.writeVarInt(state);
            buffer.writeVarInt(progress);
            buffer.writeVarInt(target);
        }

        private static TeacherStatePacket decode(FriendlyByteBuf buffer) {
            return new TeacherStatePacket(buffer.readUtf(32), buffer.readVarInt(),
                    buffer.readVarInt(), buffer.readVarInt());
        }

        private static void handle(TeacherStatePacket packet, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                    Dist.CLIENT, () -> () -> TeacherClientData.accept(packet)));
            context.setPacketHandled(true);
        }

        public String teacherId() { return teacherId; }
        public int state() { return state; }
        public int progress() { return progress; }
        public int target() { return target; }
    }
}
