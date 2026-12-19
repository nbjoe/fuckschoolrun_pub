package com.acooldog.toolbox.diagnostics;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;

/** One in-memory observation window. Callers provide monotonic milliseconds. */
final class DiagnosticWindow {
    private static final int LIMIT = 100;
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final ArrayDeque<String> events = new ArrayDeque<>();
    private final long start;
    private long last = -1, total, maximum, samples, delays, errors;
    private String previousError;

    DiagnosticWindow(long now) {
        start = now;
    }

    void event(String message) {
        if (events.size() == LIMIT) events.removeFirst();
        events.addLast(LocalTime.now().format(CLOCK) + "  " + message);
    }

    void boundary(String message) {
        last = -1;
        previousError = null;
        event(message);
    }

    void tick(long now, long interval) {
        if (last >= 0) {
            long gap = now - last;
            total += gap;
            samples++;
            maximum = Math.max(maximum, gap);
            if (gap > Math.max(1000L, interval * 3)) {
                delays++;
                event("工作线程间隔过长 · " + gap + " ms");
            }
        }
        last = now;
    }

    void error(String category) {
        errors++;
        if (!category.equals(previousError)) event("异常 · " + category);
        previousError = category;
    }

    void success() {
        if (previousError != null) event("定位写入成功");
        previousError = null;
    }

    String stats(long now) {
        return "观察时长  " + (now - start) / 1000 + " 秒\n最近执行  "
                + (last < 0 ? "暂无" : (now - last) + " ms 前")
                + "\n平均间隔  " + (samples == 0 ? "—" : total / samples + " ms")
                + "\n最大间隔  " + (samples == 0 ? "—" : maximum + " ms")
                + "\n长间隔  " + delays + " 次    异常  " + errors + " 次";
    }

    String history() {
        return String.join("\n", events);
    }
}
