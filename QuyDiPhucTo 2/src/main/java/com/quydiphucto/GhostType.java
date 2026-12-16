package com.quydiphucto;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;

import java.util.function.Supplier;

/** Danh sách 12 loại quỷ dị và chỉ số của chúng. */
public enum GhostType {
    //        id                  HP    dmg   speed  scale color     hiệu ứng khi đánh           giây amp  kỹ năng        trọng số spawn
    RED_DRESS("red_dress_ghost",  40,   7,    0.30,  1.0f, 0xB00020, () -> MobEffects.MOVEMENT_SLOWDOWN, 5,  1, Special.LEAP,     8),
    HANGED   ("hanged_ghost",     35,   6,    0.25,  1.1f, 0x8B7355, () -> MobEffects.WEAKNESS,          8,  1, Special.PULL,     8),
    HEADLESS ("headless_ghost",   50,   10,   0.33,  1.0f, 0x7A0000, null,                               0,  0, Special.LEAP,     6),
    HUNGRY   ("hungry_ghost",     30,   5,    0.27,  0.9f, 0x6B8E23, () -> MobEffects.HUNGER,            15, 2, Special.AURA,     8),
    MIRROR   ("mirror_ghost",     30,   6,    0.28,  1.0f, 0xC0D8E8, () -> MobEffects.BLINDNESS,         5,  0, Special.TELEPORT, 6),
    DOLL     ("doll_ghost",       20,   4,    0.38,  0.6f, 0xF5DEB3, () -> MobEffects.CONFUSION,         8,  0, Special.LEAP,     8),
    WATER    ("water_ghost",      45,   6,    0.25,  1.0f, 0x2E8B8B, () -> MobEffects.POISON,            6,  0, Special.PULL,     6),
    LAUGHING ("laughing_ghost",   25,   4,    0.35,  1.0f, 0xFFD700, () -> MobEffects.CONFUSION,         10, 0, Special.AURA,     8),
    SHADOW   ("shadow_ghost",     35,   7,    0.30,  1.0f, 0x1B1B2F, () -> MobEffects.DARKNESS,          10, 0, Special.AURA,     6),
    CORPSE   ("corpse_ghost",     90,   9,    0.20,  1.3f, 0x556B2F, () -> MobEffects.WITHER,            5,  0, Special.NONE,     5),
    ANCIENT  ("ancient_ghost",    70,   8,    0.26,  1.1f, 0x1E3A8A, () -> MobEffects.DIG_SLOWDOWN,      10, 1, Special.SUMMON,   2),
    KING     ("ghost_king",       300,  14,   0.28,  1.6f, 0x5B1A8F, () -> MobEffects.WITHER,            8,  1, Special.SUMMON,   1);

    public enum Special { NONE, LEAP, PULL, TELEPORT, AURA, SUMMON }

    public final String id;
    public final double health, damage, speed;
    public final float scale;
    public final int color;
    public final Supplier<MobEffect> effect;
    public final int effectSeconds, effectAmp;
    public final Special special;
    public final int spawnWeight;

    GhostType(String id, double health, double damage, double speed, float scale, int color,
              Supplier<MobEffect> effect, int effectSeconds, int effectAmp, Special special, int spawnWeight) {
        this.id = id; this.health = health; this.damage = damage; this.speed = speed;
        this.scale = scale; this.color = color; this.effect = effect;
        this.effectSeconds = effectSeconds; this.effectAmp = effectAmp;
        this.special = special; this.spawnWeight = spawnWeight;
    }

    public boolean isBoss() { return this == KING; }
}
