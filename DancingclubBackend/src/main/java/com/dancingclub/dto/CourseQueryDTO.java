package com.dancingclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

/**
 * 课程查询DTO
 */
@Data
@Schema(description = "课程查询参数")
public class CourseQueryDTO {

    @Schema(description = "课程日期", example = "2024-12-25")
    private LocalDate date;

    @Pattern(regexp = "^(hiphop|jazz|breaking|popping|locking|urban)$", message = "舞蹈风格必须是：hiphop, jazz, breaking, popping, locking, urban")
    @Schema(description = "舞蹈风格", example = "hiphop", allowableValues = {"hiphop", "jazz", "breaking", "popping", "locking", "urban"})
    private String style;

    @Schema(description = "页码", example = "1")
    private Integer pageNum = 1;

    @Schema(description = "每页大小", example = "10")
    private Integer pageSize = 10;
}
