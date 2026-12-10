package com.projectunknown.event;

import java.util.ArrayList;
import java.util.List;

/** One saved event: a trigger, some conditions and a list of steps. */
public class EventScript {
    public static final List<String> TRIGGERS = List.of("manual", "area", "use_block", "use_item", "timer", "after_event");
    public static final List<String> TIMES = List.of("any", "day", "night");
    public static final List<String> WEATHERS = List.of("any", "clear", "rain", "thunder");
    /** An "if_" step means: only run the next step when this is true. */
    public static final List<String> STEPS = List.of("message", "wait", "sound", "spawn", "block", "give",
            "weather", "time", "anomaly_on", "anomaly_off", "run", "set_flag", "clear_flag",
            "if_flag", "if_not_flag", "if_night", "if_entity", "stop");
    public static final int MAX_STEPS = 24;

    public static class Step {
        public String type = "message";
        public String value = "";
    }

    public String id = "";
    public String name = "Event";
    public boolean enabled = true;
    public boolean once = true;
    public String trigger = "manual";
    public String triggerValue = "";      // item id, seconds, or the id of another event
    public String dimension = "minecraft:overworld";
    public int x, y, z;
    public int radius = 6;
    public String time = "any";
    public String weather = "any";
    public List<Step> steps = new ArrayList<>();

    public boolean validate() {
        if (id == null || !id.matches("[a-z0-9_]{1,32}")) return false;
        name = trim(name, 40);
        triggerValue = trim(triggerValue, 100);
        if (!TRIGGERS.contains(String.valueOf(trigger))) trigger = "manual";
        if (!TIMES.contains(String.valueOf(time))) time = "any";
        if (!WEATHERS.contains(String.valueOf(weather))) weather = "any";
        if (dimension == null) dimension = "minecraft:overworld";
        radius = Math.clamp(radius, 1, 128);
        if (steps == null) steps = new ArrayList<>();
        steps.removeIf(s -> s == null || s.type == null || !STEPS.contains(s.type));
        if (steps.size() > MAX_STEPS) steps = new ArrayList<>(steps.subList(0, MAX_STEPS));
        steps.forEach(s -> s.value = trim(s.value, 100));
        return true;
    }

    private static String trim(String text, int max) {
        if (text == null) return "";
        return text.length() > max ? text.substring(0, max) : text;
    }
}
