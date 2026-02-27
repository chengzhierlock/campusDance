package com.dancingclub.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 预约信息VO
 */
@Data
@Schema(description = "预约信息")
public class BookingVO {

    @Schema(description = "预约ID")
    private Long id;

    @Schema(description = "预约编号")
    private String bookingNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "课程ID")
    private Long courseId;

    @Schema(description = "课程名称")
    private String courseName;

    @Schema(description = "舞蹈风格")
    private String danceStyle;

    @Schema(description = "授课老师")
    private String instructor;

    @Schema(description = "上课地点")
    private String location;

    @Schema(description = "课程日期")
    private String courseDate;

    @Schema(description = "开始时间")
    private String startTime;

    @Schema(description = "预约状态")
    private String status;

    @Schema(description = "预约时间")
    private LocalDateTime bookedAt;

    @Schema(description = "取消时间")
    private LocalDateTime cancelledAt;

    @Schema(description = "签到时间")
    private LocalDateTime attendedAt;

    @Schema(description = "评价内容")
    private String reviewContent;

    @Schema(description = "评分")
    private Integer reviewRating;

    @Schema(description = "评价时间")
    private LocalDateTime reviewedAt;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
