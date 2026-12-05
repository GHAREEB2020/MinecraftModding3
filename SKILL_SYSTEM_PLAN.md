# Skill System Implementation Plan

## Updated Scope — 2026-12-04

- The target is **15 implemented skills total: 3 for each of the 5 origins**.
- The larger skill tables below are concept candidates only; they are not a requirement to implement all listed skills.
- Fix and verify the existing skill foundation before implementing these 15 skills.

## Reference Analysis (12 clips in `صور/`)
Files found:
- Download (2).mp4 through Download (13).mp4 (12 video clips)
- ScreenshotFOR MOD.png, image222.png, صورة1.png (3 images)

Reviewed visual frames from the clips and all three UI screenshots.

Visual directions observed:
- Spatial bending and portal-like effects; sword flight / fast sword movement.
- Large red, gold, blue, and white energy effects, lightning beams, and area bursts.
- Golden rune barriers, different wing styles, fan-shaped projectile waves, and green meditation energy.
- UI references include origin selection, profile/sidebar, and a skill-related showcase.

These are inspiration only. Skill concepts should use distinct original names, colors, shapes, and timings rather than copying the clips. Video audio was not reviewed.

---

## Architecture Overview

### 1. Core Data Structures
- `Skill` - immutable definition (ID, name, description, cost, cooldown, range, effects)
- `SkillInstance` - per-player runtime state (cooldown remaining, charges)
- `SkillRegistry` - registers the 15 selected skills, provides lookup by ID
- `EquippedSkills` - 4-6 hotbar slots for active skills

### 2. Storage in CultivationData
Add to `CultivationData.java`:
```java
private Map<String, Integer> skillCooldowns = new HashMap<>();     // skillId -> ticks remaining
private List<String> unlockedSkills = new ArrayList<>();           // skill IDs player has learned
private String[] equippedSkills = new String[6];                   // hotbar slots (null = empty)
```

### 3. Network Packets (extend CultivationNetworking)
- `ActivateSkillPacket` (client→server): skillId, targetPos/optional entityId
- `SkillResultPacket` (server→client): skillId, success, visualData (pos, particles, sound)
- `SyncSkillsPacket` (server→client): full skill state on join/resync

### 4. Skill Execution Flow
```
Client: Player presses key → check cooldown/Qi → send ActivateSkillPacket
Server: Receive → validate (has skill, Qi, cooldown, range, valid target)
       → deduct Qi, set cooldown → execute effect (damage/heal/buff/movement)
       → send SkillResultPacket to tracking players
Client: Receive → spawn particles, play sound
```

### 5. Skill Concept Candidates per Origin (select 3 each; 15 implemented total)

#### HUMAN (6+)
| Branch | Skills |
|--------|--------|
| balanced | Qi Sense (utility), Meridian Flow (buff), Steady Breath (heal) |
| sword_heart | Sword Qi Slash (projectile), Blade Dance (dash+damage), Heart Focus (buff) |
| alchemy | Elixir Toss (AoE heal), Transmute (convert items), Golden Shell (shield) |

#### SPIRIT_BEAST (6+)
| Branch | Skills |
|--------|--------|
| ironhide | Stone Skin (buff), Earthen Wall (block), Mountain Stance (immobile resist) |
| swiftclaw | Pounce (dash), Flurry Strikes (multi-hit), Wind Step (speed buff) |
| primal_roar | Terrifying Roar (fear AoE), Savage Charge (knockback), Blood Frenzy (berserk) |

#### CELESTIAL_SPIRIT (6+)
| Branch | Skills |
|--------|--------|
| starlight | Starfall (projectile rain), Constellation Mark (debuff), Astral Step (teleport) |
| moonwell | Moonwater Heal (channel heal), Lunar Barrier (shield), Tide Pull (pull enemies) |
| dawnfire | Solar Flare (burst), Dawn Blade (melee beam), Radiant Ascension (flight) |

#### DEMON (6+)
| Branch | Skills |
|--------|--------|
| blood_oath | Blood Sacrifice (HP→Qi), Life Drain (heal on hit), Crimson Pact (shared dmg) |
| shadow_soul | Shadow Step (teleport), Umbral Veil (invisibility), Night Terror (fear) |
| chaos_flame | Chaos Bolt (random effect), Wildfire (spreading fire), Entropic Burst (AoE) |

