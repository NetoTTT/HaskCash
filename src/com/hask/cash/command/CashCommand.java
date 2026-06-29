package com.hask.cash.command;

import com.hask.cash.HaskCash;
import com.hask.cash.api.HaskCashAPI;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CashCommand implements CommandExecutor {

    private static final DecimalFormat FMT = new DecimalFormat("#,##0.00");

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("\u00A7cUse /cash <give|take|set|top>");
                return true;
            }
            Player p = (Player) sender;
            double bal = HaskCashAPI.getCash(p);
            p.sendMessage("\u00A76\u00A7l=== HaskCash ===");
            p.sendMessage("\u00A7fSaldo: \u00A76" + FMT.format(bal) + " \u00A7fcash");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give":
            case "add": {
                if (!sender.hasPermission("haskcash.admin")) {
                    sender.sendMessage("\u00A7cSem permissao!");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage("\u00A7cUso: \u00A7f/cash give <player> <valor>");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (target == null || !target.hasPlayedBefore()) {
                    sender.sendMessage("\u00A7cJogador \u00A7f" + args[1] + " \u00A7cnao encontrado.");
                    return true;
                }
                double value;
                try {
                    value = Double.parseDouble(args[2].replace(",", "."));
                    if (value <= 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    sender.sendMessage("\u00A7cValor invalido: \u00A7f" + args[2]);
                    return true;
                }
                HaskCashAPI.addCash(target, value);
                sender.sendMessage("\u00A7aAdicionado \u00A76" + FMT.format(value) + " cash \u00A7apara \u00A7f" + target.getName());
                if (target.isOnline()) {
                    ((Player) target).sendMessage("\u00A7aVoce recebeu \u00A76" + FMT.format(value) + " cash\u00A7a!");
                }
                break;
            }
            case "take":
            case "remove":
            case "tirar": {
                if (!sender.hasPermission("haskcash.admin")) {
                    sender.sendMessage("\u00A7cSem permissao!");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage("\u00A7cUso: \u00A7f/cash take <player> <valor>");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (target == null || !target.hasPlayedBefore()) {
                    sender.sendMessage("\u00A7cJogador \u00A7f" + args[1] + " \u00A7cnao encontrado.");
                    return true;
                }
                double value;
                try {
                    value = Double.parseDouble(args[2].replace(",", "."));
                    if (value <= 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    sender.sendMessage("\u00A7cValor invalido: \u00A7f" + args[2]);
                    return true;
                }
                if (HaskCashAPI.removeCash(target, value)) {
                    sender.sendMessage("\u00A7cRemovido \u00A76" + FMT.format(value) + " cash \u00A7cde \u00A7f" + target.getName());
                } else {
                    sender.sendMessage("\u00A7cJogador \u00A7f" + target.getName() + " \u00A7cnao tem cash suficiente.");
                }
                break;
            }
            case "set": {
                if (!sender.hasPermission("haskcash.admin")) {
                    sender.sendMessage("\u00A7cSem permissao!");
                    return true;
                }
                if (args.length < 3) {
                    sender.sendMessage("\u00A7cUso: \u00A7f/cash set <player> <valor>");
                    return true;
                }
                OfflinePlayer target = Bukkit.getOfflinePlayer(args[1]);
                if (target == null || !target.hasPlayedBefore()) {
                    sender.sendMessage("\u00A7cJogador \u00A7f" + args[1] + " \u00A7cnao encontrado.");
                    return true;
                }
                double value;
                try {
                    value = Double.parseDouble(args[2].replace(",", "."));
                    if (value < 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    sender.sendMessage("\u00A7cValor invalido: \u00A7f" + args[2]);
                    return true;
                }
                HaskCashAPI.setCash(target, value);
                sender.sendMessage("\u00A7aCash de \u00A7f" + target.getName() + " \u00A7adefinido para \u00A76" + FMT.format(value));
                break;
            }
            case "top": {
                List<Map.Entry<UUID, Double>> top = HaskCashAPI.getTop(10);
                if (top.isEmpty()) {
                    sender.sendMessage("\u00A77Nenhum jogador com cash registrado.");
                    return true;
                }
                sender.sendMessage("\u00A76\u00A7l=== Top Cash ===");
                int pos = 1;
                for (Map.Entry<UUID, Double> entry : top) {
                    String name = Bukkit.getOfflinePlayer(entry.getKey()).getName();
                    if (name == null) name = entry.getKey().toString().substring(0, 8) + "...";
                    sender.sendMessage("\u00A7f" + pos + ". \u00A7f" + name + " \u00A78- \u00A76" + FMT.format(entry.getValue()));
                    pos++;
                }
                break;
            }
            default:
                sender.sendMessage("\u00A7cUso: \u00A7f/cash <give|take|set|top>");
        }
        return true;
    }
}
