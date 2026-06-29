package com.hask.cash;

import com.hask.cash.api.HaskCashAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CashPlaceholderExpansion extends me.clip.placeholderapi.expansion.PlaceholderExpansion {

    private final HaskCash plugin;
    private static final DecimalFormat FMT = new DecimalFormat("#,##0.00");

    public CashPlaceholderExpansion(HaskCash plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getIdentifier() {
        return "haskcash";
    }

    @Override
    public String getAuthor() {
        return "HaskDev";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (params.equalsIgnoreCase("balance") || params.equalsIgnoreCase("bal")) {
            return FMT.format(HaskCashAPI.getCash(player));
        }

        if (params.startsWith("top_")) {
            String[] parts = params.split("_");
            if (parts.length >= 2) {
                try {
                    int pos = Integer.parseInt(parts[1]);
                    boolean showName = parts.length >= 3 && parts[2].equalsIgnoreCase("name");
                    List<Map.Entry<UUID, Double>> top = HaskCashAPI.getTop(pos);
                    if (pos <= top.size()) {
                        Map.Entry<UUID, Double> entry = top.get(pos - 1);
                        if (showName) {
                            OfflinePlayer op = Bukkit.getOfflinePlayer(entry.getKey());
                            return op.getName() != null ? op.getName() : "Desconhecido";
                        }
                        return FMT.format(entry.getValue());
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        return null;
    }
}