#### DRAGON (6+)
| Branch | Skills |
|--------|--------|
| ancient_scale | Dragon Hide (armor), Scale Shield (reflect), Molten Core (fire aura) |
| storm_breath | Lightning Breath (beam), Thunder Clap (stun AoE), Storm Wings (flight) |
| sovereign_blood | Dragon's Roar (knockback+fear), Imperial Decree (buff allies), Sovereign Form (ultimate) |

---

## Implementation Phases

### Phase 1: Core Data & Registry
1. ✅ Create `Skill.java` (definition record)
2. ⬜ Create `SkillRegistry.java` (register the 15 selected skills)
3. ✅ Extend `CultivationData.java` with skill fields + NBT serialization
4. ✅ Create `EquippedSkills` helper methods (in CultivationData)

### Phase 2: Networking
1. Add `ActivateSkillPacket`, `SkillResultPacket`, `SyncSkillsPacket` to `CultivationNetworking`
2. Register new packet IDs (3, 4, 5)

### Phase 3: Server Execution
1. Create `SkillExecutor.java` - validates and executes skills
2. Add handler in `CapabilityEvents` or new `SkillEvents.java`
3. Implement each skill's effect logic

### Phase 4: Client Activation
1. Add 6 key bindings (skill slots 1-6) in `CultivationClientEvents`
2. Create `SkillActivationHandler` client-side
3. Send packets on key press

### Phase 5: Visual Effects & Sounds
1. Particle effects per skill (using existing Minecraft particles)
2. Sound events (vanilla sounds mapped to skill types)
3. Client-side `SkillResultPacket` handler

### Phase 6: UI - Skill Screen
1. New `SkillScreen.java` (or extend CultivationScreen SKILL_TREE page)
2. Show skill tree per origin/branch
3. Drag-drop to equip skills
4. Show cooldowns, Qi costs, unlock requirements

### Phase 7: Language & Balance
1. Add all translation keys to `en_us.json`
2. Balance pass on costs/cooldowns/damage
3. Test build

---

## Validation Rules (Server-Side)
Every skill activation must check:
1. Player has the skill unlocked (in `unlockedSkills`)
2. Skill is equipped in a slot (or quick-cast from menu)
3. `currentQi >= skill.qiCost()`
4. `skillCooldowns.get(skillId) == 0`
5. Target in range / valid (for targeted skills)
6. Player has correct origin/branch for the skill (or skill is universal)
7. Deduct Qi ONCE, set cooldown, execute effect atomically

---

## Cooldown Storage
- Store as `Map<String, Integer>` in NBT (skillId → ticks remaining)
- Decrement on server tick (PlayerTickEvent)
- Persist across death/dimension change (via Capability clone)

---

## Particle/Sound Design (Vanilla Only)
| Effect Type | Particles | Sounds |
|-------------|-----------|--------|
| Qi/energy | `end_rod`, `enchant`, `electric_spark` | `entity.experience_orb.pickup`, `block.beacon.ambient` |
| Fire/chaos | `flame`, `soul_fire_flame`, `ash` | `entity.blaze.shoot`, `block.fire.ambient` |
| Ice/water | `snowflake`, `bubble`, `splash` | `entity.generic.splash`, `block.glass.break` |
| Earth/rock | `block_crack`, `dust`, `falling_dust` | `entity.generic.explode`, `block.stone.break` |
| Wind/movement | `cloud`, `poof`, `sweep_attack` | `entity.wind_charge.burst`, `item.elytra.flying` |
| Light/holy | `end_rod`, `happy_villager`, `totem_of_undying` | `entity.player.levelup`, `block.beacon.power_select` |
| Dark/shadow | `soul`, `ash`, `sculk_soul` | `entity.warden.heartbeat`, `block.sculk_sensor.click` |
| Lightning | `electric_spark`, `crit` | `entity.lightning_bolt.thunder`, `item.trident.thunder` |

---

## Key Bindings (Rebindable)
| Slot | Default Key | Category |
|------|-------------|----------|
| Skill 1 | `R` | `key.categories.examplemod` |
| Skill 2 | `T` | `key.categories.examplemod` |
| Skill 3 | `G` | `key.categories.examplemod` |
| Skill 4 | `V` | `key.categories.examplemod` |
| Skill 5 | `C` | `key.categories.examplemod` |
| Skill 6 | `X` | `key.categories.examplemod` |
| Open Skill Menu | `K` (existing) | `key.categories.examplemod` |

---

