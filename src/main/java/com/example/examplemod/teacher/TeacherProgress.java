package com.example.examplemod.teacher;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;

/** Player-owned mentor relationship and active examination state. */
public final class TeacherProgress {
    private static final String ROOT = "examplemod_teacher";
    private static final String MENTOR = "mentor";
    private static final String TRIAL = "trial";
    private static final String PROGRESS = "progress";
    private static final String START_X = "startX";
    private static final String START_Y = "startY";
    private static final String START_Z = "startZ";

    private TeacherProgress() {}

    private static CompoundTag data(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(ROOT, CompoundTag.TAG_COMPOUND)) root.put(ROOT, new CompoundTag());
        return root.getCompound(ROOT);
    }

    public static String mentorId(ServerPlayer player) { return data(player).getString(MENTOR); }
    public static String trialId(ServerPlayer player) { return data(player).getString(TRIAL); }
    public static int progress(ServerPlayer player) { return Math.max(0, data(player).getInt(PROGRESS)); }

    public static boolean isDisciple(ServerPlayer player, String teacherId) {
        return mentorId(player).equals(teacherId);
    }

    public static boolean isTrialActive(ServerPlayer player, String teacherId) {
        return trialId(player).equals(teacherId);
    }

    public static boolean hasAnyMentor(ServerPlayer player) { return !mentorId(player).isEmpty(); }

    public static void beginTrial(ServerPlayer player, TeacherArchetype teacher) {
        CompoundTag tag = data(player);
        tag.putString(TRIAL, teacher.id());
        tag.putInt(PROGRESS, 0);
        tag.putDouble(START_X, player.getX());
        tag.putDouble(START_Y, player.getY());
        tag.putDouble(START_Z, player.getZ());
    }

    public static void addProgress(ServerPlayer player, int amount) {
        CompoundTag tag = data(player);
        tag.putInt(PROGRESS, Math.min(100000, tag.getInt(PROGRESS) + Math.max(0, amount)));
    }

    public static double startX(ServerPlayer player) { return data(player).getDouble(START_X); }
    public static double startY(ServerPlayer player) { return data(player).getDouble(START_Y); }
    public static double startZ(ServerPlayer player) { return data(player).getDouble(START_Z); }

    public static void complete(ServerPlayer player, TeacherArchetype teacher) {
        CompoundTag tag = data(player);
        tag.putString(MENTOR, teacher.id());
        tag.putString(TRIAL, "");
        tag.putInt(PROGRESS, teacher.examTarget());
    }

    public static void clearTrial(ServerPlayer player) {
        CompoundTag tag = data(player);
        tag.putString(TRIAL, "");
        tag.putInt(PROGRESS, 0);
    }

    public static void copy(ServerPlayer from, ServerPlayer to) {
        CompoundTag source = from.getPersistentData();
        if (source.contains(ROOT, CompoundTag.TAG_COMPOUND)) {
            to.getPersistentData().put(ROOT, source.getCompound(ROOT).copy());
        }
    }
}
