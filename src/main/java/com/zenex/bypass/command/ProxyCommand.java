package com.zenex.bypass.command;

import com.zenex.bypass.ZenexBypass;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ProxyCommand implements CommandExecutor {
    
    private final ZenexBypass plugin;
    
    public ProxyCommand(ZenexBypass plugin) {
        this.plugin = plugin;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("zenexbypass.admin")) {
            sender.sendMessage(plugin.getMessageManager().getMessage("no-permission"));
            return true;
        }
        
        if (args.length == 0) {
            sender.sendMessage("§c/proxy <start|stop|status>");
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "start":
                if (plugin.getProxyManager().isRunning()) {
                    sender.sendMessage(plugin.getMessageManager().getMessage("proxy-running"));
                    return true;
                }
                plugin.getProxyManager().startProxy();
                sender.sendMessage(plugin.getMessageManager().getMessage("proxy-start")
                    .replace("{port}", String.valueOf(plugin.getProxyManager().getPort())));
                break;
                
            case "stop":
                if (!plugin.getProxyManager().isRunning()) {
                    sender.sendMessage(plugin.getMessageManager().getMessage("proxy-stopped"));
                    return true;
                }
                plugin.getProxyManager().stopProxy();
                sender.sendMessage(plugin.getMessageManager().getMessage("proxy-stop"));
                break;
                
            case "status":
                sender.sendMessage(plugin.getProxyManager().isRunning() ? 
                    plugin.getMessageManager().getMessage("proxy-running") : 
                    plugin.getMessageManager().getMessage("proxy-stopped"));
                break;
                
            default:
                sender.sendMessage("§c/proxy <start|stop|status>");
        }
        return true;
    }
}
