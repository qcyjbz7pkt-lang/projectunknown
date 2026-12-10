package com.projectunknown.anomaly;

/** One anomaly's saved settings. Each is a JSON file in the world folder. */
public class Anomaly {
    public String id = "";
    public String name = "Anomaly";
    public String description = "";
    public String type = "footsteps";      // footsteps, distortion or watcher
    public boolean enabled = true;
    public String dimension = "minecraft:overworld";
    public int x, y, z;
    public int radius = 12;                // activates when a player is this close
    public int durationSeconds = 10;       // deactivates after this long
    public int cooldownSeconds = 30;       // then waits this long
    public String time = "any";            // any, day or night
    public float volume = 1.0f;
    public String entity = "watcher";      // entity design used by watcher anomalies

    /** Live status for the screen. Recalculated every time, so the saved value is ignored. */
    public boolean active;

    /** Repairs out-of-range values from hand-edited files. Returns false if unusable. */
    public boolean validate() {
        if (id == null || !id.matches("[a-z0-9_]{1,32}")) return false;
        if (!"footsteps".equals(type) && !"distortion".equals(type) && !"watcher".equals(type)) return false;
        if (entity == null) entity = "watcher";
        name = trim(name, 40);
        description = trim(description, 200);
        if (dimension == null) dimension = "minecraft:overworld";
        if (!"day".equals(time) && !"night".equals(time)) time = "any";
        radius = Math.clamp(radius, 2, 128);
        durationSeconds = Math.clamp(durationSeconds, 1, 3600);
        cooldownSeconds = Math.clamp(cooldownSeconds, 0, 3600);
        volume = Math.clamp(volume, 0.0f, 4.0f);
        return true;
    }

    private static String trim(String text, int max) {
        if (text == null) return "";
        return text.length() > max ? text.substring(0, max) : text;
    }
}