## Balance Starting Values (Conservative)
| Tier | Qi Cost | Cooldown | Damage/Heal | Range |
|------|---------|----------|-------------|-------|
| Basic (Realm 0-1) | 10-20 | 60-100 ticks (3-5s) | 4-8 | 3-5 blocks |
| Intermediate (Realm 2-3) | 25-40 | 100-200 ticks (5-10s) | 8-15 | 5-8 blocks |
| Advanced (Realm 4-5) | 50-80 | 200-400 ticks (10-20s) | 15-30 | 8-12 blocks |
| Ultimate (Realm 6+) | 100+ | 400-800 ticks (20-40s) | 30-60 | 12-20 blocks |

---

## Files to Create/Modify

### New Files:
1. `src/main/java/com/example/examplemod/skill/Skill.java`
2. `src/main/java/com/example/examplemod/skill/SkillRegistry.java`
3. `src/main/java/com/example/examplemod/skill/SkillExecutor.java`
4. `src/main/java/com/example/examplemod/skill/SkillEvents.java` (server handlers)
5. `src/main/java/com/example/examplemod/client/SkillScreen.java`
6. `src/main/java/com/example/examplemod/client/SkillActivationHandler.java`

### Modified Files:
1. `CultivationData.java` - add skill fields + NBT
2. `CultivationNetworking.java` - add 3 new packets
3. `CultivationClientEvents.java` - add 6 key bindings
4. `ExampleMod.java` - register new events
4. `en_us.json` - add all translation keys
5. `CapabilityEvents.java` - add cooldown ticking

---

## Testing Checklist
- [ ] Build succeeds
- [ ] Skills unlock based on origin/branch
- [ ] Equipping skills works
- [ ] Key presses send packets
- [ ] Server validates and executes
- [ ] Qi deducted, cooldown set
- [ ] Effects applied (damage/heal/buff/movement)
- [ ] Particles and sounds play on client
- [ ] Cooldowns persist across relog
- [ ] Death preserves skill data
- [ ] Dimension change preserves skill data
- [ ] No client-trusted values used for damage
- [ ] No NPE on missing capability
- [ ] UI renders correctly at different resolutions

---

## Continuation Checkpoint — 2026-12-03

### Current status
- The skill system is incomplete. Do not treat the networking or client effects as finished.
- Existing skill-related work includes `Skill.java`, skill fields/NBT helpers in `CultivationData.java`, skill packet classes in `CultivationNetworking.java`, and client helper classes including `SkillClientHandler.java` and `SkillClientData.java`.
- Claude Code stopped with an upstream provider rate-limit error: HTTP 429 from provider `NIM`. This is separate from the Gradle/build errors.
- The teacher system is paused; do not modify it while continuing the skill work.

### Latest build result
- Ran `gradlew.bat build --no-daemon --console=plain` with Java 17 on 2026-12-03.
- **BUILD FAILED** during `compileJava`.
- Reported errors:
  - `ClientPacketHandler` accesses `CultivationNetworking.CHANNEL`, but `CHANNEL` is private.
  - `SyncDataPacket.decode` is private but referenced from `ClientPacketHandler`.
  - `SyncDataPacket.handle` was removed while the common registration still references `SyncDataPacket::handle`.
- Also review packet registration before runtime testing: packet ID 1 appears to be registered in both common registration and `ClientPacketHandler.register()`. Each packet should be registered exactly once with compatible client/server handlers.
- The earlier `cmd /c gradlew.bat ...` attempts shown in the Claude transcript did not show Gradle actually running; use the PowerShell command below and verify the final result.

### Resume instructions
1. Resume Claude Code in the project directory with `claude --continue` after the NIM provider limit clears.
2. First task: fix only the current compile errors and packet registration design. Do not add more skills until the build succeeds.
3. Run from PowerShell with Java 17:

```powershell
$env:JAVA_HOME = "C:\Users\Admin\AppData\Local\Programs\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat build --no-daemon --console=plain
```

4. Continue the remaining phases only after the build reports `BUILD SUCCESSFUL`. Keep this checkpoint and update it as work progresses.

## Continuation Checkpoint — 2026-12-04

### Completed by Codex
- Fixed the partial packet-handler refactor that prevented compilation.
- All packets are registered once in `CultivationNetworking`; removed the duplicate client-side packet registration code and its startup hook.
- Added the missing SyncData dispatch and nested packet type imports in `SkillPacketHandlers`.
- Restored `CultivationNetworking.CHANNEL` to private visibility.
- Build verified with Java 17: **BUILD SUCCESSFUL** (`gradlew.bat build --no-daemon --console=plain`).
- The `Config.java` `ResourceLocation(String)` deprecation warnings remain unrelated and do not fail the build.
- Hardened skill-data accessors to return copies, prevented duplicate equipped skills, and filtered duplicate/unlearned equipped IDs when loading NBT.
- Skill cooldowns now decrease on the server player tick.
- The existing cultivation-data request now also sends the player's skill-state sync.
- Rebuilt with Java 17 after these foundation changes: **BUILD SUCCESSFUL**.

