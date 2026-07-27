package com.minlight.studio.skywars;

import com.minlight.studio.skywars.command.SkyWarsCommand;
import com.minlight.studio.skywars.listener.BoxListener;
import com.minlight.studio.skywars.manager.BoxManager;
import com.minlight.studio.skywars.data.PlayerData;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class SkyWarsPlugin extends JavaPlugin {

    private static SkyWarsPlugin instance;
    private BoxManager boxManager;
    private PlayerData playerData;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultResources();

        playerData = new PlayerData(this);
        playerData.load();

        boxManager = new BoxManager(this);
        boxManager.loadConfig();

        registerCommands();
        registerListeners();

        getLogger().info("========================================");
        getLogger().info("  SkyWarsBox 插件已启用!");
        getLogger().info("  作者: Minlight Studio");
        getLogger().info("  版本: 1.0.0");
        getLogger().info("========================================");
    }

    @Override
    public void onDisable() {
        if (playerData != null) {
            playerData.save();
        }
        getLogger().info("SkyWarsBox 插件已禁用!");
    }

    private void saveDefaultResources() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }

        File boxConfig = new File(getDataFolder(), "box.yaml");
        if (!boxConfig.exists()) {
            try (InputStream is = getResource("box.yaml")) {
                if (is != null) {
                    Files.copy(is, boxConfig.toPath(), StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                getLogger().severe("无法保存 box.yaml 配置文件: " + e.getMessage());
            }
        }
    }

    private void registerCommands() {
        SkyWarsCommand commandExecutor = new SkyWarsCommand(this);
        getCommand("skywars").setExecutor(commandExecutor);
        getCommand("skywars").setTabCompleter(commandExecutor);
    }

    private void registerListeners() {
        getServer().getPluginManager().registerEvents(new BoxListener(this), this);
    }

    public void reload() {
        boxManager.loadConfig();
        playerData.load();
    }

    public static SkyWarsPlugin getInstance() {
        return instance;
    }

    public BoxManager getBoxManager() {
        return boxManager;
    }

    public PlayerData getPlayerData() {
        return playerData;
    }
}
