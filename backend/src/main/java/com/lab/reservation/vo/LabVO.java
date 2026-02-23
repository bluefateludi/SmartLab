package com.lab.reservation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "实验室信息")
public class LabVO {
    @Schema(description = "实验室ID", example = "1")
    private Long id;
    @Schema(description = "实验室名称", example = "物理实验室A")
    private String name;
    @Schema(description = "位置", example = "理工楼3层301室")
    private String location;
    @Schema(description = "楼栋", example = "理工楼")
    private String building;
    @Schema(description = "楼层", example = "3")
    private Integer floor;
    @Schema(description = "房间号", example = "301")
    private String roomNumber;
    @Schema(description = "管理员姓名", example = "李老师")
    private String manager;
    @Schema(description = "管理员ID", example = "1")
    private Long managerId;
    @Schema(description = "容纳人数", example = "30")
    private Integer capacity;
    @Schema(description = "开放时间", example = "08:00")
    private String openTime;
    @Schema(description = "关闭时间", example = "22:00")
    private String closeTime;
    @Schema(description = "实验室描述")
    private String description;
    @Schema(description = "实验室图片URL")
    private String image;
    @Schema(description = "实验室状态(open/closed/maintenance)", example = "open")
    private String status;
    @Schema(description = "设备数量", example = "15")
    private Integer equipmentCount;
    @Schema(description = "创建时间", example = "2026-01-01 00:00:00")
    private String createdAt;
}
