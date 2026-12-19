package com.acooldog.toolbox.diagnostics;

import org.junit.Test;
import static org.junit.Assert.*;

public class DiagnosticWindowTest {
    private final DiagnosticWindow window = new DiagnosticWindow(0);

    @Test public void calculatesRealGapsAndThreshold() {
        window.tick(0, 200);
        window.tick(1000, 200);
        window.tick(2200, 200);
        String stats = window.stats(2400);
        assertTrue(stats.contains("平均间隔  1100 ms"));
        assertTrue(stats.contains("最大间隔  1200 ms"));
        assertTrue(stats.contains("长间隔  1 次"));
        assertTrue(stats.contains("最近执行  200 ms 前"));
    }

    @Test public void configuredLongIntervalsAreNotDelays() {
        window.tick(1, 1000);
        window.tick(3001, 1000);
        assertTrue(window.stats(3001).contains("长间隔  0 次"));
    }

    @Test public void excludesServiceDowntime() {
        window.tick(1, 200);
        window.boundary("停止");
        window.tick(50000, 200);
        assertTrue(window.stats(50000).contains("最大间隔  —"));
    }

    @Test public void keepsOnlyLastHundredEvents() {
        for (int i = 0; i <= 100; i++) window.event("event-" + i);
        assertEquals(100, window.history().split("\n").length);
        assertFalse(window.history().contains("event-0"));
        assertTrue(window.history().endsWith("event-100"));
    }

    @Test public void countsRepeatedErrorsWithoutFloodingHistory() {
        window.error("GPS");
        window.error("GPS");
        window.success();
        assertEquals(2, window.history().split("\n").length);
        assertTrue(window.stats(0).contains("异常  2 次"));
    }
}
