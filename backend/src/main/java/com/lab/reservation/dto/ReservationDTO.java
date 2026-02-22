package com.lab.reservation.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class ReservationDTO {

    @Data
    public static class CreateRequest {
        @NotNull
        private Long equipmentId;
        @NotBlank
        private String date;
        @NotBlank
        private String startTime;
        @NotBlank
        private String endTime;
        @NotBlank
        private String purpose;
        @NotNull
        private Integer participants;
        private String remark;
    }

    @Data
    public static class QueryRequest {
        private Long equipmentId;
        private Long userId;
        private String status;
        private String dateFrom;
        private String dateTo;
        private int page = 1;
        private int size = 10;
    }
}
