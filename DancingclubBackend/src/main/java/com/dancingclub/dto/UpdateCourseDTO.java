package com.dancingclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 更新课程DTO
 */
@Data
@Schema(description = "更新课程请求参数")
public class UpdateCourseDTO {

    @Size(max = 128, message = "课程名称长度不能超过128")
    @Schema(description = "课程名称", example = "HipHop进阶班")
    private String name;

    @Pattern(regexp = "^(hiphop|jazz|breaking|popping|locking|urban)$", message = "舞蹈风格必须是：hiphop, jazz, breaking, popping, locking, urban")
    @Schema(description = "舞蹈风格", example = "hiphop", allowableValues = {"hiphop", "jazz", "breaking", "popping", "locking", "urban"})
    private String danceStyle;

    @Size(max = 64, message = "授课老师名称长度不能超过64")
    @Schema(description = "授课老师", example = "王老师")
    private String instructor;

    @Size(max = 128, message = "上课地点长度不能超过128")
    @Schema(description = "上课地点", example = "体育馆舞蹈室B")
    private String location;

    @FutureOrPresent(message = "课程日期必须是今天或未来日期")
    @Schema(description = "课程日期", example = "2024-12-26")
    private LocalDate courseDate;

    @Schema(description = "开始时间", example = "19:00:00")
    private LocalTime startTime;

    @Schema(description = "结束时间", example = "20:30:00")
    private LocalTime endTime;

    @Min(value = 30, message = "课程时长至少30分钟")
    @Max(value = 300, message = "课程时长不能超过300分钟")
    @Schema(description = "课程时长（分钟）", example = "90")
    private Integer duration;

    @Min(value = 1, message = "容量至少为1")
    @Max(value = 100, message = "容量不能超过100")
    @Schema(description = "容量上限", example = "25")
    private Integer capacity;

    @Size(max = 2000, message = "课程描述长度不能超过2000")
    @Schema(description = "课程描述", example = "本课程适合有基础的学员...")
    private String description;

    @Pattern(regexp = "^(upcoming|ongoing|ended|cancelled)$", message = "状态必须是：upcoming, ongoing, ended, cancelled")
    @Schema(description = "课程状态", example = "upcoming", allowableValues = {"upcoming", "ongoing", "ended", "cancelled"})
    private String status;
}
