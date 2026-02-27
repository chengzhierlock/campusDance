package com.dancingclub.service;

import com.dancingclub.dto.CourseQueryDTO;
import com.dancingclub.dto.CreateCourseDTO;
import com.dancingclub.dto.UpdateCourseDTO;
import com.dancingclub.vo.CourseVO;
import com.dancingclub.vo.PageVO;

/**
 * 课程Service接口
 */
public interface CourseService {

    /**
     * 分页查询课程列表
     *
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageVO<CourseVO> listCourses(CourseQueryDTO queryDTO);

    /**
     * 根据ID查询课程
     *
     * @param id 课程ID
     * @return 课程信息
     */
    CourseVO getCourseById(Long id);

    /**
     * 创建课程
     *
     * @param createDTO 创建参数
     * @param userId    创建者ID
     * @return 课程ID
     */
    Long createCourse(CreateCourseDTO createDTO, Long userId);

    /**
     * 更新课程
     *
     * @param id        课程ID
     * @param updateDTO 更新参数
     */
    void updateCourse(Long id, UpdateCourseDTO updateDTO);

    /**
     * 删除课程
     *
     * @param id 课程ID
     */
    void deleteCourse(Long id);

    /**
     * 检查课程是否存在且可预约
     *
     * @param courseId 课程ID
     * @return 课程信息
     */
    CourseVO checkCourseAvailable(Long courseId);
}
