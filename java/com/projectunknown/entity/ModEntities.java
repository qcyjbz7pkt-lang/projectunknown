package com.projectunknown.entity;

import com.projectunknown.ProjectUnknown;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class ModEntities {
    private static final ResourceKey<EntityType<?>> KEY = ResourceKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(ProjectUnknown.MOD_ID, "watcher"));

    public static final EntityType<WatcherEntity> WATCHER = Registry.register(BuiltInRegistries.ENTITY_TYPE, KEY,
            EntityType.Builder.<WatcherEntity>of(WatcherEntity::new, MobCategory.MISC)
                    .sized(0.6f, 1.95f).clientTrackingRange(10).build(KEY));

    private ModEntities() {}

    public static void register() {
        FabricDefaultAttributeRegistry.register(WATCHER, Mob.createMobAttributes().add(Attributes.FOLLOW_RANGE, 64.0));
    }
}
