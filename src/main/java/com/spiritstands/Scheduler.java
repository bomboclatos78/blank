package com.spiritstands;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Scheduler {
    private static final class Task { int delay; Runnable run; }
    private static final List<Task> TASKS = new ArrayList<>();

    public static void later(int ticks, Runnable r) {
        Task t = new Task(); t.delay = Math.max(1, ticks); t.run = r; TASKS.add(t);
    }

    public static void tick() {
        List<Task> due = new ArrayList<>();
        Iterator<Task> it = TASKS.iterator();
        while (it.hasNext()) { Task t = it.next(); if (--t.delay <= 0) { due.add(t); it.remove(); } }
        for (Task t : due) { try { t.run.run(); } catch (Exception ignored) {} }
    }

    public static void clear() { TASKS.clear(); }
}
