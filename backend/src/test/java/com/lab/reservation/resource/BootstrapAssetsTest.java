package com.lab.reservation.resource;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Bootstrap assets regression tests")
class BootstrapAssetsTest {

    @Test
    @DisplayName("bootstrap assets include user review record table setup")
    void bootstrapAssetsIncludeUserReviewRecordTableSetup() throws Exception {
        String schemaSql = Files.readString(
                Path.of("src", "main", "resources", "schema.sql"),
                StandardCharsets.UTF_8
        );
        String startScript = Files.readString(
                Path.of("..", "start.ps1"),
                StandardCharsets.UTF_8
        );

        assertAll(
                () -> assertTrue(
                        schemaSql.contains("CREATE TABLE IF NOT EXISTS user_review_record"),
                        "schema.sql must create user_review_record"
                ),
                () -> assertTrue(
                        startScript.contains("2026-02-25-create-user-review-record.sql"),
                        "start.ps1 must apply the user review record migration for existing databases"
                )
        );
    }

    @Test
    @DisplayName("start script dynamically selects and prints frontend dev server port")
    void startScriptSelectsFrontendPortDynamically() throws Exception {
        String startScript = Files.readString(
                Path.of("..", "start.ps1"),
                StandardCharsets.UTF_8
        );

        assertAll(
                () -> assertTrue(
                        startScript.contains("$FrontendPortStart"),
                        "start.ps1 must define a frontend port range"
                ),
                () -> assertTrue(
                        startScript.contains("$frontendPort = Find-FreePort"),
                        "start.ps1 must select a free frontend port"
                ),
                () -> assertTrue(
                        startScript.contains("npm run dev -- --host localhost --port $frontendPort --strictPort"),
                        "start.ps1 must launch vite on the selected frontend port"
                ),
                () -> assertTrue(
                        startScript.contains("http://localhost:${frontendPort}"),
                        "start.ps1 must print the dynamic frontend URL"
                )
        );
    }

    @Test
    @DisplayName("development frontend API base uses vite proxy for dynamic dev ports")
    void developmentFrontendApiBaseUsesViteProxy() throws Exception {
        String frontendDevEnv = Files.readString(
                Path.of("..", "frontend", ".env.development"),
                StandardCharsets.UTF_8
        );
        String viteConfig = Files.readString(
                Path.of("..", "frontend", "vite.config.ts"),
                StandardCharsets.UTF_8
        );
        String startScript = Files.readString(
                Path.of("..", "start.ps1"),
                StandardCharsets.UTF_8
        );

        assertAll(
                () -> assertTrue(
                        frontendDevEnv.contains("VITE_API_BASE_URL=/api"),
                        "frontend/.env.development must route API calls through the Vite proxy"
                ),
                () -> assertTrue(
                        viteConfig.contains("const backendPort = process.env.VITE_BACKEND_PORT || '8080'"),
                        "vite.config.ts must read the backend port from VITE_BACKEND_PORT"
                ),
                () -> assertTrue(
                        viteConfig.contains("ws: true"),
                        "vite.config.ts must proxy WebSocket traffic when API calls go through /api"
                ),
                () -> assertTrue(
                        startScript.contains("$env:VITE_BACKEND_PORT = $backendPort"),
                        "start.ps1 must expose the selected backend port to the frontend dev server"
                )
        );
    }

    @Test
    @DisplayName("start script forwards dynamic frontend origin to backend CORS config")
    void startScriptForwardsDynamicFrontendOriginToBackendCorsConfig() throws Exception {
        String applicationConfig = Files.readString(
                Path.of("src", "main", "resources", "application.yml"),
                StandardCharsets.UTF_8
        );
        String webMvcConfig = Files.readString(
                Path.of("src", "main", "java", "com", "lab", "reservation", "config", "WebMvcConfig.java"),
                StandardCharsets.UTF_8
        );
        String notificationWebSocketConfig = Files.readString(
                Path.of("src", "main", "java", "com", "lab", "reservation", "config", "NotificationWebSocketConfig.java"),
                StandardCharsets.UTF_8
        );
        String startScript = Files.readString(
                Path.of("..", "start.ps1"),
                StandardCharsets.UTF_8
        );

        assertAll(
                () -> assertTrue(
                        applicationConfig.contains("${CORS_ORIGINS:http://localhost:5173}"),
                        "application.yml must allow CORS origins to be overridden by CORS_ORIGINS"
                ),
                () -> assertTrue(
                        webMvcConfig.contains("${cors.allowed-origins:http://localhost:5173}"),
                        "WebMvcConfig must read the overridable cors.allowed-origins property"
                ),
                () -> assertTrue(
                        notificationWebSocketConfig.contains("${cors.allowed-origins:http://localhost:5173}"),
                        "NotificationWebSocketConfig must read the overridable cors.allowed-origins property"
                ),
                () -> assertTrue(
                        startScript.contains("$env:CORS_ORIGINS"),
                        "start.ps1 must expose the selected frontend origin to backend CORS config"
                )
        );
    }
}
