package com.library.service.Impl;

import com.library.dto.request.Room.RoomDetail;
import com.library.dto.request.Room.RoomShow;
import com.library.dto.request.Seat.SeatBase;
import com.library.dto.request.Seat.SeatReservation;
import com.library.dto.request.Seat.SeatStatus;
import com.library.dto.request.User.UserBase;
import com.library.entity.*;
import com.library.mapper.*;
import com.library.service.CacheService;
import com.library.service.RoomService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

import java.time.LocalDate;
import static com.library.utils.RedisConstants.*;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private SeatBlockMapper seatBlockMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private CacheService cacheService;

    @Override
    public List<RoomDetail> getAllRooms() {
        return cacheService.getListWithCache(CACHE_ROOMS_ALL_KEY, CACHE_ROOM_TTL,
            () -> {
                List<Room> rooms = roomMapper.selectAll();
                return rooms.stream().map(room -> {
                    RoomDetail detail = new RoomDetail();
                    BeanUtils.copyProperties(room, detail);

                    // 查询该房间的所有座位
                    List<Seat> seats = seatMapper.selectByRoomId(room.getId());
                    List<SeatBase> seatBases = seats.stream().map(seat -> {
                        SeatBase base = new SeatBase();
                        BeanUtils.copyProperties(seat, base);
                        return base;
                    }).collect(Collectors.toList());

                    detail.setSeats(seatBases);
                    return detail;
                }).collect(Collectors.toList());
            },
            RoomDetail.class
        );
    }

    @Override
    public List<RoomShow> getAllRoomsWithSeatStatusByDay(LocalDate queryDate) {
        String cacheKey = CACHE_ROOMS_STATUS_KEY + queryDate.toString();

        return cacheService.getListWithCache(cacheKey, CACHE_ROOM_STATUS_TTL,
            () -> {
        // 构造时间段列表：8:00 - 20:00 每小时
        List<LocalDateTime[]> timeSlots = new ArrayList<>();
        for (int h = 8; h < 20; h++) {
            LocalDateTime start = LocalDateTime.of(queryDate, LocalTime.of(h, 0));
            LocalDateTime end = LocalDateTime.of(queryDate, LocalTime.of(h + 1, 0));
            timeSlots.add(new LocalDateTime[]{start, end});
        }

        // 查询所有房间
        List<Room> rooms = roomMapper.selectAll();
        if (rooms.isEmpty()) {
            return new ArrayList<>();
        }

        List<Integer> roomIds = rooms.stream().map(Room::getId).collect(Collectors.toList());

        // 查询所有座位（仅这些房间）
        List<Seat> allSeats = seatMapper.selectByRoomIds(roomIds);
        List<Integer> seatIds = allSeats.stream().map(Seat::getId).collect(Collectors.toList());

        // 一天内所有有效预约
        LocalDateTime dayStart = LocalDateTime.of(queryDate, LocalTime.of(8, 0));
        LocalDateTime dayEnd = LocalDateTime.of(queryDate, LocalTime.of(20, 0));
        List<Reservation> reservations = reservationMapper.selectActiveReservationsBySeatsAndTime(
                seatIds, dayStart, dayEnd);

        // 一天内所有封锁
        List<SeatBlock> seatBlocks = seatBlockMapper.selectActiveBlocksBySeatsAndTime(seatIds, dayEnd);
        Set<Integer> blockedSeatIds = seatBlocks.stream()
                .map(SeatBlock::getSeatId)
                .collect(Collectors.toSet());

        // 预约相关用户
        Set<String> userIds = reservations.stream()
                .map(Reservation::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        List<User> users = userIds.isEmpty() ? new ArrayList<>() : userMapper.selectByUuids(new ArrayList<>(userIds));
        Map<String, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getUuid, user -> user));

        // 构造 seat_id -> List<Reservation> 映射
        Map<Integer, List<Reservation>> seatReservationsMap = reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getSeatId));

        List<RoomShow> roomShows = new ArrayList<>();

        for (Room room : rooms) {
            List<Seat> roomSeats = allSeats.stream()
                    .filter(seat -> seat.getStudyRoomId().equals(room.getId()))
                    .collect(Collectors.toList());
            
            List<SeatReservation> seatRevs = new ArrayList<>();

            for (Seat seat : roomSeats) {
                List<Reservation> seatResvs = seatReservationsMap.getOrDefault(seat.getId(), new ArrayList<>());
                List<SeatStatus> seatStatuses = new ArrayList<>();

                for (LocalDateTime[] slot : timeSlots) {
                    LocalDateTime startDt = slot[0];
                    LocalDateTime endDt = slot[1];
                    
                    if (blockedSeatIds.contains(seat.getId())) {
                        seatStatuses.add(new SeatStatus(
                                "blocked",
                                startDt,
                                endDt,
                                null
                        ));
                        continue;
                    }

                    // 查找该时间段是否有重叠预约
                    Reservation overlappedResv = seatResvs.stream()
                            .filter(r -> !(r.getEndTime().isBefore(startDt) || r.getStartTime().isAfter(endDt)))
                            .findFirst()
                            .orElse(null);

                    if (overlappedResv != null) {
                        User user = userMap.get(overlappedResv.getUserId());
                        UserBase userInfo = null;
                        if (user != null) {
                            userInfo = new UserBase(user.getNickName(), user.getEmail());
                        }
                        seatStatuses.add(new SeatStatus(
                                "reserved",
                                startDt,
                                endDt,
                                userInfo
                        ));
                    } else {
                        seatStatuses.add(new SeatStatus(
                                "active",
                                startDt,
                                endDt,
                                null
                        ));
                    }
                }

                SeatReservation seatRev = new SeatReservation(
                        seat.getId(),
                        seat.getCode(),
                        seatStatuses
                );
                seatRevs.add(seatRev);
            }

            RoomShow roomShow = new RoomShow();
            BeanUtils.copyProperties(room, roomShow);
            roomShow.setSeats(seatRevs);
            roomShows.add(roomShow);
        }

                return roomShows;
            },
            RoomShow.class
        );
    }
}


