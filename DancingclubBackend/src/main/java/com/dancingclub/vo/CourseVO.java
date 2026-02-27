package com.dancingclub.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 课程信息VO
 */
@Data
@Schema(description = "课程信息")
public class CourseVO {

    @Schema(description = "课程ID")
    private Long id;

    @Schema(description = "课程名称")
    private String name;

    @Schema(description = "舞蹈风格")
    private String danceStyle;

    @Schema(description = "授课老师")
    private String instructor;

    @Schema(description = "上课地点")
    private String location;

    @Schema(description = "课程日期")
    private LocalDate courseDate;

    @Schema(description = "开始时间")
    private LocalTime startTime;

    @Schema(description = "结束时间")
    private LocalTime endTime;

    @Schema(description = "课程时长（分钟）")
    private Integer duration;

    @Schema(description = "容量上限")
    private Integer capacity;

    @Schema(description = "已预约人数")
    private Integer bookedCount;

    @Schema(description = "剩余名额")
    private Integer remainingCount;

    @Schema(description = "课程状态")
    private String status;

    @Schema(description = "课程描述")
    private String description;

    @Schema(description = "创建者ID")
    private Long createdBy;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
