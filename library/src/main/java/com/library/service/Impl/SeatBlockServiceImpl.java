package com.library.service.Impl;

import com.library.dto.request.Seat.SeatBase;
import com.library.dto.request.SeatBlock.SeatBlockBase;
import com.library.dto.request.SeatBlock.SeatBlockCreate;
import com.library.dto.request.SeatBlock.SeatBlockRes;
import com.library.entity.Seat;
import com.library.entity.SeatBlock;
import com.library.exception.BusinessException;
import com.library.exception.NotFoundException;
import com.library.mapper.SeatBlockMapper;
import com.library.mapper.SeatMapper;
import com.library.service.CacheService;
import com.library.service.SeatBlockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static com.library.utils.RedisConstants.*;

@Slf4j
@Service
public class SeatBlockServiceImpl implements SeatBlockService {

    @Autowired
    private SeatBlockMapper seatBlockMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private CacheService cacheService;

    @Override
    @Transactional
    public SeatBlockBase createSeatBlock(SeatBlockCreate blockCreate) {
        // 检查是否已有生效中的禁用记录
        SeatBlock existing = seatBlockMapper.selectBySeatId(blockCreate.getSeatId());
        if (existing != null && "active".equals(existing.getStatus())) {
            throw new BusinessException("该座位已有生效中的禁用记录");
        }

        // 创建新的禁用记录
        SeatBlock seatBlock = new SeatBlock();
        seatBlock.setSeatId(blockCreate.getSeatId());
        seatBlock.setReason(blockCreate.getReason());
        seatBlock.setCreateTime(LocalDateTime.now());
        seatBlock.setStatus("active");
        seatBlockMapper.insert(seatBlock);

        // 清除座位相关缓存
        cacheService.deleteCache(CACHE_SEATS_ALL_KEY, CACHE_SEAT_KEY + blockCreate.getSeatId());

        SeatBlockBase result = new SeatBlockBase();
        BeanUtils.copyProperties(seatBlock, result);
        return result;
    }

    @Override
    public List<SeatBlockRes> getAllBlocks() {
        List<SeatBlock> blocks = seatBlockMapper.selectAll();
        return blocks.stream().map(block -> {
            SeatBlockRes res = new SeatBlockRes();
            BeanUtils.copyProperties(block, res);
            
            // 获取座位信息
            Seat seat = seatMapper.selectById(block.getSeatId());
            if (seat != null) {
                SeatBase seatBase = new SeatBase();
                BeanUtils.copyProperties(seat, seatBase);
                res.setSeat(seatBase);
            }
            
            return res;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SeatBlockBase updateBlockStatus(Integer seatId, String status) {
        SeatBlock block = seatBlockMapper.selectBySeatId(seatId);
        if (block == null) {
            throw new NotFoundException("故障记录未找到");
        }
        
        seatBlockMapper.updateStatus(seatId, status);
        block.setStatus(status);
        
        // 清除座位相关缓存
        cacheService.deleteCache(CACHE_SEATS_ALL_KEY, CACHE_SEAT_KEY + seatId);
        
        SeatBlockBase result = new SeatBlockBase();
        BeanUtils.copyProperties(block, result);
        return result;
    }

    @Override
    @Transactional
    public void deleteBlock(Integer seatId) {
        SeatBlock block = seatBlockMapper.selectBySeatId(seatId);
        if (block == null) {
            throw new NotFoundException("故障记录未找到");
        }
        
        seatBlockMapper.deleteBySeatId(seatId);
        
        // 清除座位相关缓存
        cacheService.deleteCache(CACHE_SEATS_ALL_KEY, CACHE_SEAT_KEY + seatId);
    }
}











