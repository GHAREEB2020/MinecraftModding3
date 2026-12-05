package com.example.examplemod.skill;

import com.example.examplemod.cultivation.data.CultivationData;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Definitions for the first three skills. They are intentionally universal
 * during the initial gameplay test and can be restricted by origin later.
 */
public final class SkillRegistry {
    public static final String QI_SENSE = "qi_sense";
    public static final String MERIDIAN_FLOW = "meridian_flow";
    public static final String STEADY_BREATH = "steady_breath";

    private static final Map<String, Skill> SKILLS = new LinkedHashMap<>();

    static {
        register(new Skill(
                QI_SENSE, "*", Set.of(), 10, 240, 16.0D,
                Skill.SkillType.UTILITY, Skill.SkillTarget.AREA_AROUND_SELF,
                "screen.examplemod.skills.qi_sense.description", 0, List.of()
        ));
        register(new Skill(
                MERIDIAN_FLOW, "*", Set.of(), 20, 500, 0.0D,
                Skill.SkillType.UTILITY, Skill.SkillTarget.SELF,
                "screen.examplemod.skills.meridians.description", 0, List.of()
        ));
        register(new Skill(
                STEADY_BREATH, "*", Set.of(), 15, 400, 0.0D,
                Skill.SkillType.HEALING, Skill.SkillTarget.SELF,
                "screen.examplemod.skills.foundation.description", 0, List.of()
        ));
    }

    private SkillRegistry() {
    }

    private static void register(Skill skill) {
        if (SKILLS.putIfAbsent(skill.id(), skill) != null) {
            throw new IllegalStateException("Duplicate skill id: " + skill.id());
        }
    }

    public static Skill get(String skillId) {
        return SKILLS.get(skillId);
    }

    public static Collection<Skill> all() {
        return List.copyOf(SKILLS.values());
    }

    /**
     * Grants and equips the prototype skills so every origin can test them.
     * Existing equipped skills are not overwritten.
     */
    public static void prepareForTesting(CultivationData data) {
        int preferredSlot = 0;
        for (Skill skill : SKILLS.values()) {
            data.unlockSkill(skill.id());
            if (data.isSkillEquipped(skill.id())) {
                continue;
            }

            while (preferredSlot < 6 && data.getEquippedSkillAt(preferredSlot) != null) {
                preferredSlot++;
            }
            if (preferredSlot < 6) {
                data.equipSkill(preferredSlot, skill.id());
                preferredSlot++;
            }
        }
    }
}
