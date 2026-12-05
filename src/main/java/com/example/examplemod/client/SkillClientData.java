package com.example.examplemod.client;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Client-side cache for skill data received from server.
 * Used by the skill UI to display cooldowns, unlocked skills, and equipped skills.
 */
public final class SkillClientData {

    private static volatile Map<String, Integer> cooldowns = new HashMap<>();
    private static volatile List<String> unlockedSkills = new ArrayList<>();
    private static volatile String[] equippedSkills = new String[6];

    private SkillClientData() {}

    public static void setSkillData(Map<String, Integer> cooldowns, List<String> unlockedSkills, String[] equippedSkills) {
        SkillClientData.cooldowns = new HashMap<>(cooldowns);
        SkillClientData.unlockedSkills = new ArrayList<>(unlockedSkills);
        SkillClientData.equippedSkills = equippedSkills.clone();
    }

    public static Map<String, Integer> getCooldowns() {
        return new HashMap<>(cooldowns);
    }

    public static List<String> getUnlockedSkills() {
        return new ArrayList<>(unlockedSkills);
    }

    public static String[] getEquippedSkills() {
        return equippedSkills.clone();
    }

    public static int getCooldown(String skillId) {
        return cooldowns.getOrDefault(skillId, 0);
    }

    public static void tickCooldowns() {
        if (cooldowns.isEmpty()) {
            return;
        }
        Map<String, Integer> updated = new HashMap<>();
        cooldowns.forEach((skillId, ticks) -> {
            if (ticks > 1) {
                updated.put(skillId, ticks - 1);
            }
        });
        cooldowns = updated;
    }

    public static boolean isUnlocked(String skillId) {
        return unlockedSkills.contains(skillId);
    }

    public static boolean isEquipped(String skillId) {
        for (String equipped : equippedSkills) {
            if (skillId.equals(equipped)) return true;
        }
        return false;
    }

    public static int getEquippedSlot(String skillId) {
        for (int i = 0; i < equippedSkills.length; i++) {
            if (skillId.equals(equippedSkills[i])) return i;
        }
        return -1;
    }

    public static String getEquippedAt(int slot) {
        if (slot < 0 || slot >= equippedSkills.length) return null;
        return equippedSkills[slot];
    }

    public static void clear() {
        cooldowns.clear();
        unlockedSkills.clear();
        for (int i = 0; i < equippedSkills.length; i++) {
            equippedSkills[i] = null;
        }
    }
}
