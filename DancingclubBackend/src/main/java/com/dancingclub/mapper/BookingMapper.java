package com.dancingclub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dancingclub.entity.Booking;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 预约Mapper接口
 */
@Mapper
public interface BookingMapper extends BaseMapper<Booking> {

    /**
     * 根据预约编号查询
     *
     * @param bookingNo 预约编号
     * @return 预约信息
     */
    @Select("SELECT * FROM bookings WHERE booking_no = #{bookingNo} AND deleted = 0")
    Booking selectByBookingNo(@Param("bookingNo") String bookingNo);

    /**
     * 查询用户的预约列表（包含课程信息）
     *
     * @param userId 用户ID
     * @return 预约列表
     */
    @Select("SELECT b.*, c.name as course_name, c.dance_style, c.instructor, c.location, " +
            "c.course_date, c.start_time " +
            "FROM bookings b " +
            "LEFT JOIN courses c ON b.course_id = c.id " +
            "WHERE b.user_id = #{userId} AND b.deleted = 0 " +
            "ORDER BY b.created_at DESC")
    List<Booking> selectListByUserId(@Param("userId") Long userId);

    /**
     * 查询用户对某课程的预约
     *
     * @param userId   用户ID
     * @param courseId 课程ID
     * @return 预约信息
     */
    @Select("SELECT * FROM bookings WHERE user_id = #{userId} AND course_id = #{courseId} AND deleted = 0 AND status != 'cancelled'")
    Booking selectByUserIdAndCourseId(@Param("userId") Long userId, @Param("courseId") Long courseId);
}
