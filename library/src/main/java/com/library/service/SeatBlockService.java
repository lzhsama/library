package com.library.service;

import com.library.dto.request.SeatBlock.SeatBlockBase;
import com.library.dto.request.SeatBlock.SeatBlockCreate;
import com.library.dto.request.SeatBlock.SeatBlockRes;

import java.util.List;

public interface SeatBlockService {
    /**
     * 创建座位封锁
     */
    SeatBlockBase createSeatBlock(SeatBlockCreate blockCreate);

    /**
     * 获取所有封锁记录
     */
    List<SeatBlockRes> getAllBlocks();

    /**
     * 更新封锁状态
     */
    SeatBlockBase updateBlockStatus(Integer seatId, String status);

    /**
     * 删除封锁记录
     */
    void deleteBlock(Integer seatId);
}











