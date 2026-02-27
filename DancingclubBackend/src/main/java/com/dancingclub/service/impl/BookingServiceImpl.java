package com.dancingclub.service.impl;

import com.dancingclub.dto.CreateBookingDTO;
import com.dancingclub.entity.Booking;
import com.dancingclub.entity.Course;
import com.dancingclub.exception.ServiceException;
import com.dancingclub.mapper.BookingMapper;
import com.dancingclub.mapper.CourseMapper;
import com.dancingclub.service.BookingService;
import com.dancingclub.service.CourseService;
import com.dancingclub.vo.BookingVO;
import com.dancingclub.vo.CourseVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 预约Service实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingMapper bookingMapper;
    private final CourseMapper courseMapper;
    private final CourseService courseService;

    @Override
    public List<BookingVO> getUserBookings(Long userId) {
        List<Booking> bookings = bookingMapper.selectListByUserId(userId);
        return bookings.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createBooking(CreateBookingDTO createDTO, Long userId) {
        log.info("创建预约，用户ID: {}, 课程ID: {}", userId, createDTO.getCourseId());

        // 检查课程是否可预约
        CourseVO courseVO = courseService.checkCourseAvailable(createDTO.getCourseId());

        // 检查用户是否已经预约过该课程
        Booking existingBooking = bookingMapper.selectByUserIdAndCourseId(userId, createDTO.getCourseId());
        if (existingBooking != null) {
            throw new ServiceException("您已经预约过该课程");
        }

        // 生成预约编号
        String bookingNo = generateBookingNo();

        // 创建预约
        Booking booking = new Booking();
        booking.setBookingNo(bookingNo);
        booking.setUserId(userId);
        booking.setCourseId(createDTO.getCourseId());
        booking.setStatus("upcoming");

        bookingMapper.insert(booking);

        // 增加课程已预约人数
        courseMapper.increaseBookedCount(createDTO.getCourseId(), 1);

        log.info("预约创建成功，预约ID: {}, 预约编号: {}", booking.getId(), bookingNo);
        return booking.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelBooking(Long bookingId, Long userId) {
        log.info("取消预约，预约ID: {}, 用户ID: {}", bookingId, userId);

        Booking booking = bookingMapper.selectById(bookingId);
        if (booking == null || booking.getDeleted() == 1) {
            throw new ServiceException("预约不存在");
        }

        // 检查是否是当前用户的预约
        if (!booking.getUserId().equals(userId)) {
            throw new ServiceException("无权操作此预约");
        }

        // 检查预约状态
        if ("cancelled".equals(booking.getStatus())) {
            throw new ServiceException("预约已取消");
        }

        if ("completed".equals(booking.getStatus())) {
            throw new ServiceException("已完成的课程不能取消");
        }

        // 检查课程是否已经开始
        Course course = courseMapper.selectById(booking.getCourseId());
        if (course != null) {
            LocalDateTime courseStart = LocalDateTime.of(course.getCourseDate(), course.getStartTime());
            if (courseStart.isBefore(LocalDateTime.now())) {
                throw new ServiceException("课程已开始，不能取消");
            }
        }

        // 更新预约状态
        booking.setStatus("cancelled");
        booking.setCancelledAt(LocalDateTime.now());
        bookingMapper.updateById(booking);

        // 减少课程已预约人数
        courseMapper.decreaseBookedCount(booking.getCourseId(), 1);

        log.info("预约取消成功，预约ID: {}", bookingId);
    }

    /**
     * 生成预约编号
     * 格式：BK + 年月日 + 6位随机数
     */
    private String generateBookingNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomStr = String.format("%06d", (int) (Math.random() * 1000000));
        return "BK" + dateStr + randomStr;
    }

    /**
     * 转换为VO
     */
    private BookingVO convertToVO(Booking booking) {
        BookingVO vo = new BookingVO();
        BeanUtils.copyProperties(booking, vo);

        // 查询课程信息并填充
        Course course = courseMapper.selectById(booking.getCourseId());
        if (course != null) {
            vo.setCourseName(course.getName());
            vo.setDanceStyle(course.getDanceStyle());
            vo.setInstructor(course.getInstructor());
            vo.setLocation(course.getLocation());
            if (course.getCourseDate() != null) {
                vo.setCourseDate(course.getCourseDate().toString());
            }
            if (course.getStartTime() != null) {
                vo.setStartTime(course.getStartTime().toString());
            }
        }

        return vo;
    }
}
