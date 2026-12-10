package com.projectunknown.client.gui;

import com.google.gson.Gson;
import com.projectunknown.entity.EntityConfig;

import java.util.List;

/** The screen's copy of the server's entity designs. */
public final class EntityCache {
    private static List<EntityConfig> configs = List.of();

    private EntityCache() {}

    public static void update(String json) {
        configs = List.of(new Gson().fromJson(json, EntityConfig[].class));
    }

    public static void clear() {
        configs = List.of();
    }

    static List<EntityConfig> list() {
        return configs;
    }
}
