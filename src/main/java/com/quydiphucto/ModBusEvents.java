package com.quydiphucto;

import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = QuyDiMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModBusEvents {
    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        for (GhostType g : GhostType.values()) {
            e.put(ModEntities.TYPES.get(g).get(), GhostEntity.attributes(g).build());
        }
    }

    @SubscribeEvent
    public static void spawns(SpawnPlacementRegisterEvent e) {
        for (GhostType g : GhostType.values()) {
            e.register(ModEntities.TYPES.get(g).get(), SpawnPlacements.Type.ON_GROUND,
                    Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                    SpawnPlacementRegisterEvent.Operation.OR);
        }
    }
}
