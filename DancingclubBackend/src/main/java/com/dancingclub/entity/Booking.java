package com.dancingclub.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 预约实体类
 * 对应数据库表 bookings
 */
@Data
@TableName("bookings")
public class Booking implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 预约ID，主键自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 预约编号，唯一
     */
    private String bookingNo;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 课程ID
     */
    private Long courseId;

    /**
     * 预约状态：upcoming-即将参加, completed-已完成, cancelled-已取消, absent-缺席
     */
    private String status;

    /**
     * 预约时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime bookedAt;

    /**
     * 取消时间
     */
    private LocalDateTime cancelledAt;

    /**
     * 签到时间
     */
    private LocalDateTime attendedAt;

    /**
     * 评价内容
     */
    private String reviewContent;

    /**
     * 评分（1-5）
     */
    private Integer reviewRating;

    /**
     * 评价时间
     */
    private LocalDateTime reviewedAt;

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
