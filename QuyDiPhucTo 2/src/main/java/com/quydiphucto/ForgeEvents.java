package com.quydiphucto;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = QuyDiMod.MODID)
public class ForgeEvents {

    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        Entity src = e.getSource().getEntity();

        // Bùa Hộ Mệnh: giảm 50% sát thương từ quỷ
        if (e.getEntity() instanceof Player p && src instanceof GhostEntity) {
            ItemStack amulet = findAmulet(p);
            if (!amulet.isEmpty()) {
                e.setAmount(e.getAmount() * 0.5F);
                amulet.hurtAndBreak(1, p, x -> { });
            }
        }

        // Kiếm Trảm Quỷ: +50% và +4 sát thương lên quỷ
        if (src instanceof Player pl && e.getEntity() instanceof GhostEntity
                && pl.getMainHandItem().is(ModItems.SLAYER_SWORD.get())) {
            e.setAmount(e.getAmount() * 1.5F + 4.0F);
        }
    }

    private static ItemStack findAmulet(Player p) {
        if (p.getOffhandItem().is(ModItems.AMULET.get())) return p.getOffhandItem();
        for (ItemStack s : p.getInventory().items) {
            if (s.is(ModItems.AMULET.get())) return s;
        }
        return ItemStack.EMPTY;
    }
}
