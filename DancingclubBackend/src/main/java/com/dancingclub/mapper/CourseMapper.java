package com.dancingclub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dancingclub.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 课程Mapper接口
 */
@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    /**
     * 增加已预约人数
     *
     * @param courseId 课程ID
     * @param count    增加数量
     * @return 影响行数
     */
    @Update("UPDATE courses SET booked_count = booked_count + #{count}, updated_at = NOW() WHERE id = #{courseId}")
    int increaseBookedCount(@Param("courseId") Long courseId, @Param("count") int count);

    /**
     * 减少已预约人数
     *
     * @param courseId 课程ID
     * @param count    减少数量
     * @return 影响行数
     */
    @Update("UPDATE courses SET booked_count = booked_count - #{count}, updated_at = NOW() WHERE id = #{courseId} AND booked_count >= #{count}")
    int decreaseBookedCount(@Param("courseId") Long courseId, @Param("count") int count);
}
