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
}
