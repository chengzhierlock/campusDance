package com.dancingclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 创建课程DTO
 */
@Data
@Schema(description = "创建课程请求参数")
public class CreateCourseDTO {

    @NotBlank(message = "课程名称不能为空")
    @Size(max = 128, message = "课程名称长度不能超过128")
    @Schema(description = "课程名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "HipHop基础班")
    private String name;

    @NotBlank(message = "舞蹈风格不能为空")
    @Pattern(regexp = "^(hiphop|jazz|breaking|popping|locking|urban)$", message = "舞蹈风格必须是：hiphop, jazz, breaking, popping, locking, urban")
    @Schema(description = "舞蹈风格", requiredMode = Schema.RequiredMode.REQUIRED, example = "hiphop", allowableValues = {"hiphop", "jazz", "breaking", "popping", "locking", "urban"})
    private String danceStyle;

    @NotBlank(message = "授课老师不能为空")
    @Size(max = 64, message = "授课老师名称长度不能超过64")
    @Schema(description = "授课老师", requiredMode = Schema.RequiredMode.REQUIRED, example = "李老师")
    private String instructor;

    @NotBlank(message = "上课地点不能为空")
    @Size(max = 128, message = "上课地点长度不能超过128")
    @Schema(description = "上课地点", requiredMode = Schema.RequiredMode.REQUIRED, example = "体育馆舞蹈室A")
    private String location;

    @NotNull(message = "课程日期不能为空")
    @FutureOrPresent(message = "课程日期必须是今天或未来日期")
    @Schema(description = "课程日期", requiredMode = Schema.RequiredMode.REQUIRED, example = "2024-12-25")
    private LocalDate courseDate;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "18:00:00")
    private LocalTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间", requiredMode = Schema.RequiredMode.REQUIRED, example = "19:30:00")
    private LocalTime endTime;

    @Min(value = 30, message = "课程时长至少30分钟")
    @Max(value = 300, message = "课程时长不能超过300分钟")
    @Schema(description = "课程时长（分钟）", example = "90")
    private Integer duration = 90;

    @Min(value = 1, message = "容量至少为1")
    @Max(value = 100, message = "容量不能超过100")
    @Schema(description = "容量上限", example = "20")
    private Integer capacity = 20;

    @Size(max = 2000, message = "课程描述长度不能超过2000")
    @Schema(description = "课程描述", example = "本课程适合零基础学员，主要学习HipHop基本功...")
    private String description;
}
