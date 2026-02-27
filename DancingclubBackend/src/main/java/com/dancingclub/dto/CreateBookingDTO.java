package com.dancingclub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建预约DTO
 */
@Data
@Schema(description = "创建预约请求参数")
public class CreateBookingDTO {

    @NotNull(message = "课程ID不能为空")
    @Schema(description = "课程ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long courseId;
}
