package com.minlight.studio.skywars.command;

import com.minlight.studio.skywars.SkyWarsPlugin;
import com.minlight.studio.skywars.manager.BoxManager;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SkyWarsCommand implements CommandExecutor, TabCompleter {

    private final SkyWarsPlugin plugin;
    private final BoxManager boxManager;

    public SkyWarsCommand(SkyWarsPlugin plugin) {
        this.plugin = plugin;
        this.boxManager = plugin.getBoxManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "box":
                handleBoxCommand(sender);
                break;
            case "reload":
                handleReloadCommand(sender);
                break;
            case "help":
            case "?":
                sendHelp(sender);
                break;
            default:
                sender.sendMessage("§c未知的子命令，使用 /skywars help 查看帮助");
                break;
        }

        return true;
    }

    private void handleBoxCommand(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§c该命令只能由玩家执行！");
            return;
        }

        if (!player.hasPermission("skywars.box") && !player.hasPermission("skywars.admin")) {
            player.sendMessage(boxManager.getNoPermissionMessage());
            return;
        }

        Block targetBlock = BoxManager.getTargetBlock(player, 5);
        boxManager.refreshBox(player, targetBlock);
    }

    private void handleReloadCommand(CommandSender sender) {
        if (!sender.hasPermission("skywars.reload") && !sender.hasPermission("skywars.admin")) {
            sender.sendMessage(boxManager.getNoPermissionMessage());
            return;
        }

        plugin.reload();
        sender.sendMessage("§a配置已重新加载！");
        sender.sendMessage("§7已加载 " + boxManager.getItemEntries().size() + " 个物品配置");
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("");
        sender.sendMessage("§6========== §eSkyWarsBox §6==========");
        sender.sendMessage("§6作者: §eMinlight Studio");
        sender.sendMessage("§6版本: §e1.0.0");
        sender.sendMessage("");
        sender.sendMessage("§e/skywars box §7- 刷新准星所指箱子的物品");
        sender.sendMessage("§e/skywars reload §7- 重载插件配置");
        sender.sendMessage("§e/skywars help §7- 显示此帮助信息");
        sender.sendMessage("§6================================");
        sender.sendMessage("");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            List<String> subs = Arrays.asList("box", "reload", "help");
            String input = args[0].toLowerCase();
            for (String s : subs) {
                if (s.startsWith(input)) {
                    completions.add(s);
                }
            }
        }

        return completions;
    }
}
