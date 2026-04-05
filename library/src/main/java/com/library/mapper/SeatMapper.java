package com.library.mapper;

import com.library.entity.Seat;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SeatMapper {
    /**
     * 插入座位
     * @param seat 座位实体
     */
    void insert(Seat seat);

    /**
     * 根据ID删除座位
     * @param seatId 座位ID
     */
    void deleteById(@Param("seatId") Integer seatId);

    /**
     * 根据ID查询座位
     * @param seatId 座位ID
     * @return 座位实体
     */
    Seat selectById(@Param("seatId") Integer seatId);

    /**
     * 查询所有座位
     * @return 座位列表
     */
    List<Seat> selectAll();

    /**
     * 根据房间ID查询座位列表
     * @param roomId 房间ID
     * @return 座位列表
     */
    List<Seat> selectByRoomId(@Param("roomId") Integer roomId);

    /**
     * 根据房间ID列表查询座位列表
     * @param roomIds 房间ID列表
     * @return 座位列表
     */
    List<Seat> selectByRoomIds(@Param("roomIds") List<Integer> roomIds);
}


