package com.projectunknown.entity;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.projectunknown.ProjectUnknown;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Loads, saves and spawns entity designs. Server side only. */
public final class EntityManager {
    private static final int MAX = 32;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, EntityConfig> CONFIGS = new TreeMap<>();
    private static final List<WatcherEntity> SPAWNED = new ArrayList<>();
    private static Path folder;

    private EntityManager() {}

    public static void load(MinecraftServer server) {
        clear();
        folder = server.getWorldPath(LevelResource.ROOT).resolve("projectunknown").resolve("entities");
        try {
            Files.createDirectories(folder);
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*.json")) {
                for (Path file : files) {
                    try {
                        EntityConfig c = GSON.fromJson(Files.readString(file), EntityConfig.class);
                        if (c != null && c.validate() && CONFIGS.size() < MAX
                                && file.getFileName().toString().equals(c.id + ".json")) {
                            CONFIGS.put(c.id, c);
                        } else {
                            ProjectUnknown.LOGGER.warn("Skipped invalid entity file {}", file);
                        }
                    } catch (Exception e) {
                        ProjectUnknown.LOGGER.warn("Skipped unreadable entity file {}", file, e);
                    }
                }
            }
        } catch (IOException e) {
            ProjectUnknown.LOGGER.error("Could not read entity folder", e);
        }
        if (CONFIGS.isEmpty() && !Files.exists(folder.resolve("watcher.json"))) {
            EntityConfig first = new EntityConfig();
            first.id = "watcher";
            CONFIGS.put(first.id, first);
            save(first);
        }
    }

    public static void clear() {
        CONFIGS.clear();
        SPAWNED.clear();
        folder = null;
    }

    public static String toJson() {
        return new Gson().toJson(new ArrayList<>(CONFIGS.values()));
    }

    public static EntityConfig get(String id) {
        return CONFIGS.get(id);
    }

    public static String nextId(String current) {
        if (CONFIGS.isEmpty()) return current;
        List<String> ids = new ArrayList<>(CONFIGS.keySet());
        return ids.get((ids.indexOf(current) + 1) % ids.size());
    }

    public static WatcherEntity spawn(ServerLevel level, EntityConfig config, double x, double y, double z) {
        WatcherEntity entity = new WatcherEntity(ModEntities.WATCHER, level);
        entity.setPos(x, y, z);
        entity.configure(config);
        level.addFreshEntity(entity);
        SPAWNED.removeIf(WatcherEntity::isRemoved);
        SPAWNED.add(entity);
        return entity;
    }

    public static void apply(ServerPlayer player, String action, String id, String value) {
        if (folder == null) return;
        if (action.equals("create")) {
            if (CONFIGS.size() >= MAX) return;
            int n = 1;
            while (CONFIGS.containsKey("entity_" + n) || Files.exists(folder.resolve("entity_" + n + ".json"))) n++;
            EntityConfig c = new EntityConfig();
            c.id = "entity_" + n;
            c.name = "Entity " + n;
            CONFIGS.put(c.id, c);
            save(c);
            return;
        }
        if (action.equals("remove_all")) {
            SPAWNED.forEach(WatcherEntity::discard);
            SPAWNED.clear();
            return;
        }
        EntityConfig c = CONFIGS.get(id);
        if (c == null) return;
        switch (action) {
            case "spawn" -> {
                spawnInFront(player, c);
                return;
            }
            case "rename" -> c.name = value;
            case "look" -> c.look = c.look.equals("pale") ? "watcher" : "pale";
            case "behaviour" -> c.behaviour = c.behaviour.equals("stare") ? "stalk" : "stare";
            case "scale_up" -> c.scale += 0.2f;
            case "scale_down" -> c.scale -= 0.2f;
            case "speed_up" -> c.speed += 0.05f;
            case "speed_down" -> c.speed -= 0.05f;
            case "vanish_up" -> c.vanishDistance += 2;
            case "vanish_down" -> c.vanishDistance -= 2;
            case "life_up" -> c.lifetimeSeconds += 10;
            case "life_down" -> c.lifetimeSeconds -= 10;
            case "sound" -> c.sound = !c.sound;
            case "delete" -> {
                CONFIGS.remove(id);
                try {
                    Files.deleteIfExists(folder.resolve(id + ".json"));
                } catch (IOException e) {
                    ProjectUnknown.LOGGER.error("Could not delete entity {}", id, e);
                }
                return;
            }
            default -> {
                return;
            }
        }
        c.validate();
        save(c);
    }

    /** Spawns past the vanish distance, on the ground if there is some nearby. */
    private static void spawnInFront(ServerPlayer player, EntityConfig c) {
        ServerLevel level = player.level();
        Vec3 spot = player.position().add(
                Vec3.directionFromRotation(0, player.getYRot()).scale(c.vanishDistance + 6));
        BlockPos start = BlockPos.containing(spot);
        double y = player.getY();
        for (int dy = 6; dy >= -8; dy--) {
            BlockPos pos = start.above(dy);
            if (!level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()
                    && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()
                    && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()) {
                y = pos.getY();
                break;
            }
        }
        spawn(level, c, spot.x, y, spot.z);
    }

    private static void save(EntityConfig c) {
        try {
            Files.writeString(folder.resolve(c.id + ".json"), GSON.toJson(c));
        } catch (IOException e) {
            ProjectUnknown.LOGGER.error("Could not save entity {}", c.id, e);
        }
    }
}
