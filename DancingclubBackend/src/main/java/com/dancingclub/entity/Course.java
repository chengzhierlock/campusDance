package com.dancingclub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 课程实体类
 * 对应数据库表 courses
 */
@Data
@TableName("courses")
public class Course implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 课程ID，主键自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 课程名称
     */
    private String name;

    /**
     * 舞蹈风格：hiphop, jazz, breaking, popping, locking, urban
     */
    private String danceStyle;

    /**
     * 授课老师
     */
    private String instructor;

    /**
     * 上课地点
     */
    private String location;

    /**
     * 课程日期
     */
    private LocalDate courseDate;

    /**
     * 开始时间
     */
    private LocalTime startTime;

    /**
     * 结束时间
     */
    private LocalTime endTime;

    /**
     * 课程时长（分钟）
     */
    private Integer duration;

    /**
     * 容量上限
     */
    private Integer capacity;

    /**
     * 已预约人数
     */
    private Integer bookedCount;

    /**
     * 状态：upcoming-即将开始, ongoing-进行中, ended-已结束, cancelled-已取消
     */
    private String status;

    /**
     * 课程描述
     */
    private String description;

    /**
     * 创建者ID
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    /**
     * 逻辑删除标志：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;
}
