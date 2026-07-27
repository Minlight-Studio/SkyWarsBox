package com.minlight.studio.skywars.data;

import com.minlight.studio.skywars.SkyWarsPlugin;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class PlayerData {

    private final SkyWarsPlugin plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;

    private final Map<UUID, Set<String>> claimedBoxes = new HashMap<>();
    private final Set<String> lockedBoxes = new HashSet<>();

    public PlayerData(SkyWarsPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "playerdata.yml");
    }

    public void load() {
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("无法创建 playerdata.yml: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        claimedBoxes.clear();
        if (dataConfig.contains("claimed-boxes")) {
            for (String uuidStr : dataConfig.getConfigurationSection("claimed-boxes").getKeys(false)) {
                UUID uuid = UUID.fromString(uuidStr);
                List<String> boxes = dataConfig.getStringList("claimed-boxes." + uuidStr);
                claimedBoxes.put(uuid, new HashSet<>(boxes));
            }
        }

        lockedBoxes.clear();
        if (dataConfig.contains("locked-boxes")) {
            lockedBoxes.addAll(dataConfig.getStringList("locked-boxes"));
        }
    }

    public void save() {
        if (dataConfig == null) {
            dataConfig = new YamlConfiguration();
        }

        dataConfig.set("claimed-boxes", null);
        for (Map.Entry<UUID, Set<String>> entry : claimedBoxes.entrySet()) {
            dataConfig.set("claimed-boxes." + entry.getKey().toString(), new ArrayList<>(entry.getValue()));
        }

        dataConfig.set("locked-boxes", new ArrayList<>(lockedBoxes));

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("无法保存 playerdata.yml: " + e.getMessage());
        }
    }

    public boolean hasClaimed(UUID playerUuid, String boxLocation) {
        Set<String> boxes = claimedBoxes.get(playerUuid);
        return boxes != null && boxes.contains(boxLocation);
    }

    public void markClaimed(UUID playerUuid, String boxLocation) {
        claimedBoxes.computeIfAbsent(playerUuid, k -> new HashSet<>()).add(boxLocation);
        save();
    }

    public boolean isBoxLocked(String boxLocation) {
        return lockedBoxes.contains(boxLocation);
    }

    public void lockBox(String boxLocation) {
        lockedBoxes.add(boxLocation);
        save();
    }

    public void unlockBox(String boxLocation) {
        lockedBoxes.remove(boxLocation);
        save();
    }

    public void unlockAllBoxes() {
        lockedBoxes.clear();
        save();
    }

    public void resetAllClaims() {
        claimedBoxes.clear();
        save();
    }

    public void resetPlayerClaims(UUID playerUuid) {
        claimedBoxes.remove(playerUuid);
        save();
    }

    public Set<String> getLockedBoxes() {
        return Collections.unmodifiableSet(lockedBoxes);
    }
}
