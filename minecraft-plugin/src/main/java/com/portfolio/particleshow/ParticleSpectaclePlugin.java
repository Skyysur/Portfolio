package com.portfolio.particleshow;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class ParticleSpectaclePlugin extends JavaPlugin implements CommandExecutor, TabCompleter {
    private ParticleShowManager showManager;

    @Override
    public void onEnable() {
        showManager = new ParticleShowManager(this);
        var cmd = getCommand("spectacle");
        if (cmd == null) {
            getLogger().severe("Command spectacle is missing from plugin.yml");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        cmd.setExecutor(this);
        cmd.setTabCompleter(this);
    }

    @Override
    public void onDisable() {
        if (showManager != null) {
            showManager.stopAll();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can run this command.");
            return true;
        }

        if (!player.hasPermission("particlespectacle.use")) {
            player.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("list")) {
            String shows = List.of(ShowType.values()).stream()
                    .map(ShowType::label)
                    .collect(Collectors.joining(ChatColor.GRAY + ", " + ChatColor.AQUA, ChatColor.AQUA.toString(), ""));
            player.sendMessage(ChatColor.GOLD + "Particle shows: " + shows);
            player.sendMessage(ChatColor.YELLOW + "Use: /spectacle start <show>");
            return true;
        }

        if (args[0].equalsIgnoreCase("stop")) {
            showManager.stop(player.getUniqueId());
            player.sendMessage(ChatColor.RED + "Stopped your running show.");
            return true;
        }

        if (!args[0].equalsIgnoreCase("start") || args.length < 2) {
            player.sendMessage(ChatColor.RED + "Usage: /spectacle <list|start|stop> [show]");
            return true;
        }

        ShowType.parse(args[1]).ifPresentOrElse(type -> {
            showManager.start(player, type);
            player.sendMessage(ChatColor.LIGHT_PURPLE + "Launching " + type.label() + " show!");
        }, () -> player.sendMessage(ChatColor.RED + "Unknown show. Try /spectacle list"));

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(args[0], List.of("list", "start", "stop"));
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("start")) {
            return filter(args[1], List.of(ShowType.values()).stream().map(ShowType::label).toList());
        }
        return Collections.emptyList();
    }

    private List<String> filter(String token, List<String> values) {
        String lower = token.toLowerCase(Locale.ROOT);
        List<String> out = new ArrayList<>();
        for (String value : values) {
            if (value.startsWith(lower)) {
                out.add(value);
            }
        }
        return out;
    }
}
