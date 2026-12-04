package com.testvisuals.core;

import net.minecraft.client.MinecraftClient;

public final class ClientSession {
    private static String customNickname = "";
    private static boolean proxyEnabled = false;
    private static String proxyHost = "";
    private static int proxyPort = 1080;
    private static String proxyType = "SOCKS5";

    private ClientSession() {}

    public static String getDisplayNickname() {
        if (customNickname != null && !customNickname.isBlank()) {
            return customNickname;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        return mc.getSession() != null ? mc.getSession().getUsername() : "Player";
    }

    public static String getCustomNickname() {
        return customNickname;
    }

    public static void setCustomNickname(String nickname) {
        customNickname = nickname == null ? "" : nickname.trim();
    }

    public static boolean isProxyEnabled() {
        return proxyEnabled && proxyHost != null && !proxyHost.isBlank();
    }

    public static void setProxyEnabled(boolean enabled) {
        proxyEnabled = enabled;
    }

    public static String getProxyHost() {
        return proxyHost;
    }

    public static void setProxyHost(String host) {
        proxyHost = host == null ? "" : host.trim();
    }

    public static int getProxyPort() {
        return proxyPort;
    }

    public static void setProxyPort(int port) {
        proxyPort = Math.max(1, Math.min(65535, port));
    }

    public static String getProxyType() {
        return proxyType;
    }

    public static void setProxyType(String type) {
        if ("SOCKS5".equalsIgnoreCase(type) || "HTTP".equalsIgnoreCase(type)) {
            proxyType = type.toUpperCase();
        }
    }

    public static String getProxyStatusText() {
        if (!isProxyEnabled()) {
            return "Прокси: Выкл";
        }
        return "Прокси: " + proxyType + " (" + proxyHost + ":" + proxyPort + ")";
    }
}
