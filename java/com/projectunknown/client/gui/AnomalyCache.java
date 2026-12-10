package com.projectunknown.client.gui;

import com.google.gson.Gson;
import com.projectunknown.anomaly.Anomaly;

import java.util.List;

/** The screen's copy of the server's anomalies. */
public final class AnomalyCache {
    private static List<Anomaly> anomalies = List.of();
    private static int brokenFiles;

    private AnomalyCache() {}

    public static void update(String json, int broken) {
        anomalies = List.of(new Gson().fromJson(json, Anomaly[].class));
        brokenFiles = broken;
    }

    public static void clear() {
        anomalies = List.of();
        brokenFiles = 0;
    }

    static List<Anomaly> list() {
        return anomalies;
    }

    static int brokenFiles() {
        return brokenFiles;
    }

    static long activeCount() {
        return anomalies.stream().filter(a -> a.active).count();
    }
}
