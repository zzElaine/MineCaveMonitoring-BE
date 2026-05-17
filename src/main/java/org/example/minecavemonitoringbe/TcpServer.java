package org.example.minecavemonitoringbe;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import jakarta.annotation.PostConstruct;
import java.io.*;
import java.net.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.example.minecavemonitoringbe.service.DataService;

@Component
public class TcpServer {

    @Autowired
    private DataService dataService;

    @PostConstruct
    public void start() {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(8083)) {
                System.out.println("TCP Server started on port 8083");
                while (true) {
                    Socket socket = serverSocket.accept();
                    System.out.println("ESP8266 connected: " + socket.getInetAddress());
                    new Thread(() -> handleClient(socket)).start();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void handleClient(Socket socket) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                System.out.println("Received: " + line);
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode json = mapper.readTree(line);

                    String dev = json.get("dev").asText();
                    Double temp = json.has("temp") ? json.get("temp").asDouble() : null;
                    Double humi = json.has("humi") ? json.get("humi").asDouble() : null;
                    Integer smoke = json.has("smoke") ? json.get("smoke").asInt() : null;
                    Integer light = json.has("light") ? json.get("light").asInt() : null;

                    // 调用保存方法
                    dataService.saveData(dev, temp, humi, smoke, light);
                    System.out.println("Data saved: " + dev);
                } catch (Exception e) {
                    System.out.println("Parse error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}