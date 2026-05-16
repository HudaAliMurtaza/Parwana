package com.parwana.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * [GoF — Observer]
 * Lightweight event bus for decoupled communication.
 * Services publish events after state changes; controllers subscribe to refresh UI.
 */
public class AppEventBus {

    private static final Map<String, List<Runnable>> listeners = new HashMap<>();

    /**
     * Subscribe a listener to a named event.
     */
    public static void subscribe(String event, Runnable listener) {
        listeners.computeIfAbsent(event, k -> new ArrayList<>()).add(listener);
    }

    /**
     * Publish a named event — all subscribed listeners are notified.
     */
    public static void publish(String event) {
        List<Runnable> subs = listeners.get(event);
        if (subs != null) {
            for (Runnable r : subs) {
                r.run();
            }
        }
    }

    /**
     * Remove all listeners for a given event (useful for cleanup).
     */
    public static void clear(String event) {
        listeners.remove(event);
    }

    /**
     * Event constants to avoid magic strings.
     */
    public static final String STATS_CHANGED = "stats_changed";
}
