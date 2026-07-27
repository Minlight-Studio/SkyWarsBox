package com.minlight.studio.skywars.manager;

import com.minlight.studio.skywars.SkyWarsPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionData;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.io.File;
import java.util.*;

public class BoxManager {

    private final SkyWarsPlugin plugin;
    private final File configFile;
    private FileConfiguration config;

    private final List<BoxItemEntry> itemEntries = new ArrayList<>();
    private int minItemsPerRefresh = 5;
    private int maxItemsPerRefresh = 10;
    private boolean allowDuplicateItems = false;

    private String boxLockedMessage;
    private String boxRefreshedMessage;
    private String alreadyClaimedMessage;
    private String noBoxFoundMessage;
    private String noPermissionMessage;

    public BoxManager(SkyWarsPlugin plugin) {
        this.plugin = plugin;
        this.configFile = new File(plugin.getDataFolder(), "box.yaml");
    }

    public void loadConfig() {
        if (!configFile.exists()) {
            plugin.saveResource("box.yaml", false);
        }
        config = YamlConfiguration.loadConfiguration(configFile);

        itemEntries.clear();
        List<String> items = config.getStringList("items");
        for (String itemLine : items) {
            try {
                BoxItemEntry entry = parseItemEntry(itemLine.trim());
                if (entry != null) {
                    itemEntries.add(entry);
                }
            } catch (Exception e) {
                plugin.getLogger().warning("解析物品配置出错: " + itemLine + " - " + e.getMessage());
            }
        }

        ConfigurationSection settings = config.getConfigurationSection("settings");
        if (settings != null) {
            minItemsPerRefresh = settings.getInt("min-items-per-refresh", 5);
            maxItemsPerRefresh = settings.getInt("max-items-per-refresh", 10);
            allowDuplicateItems = settings.getBoolean("allow-duplicate-items", false);
            boxLockedMessage = settings.getString("box-locked-message", "§c该箱子已被锁定，物品已被领取完毕");
            boxRefreshedMessage = settings.getString("box-refreshed-message", "§a箱子物品已成功刷新！");
            alreadyClaimedMessage = settings.getString("already-claimed-message", "§c你已经领取过这个箱子的物品了！");
            noBoxFoundMessage = settings.getString("no-box-found-message", "§c请将准星对准一个箱子后再使用此命令");
            noPermissionMessage = settings.getString("no-permission-message", "§c你没有权限执行此命令");
        } else {
            boxLockedMessage = "§c该箱子已被锁定，物品已被领取完毕";
            boxRefreshedMessage = "§a箱子物品已成功刷新！";
            alreadyClaimedMessage = "§c你已经领取过这个箱子的物品了！";
            noBoxFoundMessage = "§c请将准星对准一个箱子后再使用此命令";
            noPermissionMessage = "§c你没有权限执行此命令";
        }

        plugin.getLogger().info("已加载 " + itemEntries.size() + " 个物品配置");
    }

