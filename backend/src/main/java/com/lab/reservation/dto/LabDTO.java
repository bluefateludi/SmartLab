package com.lab.reservation.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class LabDTO {

    @Data
    public static class CreateRequest {
        @NotBlank
        private String name;
        @NotBlank
        private String location;
        @NotBlank
        private String building;
        @NotNull
        private Integer floor;
        @NotBlank
        private String roomNumber;
        @NotNull
        private Long managerId;
        @NotNull
        private Integer capacity;
        @NotBlank
        private String openTime;
        @NotBlank
        private String closeTime;
        private String description;
    }
}
