package co.edu.eci.arep.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/proxy")
public class ProxyController {

    private static final Logger LOGGER = Logger.getLogger(ProxyController.class.getName());

    // Retrieve math service URLs from environment variables, fallback to defaults
    private String getService1Url() {
        String envUrl = System.getenv("MATH_SERVICE_1_URL");
        return (envUrl != null && !envUrl.isEmpty()) ? envUrl : "http://localhost:35001";
    }

    private String getService2Url() {
        String envUrl = System.getenv("MATH_SERVICE_2_URL");
        return (envUrl != null && !envUrl.isEmpty()) ? envUrl : "http://localhost:35002";
    }

    @GetMapping("/sin")
    public ResponseEntity<String> sin(@RequestParam("value") double value) {
        return routeRequest("sin", "value=" + value);
    }

    @GetMapping("/cos")
    public ResponseEntity<String> cos(@RequestParam("value") double value) {
        return routeRequest("cos", "value=" + value);
    }

    @GetMapping("/factorial")
    public ResponseEntity<String> factorial(@RequestParam("value") int value) {
        return routeRequest("factorial", "value=" + value);
    }

    @GetMapping("/fibonacci")
    public ResponseEntity<String> fibonacci(@RequestParam("value") int value) {
        return routeRequest("fibonacci", "value=" + value);
    }

    private ResponseEntity<String> routeRequest(String operation, String queryParams) {
        String service1 = getService1Url();
        String service2 = getService2Url();
        String path = "/math/" + operation + "?" + queryParams;

        // Active-Passive algorithm: Try service 1 (Active) first
        LOGGER.info("Active-Passive: Attempting primary service (Active) at " + service1);
        try {
            String response = executeGet(service1 + path);
            LOGGER.info("Active-Passive: Successfully received response from primary service.");
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Active-Passive: Primary service failed or unreachable (" + e.getMessage() + "). Falling back to secondary service (Passive) at " + service2, e);
            
            // Try service 2 (Passive/Failover)
            try {
                String response = executeGet(service2 + path);
                LOGGER.info("Active-Passive: Successfully received response from secondary service.");
                return ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(response);
            } catch (IOException ex) {
                LOGGER.log(Level.SEVERE, "Active-Passive: Both primary and secondary services are unreachable.", ex);
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"error\": \"Service Unavailable\", \"message\": \"Both mathematical backend instances are unreachable.\"}");
            }
        }
    }

    private String executeGet(String targetUrl) throws IOException {
        URL obj = new URL(targetUrl);
        HttpURLConnection con = (HttpURLConnection) obj.openConnection();
        con.setRequestMethod("GET");
        con.setRequestProperty("User-Agent", "Mozilla/5.0");
        con.setConnectTimeout(2000); // 2 seconds connect timeout
        con.setReadTimeout(2000);    // 2 seconds read timeout

        int responseCode = con.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                String inputLine;
                StringBuilder response = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                return response.toString();
            }
        } else {
            throw new IOException("HTTP response code: " + responseCode);
        }
    }
}
