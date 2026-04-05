package com.library.mapper;

import com.library.entity.SeatBlock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SeatBlockMapper {
    /**
     * 根据座位ID列表和时间查询有效封锁
     * @param seatIds 座位ID列表
     * @param endTime 结束时间
     * @return 封锁列表
     */
    List<SeatBlock> selectActiveBlocksBySeatsAndTime(
            @Param("seatIds") List<Integer> seatIds,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 根据座位ID查询所有有效封锁
     * @param seatId 座位ID
     * @return 封锁列表
     */
    List<SeatBlock> selectActiveBlocksBySeatId(@Param("seatId") Integer seatId);

    /**
     * 根据座位ID和时间查询有效封锁
     * @param seatId 座位ID
     * @param endTime 结束时间
     * @return 封锁列表
     */
    List<SeatBlock> selectActiveBlocksBySeatAndTime(
            @Param("seatId") Integer seatId,
            @Param("endTime") LocalDateTime endTime
    );

    /**
     * 插入座位封锁记录
     */
    int insert(SeatBlock seatBlock);

    /**
     * 查询所有封锁记录
     */
    List<SeatBlock> selectAll();

    /**
     * 根据座位ID查询封锁记录（包括非active状态）
     */
    SeatBlock selectBySeatId(@Param("seatId") Integer seatId);

    /**
     * 更新封锁状态
     */
    int updateStatus(@Param("seatId") Integer seatId, @Param("status") String status);

    /**
     * 根据座位ID删除封锁记录
     */
    int deleteBySeatId(@Param("seatId") Integer seatId);
}

