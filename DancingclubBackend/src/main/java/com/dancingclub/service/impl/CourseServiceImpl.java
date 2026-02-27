package com.dancingclub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dancingclub.dto.CourseQueryDTO;
import com.dancingclub.dto.CreateCourseDTO;
import com.dancingclub.dto.UpdateCourseDTO;
import com.dancingclub.entity.Course;
import com.dancingclub.exception.ServiceException;
import com.dancingclub.mapper.CourseMapper;
import com.dancingclub.service.CourseService;
import com.dancingclub.vo.CourseVO;
import com.dancingclub.vo.PageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 课程Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseMapper courseMapper;

    @Override
    public PageVO<CourseVO> listCourses(CourseQueryDTO queryDTO) {
        // 构建查询条件
        LambdaQueryWrapper<Course> wrapper = new LambdaQueryWrapper<>();

        // 按日期查询
        if (queryDTO.getDate() != null) {
            wrapper.eq(Course::getCourseDate, queryDTO.getDate());
        }

        // 按舞蹈风格查询
        if (StringUtils.hasText(queryDTO.getStyle())) {
            wrapper.eq(Course::getDanceStyle, queryDTO.getStyle());
        }

        // 只查询未删除且未取消的课程
        wrapper.eq(Course::getDeleted, 0);
        wrapper.ne(Course::getStatus, "cancelled");

        // 按日期和时间排序
        wrapper.orderByAsc(Course::getCourseDate)
                .orderByAsc(Course::getStartTime);

        // 执行分页查询
        Page<Course> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        Page<Course> coursePage = courseMapper.selectPage(page, wrapper);

        // 转换为VO
        List<CourseVO> voList = coursePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        PageVO<CourseVO> result = new PageVO<>();
        result.setPageNum((int) coursePage.getCurrent());
        result.setPageSize((int) coursePage.getSize());
        result.setTotal(coursePage.getTotal());
        result.setPages((int) coursePage.getPages());
        result.setList(voList);

        return result;
    }

    @Override
    public CourseVO getCourseById(Long id) {
        Course course = courseMapper.selectById(id);
        if (course == null || course.getDeleted() == 1) {
            throw new ServiceException("课程不存在");
        }
        return convertToVO(course);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCourse(CreateCourseDTO createDTO, Long userId) {
        log.info("创建课程，名称: {}, 创建者: {}", createDTO.getName(), userId);

        // 验证时间
        if (createDTO.getEndTime().isBefore(createDTO.getStartTime())
                || createDTO.getEndTime().equals(createDTO.getStartTime())) {
            throw new ServiceException("结束时间必须晚于开始时间");
        }

        // 如果日期是今天，验证时间是否已过
        if (createDTO.getCourseDate().equals(LocalDate.now())
                && createDTO.getStartTime().isBefore(LocalTime.now())) {
            throw new ServiceException("课程开始时间不能早于当前时间");
        }

        Course course = new Course();
        BeanUtils.copyProperties(createDTO, course);
        course.setCreatedBy(userId);
        course.setBookedCount(0);
        course.setStatus("upcoming");

        courseMapper.insert(course);

        log.info("课程创建成功，ID: {}", course.getId());
        return course.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCourse(Long id, UpdateCourseDTO updateDTO) {
        log.info("更新课程，ID: {}", id);

        Course existingCourse = courseMapper.selectById(id);
        if (existingCourse == null || existingCourse.getDeleted() == 1) {
            throw new ServiceException("课程不存在");
        }

        // 如果课程已结束，不允许修改
        if ("ended".equals(existingCourse.getStatus())) {
            throw new ServiceException("已结束的课程不能修改");
        }

        Course course = new Course();
        course.setId(id);

        // 只复制非空字段
        if (StringUtils.hasText(updateDTO.getName())) {
            course.setName(updateDTO.getName());
        }
        if (StringUtils.hasText(updateDTO.getDanceStyle())) {
            course.setDanceStyle(updateDTO.getDanceStyle());
        }
        if (StringUtils.hasText(updateDTO.getInstructor())) {
            course.setInstructor(updateDTO.getInstructor());
        }
        if (StringUtils.hasText(updateDTO.getLocation())) {
            course.setLocation(updateDTO.getLocation());
        }
        if (updateDTO.getCourseDate() != null) {
            course.setCourseDate(updateDTO.getCourseDate());
        }
        if (updateDTO.getStartTime() != null) {
            course.setStartTime(updateDTO.getStartTime());
        }
        if (updateDTO.getEndTime() != null) {
            course.setEndTime(updateDTO.getEndTime());
        }
        if (updateDTO.getDuration() != null) {
            course.setDuration(updateDTO.getDuration());
        }
        if (updateDTO.getCapacity() != null) {
            // 检查容量是否小于已预约人数
            if (updateDTO.getCapacity() < existingCourse.getBookedCount()) {
                throw new ServiceException("容量不能小于已预约人数");
            }
            course.setCapacity(updateDTO.getCapacity());
        }
        if (StringUtils.hasText(updateDTO.getDescription())) {
            course.setDescription(updateDTO.getDescription());
        }
        if (StringUtils.hasText(updateDTO.getStatus())) {
            course.setStatus(updateDTO.getStatus());
        }

        courseMapper.updateById(course);
        log.info("课程更新成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCourse(Long id) {
        log.info("删除课程，ID: {}", id);

        Course course = courseMapper.selectById(id);
        if (course == null || course.getDeleted() == 1) {
            throw new ServiceException("课程不存在");
        }

        // 如果有预约记录，不能直接删除，改为取消状态
        if (course.getBookedCount() > 0) {
            course.setStatus("cancelled");
            courseMapper.updateById(course);
            log.info("课程已取消（有预约记录），ID: {}", id);
        } else {
            courseMapper.deleteById(id);
            log.info("课程删除成功，ID: {}", id);
        }
    }

    @Override
    public CourseVO checkCourseAvailable(Long courseId) {
        Course course = courseMapper.selectById(courseId);
        if (course == null || course.getDeleted() == 1) {
            throw new ServiceException("课程不存在");
        }

        if ("cancelled".equals(course.getStatus())) {
            throw new ServiceException("课程已取消");
        }

        if ("ended".equals(course.getStatus())) {
            throw new ServiceException("课程已结束");
        }

        // 检查是否已满
        if (course.getBookedCount() >= course.getCapacity()) {
            throw new ServiceException("课程已满员");
        }

        // 检查时间是否已过
        LocalDateTime courseStart = LocalDateTime.of(course.getCourseDate(), course.getStartTime());
        if (courseStart.isBefore(LocalDateTime.now())) {
            throw new ServiceException("课程已开始或已结束");
        }

        return convertToVO(course);
    }

    /**
     * 转换为VO
     */
    private CourseVO convertToVO(Course course) {
        CourseVO vo = new CourseVO();
        BeanUtils.copyProperties(course, vo);
        // 计算剩余名额
        vo.setRemainingCount(course.getCapacity() - course.getBookedCount());
        return vo;
    }
}
