package com.zenex.bypass.manager;

import com.zenex.bypass.ZenexBypass;
import java.io.*;
import java.net.*;

public class ProxyManager {
    
    private final ZenexBypass plugin;
    private ServerSocket serverSocket;
    private boolean running = false;
    private int port;
    
    public ProxyManager(ZenexBypass plugin) {
        this.plugin = plugin;
        this.port = plugin.getConfig().getInt("proxy.port", 25566);
    }
    
    public void startProxy() {
        try {
            serverSocket = new ServerSocket(port);
            running = true;
            plugin.getLogger().info("✅ Прокси сервер запущен на порту " + port);
            
            // Запускаем поток для принятия соединений
            new Thread(() -> {
                while (running) {
                    try {
                        Socket clientSocket = serverSocket.accept();
                        new Thread(() -> handleClient(clientSocket)).start();
                    } catch (IOException e) {
                        if (running) {
                            plugin.getLogger().severe("Ошибка принятия соединения: " + e.getMessage());
                        }
                    }
                }
            }).start();
            
        } catch (IOException e) {
            plugin.getLogger().severe("❌ Не удалось запустить прокси: " + e.getMessage());
        }
    }
    
    private void handleClient(Socket clientSocket) {
        try {
            // Получаем IP клиента
            String clientIP = clientSocket.getInetAddress().getHostAddress();
            plugin.getLogger().info("Новое соединение от: " + clientIP);
            
            // Проверка разрешённых IP
            if (!isAllowed(clientIP)) {
                clientSocket.close();
                plugin.getLogger().warning("❌ IP " + clientIP + " заблокирован");
                return;
            }
            
            // Подключаемся к целевому серверу
            String targetHost = plugin.getConfig().getString("proxy.relay-host", "localhost");
            int targetPort = plugin.getConfig().getInt("proxy.relay-port", 25565);
            
            Socket targetSocket = new Socket();
            targetSocket.connect(new InetSocketAddress(targetHost, targetPort), 
                plugin.getConfig().getInt("proxy.timeout", 10000));
            
            // Создаём потоки для передачи данных
            Thread clientToTarget = new Thread(() -> forwardData(clientSocket, targetSocket));
            Thread targetToClient = new Thread(() -> forwardData(targetSocket, clientSocket));
            
            clientToTarget.start();
            targetToClient.start();
            
            // Ждём завершения
            clientToTarget.join();
            targetToClient.join();
            
        } catch (Exception e) {
            plugin.getLogger().warning("Ошибка обработки клиента: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException ignored) {}
        }
    }
    
    private void forwardData(Socket from, Socket to) {
        try {
            byte[] buffer = new byte[4096];
            int bytesRead;
            InputStream in = from.getInputStream();
            OutputStream out = to.getOutputStream();
            
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
                out.flush();
            }
        } catch (IOException ignored) {}
    }
    
    private boolean isAllowed(String ip) {
        // Проверка по списку разрешённых IP
        for (String allowed : plugin.getConfig().getStringList("connection.allowed-ips")) {
            if (allowed.equals("0.0.0.0") || allowed.equals(ip)) {
                return true;
            }
        }
        return false;
    }
    
    public void stopProxy() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
            plugin.getLogger().info("Прокси сервер остановлен");
        } catch (IOException e) {
            plugin.getLogger().severe("Ошибка остановки прокси: " + e.getMessage());
        }
    }
    
    public boolean isRunning() {
        return running;
    }
    
    public int getPort() {
        return port;
    }
}
