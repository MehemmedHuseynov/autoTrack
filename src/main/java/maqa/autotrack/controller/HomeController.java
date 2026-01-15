package maqa.autotrack.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.Map;

@RestController
public class HomeController {


    @Value("${server.port}")
    private String serverPort;


    @Value("${app.server.url}")
    private String serverUrl;


    @GetMapping("/")
    public Map<String, Object> home() {
        Map<String, Object> response = new HashMap<>();

        try {
            String hostAddress = InetAddress.getLocalHost().getHostAddress();
            String hostName = InetAddress.getLocalHost().getHostName();

            response.put("application", "autoTrack API");
            response.put("version", "1.0.0");
            response.put("status", "running");
            response.put("message", "Backend xarici cihazlardan erisime aciqdir");

            Map<String, String> network = new HashMap<>();
            network.put("hostName", hostName);
            network.put("localIP", hostAddress);
            network.put("port", serverPort);
            network.put("serverUrl", serverUrl);
            response.put("network", network);


            Map<String, String> urls = new HashMap<>();
            urls.put("swagger", serverUrl + "/swagger-ui.html");
            urls.put("apiDocs", serverUrl + "/api-docs");
            urls.put("health", serverUrl + "/health");
            response.put("urls", urls);


            Map<String, String> endpoints = new HashMap<>();
            endpoints.put("auth", "/api/auth/*");
            endpoints.put("cars", "/api/cars/*");
            response.put("endpoints", endpoints);


            response.put("cors", "enabled");
            response.put("note", "Frontend ferqli cihazlardan qosula biler");

        } catch (UnknownHostException e) {
            response.put("error", "Network melumatlari alinmadi");
        }

        return response;
    }


    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("timestamp", System.currentTimeMillis());

        try {
            String hostAddress = InetAddress.getLocalHost().getHostAddress();
            response.put("ip", hostAddress);
        } catch (UnknownHostException e) {
            response.put("ip", "unknown");
        }

        return response;
    }
}
