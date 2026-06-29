package com.hask.cash.api;

import com.hask.cash.storage.Storage;
import org.bukkit.OfflinePlayer;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class HaskCashAPI {

    private static Storage storage;

    HaskCashAPI() {}

    public static void init(Storage s) {
        storage = s;
    }

    public static double getCash(UUID uuid) {
        return storage.getCash(uuid);
    }

    public static double getCash(OfflinePlayer player) {
        return getCash(player.getUniqueId());
    }

    public static void setCash(UUID uuid, double value) {
        if (value < 0) value = 0;
        storage.setCash(uuid, value);
    }

    public static void setCash(OfflinePlayer player, double value) {
        setCash(player.getUniqueId(), value);
    }

    public static void addCash(UUID uuid, double value) {
        if (value <= 0) return;
        storage.addCash(uuid, value);
    }

    public static void addCash(OfflinePlayer player, double value) {
        addCash(player.getUniqueId(), value);
    }

    public static boolean removeCash(UUID uuid, double value) {
        if (value <= 0) return false;
        return storage.removeCash(uuid, value);
    }

    public static boolean removeCash(OfflinePlayer player, double value) {
        return removeCash(player.getUniqueId(), value);
    }

    public static boolean hasCash(UUID uuid, double value) {
        return storage.hasCash(uuid, value);
    }

    public static boolean hasCash(OfflinePlayer player, double value) {
        return hasCash(player.getUniqueId(), value);
    }

    public static List<Map.Entry<UUID, Double>> getTop(int limit) {
        return storage.getTop(limit);
    }
}
