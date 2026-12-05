package com.example.examplemod.cultivation.data;

import java.util.Arrays;
import java.util.Locale;

/**
 * Playable origins and their cultivation branches. IDs are sent over the network
 * and persisted, so keep them stable.
 */
public enum CultivationPath {
    HUMAN("human", "balanced", 1.10D, 0.0D, 0.0D),
    SPIRIT_BEAST("spirit_beast", "ironhide", 0.90D, 4.0D, 0.0D),
    CELESTIAL_SPIRIT("celestial_spirit", "starlight", 1.20D, 0.0D, 0.0D),
    DEMON("demon", "blood_oath", 1.00D, 0.0D, 0.10D),
    DRAGON("dragon", "ancient_scale", 1.00D, 2.0D, 0.05D);

    private final String id;
    private final String defaultBranch;
    private final double qiMultiplier;
    private final double bonusHealth;
    private final double bonusAttack;

    CultivationPath(String id, String defaultBranch, double qiMultiplier,
                    double bonusHealth, double bonusAttack) {
        this.id = id;
        this.defaultBranch = defaultBranch;
        this.qiMultiplier = qiMultiplier;
        this.bonusHealth = bonusHealth;
        this.bonusAttack = bonusAttack;
    }

    public String id() { return id; }
    public String defaultBranch() { return defaultBranch; }
    public double qiMultiplier() { return qiMultiplier; }
    public double bonusHealth() { return bonusHealth; }
    public double bonusAttack() { return bonusAttack; }

    public static double branchQiMultiplier(String branch) {
        return switch (branch) {
            case "balanced" -> 1.05D;
            case "sword_heart" -> 1.00D;
            case "alchemy" -> 1.18D;
            case "ironhide" -> 0.90D;
            case "swiftclaw" -> 1.08D;
            case "primal_roar" -> 0.95D;
            case "starlight" -> 1.20D;
            case "moonwell" -> 1.15D;
            case "dawnfire" -> 1.00D;
            case "blood_oath" -> 0.92D;
            case "shadow_soul" -> 1.12D;
            case "chaos_flame" -> 1.10D;
            case "ancient_scale" -> 0.95D;
            case "storm_breath" -> 1.08D;
            case "sovereign_blood" -> 1.00D;
            default -> 1.0D;
        };
    }

    public static double branchBonusHealth(String branch) {
        return switch (branch) {
            case "ironhide", "ancient_scale" -> 4.0D;
            case "primal_roar", "sovereign_blood" -> 2.0D;
            default -> 0.0D;
        };
    }

    public static double branchBonusAttack(String branch) {
        return switch (branch) {
            case "sword_heart", "dawnfire", "blood_oath", "sovereign_blood" -> 0.15D;
            case "primal_roar", "chaos_flame", "storm_breath" -> 0.10D;
            default -> 0.0D;
        };
    }

    public static double branchBonusSpeed(String branch) {
        return switch (branch) {
            case "swiftclaw", "shadow_soul" -> 0.12D;
            case "storm_breath" -> 0.08D;
            case "moonwell" -> 0.04D;
            default -> 0.0D;
        };
    }

    public static String methodTranslationKey(String pathId) {
        return "screen.examplemod.race.method." + pathId;
    }

    public static String giftTranslationKey(String pathId) {
        return "screen.examplemod.race.gift." + pathId;
    }

    public static String branchGiftTranslationKey(String branchId) {
        return "screen.examplemod.branch.gift." + branchId;
    }

    public static CultivationPath byId(String id) {
        return Arrays.stream(values()).filter(path -> path.id.equals(id)).findFirst().orElse(null);
    }

    public static boolean hasBranch(String pathId, String branchId) {
        CultivationPath path = byId(pathId);
        if (path == null) return false;
        return Arrays.asList(branches(path)).contains(branchId);
    }

    public static String[] branches(CultivationPath path) {
        return switch (path) {
            case HUMAN -> new String[]{"balanced", "sword_heart", "alchemy"};
            case SPIRIT_BEAST -> new String[]{"ironhide", "swiftclaw", "primal_roar"};
            case CELESTIAL_SPIRIT -> new String[]{"starlight", "moonwell", "dawnfire"};
            case DEMON -> new String[]{"blood_oath", "shadow_soul", "chaos_flame"};
            case DRAGON -> new String[]{"ancient_scale", "storm_breath", "sovereign_blood"};
        };
    }

    public static String translationKey(String pathId) {
        return "screen.examplemod.race." + pathId.toLowerCase(Locale.ROOT);
    }
}
