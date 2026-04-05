-- Redis Lua脚本：原子性座位预约检查
-- KEYS[1]: seat:reservation:{seatId} - 座位预约时间段集合
-- ARGV[1]: userId - 用户ID
-- ARGV[2]: startTime - 开始时间戳
-- ARGV[3]: endTime - 结束时间戳
-- ARGV[4]: lockExpireSeconds - 锁定过期时间(秒)
-- ARGV[5]: currentTime - 当前时间戳
-- ARGV[6]: date - 日期字符串 (yyyy-MM-dd)
-- ARGV[7]: startHour - 开始小时
-- ARGV[8]: endHour - 结束小时
-- ARGV[9]: reservationExpireSeconds - 预约记录过期时间(秒，从现在到预约结束)
--
-- 返回值:
-- 0: 预约成功
-- 1: 其他用户时间冲突
-- 2: 当前用户已预约此时间段（重复预约）
-- 3: 系统错误

-- 使用 pcall 捕获所有错误
local function safe_call(...)
    local ok, result = pcall(redis.call, ...)
    if not ok then
        return nil, result
    end
    return result
end

local reservationKey = KEYS[1]
local userId = ARGV[1]
local startTime = tonumber(ARGV[2])
local endTime = tonumber(ARGV[3])
local lockExpireSeconds = tonumber(ARGV[4])
local currentTime = tonumber(ARGV[5])
local date = ARGV[6]
local startHour = tonumber(ARGV[7])
local endHour = tonumber(ARGV[8])
local reservationExpireSeconds = tonumber(ARGV[9])

-- 验证参数
if not reservationKey or not userId or not startTime or not endTime then
    return 3
end

-- 生成时间段锁键：seat:lock:{seatId}:{date}:{startHour}-{endHour}
-- 从 reservationKey 中提取 seatId
local seatId = string.match(reservationKey, "reservation:(%d+)$")
if not seatId then
    return 3
end

local timeSlotKey = date .. ":" .. startHour .. "-" .. endHour
local lockKey = "seat:lock:" .. seatId .. ":" .. timeSlotKey

-- 检查是否已有锁定
local existingLock = redis.call('GET', lockKey)
if existingLock then
    local lockUserId = string.match(existingLock, "([^:]+)")
    if lockUserId ~= userId then
        -- 其他用户已锁定
        return 1
    end
end

-- 获取所有现有预约时间段
local existingReservations = redis.call('ZRANGE', reservationKey, 0, -1, 'WITHSCORES')

-- 检查时间冲突和重复预约
-- ZRANGE WITHSCORES 返回: [member1, score1, member2, score2, ...]
if existingReservations and #existingReservations > 0 then
    for i = 1, #existingReservations, 2 do
        local member = existingReservations[i]
        
        -- 解析预约记录: startTime:endTime:userId
        local parts = {}
        for part in string.gmatch(member, "([^:]+)") do
            table.insert(parts, part)
        end
        
        -- 确保解析出足够的部分
        if #parts >= 3 then
            local existingStart = tonumber(parts[1])
            local existingEnd = tonumber(parts[2])
            local existingUserId = parts[3]
            
            -- 检查时间重叠
            if existingStart and existingEnd and existingUserId then
                if not (endTime <= existingStart or startTime >= existingEnd) then
                    -- 如果是同一用户，说明重复预约
                    if existingUserId == userId then
                        return 2  -- 当前用户已预约此时间段
                    else
                        return 1  -- 其他用户时间冲突
                    end
                end
            end
        end
    end
end

-- 添加预约时间段到有序集合
local zaddResult = redis.call('ZADD', reservationKey, startTime, startTime .. ':' .. endTime .. ':' .. userId)
if not zaddResult then
    return 3
end

-- 设置预约记录的过期时间
redis.call('EXPIRE', reservationKey, reservationExpireSeconds)

-- 创建分布式锁
local setResult = redis.call('SET', lockKey, userId, 'EX', reservationExpireSeconds)
if not setResult then
    return 3
end

return 0  -- 预约成功
