package com.acooldog.toolbox.config;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.StringJoiner;

public final class BaiduMapSettings {
    private static final String API_KEY_FILENAME = "baidu-android-ak";

    private BaiduMapSettings() {
    }

    public static String readCustomApiKey(Context context) throws IOException {
        Path target = context.getNoBackupFilesDir().toPath().resolve(API_KEY_FILENAME);
        try {
            return new String(Files.readAllBytes(target), StandardCharsets.UTF_8).trim();
        } catch (NoSuchFileException ignored) {
            return "";
        }
    }

    public static void writeCustomApiKey(Context context, String apiKey) throws IOException {
        Path directory = context.getNoBackupFilesDir().toPath();
        Path target = directory.resolve(API_KEY_FILENAME);
        Path pending = Files.createTempFile(directory, "baidu-android-ak-", ".tmp");
        try {
            Files.write(pending, apiKey.getBytes(StandardCharsets.UTF_8));
            Files.move(pending, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(pending);
        }
    }

    public static String getSigningSha1(Context context) {
        try {
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo(
                    context.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
            Signature[] signatures = packageInfo.signingInfo == null
                    ? null : packageInfo.signingInfo.getApkContentsSigners();
            if (signatures == null || signatures.length == 0) {
                return "";
            }

            byte[] digest = MessageDigest.getInstance("SHA-1").digest(signatures[0].toByteArray());
            StringJoiner sha1 = new StringJoiner(":");
            for (byte value : digest) {
                sha1.add(String.format(Locale.ROOT, "%02X", value & 0xFF));
            }
            return sha1.toString();
        } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException exception) {
            return "";
        }
    }
}
