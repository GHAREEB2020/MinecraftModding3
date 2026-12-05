package com.example.examplemod.skill;

import com.example.examplemod.cultivation.data.CultivationPath;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Set;

/**
 * Immutable definition of a cultivation skill.
 * All fields are final and set at registration time.
 */
public record Skill(
        String id,                    // Unique identifier: "human_balanced_qi_sense"
        String originId,              // "human", "spirit_beast", etc.
        Set<String> branchIds,        // branches that can use this skill (empty = all branches of origin)
        int qiCost,                   // Qi cost to activate
        int cooldownTicks,            // Cooldown in ticks (20 ticks = 1 second)
        double range,                 // Maximum range in blocks
        SkillType type,               // Classification for UI/effects
        SkillTarget targetType,       // Who/what the skill affects
        String descriptionKey,        // Translation key for description
        int minRealmTier,             // Minimum realm tier required (0 = mortal)
        List<SkillEffect> effects     // List of effects to apply
) {
    /**
     * Check if a player with given origin/branch can use this skill.
     */
    public boolean canUse(String playerOriginId, String playerBranchId) {
        if ("*".equals(originId)) return true; // Temporary universal access for testing
        if (!originId.equals(playerOriginId)) return false;
        if (branchIds.isEmpty()) return true; // Available to all branches of this origin
        return branchIds.contains(playerBranchId);
    }

    /**
     * Check if player meets realm requirement.
     */
    public boolean meetsRealmRequirement(int playerRealmTier) {
        return playerRealmTier >= minRealmTier;
    }

    /**
     * Translation key for skill name.
     */
    public String nameTranslationKey() {
        return "skill.examplemod." + id + ".name";
    }

    /**
     * Translation key for skill description.
     */
    public String descriptionTranslationKey() {
        return descriptionKey;
    }

    /**
     * Enum for skill classification.
     */
    public enum SkillType {
        OFFENSIVE,      // Direct damage
        DEFENSIVE,      // Shields, damage reduction
        MOVEMENT,       // Dash, teleport, speed
        UTILITY,        // Buffs, debuffs, vision
        HEALING,        // Restore health/Qi
        AREA_EFFECT,    // AoE damage/control
        CHANNELING,     // Continuous effect over time
        ULTIMATE        // High cost, long cooldown, powerful
    }

    /**
     * Enum for targeting type.
     */
    public enum SkillTarget {
        SELF,           // Only affects caster
        TARGET_ENTITY,  // Single entity (hostile or friendly)
        TARGET_POSITION,// Target block position
        DIRECTIONAL,    // In looking direction (beam, projectile)
        AREA_AROUND_SELF, // Radius around caster
        AREA_AT_POSITION, // Radius at target position
        CONE_IN_FRONT   // Cone in front of caster
    }

    /**
     * Represents a single effect of a skill.
     * Used for data-driven effect application.
     */
    public record SkillEffect(
            EffectType type,
            double value,           // Damage, heal amount, duration, etc.
            double secondaryValue,  // Radius, knockback, secondary effect
            int durationTicks,      // For buffs/debuffs
            String particleId,      // Particle effect identifier
            String soundId          // Sound effect identifier
    ) {
        public enum EffectType {
            DAMAGE,             // Direct damage
            HEAL,               // Restore health
            QI_GAIN,            // Restore Qi
            QI_DRAIN,           // Drain target Qi
            KNOCKBACK,          // Push entities
            PULL,               // Pull entities toward caster
            TELEPORT,           // Teleport caster
            DASH,               // Quick movement in direction
            BUFF_ARMOR,         // Temporary armor increase
            BUFF_DAMAGE,        // Temporary damage increase
            BUFF_SPEED,         // Temporary speed increase
            BUFF_RESISTANCE,    // Damage resistance
            INVISIBILITY,       // Invisibility
            FEAR,               // Cause flee
            STUN,               // Immobilize
            SLOW,               // Reduce movement speed
            ROOT,               // Prevent movement
            SHIELD,             // Absorb damage
            REFLECT,            // Reflect damage
            SUMMON,             // Summon entity
            PROJECTILE,         // Fire projectile
            BEAM,               // Continuous beam
            EXPLOSION,          // Explosion at position
            PARTICLE_ONLY       // Visual only (for combos)
        }
    }
}
