package com.quydiphucto;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, QuyDiMod.MODID);

    public static final RegistryObject<Item> GHOST_CORE = ITEMS.register("ghost_core",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> TALISMAN = ITEMS.register("ghost_talisman",
            () -> new TalismanItem(new Item.Properties().stacksTo(1).durability(16)));
    public static final RegistryObject<Item> SLAYER_SWORD = ITEMS.register("ghost_slayer_sword",
            () -> new SwordItem(Tiers.IRON, 3, -2.4F, new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> BELL = ITEMS.register("soul_bell",
            () -> new SoulBellItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> INCENSE = ITEMS.register("exorcism_incense",
            () -> new IncenseItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> EYE = ITEMS.register("yin_yang_eye",
            () -> new YinYangEyeItem(new Item.Properties().stacksTo(1).durability(8).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> AMULET = ITEMS.register("protection_amulet",
            () -> new Item(new Item.Properties().stacksTo(1).durability(32).rarity(Rarity.RARE)));

    static {
        for (GhostType g : GhostType.values()) {
            ITEMS.register(g.id + "_spawn_egg",
                    () -> new ForgeSpawnEggItem(ModEntities.TYPES.get(g), g.color, 0x1A1A1A, new Item.Properties()));
        }
    }

    /** Bùa Trấn Quỷ: gây sát thương phép, làm yếu và đẩy lùi quỷ trong 8 ô. */
    public static class TalismanItem extends Item {
        public TalismanItem(Properties p) { super(p); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            ItemStack stack = p.getItemInHand(hand);
            if (!level.isClientSide) {
                List<GhostEntity> list = level.getEntitiesOfClass(GhostEntity.class, p.getBoundingBox().inflate(8.0D));
                for (GhostEntity g : list) {
                    g.hurt(level.damageSources().indirectMagic(p, p), 12.0F);
                    g.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
                    g.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                    g.knockback(1.2D, p.getX() - g.getX(), p.getZ() - g.getZ());
                }
                ((ServerLevel) level).sendParticles(ParticleTypes.ENCHANT, p.getX(), p.getY() + 1, p.getZ(), 60, 3, 1, 3, 0.3);
                stack.hurtAndBreak(1, p, x -> x.broadcastBreakEvent(hand));
            }
            level.playSound(null, p.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1.0F, 1.2F);
            p.getCooldowns().addCooldown(this, 40);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    /** Chuông Nhiếp Hồn: làm mọi con quỷ trong 32 ô phát sáng (lộ diện). */
    public static class SoulBellItem extends Item {
        public SoulBellItem(Properties p) { super(p); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            ItemStack stack = p.getItemInHand(hand);
            if (!level.isClientSide) {
                List<GhostEntity> list = level.getEntitiesOfClass(GhostEntity.class, p.getBoundingBox().inflate(32.0D));
                for (GhostEntity g : list) g.addEffect(new MobEffectInstance(MobEffects.GLOWING, 200, 0));
                p.displayClientMessage(Component.translatable("message.quydiphucto.bell", list.size()), true);
            }
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0F, 0.6F);
            p.getCooldowns().addCooldown(this, 200);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    /** Nhang Trừ Tà: làm chậm, làm yếu quỷ xung quanh, người dùng nhận kháng sát thương. */
    public static class IncenseItem extends Item {
        public IncenseItem(Properties p) { super(p); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            ItemStack stack = p.getItemInHand(hand);
            if (!level.isClientSide) {
                for (GhostEntity g : level.getEntitiesOfClass(GhostEntity.class, p.getBoundingBox().inflate(12.0D))) {
                    g.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                    g.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 0));
                    g.knockback(0.8D, p.getX() - g.getX(), p.getZ() - g.getZ());
                }
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 0));
                ((ServerLevel) level).sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 30, 1, 0.5, 1, 0.02);
                if (!p.getAbilities().instabuild) stack.shrink(1);
            }
            level.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }

    /** Âm Dương Nhãn: nhìn xuyên đêm và thấy quỷ trong 48 ô. */
    public static class YinYangEyeItem extends Item {
        public YinYangEyeItem(Properties p) { super(p); }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
            ItemStack stack = p.getItemInHand(hand);
            if (!level.isClientSide) {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0));
                for (GhostEntity g : level.getEntitiesOfClass(GhostEntity.class, p.getBoundingBox().inflate(48.0D))) {
                    g.addEffect(new MobEffectInstance(MobEffects.GLOWING, 400, 0));
                }
                stack.hurtAndBreak(1, p, x -> x.broadcastBreakEvent(hand));
            }
            level.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.5F, 0.7F);
            p.getCooldowns().addCooldown(this, 400);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }
}
