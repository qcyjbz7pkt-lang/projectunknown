package com.projectunknown.anomaly;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.projectunknown.ProjectUnknown;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Loads, saves and runs the anomalies of the current world. Server side only. */
public final class AnomalyManager {
    public static final int MAX = 32;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, Anomaly> ANOMALIES = new TreeMap<>();
    private static final Map<String, State> STATES = new HashMap<>();
    private static Path folder;
    private static int brokenFiles;

    private static final class State {
        boolean active;
        int endsAt;
        int readyAt;
    }

    private AnomalyManager() {}

    public static void load(MinecraftServer server) {
        clear();
        folder = server.getWorldPath(LevelResource.ROOT).resolve("projectunknown").resolve("anomalies");
        try {
            Files.createDirectories(folder);
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*.json")) {
                for (Path file : files) read(file);
            }
        } catch (IOException e) {
            ProjectUnknown.LOGGER.error("Could not read anomaly folder", e);
        }
    }

    /** A bad file is logged and skipped, so it can never crash the world. */
    private static void read(Path file) {
        try {
            Anomaly anomaly = GSON.fromJson(Files.readString(file), Anomaly.class);
            if (anomaly != null && anomaly.validate() && ANOMALIES.size() < MAX
                    && file.getFileName().toString().equals(anomaly.id + ".json")) {
                ANOMALIES.put(anomaly.id, anomaly);
                return;
            }
            ProjectUnknown.LOGGER.warn("Skipped invalid anomaly file {}", file);
        } catch (Exception e) {
            ProjectUnknown.LOGGER.warn("Skipped unreadable anomaly file {}", file, e);
        }
        brokenFiles++;
    }

    public static void clear() {
        ANOMALIES.clear();
        STATES.clear();
        folder = null;
        brokenFiles = 0;
    }

    public static int brokenFiles() {
        return brokenFiles;
    }

    public static String toJson() {
        for (Anomaly a : ANOMALIES.values()) {
            State state = STATES.get(a.id);
            a.active = state != null && state.active;
        }
        return new Gson().toJson(ANOMALIES.values());
    }

    /** Applies one request from the creator screen. The caller has already checked permission. */
    public static void apply(ServerPlayer player, String action, String id, String value) {
        if (folder == null) return;
        if (action.equals("create")) {
            create(player, value);
            return;
        }
        Anomaly a = ANOMALIES.get(id);
        if (a == null) return;
        switch (action) {
            case "toggle" -> a.enabled = !a.enabled;
            case "rename" -> a.name = value;
            case "time" -> a.time = a.time.equals("any") ? "night" : a.time.equals("night") ? "day" : "any";
            case "radius_up" -> a.radius += 2;
            case "radius_down" -> a.radius -= 2;
            case "cooldown_up" -> a.cooldownSeconds += 5;
            case "cooldown_down" -> a.cooldownSeconds -= 5;
            case "move" -> place(a, player);
            case "reset" -> STATES.remove(id);
            case "delete" -> {
                ANOMALIES.remove(id);
                STATES.remove(id);
                try {
                    Files.deleteIfExists(folder.resolve(id + ".json"));
                } catch (IOException e) {
                    ProjectUnknown.LOGGER.error("Could not delete anomaly {}", id, e);
                }
                return;
            }
            default -> {
                return;
            }
        }
        a.validate();
        save(a);
    }

    private static void create(ServerPlayer player, String type) {
        if (ANOMALIES.size() >= MAX || !(type.equals("footsteps") || type.equals("distortion"))) return;
        int n = 1;
        while (ANOMALIES.containsKey(type + "_" + n) || Files.exists(folder.resolve(type + "_" + n + ".json"))) n++;
        Anomaly a = new Anomaly();
        a.id = type + "_" + n;
        a.type = type;
        a.name = (type.equals("footsteps") ? "Phantom Footsteps " : "World Distortion ") + n;
        place(a, player);
        ANOMALIES.put(a.id, a);
        save(a);
    }

    private static void place(Anomaly a, ServerPlayer player) {
        a.dimension = player.level().dimension().identifier().toString();
        a.x = player.blockPosition().getX();
        a.y = player.blockPosition().getY();
        a.z = player.blockPosition().getZ();
    }

    private static void save(Anomaly a) {
        try {
            Files.writeString(folder.resolve(a.id + ".json"), GSON.toJson(a));
        } catch (IOException e) {
            ProjectUnknown.LOGGER.error("Could not save anomaly {}", a.id, e);
        }
    }

    public static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        for (Anomaly a : ANOMALIES.values()) {
            State state = STATES.computeIfAbsent(a.id, key -> new State());
            List<ServerPlayer> nearby = nearby(server, a);
            if (!state.active) {
                if (a.enabled && !nearby.isEmpty() && now >= state.readyAt) {
                    state.active = true;
                    state.endsAt = now + a.durationSeconds * 20;
                }
            } else if (!a.enabled || nearby.isEmpty() || now >= state.endsAt) {
                state.active = false;
                state.readyAt = now + a.cooldownSeconds * 20;
            } else {
                for (ServerPlayer player : nearby) effect(a, player, now);
            }
        }
    }

    private static List<ServerPlayer> nearby(MinecraftServer server, Anomaly a) {
        List<ServerPlayer> found = new ArrayList<>();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator()) continue; // spectator cameras don't set things off
            if (!player.level().dimension().identifier().toString().equals(a.dimension)) continue;
            if (player.distanceToSqr(a.x + 0.5, a.y, a.z + 0.5) > (double) a.radius * a.radius) continue;
            long time = player.level().getDayTime() % 24000;
            boolean night = time >= 13000 && time < 23000;
            if (a.time.equals("night") && !night || a.time.equals("day") && night) continue;
            found.add(player);
        }
        return found;
    }

    private static void effect(Anomaly a, ServerPlayer player, int now) {
        ServerLevel level = player.level();
        if (a.type.equals("footsteps") && now % 11 == 0) {
            Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
            Vec3 behind = player.position().subtract(look.scale(4));
            level.playSound(null, behind.x, behind.y, behind.z, SoundEvents.STONE_STEP,
                    SoundSource.AMBIENT, a.volume, 0.8f);
        } else if (a.type.equals("distortion") && now % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
            level.sendParticles(ParticleTypes.PORTAL, a.x + 0.5, a.y + 1.0, a.z + 0.5, 80, 2.0, 1.0, 2.0, 0.1);
            level.playSound(null, a.x, a.y, a.z, SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.AMBIENT, a.volume, 0.5f);
        }
    }
}
