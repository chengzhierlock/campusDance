package com.dancingclub.controller;

import com.dancingclub.common.Result;
import com.dancingclub.dto.CreateBookingDTO;
import com.dancingclub.service.BookingService;
import com.dancingclub.util.UserContext;
import com.dancingclub.vo.BookingVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 预约控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@Tag(name = "预约管理", description = "课程预约相关接口")
public class BookingController {

    private final BookingService bookingService;

    /**
     * 获取当前用户的预约列表
     *
     * @return 预约列表
     */
    @GetMapping
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "获取我的预约列表", description = "获取当前登录用户的所有预约记录")
    public Result<List<BookingVO>> getMyBookings() {
        Long userId = UserContext.getCurrentUserId();
        log.info("获取用户预约列表，用户ID: {}", userId);
        List<BookingVO> bookings = bookingService.getUserBookings(userId);
        return Result.success(bookings);
    }

    /**
     * 创建预约
     *
     * @param createDTO 创建参数
     * @return 预约ID
     */
    @PostMapping
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "创建预约", description = "预约指定课程（需要登录）")
    public Result<Long> createBooking(@Valid @RequestBody CreateBookingDTO createDTO) {
        Long userId = UserContext.getCurrentUserId();
        log.info("创建预约，用户ID: {}, 课程ID: {}", userId, createDTO.getCourseId());
        Long bookingId = bookingService.createBooking(createDTO, userId);
        return Result.success(bookingId);
    }

    /**
     * 取消预约
     *
     * @param id 预约ID
     * @return 结果
     */
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "取消预约", description = "取消指定预约（需要登录）")
    public Result<Void> cancelBooking(
            @Parameter(description = "预约ID", required = true) @PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        log.info("取消预约，预约ID: {}, 用户ID: {}", id, userId);
        bookingService.cancelBooking(id, userId);
        return Result.success();
    }
}
