package com.quydiphucto;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Map;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> REG =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, QuyDiMod.MODID);

    public static final Map<GhostType, RegistryObject<EntityType<GhostEntity>>> TYPES = new EnumMap<>(GhostType.class);

    static {
        for (GhostType g : GhostType.values()) {
            TYPES.put(g, REG.register(g.id, () ->
                    EntityType.Builder.<GhostEntity>of((t, l) -> new GhostEntity(t, l, g), MobCategory.MONSTER)
                            .sized(0.6F * g.scale, 1.95F * g.scale)
                            .clientTrackingRange(10)
                            .build(QuyDiMod.MODID + ":" + g.id)));
        }
    }
}
