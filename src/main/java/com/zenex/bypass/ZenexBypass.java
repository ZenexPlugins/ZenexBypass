package com.zenex.bypass;

import com.zenex.bypass.command.BypassCommand;
import com.zenex.bypass.command.ProxyCommand;
import com.zenex.bypass.manager.ProxyManager;
import com.zenex.bypass.network.ConnectionManager;
import com.zenex.bypass.utils.MessageManager;
import org.bukkit.plugin.java.JavaPlugin;

public class ZenexBypass extends JavaPlugin {
    
    private static ZenexBypass instance;
    private ProxyManager proxyManager;
    private ConnectionManager connectionManager;
    private MessageManager messageManager;
    
    @Override
    public void onEnable() {
        instance = this;
        
        printStartupArt();
        
        saveDefaultConfig();
        saveResource("messages.yml", false);
        
        messageManager = new MessageManager(this);
        proxyManager = new ProxyManager(this);
        connectionManager = new ConnectionManager(this);
        
        getCommand("bypass").setExecutor(new BypassCommand(this));
        getCommand("proxy").setExecutor(new ProxyCommand(this));
        
        // Автозапуск прокси
        if (getConfig().getBoolean("enabled", true)) {
            getServer().getScheduler().runTaskLater(this, () -> {
                proxyManager.startProxy();
            }, 20L);
        }
        
        getLogger().info("✅ ZenexBypass v" + getDescription().getVersion() + " enabled!");
        getLogger().info("🔓 Обход географических ограничений активен!");
    }
    
    @Override
    public void onDisable() {
        if (proxyManager != null) {
            proxyManager.stopProxy();
        }
        getLogger().info("ZenexBypass disabled!");
    }
    
    private void printStartupArt() {
        String[] art = {
            "§b╔══════════════════════════════════════════════════════════════════╗",
            "§b║                                                                  ║",
            "§b║   §6██████╗  ██████╗                                           §b║",
            "§b║   §6██╔══██╗██╔═══██╗                                          §b║",
            "§b║   §6██████╔╝██║   ██║                                          §b║",
            "§b║   §6██╔═══╝ ██║   ██║                                          §b║",
            "§b║   §6██║     ╚██████╔╝                                          §b║",
            "§b║   §6╚═╝      ╚═════╝                                           §b║",
            "§b║                                                                  ║",
            "§b║   §6§lZP §f§lZenexBypass §ev" + getDescription().getVersion() + "        §fBy §eZenexPlugins   §b║",
            "§b║   §7🔓 Обход географических ограничений                        §b║",
            "§b║                                                                  ║",
            "§b╚══════════════════════════════════════════════════════════════════╝"
        };
        
        for (String line : art) {
            getLogger().info(line.replace("§", ""));
        }
    }
    
    public static ZenexBypass getInstance() {
        return instance;
    }
    
    public ProxyManager getProxyManager() {
        return proxyManager;
    }
    
    public ConnectionManager getConnectionManager() {
        return connectionManager;
    }
    
    public MessageManager getMessageManager() {
        return messageManager;
    }
}
