package com.library.mapper;

import com.library.entity.Room;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RoomMapper {
    /**
     * 查询所有房间
     * @return 房间列表
     */
    List<Room> selectAll();

    /**
     * 根据ID查询房间
     * @param id 房间ID
     * @return 房间实体
     */
    Room selectById(@Param("id") Integer id);
}

