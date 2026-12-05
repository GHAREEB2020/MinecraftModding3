package com.example.examplemod.teacher;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.Arrays;

/**
 * Five adult woman mentors. The ID is persisted and used by the server protocol;
 * never change an ID after release.
 */
public enum TeacherArchetype {
    HUMAN("human", "teacher_lin", VillagerProfession.LIBRARIAN, "human", 2, 20,
            "kill_hostiles", 3),
    BEAST("beast", "teacher_yao", VillagerProfession.ARMORER, "spirit_beast", 1, 30,
            "travel", 80),
    CELESTIAL("celestial", "teacher_xue", VillagerProfession.CLERIC, "celestial_spirit", 1, 50,
            "sky_meditation", 200),
    DEMON("demon", "teacher_ming", VillagerProfession.WEAPONSMITH, "demon", 2, 30,
            "low_health_kills", 2),
    DRAGON("dragon", "teacher_long", VillagerProfession.TOOLSMITH, "dragon", 3, 60,
            "high_altitude", 110);

    private final String id;
    private final String nameKey;
    private final VillagerProfession profession;
    private final String requiredPath;
    private final int requiredStage;
    private final long requiredQi;
    private final String examType;
    private final int examTarget;

    TeacherArchetype(String id, String nameKey, VillagerProfession profession, String requiredPath,
                     int requiredStage, long requiredQi, String examType, int examTarget) {
        this.id = id;
        this.nameKey = nameKey;
        this.profession = profession;
        this.requiredPath = requiredPath;
        this.requiredStage = requiredStage;
        this.requiredQi = requiredQi;
        this.examType = examType;
        this.examTarget = examTarget;
    }

    public String id() { return id; }
    public String nameKey() { return nameKey; }
    public VillagerProfession profession() { return profession; }
    public String requiredPath() { return requiredPath; }
    public int requiredStage() { return requiredStage; }
    public long requiredQi() { return requiredQi; }
    public String examType() { return examType; }
    public int examTarget() { return examTarget; }
    public Component displayName() { return Component.translatable("entity.examplemod." + nameKey); }

    public static TeacherArchetype byId(String id) {
        return Arrays.stream(values()).filter(teacher -> teacher.id.equals(id)).findFirst().orElse(null);
    }

    public boolean prerequisitesMet(ServerPlayer player) {
        return player.getCapability(com.example.examplemod.core.capability.CultivationDataProvider.CAP)
                .map(data -> data.getCultivationPathId().equals(requiredPath)
                        && data.getRealmStage() >= requiredStage
                        && data.getCurrentQi() >= requiredQi)
                .orElse(false);
    }

    public boolean isTargetExamMob(net.minecraft.world.entity.LivingEntity entity) {
        return entity instanceof Monster;
    }

    public static boolean hasTeacherName(net.minecraft.world.entity.Entity entity) {
        if (entity.getCustomName() == null) return false;
        var contents = entity.getCustomName().getContents();
        if (!(contents instanceof net.minecraft.network.chat.contents.TranslatableContents translated)) return false;
        String key = translated.getKey();
        return Arrays.stream(values()).anyMatch(teacher -> key.equals("entity.examplemod." + teacher.nameKey));
    }

    public static TeacherArchetype fromName(net.minecraft.world.entity.Entity entity) {
        if (entity.getCustomName() == null) return null;
        var contents = entity.getCustomName().getContents();
        if (!(contents instanceof net.minecraft.network.chat.contents.TranslatableContents translated)) return null;
        String key = translated.getKey();
        return Arrays.stream(values()).filter(teacher ->
                key.equals("entity.examplemod." + teacher.nameKey)).findFirst().orElse(null);
    }

    public boolean isLowHealth(Player player) {
        return player.getHealth() <= player.getMaxHealth() * 0.5F;
    }
}