    private BoxItemEntry parseItemEntry(String line) {
        if (line.isEmpty() || line.startsWith("#")) {
            return null;
        }

        int nbtStart = line.indexOf('{');
        int nbtEnd = line.lastIndexOf('}');
        if (nbtStart == -1 || nbtEnd == -1) {
            plugin.getLogger().warning("物品格式错误（缺少NBT括号）: " + line);
            return null;
        }

        String itemId = line.substring(0, nbtStart).trim();
        String nbtContent = line.substring(nbtStart + 1, nbtEnd).trim();
        String remaining = line.substring(nbtEnd + 1).trim();

        if (remaining.isEmpty()) {
            plugin.getLogger().warning("物品格式错误（缺少最大数量）: " + line);
            return null;
        }

        int maxAmount;
        try {
            maxAmount = Integer.parseInt(remaining);
        } catch (NumberFormatException e) {
            plugin.getLogger().warning("物品格式错误（最大数量不是数字）: " + line);
            return null;
        }

        if (maxAmount < 1) {
            maxAmount = 1;
        }

        Map<Enchantment, Integer> enchantments = new HashMap<>();
        Map<String, String> specialNbt = new HashMap<>();

        if (!nbtContent.isEmpty() && !nbtContent.equals("0")) {
            String[] nbtParts = nbtContent.split(",");
            for (String part : nbtParts) {
                part = part.trim();
                if (part.isEmpty()) continue;

                int colonIdx = part.indexOf(':');
                String key;
                String valueStr;
                if (colonIdx != -1) {
                    key = part.substring(0, colonIdx).trim();
                    valueStr = part.substring(colonIdx + 1).trim();
                } else {
                    key = part;
                    valueStr = "1";
                }

                Enchantment ench = Enchantment.getByKey(NamespacedKey.minecraft(key.toLowerCase()));
                if (ench != null) {
                    try {
                        int level = Integer.parseInt(valueStr);
                        enchantments.put(ench, level);
                    } catch (NumberFormatException e) {
                        enchantments.put(ench, 1);
                    }
                } else {
                    specialNbt.put(key, valueStr);
                }
            }
        }

        return new BoxItemEntry(itemId, enchantments, specialNbt, maxAmount);
    }

    public ItemStack createItemStack(BoxItemEntry entry) {
        String itemId = entry.getItemId().toLowerCase();
        int amount = 1 + new Random().nextInt(entry.getMaxAmount());

        Material material = Material.matchMaterial(itemId);
        ItemStack itemStack;

        if (material != null) {
            itemStack = new ItemStack(material, amount);
        } else {
            itemStack = Bukkit.getItemFactory().createItemStack(itemId);
            if (itemStack == null) {
                plugin.getLogger().warning("无法识别的物品ID: " + itemId);
                return null;
            }
            itemStack.setAmount(amount);
        }

        ItemMeta meta = itemStack.getItemMeta();
        if (meta != null) {
            if (entry.getEnchantments() != null && !entry.getEnchantments().isEmpty()) {
                if (meta instanceof EnchantmentStorageMeta esm) {
                    for (Map.Entry<Enchantment, Integer> e : entry.getEnchantments().entrySet()) {
                        esm.addStoredEnchant(e.getKey(), e.getValue(), true);
                    }
                } else {
                    for (Map.Entry<Enchantment, Integer> e : entry.getEnchantments().entrySet()) {
                        meta.addEnchant(e.getKey(), e.getValue(), true);
                    }
                }
            }

            if (!entry.getSpecialNbt().isEmpty()) {
                applySpecialNbt(meta, itemStack.getType(), entry.getSpecialNbt());
            }

            itemStack.setItemMeta(meta);
        }

        return itemStack;
    }

    private void applySpecialNbt(ItemMeta meta, Material material, Map<String, String> specialNbt) {
        if (meta instanceof PotionMeta potionMeta) {
            for (Map.Entry<String, String> entry : specialNbt.entrySet()) {
                String key = entry.getKey().toLowerCase();
                String value = entry.getValue().toLowerCase();
                boolean strong = value.contains("strong") || value.contains("ii") || value.equals("2");
                boolean long_ = value.contains("long");

                PotionEffectType effectType = PotionEffectType.getByKey(NamespacedKey.minecraft(key));
                if (effectType != null) {
                    int duration = long_ ? 9600 : 3600;
                    int amplifier = strong ? 1 : 0;
                    potionMeta.addCustomEffect(new PotionEffect(effectType, duration, amplifier), true);
                } else {
                    PotionType potionType = null;
                    try {
                        potionType = PotionType.valueOf(key.toUpperCase());
                    } catch (IllegalArgumentException ignored) {
                    }
                    if (potionType != null) {
                        potionMeta.setBasePotionData(new PotionData(potionType, long_, strong));
                    }
                }
            }
        }

        if (material == Material.TIPPED_ARROW && meta instanceof PotionMeta potionMeta) {
            for (Map.Entry<String, String> entry : specialNbt.entrySet()) {
                String key = entry.getKey().toLowerCase();
                PotionEffectType effectType = PotionEffectType.getByKey(NamespacedKey.minecraft(key));
                if (effectType != null) {
                    potionMeta.addCustomEffect(new PotionEffect(effectType, 200, 0), true);
                }
            }
        }

        try {
            meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        } catch (Exception ignored) {
        }
    }

