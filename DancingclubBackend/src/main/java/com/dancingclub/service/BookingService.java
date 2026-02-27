package com.dancingclub.service;

import com.dancingclub.dto.CreateBookingDTO;
import com.dancingclub.vo.BookingVO;
import com.dancingclub.vo.PageVO;

import java.util.List;

/**
 * 预约Service接口
 */
public interface BookingService {

    /**
     * 获取当前用户的预约列表
     *
     * @param userId 用户ID
     * @return 预约列表
     */
    List<BookingVO> getUserBookings(Long userId);

    /**
     * 创建预约
     *
     * @param createDTO 创建参数
     * @param userId    用户ID
     * @return 预约ID
     */
    Long createBooking(CreateBookingDTO createDTO, Long userId);

    /**
     * 取消预约
     *
     * @param bookingId 预约ID
     * @param userId    用户ID
     */
    void cancelBooking(Long bookingId, Long userId);
}
