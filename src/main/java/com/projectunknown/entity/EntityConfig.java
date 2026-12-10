package com.projectunknown.entity;

/** One saved entity design. */
public class EntityConfig {
    public String id = "";
    public String name = "The Watcher";
    public String look = "watcher";        // watcher or pale
    public String behaviour = "stare";     // stare, or stalk (moves only while unwatched)
    public float scale = 1.2f;
    public float speed = 0.25f;
    public int vanishDistance = 10;        // disappears when a player gets this close
    public int lifetimeSeconds = 30;
    public boolean sound = true;

    public boolean validate() {
        if (id == null || !id.matches("[a-z0-9_]{1,32}")) return false;
        if (name == null) name = "";
        if (name.length() > 40) name = name.substring(0, 40);
        if (!"pale".equals(look)) look = "watcher";
        if (!"stalk".equals(behaviour)) behaviour = "stare";
        scale = Math.clamp(scale, 0.4f, 4.0f);
        speed = Math.clamp(speed, 0.05f, 0.6f);
        vanishDistance = Math.clamp(vanishDistance, 0, 64);
        lifetimeSeconds = Math.clamp(lifetimeSeconds, 1, 3600);
        return true;
    }
}