    public boolean refreshBox(Player player, Block targetBlock) {
        if (targetBlock == null || !(targetBlock.getState() instanceof Chest chest)) {
            player.sendMessage(noBoxFoundMessage);
            return false;
        }

        Inventory inventory = chest.getInventory();
        inventory.clear();

        List<ItemStack> randomItems = generateRandomItems();
        Random random = new Random();

        for (ItemStack item : randomItems) {
            int slot;
            int attempts = 0;
            do {
                slot = random.nextInt(inventory.getSize());
                attempts++;
            } while (inventory.getItem(slot) != null && attempts < 50);

            if (inventory.getItem(slot) == null) {
                inventory.setItem(slot, item);
            } else {
                inventory.addItem(item);
            }
        }

        String boxKey = getBoxKey(targetBlock.getLocation());
        plugin.getPlayerData().unlockBox(boxKey);

        player.sendMessage(boxRefreshedMessage);
        return true;
    }

    private List<ItemStack> generateRandomItems() {
        List<ItemStack> result = new ArrayList<>();
        if (itemEntries.isEmpty()) {
            return result;
        }

        Random random = new Random();
        int itemCount = minItemsPerRefresh + random.nextInt(Math.max(1, maxItemsPerRefresh - minItemsPerRefresh + 1));

        List<BoxItemEntry> availableEntries = new ArrayList<>(itemEntries);

        for (int i = 0; i < itemCount; i++) {
            if (availableEntries.isEmpty()) {
                break;
            }

            BoxItemEntry selected = availableEntries.get(random.nextInt(availableEntries.size()));
            ItemStack item = createItemStack(selected);
            if (item != null) {
                result.add(item);
            }

            if (!allowDuplicateItems) {
                availableEntries.remove(selected);
            }
        }

        return result;
    }

    public static String getBoxKey(Location loc) {
        return Objects.requireNonNull(loc.getWorld()).getName() + "_" +
               loc.getBlockX() + "_" + loc.getBlockY() + "_" + loc.getBlockZ();
    }

    public static Block getTargetBlock(Player player, int maxDistance) {
        return player.getTargetBlockExact(maxDistance);
    }

    public boolean isInventoryEmpty(Inventory inventory) {
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.getType() != Material.AIR) {
                return false;
            }
        }
        return true;
    }

    public String getBoxLockedMessage() {
        return boxLockedMessage;
    }

    public String getAlreadyClaimedMessage() {
        return alreadyClaimedMessage;
    }

    public String getNoBoxFoundMessage() {
        return noBoxFoundMessage;
    }

    public String getNoPermissionMessage() {
        return noPermissionMessage;
    }

    public List<BoxItemEntry> getItemEntries() {
        return Collections.unmodifiableList(itemEntries);
    }

    public static class BoxItemEntry {
        private final String itemId;
        private final Map<Enchantment, Integer> enchantments;
        private final Map<String, String> specialNbt;
        private final int maxAmount;

        public BoxItemEntry(String itemId, Map<Enchantment, Integer> enchantments, Map<String, String> specialNbt, int maxAmount) {
            this.itemId = itemId;
            this.enchantments = enchantments;
            this.specialNbt = specialNbt;
            this.maxAmount = maxAmount;
        }

        public String getItemId() {
            return itemId;
        }

        public Map<Enchantment, Integer> getEnchantments() {
            return enchantments;
        }

        public Map<String, String> getSpecialNbt() {
            return specialNbt;
        }

        public int getMaxAmount() {
            return maxAmount;
        }
    }
}