### Next steps
1. Do not modify the teacher system.
2. Continue foundation work before adding skill behaviors: implement and test the server-side activation/validation path, client key activation, and real state-driven skill UI.
3. Then implement exactly 15 skills total, 3 per origin; do not implement every candidate in the long tables above.
4. Build after each contained phase. A successful build does not yet prove the skill packets or gameplay work in-game.

## Skill Prototype Checkpoint — 2026-12-04

### Implemented for initial testing
- Added three prototype skills: `Qi Sense`, `Meridian Flow`, and `Steady Breath`.
- These prototypes are temporarily universal so players of every origin can test them. This is a testing shortcut, not the final origin/branch design.
- The server validates unlock/equip state, Qi, cooldown, and origin compatibility before applying an effect.
- Effects: reveal nearby living entities, grant Speed/Strength, or heal and restore a small amount of Qi.
- Default test keys: `R` (Qi Sense), `G` (Meridian Flow), and `V` (Steady Breath). Keys can be rebound in Controls.
- The prototype skills are unlocked/equipped when the client requests cultivation data (normally on joining or opening the profile).
- Added client visuals, cooldown display, and English UI/messages.

### Verification
- `gradlew.bat build --no-daemon --console=plain` with Java 17: **BUILD SUCCESSFUL** on 2026-12-04.
- Build success confirms compilation/package tasks only. The skills still need in-game testing; no `runClient` gameplay test has been completed.

### Next
1. Test all three keys in a world/server and verify Qi costs, cooldowns, effects, and UI.
2. Fix any gameplay issues found before creating additional skills.
3. Keep the temporary universal access until the initial test pass is complete; then apply the final per-origin design.
4. Do not modify the teacher system.

## Cultivation HUD Checkpoint — 2026-12-04

- Added a custom in-game HUD showing player health and synchronized Qi with jade/gold styling.
- Added an editor opened with `H`: toggle the HUD, choose top-left/top-right, adjust size, or drag it freely. Settings are saved client-side in `config/examplemod_hud.json`.
- The HUD is hidden when the player hides the regular GUI and can be turned off from its editor.
- Verified with Java 17: `gradlew.bat build --no-daemon --console=plain` reports **BUILD SUCCESSFUL**.
- The HUD still needs visual testing in-game at different GUI scales/resolutions.

## Cultivation Progression Direction — 2026-12-04

- Priority is now the cultivation/progression system; do not add more active skills until its foundation is playable.
- Early cultivation progression should come only from eating Age Fruits; later realms/stages should require increasingly greater progress and additional breakthrough preparation.
- Breakthrough is explicitly player-triggered, not automatic.
- Confirmed breakthrough presentation: the player sits/meditates, Qi gathers around them, then a breakthrough effect plays.
- Added persistent `cultivationProgress` and `breakthroughProgressTicks` fields to `CultivationData` as groundwork. No fruit rewards, breakthrough request flow, or cinematic behavior are connected yet.
- Java 17 build after adding these persistent fields: **BUILD SUCCESSFUL**.
- The reference is for broad genre/mechanics inspiration only. Keep all implementation, names, art, skill concepts, and balance original; do not copy its source, assets, or distinctive content.
- Next implementation slice: define progressive thresholds and Qi requirements, then implement server-authoritative manual breakthrough flow and synced UI; afterward add the 10 age fruits and natural growth on vanilla trees.

## Cultivation UI Visual Direction — 2026-12-04

- Reviewed the three Xianxia UI reference images in `صور/`; they are design direction, not screens to install as-is.
- Added a shared transparent nine-slice frame and Minecraft `GuiGraphics` panel renderer with ink-dark surfaces, gold filigree, lotus accents, and jade details.
- Applied the common styling to the player profile/skill pages, origin selection, health/Qi HUD and its editor, and mentor dialogue.
- The profile preview continues to render the actual local player model and skin rather than a generated portrait.
- Added `صور/UI_IMPLEMENTATION_NOTES.md`; remaining verification is visual testing across GUI scales and small resolutions.
