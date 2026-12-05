package com.example.examplemod.cultivation.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraftforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CultivationData implements INBTSerializable<CompoundTag> {
    // ── Realm & Stage ──
    private Realm currentRealm = Realm.QI_CONDENSATION;
    private int realmStage = 1;

    // ── Qi ──
    private long currentQi = 0;
    private long maxQi = 100;
    private long totalQiGained = 0;
    private long cultivationProgress = 0;

    // ── Spirit Root & Physique (placeholders for Phase 0.3) ──
    private String spiritRootId = "none";
    private String physiqueId = "none";
    private String cultivationPathId = "";
    private String cultivationBranchId = "";

    // ── Breakthrough ──
    private boolean inBreakthrough = false;
    private int breakthroughCooldownTicks = 0;
    private int breakthroughProgressTicks = 0;

    // ── Skills ──
    private final Map<String, Integer> skillCooldowns = new HashMap<>();     // skillId -> ticks remaining
    private final List<String> unlockedSkills = new ArrayList<>();           // skill IDs player has learned
    private final String[] equippedSkills = new String[6];                   // hotbar slots (null = empty)

    // ── INBTSerializable (Forge 47.4.28: no HolderLookup.Provider) ──
    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("realm", currentRealm.getId());
        tag.putInt("stage", realmStage);
        tag.putLong("qi", currentQi);
        tag.putLong("maxQi", maxQi);
        tag.putLong("totalQi", totalQiGained);
        tag.putLong("cultivationProgress", cultivationProgress);
        tag.putString("spiritRoot", spiritRootId);
        tag.putString("physique", physiqueId);
        tag.putString("cultivationPath", cultivationPathId);
        tag.putString("cultivationBranch", cultivationBranchId);
        tag.putBoolean("inBreakthrough", inBreakthrough);
        tag.putInt("breakthroughCd", breakthroughCooldownTicks);
        tag.putInt("breakthroughProgressTicks", breakthroughProgressTicks);

        // Skills
        ListTag cooldownList = new ListTag();
        for (Map.Entry<String, Integer> entry : skillCooldowns.entrySet()) {
            if (entry.getValue() > 0) {
                CompoundTag cdTag = new CompoundTag();
                cdTag.putString("id", entry.getKey());
                cdTag.putInt("ticks", entry.getValue());
                cooldownList.add(cdTag);
            }
        }
        tag.put("skillCooldowns", cooldownList);

        ListTag unlockedList = new ListTag();
        for (String skillId : unlockedSkills) {
            unlockedList.add(net.minecraft.nbt.StringTag.valueOf(skillId));
        }
        tag.put("unlockedSkills", unlockedList);

        ListTag equippedList = new ListTag();
        for (int i = 0; i < equippedSkills.length; i++) {
            CompoundTag eqTag = new CompoundTag();
            eqTag.putInt("slot", i);
            if (equippedSkills[i] != null) {
                eqTag.putString("skillId", equippedSkills[i]);
            }
            equippedList.add(eqTag);
        }
        tag.put("equippedSkills", equippedList);

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        // Realm: empty/missing key → new player default (QI_CONDENSATION)
        // unknown id → MORTAL (data corruption fallback)
        String realmId = tag.getString("realm");
        this.currentRealm = realmId.isEmpty() ? Realm.QI_CONDENSATION : Realm.byId(realmId);

        // Stage: clamp to 1-9
        int rawStage = tag.getInt("stage");
        this.realmStage = rawStage < 1 ? 1 : (rawStage > 9 ? 9 : rawStage);

        // Qi: missing key → 0; clamp to >= 0
        this.currentQi = Math.max(0L, tag.getLong("qi"));

        // maxQi: missing key → 100 (default for QI_CONDENSATION stage 1)
        long rawMaxQi = tag.getLong("maxQi");
        this.maxQi = rawMaxQi <= 0 ? 100L : rawMaxQi;

        // Ensure currentQi does not exceed maxQi
        if (this.currentQi > this.maxQi) {
            this.currentQi = this.maxQi;
        }

        // totalQiGained: missing key → 0; clamp to >= 0
        this.totalQiGained = Math.max(0L, tag.getLong("totalQi"));
        this.cultivationProgress = Math.max(0L, tag.getLong("cultivationProgress"));

        // Spirit Root / Physique: missing/empty → "none"
        String root = tag.getString("spiritRoot");
        this.spiritRootId = root.isEmpty() ? "none" : root;

        String phys = tag.getString("physique");
        this.physiqueId = phys.isEmpty() ? "none" : phys;

        String pathId = tag.getString("cultivationPath");
        CultivationPath path = CultivationPath.byId(pathId);
        String branchId = tag.getString("cultivationBranch");
        if (path == null || !CultivationPath.hasBranch(pathId, branchId)) {
            this.cultivationPathId = "";
            this.cultivationBranchId = "";
        } else {
            this.cultivationPathId = pathId;
            this.cultivationBranchId = branchId;
        }

        // Breakthrough
        this.inBreakthrough = tag.getBoolean("inBreakthrough");
        int rawCd = tag.getInt("breakthroughCd");
        this.breakthroughCooldownTicks = rawCd < 0 ? 0 : rawCd;
        this.breakthroughProgressTicks = Math.max(0, tag.getInt("breakthroughProgressTicks"));
        if (!this.inBreakthrough) {
            this.breakthroughProgressTicks = 0;
        }

        // Skills
        this.skillCooldowns.clear();
        if (tag.contains("skillCooldowns")) {
            ListTag cooldownList = tag.getList("skillCooldowns", 10); // TAG_COMPOUND = 10
            for (int i = 0; i < cooldownList.size(); i++) {
                CompoundTag cdTag = cooldownList.getCompound(i);
                String skillId = cdTag.getString("id");
                int ticks = cdTag.getInt("ticks");
                if (!skillId.isEmpty() && ticks > 0) {
                    this.skillCooldowns.put(skillId, ticks);
                }
            }
        }

        this.unlockedSkills.clear();
        if (tag.contains("unlockedSkills")) {
            ListTag unlockedList = tag.getList("unlockedSkills", 8); // TAG_STRING = 8
            for (int i = 0; i < unlockedList.size(); i++) {
                String skillId = unlockedList.getString(i);
                if (!skillId.isEmpty() && !this.unlockedSkills.contains(skillId)) {
                    this.unlockedSkills.add(skillId);
                }
            }
        }

        // Initialize equipped skills array
        for (int i = 0; i < this.equippedSkills.length; i++) {
            this.equippedSkills[i] = null;
        }
        if (tag.contains("equippedSkills")) {
            ListTag equippedList = tag.getList("equippedSkills", 10); // TAG_COMPOUND = 10
            for (int i = 0; i < equippedList.size(); i++) {
                CompoundTag eqTag = equippedList.getCompound(i);
                int slot = eqTag.getInt("slot");
                if (slot >= 0 && slot < this.equippedSkills.length && eqTag.contains("skillId")) {
                    String skillId = eqTag.getString("skillId");
                    if (this.unlockedSkills.contains(skillId) && !isSkillEquipped(skillId)) {
                        this.equippedSkills[slot] = skillId;
                    }
                }
            }
        }
    }

    // ── Getters / Setters ──
    public Realm getCurrentRealm() {
        return currentRealm;
    }

    public void setCurrentRealm(Realm realm) {
        this.currentRealm = Objects.requireNonNull(realm, "Realm cannot be null; fallback to QI_CONDENSATION");
    }

    public int getRealmStage() {
        return realmStage;
    }

    public void setRealmStage(int stage) {
        if (stage < 1) stage = 1;
        else if (stage > 9) stage = 9;
        this.realmStage = stage;
    }

    public long getCurrentQi() {
        return currentQi;
    }

    public void setCurrentQi(long qi) {
        if (qi < 0) qi = 0;
        if (qi > maxQi) qi = maxQi;
        this.currentQi = qi;
    }

    public long getMaxQi() {
        return maxQi;
    }

    public void setMaxQi(long maxQi) {
        if (maxQi < 1) maxQi = 1;
        this.maxQi = maxQi;
        if (currentQi > maxQi) {
            currentQi = maxQi;
        }
    }

    // Qi operations with overflow protection
    public long addQi(long amount) {
        if (amount <= 0) return 0;
        CultivationPath path = CultivationPath.byId(cultivationPathId);
        if (path != null) {
            double multiplier = path.qiMultiplier()
                    * CultivationPath.branchQiMultiplier(cultivationBranchId);
            amount = Math.max(1L, (long) Math.floor(amount * multiplier));
        }
        long oldQi = currentQi;
        // Check for overflow before addition
        if (amount > Long.MAX_VALUE - currentQi) {
            amount = Long.MAX_VALUE - currentQi;
        }
        long newQi = currentQi + amount;
        if (newQi > maxQi) newQi = maxQi;
        currentQi = newQi;

        long gained = currentQi - oldQi;
        // Check for overflow before adding to total
        if (gained > 0 && gained > Long.MAX_VALUE - totalQiGained) {
            totalQiGained = Long.MAX_VALUE;
        } else {
            totalQiGained += gained;
        }
        return gained;
    }

    public boolean removeQi(long amount) {
        if (amount <= 0 || currentQi < amount) return false;
        currentQi -= amount;
        return true;
    }

    public long getTotalQiGained() {
        return totalQiGained;
    }

    public long getCultivationProgress() {
        return cultivationProgress;
    }

    public long addCultivationProgress(long amount) {
        if (amount <= 0) return 0;
        long oldValue = cultivationProgress;
        cultivationProgress = amount > Long.MAX_VALUE - cultivationProgress
                ? Long.MAX_VALUE : cultivationProgress + amount;
        return cultivationProgress - oldValue;
    }

    public void subtractCultivationProgress(long amount) {
        cultivationProgress = Math.max(0L, cultivationProgress - Math.max(0L, amount));
    }

    // Spirit Root / Physique (strings now, enums in Phase 0.3)
    public String getSpiritRootId() {
        return spiritRootId;
    }

    public void setSpiritRootId(String id) {
        this.spiritRootId = (id == null || id.isEmpty()) ? "none" : id;
    }

    public String getPhysiqueId() {
        return physiqueId;
    }

    public void setPhysiqueId(String id) {
        this.physiqueId = (id == null || id.isEmpty()) ? "none" : id;
    }

    public String getCultivationPathId() {
        return cultivationPathId;
    }

    public String getCultivationBranchId() {
        return cultivationBranchId;
    }

    public boolean hasCultivationPath() {
        return !cultivationPathId.isEmpty();
    }

    public boolean chooseCultivationPath(String pathId, String branchId) {
        if (hasCultivationPath() || !CultivationPath.hasBranch(pathId, branchId)) {
            return false;
        }
        this.cultivationPathId = pathId;
        this.cultivationBranchId = branchId;
        return true;
    }

    // Breakthrough
    public boolean isInBreakthrough() {
        return inBreakthrough;
    }

    public void setInBreakthrough(boolean inBreakthrough) {
        this.inBreakthrough = inBreakthrough;
        if (!inBreakthrough) {
            this.breakthroughProgressTicks = 0;
        }
    }

    public int getBreakthroughProgressTicks() {
        return breakthroughProgressTicks;
    }

    public void setBreakthroughProgressTicks(int ticks) {
        this.breakthroughProgressTicks = Math.max(0, ticks);
    }

    public int getBreakthroughCooldownTicks() {
        return breakthroughCooldownTicks;
    }

    public void setBreakthroughCooldownTicks(int ticks) {
        this.breakthroughCooldownTicks = ticks < 0 ? 0 : ticks;
    }

    // ── Skills ──
    public Map<String, Integer> getSkillCooldowns() {
        return new HashMap<>(skillCooldowns);
    }

    public List<String> getUnlockedSkills() {
        return new ArrayList<>(unlockedSkills);
    }

    public String[] getEquippedSkills() {
        return equippedSkills.clone();
    }

    public boolean hasSkillUnlocked(String skillId) {
        return unlockedSkills.contains(skillId);
    }

    public boolean unlockSkill(String skillId) {
        if (skillId == null || skillId.isEmpty() || unlockedSkills.contains(skillId)) {
            return false;
        }
        unlockedSkills.add(skillId);
        return true;
    }

    public int getSkillCooldown(String skillId) {
        return skillCooldowns.getOrDefault(skillId, 0);
    }

    public void setSkillCooldown(String skillId, int ticks) {
        if (ticks <= 0) {
            skillCooldowns.remove(skillId);
        } else {
            skillCooldowns.put(skillId, ticks);
        }
    }

    public void reduceSkillCooldowns(int ticks) {
        if (ticks <= 0) return;
        skillCooldowns.entrySet().removeIf(entry -> {
            int newValue = entry.getValue() - ticks;
            if (newValue <= 0) {
                return true;
            }
            entry.setValue(newValue);
            return false;
        });
    }

    public boolean isSkillEquipped(String skillId) {
        if (skillId == null) return false;
        for (String equipped : equippedSkills) {
            if (skillId.equals(equipped)) return true;
        }
        return false;
    }

    public int getEquippedSkillSlot(String skillId) {
        if (skillId == null) return -1;
        for (int i = 0; i < equippedSkills.length; i++) {
            if (skillId.equals(equippedSkills[i])) return i;
        }
        return -1;
    }

    public String getEquippedSkillAt(int slot) {
        if (slot < 0 || slot >= equippedSkills.length) return null;
        return equippedSkills[slot];
    }

    public boolean equipSkill(int slot, String skillId) {
        if (slot < 0 || slot >= equippedSkills.length) return false;
        if (skillId != null && (skillId.isEmpty() || !hasSkillUnlocked(skillId))) return false;
        int existingSlot = getEquippedSkillSlot(skillId);
        if (skillId != null && existingSlot >= 0 && existingSlot != slot) return false;
        equippedSkills[slot] = skillId;
        return true;
    }

    public boolean unequipSkill(int slot) {
        if (slot < 0 || slot >= equippedSkills.length) return false;
        equippedSkills[slot] = null;
        return true;
    }

    public boolean unequipSkillById(String skillId) {
        if (skillId == null) return false;
        for (int i = 0; i < equippedSkills.length; i++) {
            if (skillId.equals(equippedSkills[i])) {
                equippedSkills[i] = null;
                return true;
            }
        }
        return false;
    }
}
