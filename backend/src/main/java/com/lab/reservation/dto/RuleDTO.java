package com.lab.reservation.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class RuleDTO {

    @Data
    public static class CreateRequest {
        @NotBlank
        private String name;
        private Long equipmentId;
        private Long labId;
        @NotBlank
        private String targetRole;
        @NotNull
        private Integer maxDuration;
        @NotNull
        private Integer maxAdvanceDays;
        @NotNull
        private Integer minCancelHours;
        @NotNull
        private Integer maxActiveReservations;
        @NotNull
        private Integer priority;
        @NotNull
        private Integer minCreditScore;
    }

    @Data
    public static class ToggleRequest {
        private Boolean enabled;
    }
}
