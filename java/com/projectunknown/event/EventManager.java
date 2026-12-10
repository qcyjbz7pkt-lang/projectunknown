package com.projectunknown.event;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.projectunknown.ProjectUnknown;
import com.projectunknown.anomaly.AnomalyManager;
import com.projectunknown.entity.EntityConfig;
import com.projectunknown.entity.EntityManager;
import com.projectunknown.entity.WatcherEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Loads, saves and runs events. Server side only. */
public final class EventManager {
    private static final int MAX = 24;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String, EventScript> EVENTS = new TreeMap<>();
    private static final Map<String, Run> RUNNING = new LinkedHashMap<>();
    private static final Set<String> INSIDE = new HashSet<>();
    private static final LinkedList<String> LOG = new LinkedList<>();
    private static Progress progress = new Progress();
    private static Path root;
    private static Path folder;

    /** What has happened in this world so far. */
    private static class Progress {
        Set<String> flags = new TreeSet<>();
        Set<String> done = new TreeSet<>();
    }

    private static class Run {
        UUID player;
        int step;
        int resumeAt;
    }

    private record Snapshot(Collection<EventScript> events, Collection<String> running, List<String> log) {}

    private EventManager() {}

    public static void load(MinecraftServer server) {
        clear();
        root = server.getWorldPath(LevelResource.ROOT).resolve("projectunknown");
        folder = root.resolve("events");
        try {
            Files.createDirectories(folder);
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*.json")) {
                for (Path file : files) {
                    try {
                        EventScript e = GSON.fromJson(Files.readString(file), EventScript.class);
                        if (e != null && e.validate() && EVENTS.size() < MAX
                                && file.getFileName().toString().equals(e.id + ".json")) {
                            EVENTS.put(e.id, e);
                        } else {
                            log("Skipped invalid file " + file.getFileName());
                        }
                    } catch (Exception ex) {
                        ProjectUnknown.LOGGER.warn("Skipped unreadable event file {}", file, ex);
                        log("Skipped unreadable file " + file.getFileName());
                    }
                }
            }
            Path state = root.resolve("event_state.json");
            if (Files.exists(state)) {
                Progress loaded = GSON.fromJson(Files.readString(state), Progress.class);
                if (loaded != null && loaded.flags != null && loaded.done != null) progress = loaded;
            }
        } catch (Exception e) {
            ProjectUnknown.LOGGER.error("Could not load events", e);
        }
    }

    public static void clear() {
        EVENTS.clear();
        RUNNING.clear();
        INSIDE.clear();
        LOG.clear();
        progress = new Progress();
        root = null;
        folder = null;
    }

    public static String toJson() {
        return new Gson().toJson(new Snapshot(new ArrayList<>(EVENTS.values()),
                new ArrayList<>(RUNNING.keySet()), new ArrayList<>(LOG)));
    }

    private static void log(String message) {
        LOG.addFirst(message);
        if (LOG.size() > 10) LOG.removeLast();
        ProjectUnknown.LOGGER.info("[event] {}", message);
    }

    // ---- Triggers ----

    private static boolean start(EventScript e, ServerPlayer player, boolean forced) {
        if (RUNNING.containsKey(e.id)) return false;
        if (!forced && (!e.enabled || e.once && progress.done.contains(e.id) || !conditions(e, player))) return false;
        Run run = new Run();
        run.player = player.getUUID();
        RUNNING.put(e.id, run);
        log("Started " + e.name);
        return true;
    }

    private static boolean conditions(EventScript e, ServerPlayer player) {
        ServerLevel level = player.level();
        if (!level.dimension().identifier().toString().equals(e.dimension)) return false;
        long time = level.getDayTime() % 24000;
        boolean night = time >= 13000 && time < 23000;
        if (e.time.equals("night") && !night || e.time.equals("day") && night) return false;
        return switch (e.weather) {
            case "clear" -> !level.isRaining();
            case "rain" -> level.isRaining();
            case "thunder" -> level.isThundering();
            default -> true;
        };
    }

    public static void onUseBlock(ServerPlayer player, BlockPos pos) {
        for (EventScript e : EVENTS.values()) {
            if (e.trigger.equals("use_block") && pos.getX() == e.x && pos.getY() == e.y && pos.getZ() == e.z) {
                start(e, player, false);
            }
        }
    }

    public static void onUseItem(ServerPlayer player, ItemStack stack) {
        String item = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        for (EventScript e : EVENTS.values()) {
            if (e.trigger.equals("use_item") && e.triggerValue.equals(item)) start(e, player, false);
        }
    }

    public static void tick(MinecraftServer server) {
        int now = server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator()) continue;
            for (EventScript e : EVENTS.values()) {
                if (e.trigger.equals("area")) {
                    String key = e.id + player.getUUID();
                    boolean inside = conditions(e, player)
                            && player.distanceToSqr(e.x + 0.5, e.y, e.z + 0.5) <= (double) e.radius * e.radius;
                    if (!inside) INSIDE.remove(key);
                    else if (INSIDE.add(key)) start(e, player, false);
                } else if (e.trigger.equals("timer")) {
                    int seconds = Math.max(1, number(e.triggerValue, 60));
                    if (now % (seconds * 20L) == 0) start(e, player, false);
                }
            }
        }
        for (String id : new ArrayList<>(RUNNING.keySet())) advance(server, id, now);
    }

    // ---- Running steps ----

    private static void advance(MinecraftServer server, String id, int now) {
        Run run = RUNNING.get(id);
        EventScript e = EVENTS.get(id);
        ServerPlayer player = run == null ? null : server.getPlayerList().getPlayer(run.player);
        if (e == null || player == null) {
            RUNNING.remove(id);
            return;
        }
        if (now < run.resumeAt) return;

        while (run.step < e.steps.size()) {
            EventScript.Step step = e.steps.get(run.step++);
            if (step.type.equals("wait")) {
                run.resumeAt = now + Math.clamp(number(step.value, 1), 1, 3600) * 20;
                return;
            }
            if (step.type.equals("stop")) break;
            if (step.type.startsWith("if_")) {
                if (!test(step, player)) run.step++; // skip the next step
                continue;
            }
            try {
                perform(server, e, step, player);
            } catch (Exception ex) {
                ProjectUnknown.LOGGER.warn("Event {} step {} failed", id, step.type, ex);
                log("Error in " + e.name + ": " + step.type);
            }
        }

        RUNNING.remove(id);
        progress.done.add(id);
        saveProgress();
        log("Finished " + e.name);
        for (EventScript next : EVENTS.values()) {
            if (next.trigger.equals("after_event") && next.triggerValue.equals(id)) start(next, player, false);
        }
    }

    private static boolean test(EventScript.Step step, ServerPlayer player) {
        return switch (step.type) {
            case "if_flag" -> progress.flags.contains(step.value);
            case "if_not_flag" -> !progress.flags.contains(step.value);
            case "if_night" -> {
                long time = player.level().getDayTime() % 24000;
                yield time >= 13000 && time < 23000;
            }
            case "if_entity" -> !player.level()
                    .getEntitiesOfClass(WatcherEntity.class, player.getBoundingBox().inflate(32)).isEmpty();
            default -> false;
        };
    }

    private static void perform(MinecraftServer server, EventScript e, EventScript.Step step, ServerPlayer player) {
        ServerLevel level = player.level();
        for (ServerLevel candidate : server.getAllLevels()) {
            if (candidate.dimension().identifier().toString().equals(e.dimension)) level = candidate;
        }
        BlockPos pos = new BlockPos(e.x, e.y, e.z);
        Identifier value = Identifier.tryParse(step.value);

        switch (step.type) {
            case "message" -> player.sendSystemMessage(Component.literal(step.value));
            case "sound" -> {
                if (value == null) return;
                var sound = BuiltInRegistries.SOUND_EVENT.getOptional(value);
                if (sound.isPresent()) {
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            sound.get(), SoundSource.AMBIENT, 1.0f, 1.0f);
                }
            }
            case "spawn" -> {
                EntityConfig config = EntityManager.get(step.value);
                if (config != null) EntityManager.spawn(level, config, e.x + 0.5, e.y, e.z + 0.5);
            }
            case "block" -> {
                if (value == null) return;
                var block = BuiltInRegistries.BLOCK.getOptional(value);
                if (block.isPresent()) level.setBlockAndUpdate(pos, block.get().defaultBlockState());
            }
            case "give" -> {
                if (value == null) return;
                var item = BuiltInRegistries.ITEM.getOptional(value);
                if (item.isPresent()) {
                    ItemStack stack = new ItemStack(item.get());
                    if (!player.getInventory().add(stack)) player.drop(stack, false);
                }
            }
            case "weather" -> level.setWeatherParameters(
                    step.value.equals("clear") ? 12000 : 0, 12000,
                    step.value.equals("rain") || step.value.equals("thunder"), step.value.equals("thunder"));
            case "time" -> level.setDayTime(number(step.value, 18000));
            case "anomaly_on" -> AnomalyManager.setEnabled(step.value, true);
            case "anomaly_off" -> AnomalyManager.setEnabled(step.value, false);
            case "run" -> {
                EventScript other = EVENTS.get(step.value);
                if (other != null) start(other, player, true);
            }
            case "set_flag" -> {
                progress.flags.add(step.value);
                saveProgress();
            }
            case "clear_flag" -> {
                progress.flags.remove(step.value);
                saveProgress();
            }
            default -> {}
        }
    }

    // ---- Editing (the caller has already checked permission) ----

    public static void apply(ServerPlayer player, String action, String id, String value) {
        if (folder == null) return;
        switch (action) {
            case "create" -> {
                if (EVENTS.size() >= MAX) return;
                int n = 1;
                while (EVENTS.containsKey("event_" + n) || Files.exists(folder.resolve("event_" + n + ".json"))) n++;
                EventScript e = new EventScript();
                e.id = "event_" + n;
                e.name = "Event " + n;
                place(e, player);
                EVENTS.put(e.id, e);
                save(e);
                return;
            }
            case "stop_all" -> {
                RUNNING.clear();
                log("Stopped all events");
                return;
            }
            case "reset_progress" -> {
                RUNNING.clear();
                INSIDE.clear();
                progress = new Progress();
                saveProgress();
                log("Progress reset");
                return;
            }
            default -> {}
        }
        EventScript e = EVENTS.get(id);
        if (e == null) return;
        switch (action) {
            case "run" -> {
                start(e, player, true);
                return;
            }
            case "rename" -> e.name = value;
            case "enabled" -> e.enabled = !e.enabled;
            case "once" -> e.once = !e.once;
            case "trigger" -> e.trigger = next(EventScript.TRIGGERS, e.trigger);
            case "trigger_value" -> e.triggerValue = value.trim();
            case "time" -> e.time = next(EventScript.TIMES, e.time);
            case "weather" -> e.weather = next(EventScript.WEATHERS, e.weather);
            case "move" -> place(e, player);
            case "radius_up" -> e.radius++;
            case "radius_down" -> e.radius--;
            case "add_step" -> {
                if (e.steps.size() < EventScript.MAX_STEPS) e.steps.add(new EventScript.Step());
            }
            case "step_type", "step_remove", "step_up", "step_value" -> {
                String[] parts = value.split("\\|", 2);
                int i = number(parts[0], -1);
                if (i < 0 || i >= e.steps.size()) return;
                if (action.equals("step_type")) e.steps.get(i).type = next(EventScript.STEPS, e.steps.get(i).type);
                if (action.equals("step_remove")) e.steps.remove(i);
                if (action.equals("step_up") && i > 0) Collections.swap(e.steps, i, i - 1);
                if (action.equals("step_value") && parts.length == 2) e.steps.get(i).value = parts[1];
            }
            case "delete" -> {
                EVENTS.remove(id);
                RUNNING.remove(id);
                try {
                    Files.deleteIfExists(folder.resolve(id + ".json"));
                } catch (IOException ex) {
                    ProjectUnknown.LOGGER.error("Could not delete event {}", id, ex);
                }
                return;
            }
            default -> {
                return;
            }
        }
        e.validate();
        save(e);
    }

    private static void place(EventScript e, ServerPlayer player) {
        e.dimension = player.level().dimension().identifier().toString();
        e.x = player.blockPosition().getX();
        e.y = player.blockPosition().getY();
        e.z = player.blockPosition().getZ();
    }

    private static String next(List<String> options, String current) {
        return options.get((options.indexOf(current) + 1) % options.size());
    }

    private static int number(String text, int fallback) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static void save(EventScript e) {
        write(folder.resolve(e.id + ".json"), e);
    }

    private static void saveProgress() {
        write(root.resolve("event_state.json"), progress);
    }

    private static void write(Path file, Object data) {
        try {
            Files.writeString(file, GSON.toJson(data));
        } catch (IOException e) {
            ProjectUnknown.LOGGER.error("Could not save {}", file, e);
        }
    }
}
