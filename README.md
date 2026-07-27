# SkyWarsBox

> A Minecraft SkyWars chest loot randomization plugin for Paper 1.21.1  
> Created by **Minlight Studio**

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.1-56923?style=for-the-badge" alt="Minecraft Version">
  <img src="https://img.shields.io/badge/Server-Paper-6b4b8e?style=for-the-badge" alt="Server Software">
  <img src="https://img.shields.io/badge/Build-Maven-C71A36?style=for-the-badge" alt="Build System">
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge" alt="Java Version">
  <img src="https://img.shields.io/badge/Version-1.0.0-blue?style=for-the-badge" alt="Plugin Version">
  <img src="https://img.shields.io/badge/Author-Minlight%20Studio-§6?style=for-the-badge" alt="Author">
</p>

---

## ✨ Features

- 🎯 **Aim-and-Click Refill**: Target any chest with your crosshair and run `/skywars box` to randomize its contents instantly
- 📦 **Configurable Loot Pool**: Fully customizable item definitions via `box.yaml` with NBT/enchantment support
- 👤 **One-Time Claim Per Player**: Each player can only loot each chest once — prevents farming
- 🔒 **Auto-Lock on Empty**: Chests are automatically locked when emptied so nobody else can claim the same chest
- 🔌 **Custom Item Compatibility**: Works with vanilla items AND custom items registered by other plugins
- ⚡ **Lightweight & Performant**: Zero background tasks, minimal memory footprint
- 🔄 **Hot-Reloadable**: Modify your loot config and reload without restarting the server

---

## 📋 Requirements

| Requirement | Version |
|-------------|---------|
| Server Software | **Paper 1.21.1** (or compatible forks) |
| Java | **21** or higher |
| Maven | **3.9+** (for building from source) |

---

## 🚀 Installation

