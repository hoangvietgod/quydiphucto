package com.quydiphucto;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class GhostEntity extends Monster {
    private final GhostType ghost;
    private final ServerBossEvent bossEvent;
    private int abilityCooldown = 80;

    public GhostEntity(EntityType<? extends GhostEntity> type, Level level, GhostType ghost) {
        super(type, level);
        this.ghost = ghost;
        this.xpReward = ghost.isBoss() ? 250 : 12 + (int) (ghost.health / 10);
        this.bossEvent = ghost.isBoss()
                ? (ServerBossEvent) new ServerBossEvent(this.getDisplayName(), BossEvent.BossBarColor.PURPLE,
                        BossEvent.BossBarOverlay.NOTCHED_10).setDarkenScreen(true)
                : null;
    }

    public GhostType getGhostType() { return ghost; }

    public static AttributeSupplier.Builder attributes(GhostType g) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, g.health)
                .add(Attributes.ATTACK_DAMAGE, g.damage)
                .add(Attributes.MOVEMENT_SPEED, g.speed)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, g.isBoss() ? 0.8D : 0.1D);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, GhostEntity.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean ok = super.doHurtTarget(target);
        if (ok && target instanceof LivingEntity le && ghost.effect != null) {
            le.addEffect(new MobEffectInstance(ghost.effect.get(), ghost.effectSeconds * 20, ghost.effectAmp), this);
        }
        return ok;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && random.nextInt(5) == 0) {
            level().addParticle(ghost.isBoss() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SOUL,
                    getRandomX(0.6D), getRandomY(), getRandomZ(0.6D), 0.0D, 0.02D, 0.0D);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (bossEvent != null) bossEvent.setProgress(getHealth() / getMaxHealth());
        if (--abilityCooldown > 0) return;

        LivingEntity t = getTarget();
        switch (ghost.special) {
            case AURA -> {
                abilityCooldown = 40;
                if (ghost.effect != null) {
                    for (Player p : level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(6.0D),
                            EntitySelector.NO_CREATIVE_OR_SPECTATOR)) {
                        p.addEffect(new MobEffectInstance(ghost.effect.get(), ghost.effectSeconds * 20, ghost.effectAmp), this);
                    }
                }
            }
            case LEAP -> {
                if (t != null && onGround()) {
                    double d = distanceToSqr(t);
                    if (d > 9.0D && d < 64.0D) {
                        Vec3 v = t.position().subtract(position()).normalize();
                        setDeltaMovement(v.x * 0.9D, 0.45D, v.z * 0.9D);
                        playSound(SoundEvents.VEX_CHARGE, 1.0F, 0.8F);
                        abilityCooldown = 60;
                    }
                }
            }
            case PULL -> {
                if (t != null) {
                    double d = distanceToSqr(t);
                    if (d > 9.0D && d < 144.0D) {
                        Vec3 v = position().subtract(t.position()).normalize().scale(0.8D);
                        t.setDeltaMovement(t.getDeltaMovement().add(v.x, 0.3D, v.z));
                        t.hurtMarked = true;
                        playSound(SoundEvents.SOUL_ESCAPE, 1.0F, 0.6F);
                        abilityCooldown = 80;
                    }
                }
            }
            case TELEPORT -> {
                if (t != null && distanceToSqr(t) < 400.0D) {
                    Vec3 look = new Vec3(t.getLookAngle().x, 0, t.getLookAngle().z).normalize();
                    if (randomTeleport(t.getX() - look.x * 1.5D, t.getY(), t.getZ() - look.z * 1.5D, true)) {
                        playSound(SoundEvents.ENDERMAN_TELEPORT, 1.0F, 1.0F);
                    }
                    abilityCooldown = 100;
                }
            }
            case SUMMON -> {
                if (t != null) {
                    summonMinions(t);
                    abilityCooldown = 200;
                }
            }
            default -> { }
        }
    }

    private void summonMinions(LivingEntity target) {
        if (!(level() instanceof ServerLevel sl)) return;
        if (sl.getEntitiesOfClass(GhostEntity.class, getBoundingBox().inflate(24.0D)).size() >= 7) return;
        GhostType[] pool = ghost == GhostType.KING
                ? new GhostType[]{GhostType.RED_DRESS, GhostType.HEADLESS, GhostType.SHADOW, GhostType.HANGED}
                : new GhostType[]{GhostType.DOLL, GhostType.HUNGRY};
        for (int i = 0; i < 2; i++) {
            GhostType m = pool[random.nextInt(pool.length)];
            GhostEntity e = ModEntities.TYPES.get(m).get().create(sl);
            if (e == null) continue;
            e.moveTo(getX() + random.nextInt(5) - 2, getY(), getZ() + random.nextInt(5) - 2, random.nextFloat() * 360F, 0F);
            e.setTarget(target);
            sl.addFreshEntity(e);
            sl.sendParticles(ParticleTypes.SOUL, e.getX(), e.getY() + 1, e.getZ(), 15, 0.4, 0.8, 0.4, 0.02);
        }
        playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 1.5F, 0.7F);
    }

    // ---- Boss bar ----
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); if (bossEvent != null) bossEvent.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); if (bossEvent != null) bossEvent.removePlayer(p); }
    @Override public void setCustomName(@Nullable Component n) { super.setCustomName(n); if (bossEvent != null) bossEvent.setName(getDisplayName()); }

    // ---- Âm thanh / khác ----
    @Override protected SoundEvent getAmbientSound() {
        return ghost == GhostType.LAUGHING ? SoundEvents.WITCH_CELEBRATE : SoundEvents.VEX_AMBIENT;
    }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
    @Override public boolean causeFallDamage(float dist, float mult, DamageSource src) { return false; }
}
