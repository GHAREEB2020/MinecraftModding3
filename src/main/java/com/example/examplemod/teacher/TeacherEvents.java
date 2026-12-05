package com.example.examplemod.teacher;

import com.example.examplemod.ExampleMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID)
public final class TeacherEvents {
    private static final String ASSIGNED_TAG = ExampleMod.MODID + ":teacher_assigned";

    private TeacherEvents() {}

    @SubscribeEvent
    public static void onVillagerJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof Villager villager)
                || villager.isBaby() || villager.getCustomName() != null
                || villager.getPersistentData().getBoolean(ASSIGNED_TAG)) return;

        // Mark all villagers once so chunk reloads cannot reroll ordinary villagers.
        villager.getPersistentData().putBoolean(ASSIGNED_TAG, true);
        // One in five adult villagers can become a named mentor.
        if (villager.getRandom().nextInt(5) != 0) return;
        TeacherArchetype[] teachers = TeacherArchetype.values();
        TeacherArchetype teacher = teachers[villager.getRandom().nextInt(teachers.length)];
        villager.setVillagerData(villager.getVillagerData().setProfession(teacher.profession()));
        villager.setCustomName(teacher.displayName());
        villager.setCustomNameVisible(true);
        villager.setPersistenceRequired();
    }

    @SubscribeEvent
    public static void onTeacherInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getTarget() instanceof Villager villager)) return;
        TeacherArchetype teacher = TeacherArchetype.fromName(villager);
        if (teacher == null) return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer original
                && event.getEntity() instanceof ServerPlayer clone) {
            TeacherProgress.copy(original, clone);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        TeacherArchetype teacher = TeacherArchetype.byId(TeacherProgress.trialId(player));
        if (teacher == null) return;

        if (teacher.examType().equals("travel")) {
            double dx = player.getX() - TeacherProgress.startX(player);
            double dz = player.getZ() - TeacherProgress.startZ(player);
            int blocks = (int) Math.sqrt(dx * dx + dz * dz);
            TeacherProgress.addProgress(player, Math.max(0, blocks - TeacherProgress.progress(player)));
        } else if (teacher.examType().equals("sky_meditation")) {
            if (player.level().canSeeSky(player.blockPosition())
                    && player.getDeltaMovement().horizontalDistanceSqr() < 0.0001D) {
                TeacherProgress.addProgress(player, 1);
            }
        } else if (teacher.examType().equals("high_altitude")
                && player.getY() >= teacher.examTarget()) {
            TeacherProgress.addProgress(player, teacher.examTarget());
        }

        int progress = TeacherProgress.progress(player);
        if (progress >= teacher.examTarget()) {
            TeacherProgress.complete(player, teacher);
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.examplemod.teacher.exam_passed", teacher.displayName()));
        }
        if (player.tickCount % 20 == 0) TeacherNetworking.syncState(player, teacher);
    }

    @SubscribeEvent
    public static void onExamKill(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getEntity() instanceof Monster)) return;
        TeacherArchetype teacher = TeacherArchetype.byId(TeacherProgress.trialId(player));
        if (teacher == null || !teacher.examType().equals("kill_hostiles")
                && !teacher.examType().equals("low_health_kills")) return;
        if (teacher.examType().equals("low_health_kills") && !teacher.isLowHealth(player)) return;
        TeacherProgress.addProgress(player, 1);
        if (TeacherProgress.progress(player) >= teacher.examTarget()) {
            TeacherProgress.complete(player, teacher);
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.examplemod.teacher.exam_passed", teacher.displayName()));
        }
        TeacherNetworking.syncState(player, teacher);
    }

    @Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT)
    public static final class ClientEvents {
        private ClientEvents() {}

        @SubscribeEvent
        public static void onTeacherInteractClient(PlayerInteractEvent.EntityInteract event) {
            if (!(event.getTarget() instanceof Villager villager)) return;
            TeacherArchetype teacher = TeacherArchetype.fromName(villager);
            if (teacher == null) return;
            event.setCanceled(true);
            TeacherClientData.clear();
            net.minecraft.client.Minecraft.getInstance().setScreen(
                    new TeacherScreen(teacher.id(), villager.getId()));
            TeacherNetworking.requestTeacherState(villager.getId(), teacher.id());
        }
    }
}
