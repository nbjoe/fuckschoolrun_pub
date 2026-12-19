package com.acooldog.toolbox.diagnostics;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;

import java.time.LocalDateTime;

/** Process-local observer. No coordinates, API keys, raw exceptions or persistent files. */
public final class LocationDiagnostics {
    public static final LocationDiagnostics INSTANCE = new LocationDiagnostics();
    private DiagnosticWindow window;
    private boolean running, foreground;
    private PowerManager.WakeLock lock;
    private GnssStatus.Callback listener;
    private BroadcastReceiver receiver;
    private long satelliteTime;
    private String satellites;
    private long lastWrite;

    private LocationDiagnostics() {}

    public synchronized boolean enabled() { return window != null; }

    public synchronized void service(boolean active) {
        running = active;
        foreground = false;
        lock = null;
        lastWrite = 0;
        if (window != null) window.boundary(active ? "定位服务启动" : "定位服务停止");
    }

    public synchronized void foreground(PowerManager.WakeLock wakeLock) {
        foreground = true;
        lock = wakeLock;
        if (window != null) window.event("进入前台服务");
    }

    public synchronized void tick(long interval) {
        if (window != null && running) window.tick(SystemClock.elapsedRealtime(), interval);
    }

    public synchronized void written() {
        if (window != null && running) {
            lastWrite = SystemClock.elapsedRealtime();
            window.success();
        }
    }

    public synchronized void error(String category) {
        if (window != null) window.error(category);
    }

    private static boolean fine(Context app) {
        return app.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    public synchronized void reset() {
        window = new DiagnosticWindow(SystemClock.elapsedRealtime());
        lastWrite = 0;
        window.event(running ? "开始观察 · 服务运行中" : "开始观察 · 服务未启动");
    }

    public synchronized void enable(Context context) {
        if (enabled()) return;
        Context app = context.getApplicationContext();
        reset();
        receiver = new BroadcastReceiver() {
            @Override public void onReceive(Context context, Intent intent) {
                synchronized (LocationDiagnostics.this) {
                    if (receiver != this || window == null) return;
                    window.event("电源状态 · " + power(app));
                }
            }
        };
        IntentFilter filter = new IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        try {
            app.registerReceiver(receiver, filter);
        } catch (RuntimeException denied) {
            receiver = null;
            window.error("无法监听电源状态");
        }
        satellites = "未获得精确定位权限";
        if (!fine(app)) return;
        LocationManager manager = app.getSystemService(LocationManager.class);
        listener = new GnssStatus.Callback() {
            @Override public void onSatelliteStatusChanged(GnssStatus status) {
                synchronized (LocationDiagnostics.this) {
                    if (listener != this || window == null) return;
                    int used = 0;
                    for (int i = 0; i < status.getSatelliteCount(); i++) {
                        if (status.usedInFix(i)) used++;
                    }
                    satellites = "可见 " + status.getSatelliteCount() + " 颗    参与定位 " + used + " 颗";
                    satelliteTime = SystemClock.elapsedRealtime();
                }
            }
        };
        try {
            if (manager != null && manager.registerGnssStatusCallback(listener, new Handler(Looper.getMainLooper()))) {
                satellites = "等待系统 GNSS 数据";
                return;
            }
        } catch (RuntimeException unavailable) {
            window.error("无法监听卫星状态");
        }
        listener = null;
        satellites = "系统未提供卫星状态";
    }

    public synchronized void disable(Context context) {
        Context app = context.getApplicationContext();
        window = null;
        lastWrite = satelliteTime = 0;
        satellites = null;
        if (receiver != null) {
            try { app.unregisterReceiver(receiver); } catch (IllegalArgumentException ignored) {}
            receiver = null;
        }
        if (listener != null) {
            try { app.getSystemService(LocationManager.class).unregisterGnssStatusCallback(listener); }
            catch (RuntimeException ignored) {}
            listener = null;
        }
    }

    private static String power(Context app) {
        PowerManager pm = app.getSystemService(PowerManager.class);
        return (pm.isInteractive() ? "亮屏" : "息屏") + (pm.isPowerSaveMode() ? " · 省电模式" : " · 常规模式");
    }

    public synchronized String status(Context app) {
        PowerManager pm = app.getSystemService(PowerManager.class);
        return "定位服务  " + (running ? "运行中" : "未启动")
                + "\n前台服务  " + (foreground ? "已启动" : "未启动")
                + "\nCPU 唤醒锁  " + (lock != null && lock.isHeld() ? "已持有" : "未持有")
                + "\n精确定位权限  " + (fine(app) ? "已授予" : "未授予")
                + "\n系统定位  " + (app.getSystemService(LocationManager.class).isLocationEnabled() ? "开启" : "关闭")
                + "\n电池优化  " + (pm.isIgnoringBatteryOptimizations(app.getPackageName()) ? "已豁免" : "未豁免")
                + "\n" + power(app);
    }

    public synchronized String stats() {
        long now = SystemClock.elapsedRealtime();
        return window == null ? "" : window.stats(now) + "\n最近 GPS 写入  "
                + (lastWrite == 0 ? "暂无" : (now - lastWrite) + " ms 前");
    }

    public synchronized String gnss() {
        return window == null ? "" : satellites + (satelliteTime == 0 ? ""
                : "\n上次更新  " + (SystemClock.elapsedRealtime() - satelliteTime) / 1000 + " 秒前");
    }

    public synchronized String history() { return window == null ? "" : window.history(); }

    public synchronized String report(Context context) {
        return "定位诊断 " + LocalDateTime.now() + "\n" + status(context) + "\n\n" + stats()
                + "\n\n" + gnss() + "\n\n" + history() + "\n";
    }
}
