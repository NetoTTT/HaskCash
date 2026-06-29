package com.hask.cash;

import com.hask.cash.api.HaskCashAPI;
import com.hask.cash.command.CashCommand;
import com.hask.cash.storage.MySQLStorage;
import com.hask.cash.storage.SQLiteStorage;
import com.hask.cash.storage.Storage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;

public class HaskCash extends JavaPlugin {

    public static HaskCash instance;
    private Storage storage;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        this.storage = setupStorage();

        if (storage == null) {
            getLogger().severe("Nao foi possivel conectar ao MySQL nem ao SQLite. Plugin desabilitado.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        HaskCashAPI.init(storage);

        getCommand("cash").setExecutor(new CashCommand());

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new CashPlaceholderExpansion(this).register();
            getLogger().info("PlaceholderAPI detectado! %haskcash_balance% disponivel.");
        }

        getLogger().info("HaskCash ativo! (" + storage.getType() + ")");
    }

    private Storage setupStorage() {
        FileConfiguration cfg = getConfig();
        boolean useMySQL = cfg.getBoolean("mysql.enabled", true);

        if (useMySQL) {
            try {
                MySQLStorage mysql = new MySQLStorage(
                    cfg.getString("mysql.host", "localhost"),
                    cfg.getInt("mysql.port", 3306),
                    cfg.getString("mysql.database", "minecraft"),
                    cfg.getString("mysql.user", "root"),
                    cfg.getString("mysql.password", "")
                );
                mysql.initialize();
                getLogger().info("MySQL conectado com sucesso!");
                return mysql;
            } catch (Exception e) {
                getLogger().warning("Falha ao conectar MySQL: " + e.getMessage());
                getLogger().info("Tentando fallback para SQLite...");
            }
        }

        try {
            SQLiteStorage sqlite = new SQLiteStorage(new File(getDataFolder(), "haskcash.db"));
            sqlite.initialize();
            getLogger().info("SQLite ativado (fallback).");
            startBackupTask();
            return sqlite;
        } catch (Exception e) {
            getLogger().severe("Falha ao inicializar SQLite: " + e.getMessage());
            return null;
        }
    }

    public Storage getStorage() {
        return storage;
    }

    private void startBackupTask() {
        Bukkit.getScheduler().runTaskTimerAsynchronously(this, () -> {
            try {
                File dbFile = new File(getDataFolder(), "haskcash.db");
                if (!dbFile.exists()) return;
                File backupDir = new File(getDataFolder(), "backups");
                backupDir.mkdirs();
                String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm").format(new java.util.Date());
                File backupFile = new File(backupDir, "haskcash_" + timestamp + ".db");
                java.nio.file.Files.copy(dbFile.toPath(), backupFile.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                // Manter apenas os ultimos 10 backups
                File[] backups = backupDir.listFiles((dir, name) -> name.startsWith("haskcash_"));
                if (backups != null && backups.length > 50) {
                    java.util.Arrays.sort(backups);
                    for (int i = 0; i < backups.length - 50; i++) {
                        backups[i].delete();
                    }
                }
            } catch (Exception e) {
                getLogger().warning("Erro ao fazer backup: " + e.getMessage());
            }
        }, 12000L, 12000L);
    }

    @Override
    public void onDisable() {
        if (storage != null) {
            storage.close();
        }
    }
}
