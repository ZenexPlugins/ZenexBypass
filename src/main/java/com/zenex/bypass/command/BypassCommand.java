package com.zenex.bypass.command;

import com.zenex.bypass.ZenexBypass;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BypassCommand implements CommandExecutor {
    
    private final ZenexBypass plugin;
    
    public BypassCommand(ZenexBypass plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cТолько для игроков!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (args.length == 0) {
            sendHelp(player);
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "connect":
                if (args.length < 2) {
                    player.sendMessage("§c/bypass connect <host> [port]");
                    return true;
                }
                String host = args[1];
                int port = args.length > 2 ? Integer.parseInt(args[2]) : 25565;
                plugin.getConnectionManager().connectToServer(player, host, port);
                break;
                
            case "status":
                showStatus(player);
                break;
                
            case "reload":
                if (!sender.hasPermission("zenexbypass.admin")) {
                    sender.sendMessage(plugin.getMessageManager().getMessage("no-permission"));
                    return true;
                }
                plugin.reloadConfig();
                plugin.getMessageManager().reload();
                sender.sendMessage(plugin.getMessageManager().getMessage("reload"));
                break;
                
            default:
                sendHelp(player);
        }
        return true;
    }
    
    private void showStatus(Player player) {
        String status = plugin.getMessageManager().getMessage("status-title") + "\n" +
            plugin.getMessageManager().getMessage("status-mode")
                .replace("{mode}", plugin.getConfig().getString("proxy.mode", "RELAY")) + "\n" +
            plugin.getMessageManager().getMessage("status-ip")
                .replace("{ip}", player.getAddress().getAddress().getHostAddress()) + "\n" +
            plugin.getMessageManager().getMessage("status-proxy")
                .replace("{proxy}", plugin.getProxyManager().isRunning() ? "§aЗапущен" : "§cОстановлен");
        
        for (String line : status.split("\n")) {
            player.sendMessage(line);
        }
    }
    
    private void sendHelp(Player player) {
        player.sendMessage("§6=== ZenexBypass Help ===");
        player.sendMessage("§e/bypass connect <host> [port] §7- Подключиться к серверу");
        player.sendMessage("§e/bypass status §7- Статус подключения");
        player.sendMessage("§e/bypass reload §7- Перезагрузить конфиг");
    }
}