1. Download the latest `SkyWarsBox-1.0.0.jar` from the [Releases](https://github.com/yourusername/SkyWarsBox/releases) page
2. Place the JAR into your server's `plugins/` directory
3. Start (or restart) the server
4. Two config files will be generated at `plugins/SkyWarsBox/`:
   - `box.yaml` — loot pool and settings
   - `playerdata.yml` — claim records (auto-managed)
5. Customize `box.yaml` to your liking and run `/skywars reload`

---

## 🎮 Commands & Permissions

### Commands

| Command | Alias | Description |
|---------|-------|-------------|
| `/skywars box` | `/sw box` | Refill the chest you are looking at with random items |
| `/skywars reload` | `/sw reload` | Reload the `box.yaml` configuration |
| `/skywars help` | `/sw help` | Display the help menu |

### Permissions

| Permission | Default | Description |
|------------|---------|-------------|
| `skywars.use` | `true` | Base permission (access to help command) |
| `skywars.box` | `op` | Allows use of `/skywars box` to refill chests |
| `skywars.reload` | `op` | Allows use of `/skywars reload` |
| `skywars.admin` | `op` | Grants all SkyWarsBox permissions |

---

## ⚙️ Configuration (`box.yaml`)

### Format

Each loot entry follows this exact format:

```
<item_id> {<enchantment>:<level>,...} <max_random_amount>
```

| Part | Required | Description |
|------|----------|-------------|
| `item_id` | ✅ | Minecraft item ID or custom plugin item ID (e.g. `diamond_sword`) |
| `{nbt}` | ✅ | Enchantments/NBT data. Use `{}` for no NBT. Enchant format: `{sharpness:5,unbreaking:3}`. Use `{enchant}` for level-1-only enchants (e.g. `{mending}` for enchanted books) |
| `max_random_amount` | ✅ | Upper bound for random stack size. Actual amount is `1` to `N` inclusive. |

### Example Entries

```yaml
items:
  - "diamond_sword {sharpness:5,unbreaking:3} 1"      # Sharpness V, Unbreaking III, quantity always 1
  - "diamond_axe {sharpness:4,efficiency:5} 1"        # 4/5 enchants, single item
  - "diamond_helmet {protection:4,unbreaking:3} 1"    # Armor piece
  - "bow {power:5,unbreaking:3,infinity:1} 1"         # 3-enchant bow
  - "diamond {} 8"                                    # Plain diamonds, 1-8 per stack
  - "golden_apple {} 4"                               # 1-4 apples
  - "enchanted_golden_apple {} 1"                     # Notch apple (rare)
  - "ender_pearl {} 6"                                # 1-6 pearls
  - "potion {healing:strong} 3"                       # Strong healing potion
  - "potion {swiftness:long} 2"                       # Long swiftness potion
  - "enchanted_book {mending} 1"                      # Mending book
  - "enchanted_book {protection:4} 1"                 # Protection IV book
```

### Settings

```yaml
settings:
  min-items-per-refresh: 5          # Minimum number of unique items per refill
  max-items-per-refresh: 10         # Maximum number of unique items per refill
  allow-duplicate-items: false      # Allow the same item to appear multiple times

  # Messages (support § color codes)
  box-locked-message: "§cThis chest is locked — all items have been claimed!"
  box-refreshed-message: "§aChest contents randomized successfully!"
  already-claimed-message: "§cYou have already claimed this chest!"
  no-box-found-message: "§cPlease aim your crosshair at a chest first!"
  no-permission-message: "§cYou do not have permission to use this command!"
```

---

## 🧱 How It Works

### Player Flow
1. **Admin/Opped Player** aims at a chest and runs `/skywars box` → chest fills with random loot
2. **Regular Player** opens the chest → permission system checks:
   - ❌ If chest is locked → blocked + locked message
   - ❌ If player already claimed → blocked + already-claimed message
   - ✅ Otherwise → opens normally
3. Player takes items, **closes inventory** →
   - Player is marked as having claimed this chest
   - If chest inventory is now empty → chest is permanently locked

### Data Persistence

All data is saved to `plugins/SkyWarsBox/playerdata.yml`:
```yaml
claimed-boxes:
  <player-uuid>:
    - world_x_y_z
    - world_x_y_z
locked-boxes:
  - world_x_y_z
  - world_x_y_z
```

---

## 🔨 Building From Source

### Prerequisites
- Java 21+ JDK
- Maven 3.9+

### Build Steps

```bash
# Clone the repository
git clone https://github.com/yourusername/SkyWarsBox.git
cd SkyWarsBox

# Ensure JAVA_HOME points to Java 21
# Windows (PowerShell):
#   $env:JAVA_HOME = "C:\path\to\jdk-21"
# Linux/macOS:
#   export JAVA_HOME=/path/to/jdk-21

# Build (skip tests for speed)
mvn clean package -DskipTests
```

The compiled JAR will be at:
```
target/SkyWarsBox-1.0.0.jar
```

### Maven Local Repository Note

The plugin depends on **Paper 1.21.1 API** from the official PaperMC repository, declared in `pom.xml`:

```xml
<repository>
    <id>papermc</id>
    <url>https://repo.papermc.io/repository/maven-public/</url>
</repository>
```

Maven will automatically download it on first build.

---

## 📁 Project Structure

```
SkyWarsBox/
├── pom.xml                                         # Maven build config
├── src/main/
│   ├── resources/
│   │   ├── plugin.yml                              # Bukkit plugin descriptor
│   │   └── box.yaml                                # Default loot configuration
│   └── java/com/minlight/studio/skywars/
│       ├── SkyWarsPlugin.java                      # Main entry point
│       ├── command/
│       │   └── SkyWarsCommand.java                 # /skywars command handler + tab complete
│       ├── manager/
│       │   └── BoxManager.java                     # Loot parsing & chest refill logic
│       ├── listener/
│       │   └── BoxListener.java                    # Interact / inventory events
│       └── data/
│           └── PlayerData.java                     # Persistent claim & lock storage
└── target/
    └── SkyWarsBox-1.0.0.jar                        # Compiled plugin JAR
```

---

## 🐛 Common Issues & FAQ

### Q: Player can still open a locked chest?
**A:** Ensure `BoxListener` is registered (it should be, by default in `SkyWarsPlugin.onEnable()`). Check that the server is running **Paper** and not a very old Spigot build.

### Q: Items spawn but are un-enchanted?
**A:** Double-check enchantment IDs. Vanilla names: `sharpness`, `protection`, `efficiency`, `unbreaking`, `fortune`, `mending`, `power`, `infinity`, etc.

### Q: Custom items from another plugin don't work?
**A:** SkyWarsBox uses `Bukkit.getItemFactory().createItemStack(id)` for unknown Materials. The target plugin **must register its items to Bukkit's item registry** before SkyWarsBox tries to parse them.

### Q: Can I reset all claims / unlock all chests?
**A:** Delete `playerdata.yml` from the `plugins/SkyWarsBox/` folder and run `/skywars reload`. Or edit the file directly (it is plain YAML).

---

## 📝 License

This project is licensed under the **MIT License** — see below:

```
MIT License

Copyright (c) 2025 Minlight Studio

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

## 🤝 Contributing

Contributions are welcome! Feel free to:

1. **Fork** the repository
2. Create a **feature branch** (`git checkout -b feature/amazing-feature`)
3. **Commit** your changes (`git commit -m 'Add some amazing feature'`)
4. **Push** to the branch (`git push origin feature/amazing-feature`)
5. Open a **Pull Request**

### Suggested Improvements
- Weighted loot rarity system (common / rare / epic)
- Chest tiers / multiple loot pools
- WorldGuard region support (only allow refill in specified regions)
- Particle effects on refill
- In-game GUI editor for `box.yaml`

---

## ⭐ Credits

- **Author**: Minlight Studio
- **Plugin Platform**: [PaperMC](https://papermc.io/) — High-performance Minecraft server
- **Build Tool**: [Apache Maven](https://maven.apache.org/)

---

<div align="center">

**Made with 💜 by Minlight Studio**

*If you find this plugin useful, give the repository a ⭐ star!*

</div>
