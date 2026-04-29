package com.adderwave.airpivot.api.hotel.service;

import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class TaskProgressHolder {

    private final ConcurrentHashMap<String, Progress> tasks = new ConcurrentHashMap<>();

    public void start(String taskId, int total) {
        tasks.put(taskId, new Progress(total));
    }

    public void start(String taskId, int total, String label) {
        Progress p = new Progress(total);
        p.label = label;
        tasks.put(taskId, p);
    }

    public void setLabel(String taskId, String label) {
        Progress p = tasks.get(taskId);
        if (p != null) p.label = label;
    }

    public void reset(String taskId, int total, String label) {
        Progress p = tasks.get(taskId);
        if (p != null) {
            p.total = total;
            p.current.set(0);
            p.label = label;
            p.done = false;
        }
    }

    public void increment(String taskId) {
        Progress p = tasks.get(taskId);
        if (p != null) p.current.incrementAndGet();
    }

    public void finish(String taskId, String message) {
        Progress p = tasks.get(taskId);
        if (p != null) {
            p.current.set(p.total);
            p.message = message;
            p.done = true;
        }
    }

    public Map<String, Object> get(String taskId) {
        Progress p = tasks.get(taskId);
        if (p == null) return Map.of("active", false);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("active", !p.done);
        result.put("current", p.current.get());
        result.put("total", p.total);
        result.put("percent", p.total > 0 ? Math.round(p.current.get() * 100.0 / p.total) : 0);
        result.put("done", p.done);
        if (p.label != null) result.put("label", p.label);
        if (p.message != null) result.put("message", p.message);
        return result;
    }

    public void remove(String taskId) {
        tasks.remove(taskId);
    }

    private static class Progress {
        int total;
        final AtomicInteger current = new AtomicInteger(0);
        volatile boolean done = false;
        volatile String message;
        volatile String label;

        Progress(int total) {
            this.total = total;
        }
    }
}
