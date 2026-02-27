package com.dancingclub.controller;

import com.dancingclub.common.Result;
import com.dancingclub.dto.CourseQueryDTO;
import com.dancingclub.dto.CreateCourseDTO;
import com.dancingclub.dto.UpdateCourseDTO;
import com.dancingclub.exception.ServiceException;
import com.dancingclub.service.CourseService;
import com.dancingclub.util.UserContext;
import com.dancingclub.vo.CourseVO;
import com.dancingclub.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 课程控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "课程管理", description = "课程相关接口")
public class CourseController {

    private final CourseService courseService;

    /**
     * 获取课程列表
     *
     * @param queryDTO 查询参数
     * @return 课程列表
     */
    @GetMapping
    @Operation(summary = "获取课程列表", description = "支持按日期和舞蹈风格筛选，分页返回")
    public Result<PageVO<CourseVO>> listCourses(@Valid CourseQueryDTO queryDTO) {
        log.info("获取课程列表，参数: {}", queryDTO);
        PageVO<CourseVO> pageVO = courseService.listCourses(queryDTO);
        return Result.success(pageVO);
    }

    /**
     * 根据ID查询课程
     *
     * @param id 课程ID
     * @return 课程信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取课程详情", description = "根据课程ID获取详细信息")
    public Result<CourseVO> getCourseById(
            @Parameter(description = "课程ID", required = true) @PathVariable Long id) {
        log.info("获取课程详情，ID: {}", id);
        CourseVO courseVO = courseService.getCourseById(id);
        return Result.success(courseVO);
    }

    /**
     * 检查管理员权限
     */
    private void checkAdminPermission() {
        String role = UserContext.getCurrentRole();
        log.info("当前用户角色: {}", role);
        if (role == null || !role.equalsIgnoreCase("admin")) {
            throw new ServiceException(403, "无权访问，需要管理员权限");
        }
    }

    /**
     * 创建课程（管理员权限）
     *
     * @param createDTO 创建参数
     * @return 课程ID
     */
    @PostMapping
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "创建课程", description = "创建新课程（需要管理员权限）")
    public Result<Long> createCourse(@Valid @RequestBody CreateCourseDTO createDTO) {
        checkAdminPermission();
        Long userId = UserContext.getCurrentUserId();
        log.info("创建课程，用户ID: {}", userId);
        Long courseId = courseService.createCourse(createDTO, userId);
        return Result.success(courseId);
    }

    /**
     * 更新课程（管理员权限）
     *
     * @param id        课程ID
     * @param updateDTO 更新参数
     * @return 结果
     */
    @PutMapping("/{id}")
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "更新课程", description = "更新课程信息（需要管理员权限）")
    public Result<Void> updateCourse(
            @Parameter(description = "课程ID", required = true) @PathVariable Long id,
            @Valid @RequestBody UpdateCourseDTO updateDTO) {
        checkAdminPermission();
        log.info("更新课程，ID: {}", id);
        courseService.updateCourse(id, updateDTO);
        return Result.success();
    }

    /**
     * 删除课程（管理员权限）
     *
     * @param id 课程ID
     * @return 结果
     */
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "Authorization")
    @Operation(summary = "删除课程", description = "删除课程（需要管理员权限）")
    public Result<Void> deleteCourse(
            @Parameter(description = "课程ID", required = true) @PathVariable Long id) {
        checkAdminPermission();
        log.info("删除课程，ID: {}", id);
        courseService.deleteCourse(id);
        return Result.success();
    }
}
