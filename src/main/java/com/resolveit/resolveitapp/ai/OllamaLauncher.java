package com.resolveit.resolveitapp.ai;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Local development helper: starts "ollama serve" if nothing is listening. */
@Component
@ConditionalOnProperty(name = "ai.ollama.autostart", havingValue = "true")
public class OllamaLauncher implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(OllamaLauncher.class);

    private final String baseUrl;
    private Process started;

    public OllamaLauncher(@Value("${spring.ai.ollama.base-url:http://localhost:11434}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (reachable()) {
            log.info("Ollama is already running at {}", baseUrl);
            return;
        }
        try {
            log.info("Ollama is not running. Starting 'ollama serve'...");
            started = new ProcessBuilder("ollama", "serve")
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                    .start();
            for (int i = 0; i < 20; i++) {
                Thread.sleep(1000);
                if (reachable()) {
                    log.info("Ollama started");
                    return;
                }
            }
            log.warn("Ollama did not become ready within 20 seconds");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.warn("Could not start Ollama automatically ({}). Start it yourself.", e.getMessage());
        }
    }

    private boolean reachable() {
        try {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl)).timeout(Duration.ofSeconds(2)).GET().build();
            client.send(request, HttpResponse.BodyHandlers.discarding());
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    @PreDestroy
    public void stop() {
        if (started != null && started.isAlive()) {
            started.destroy();
        }
    }
}