<template>
  <q-page class="q-pa-md">
    <!-- 页面标题 + 日期选择器并排显示 -->
    <div class="row items-center q-mb-md">
      <!-- 标题 -->
      <div class="text-h6 text-black text-weight-bold q-mr-md">
        座位预约排班表
      </div>

      <!-- 日期选择器 -->
      <div style="width: 240px;">
        <q-input filled v-model="displayDate" label="选择日期" readonly dense rounded>
          <template #append>
            <q-icon name="event" class="cursor-pointer text-primary">
              <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                <q-date v-model="displayDate" mask="YYYY-MM-DD" />
              </q-popup-proxy>
            </q-icon>
          </template>
        </q-input>
      </div>
    </div>

    <!-- 房间信息 -->
    <q-list bordered separator>
      <q-expansion-item
        v-for="room in rooms"
        :key="room.id"
        :label="room.name"
        expand-separator
        expand-icon="meeting_room"
        header-class="bg-grey-2 text-primary text-weight-medium"
      >
        <!-- 时间排班表 -->
        <div class="q-pa-sm">
          <!-- 表头时间段 -->
          <div class="row no-wrap bg-grey-2 text-center text-bold">
            <div style="width: 100px;">座位</div>
            <div
              v-for="slot in timeSlots"
              :key="slot"
              class="q-pa-xs"
              style="border-left: 1px solid #ccc; flex: 1 1 0;"
            >
              {{ slot }}
            </div>
          </div>

          <!-- 每行座位 -->
          <div
            v-for="seat in room.seats"
            :key="seat.id"
            class="row no-wrap items-center"
            style="border-bottom: 1px solid #eee;"
          >
            <!-- 座位信息 -->
            <div style="width: 100px;" class="text-weight-medium q-pa-sm">
              座位 {{ seat.code }}
            </div>

           <!-- 每小时状态 -->
            <div
              v-for="(statusInfo, idx) in seat.statusInfo"
              :key="idx"
              :class="[
                'text-center', 'cursor-pointer', 'q-pa-sm', 'column', 'justify-center', 'items-center',
                statusInfo.status === 'active' ? 'bg-green-2' :
                statusInfo.status === 'reserved' ? 'bg-grey-4' : 'bg-red-3'
              ]"
              style="border-left: 1px solid #ccc; flex: 1 1 0; height: 70px;"
              @click="onCellClick(room.id, seat.code, idx)"
            >
              <q-tooltip>
                <div>{{ timeSlots[idx] }} - {{ statusLabel(statusInfo.status) }}</div>
                <div v-if="statusInfo.status === 'reserved' && statusInfo.user">
                  <div>预约人：{{ statusInfo.user.nickname }}</div>
                  <div>{{ statusInfo.user.email }}</div>
                </div>
              </q-tooltip>

              <q-icon :name="statusIcon(statusInfo.status)" size="sm" />

              <div
                v-if="statusInfo.status === 'reserved' && statusInfo.user"
                class="text-caption text-weight-light text-dark q-mt-xs text-center"
                style="font-size: 10px;line-height: 1.1;"
              >
                <div>用户名:{{ statusInfo.user.nickname }}</div>
                <div>邮箱:{{ statusInfo.user.email }}</div>
              </div>
            </div>
          </div>
        </div>
      </q-expansion-item>
    </q-list>
  </q-page>
</template>

<script setup lang="ts">
import { apiGetAllRoomSeats } from 'src/utils/api_utils/room_api'
import { ref, onMounted } from 'vue'

// 当前选中日期
const displayDate = ref(new Date().toISOString().split('T')[0])
const counter = ref(0)
// 每小时段（可扩展）
const timeSlots = [
  '8:00-9:00', '9:00-10:00', '10:00-11:00', '11:00-12:00',
  '12:00-13:00', '13:00-14:00', '14:00-15:00', '15:00-16:00',
  '16:00-17:00', '17:00-18:00', '18:00-19:00', '19:00-20:00'
]

// 工具函数：状态图标与文本
const statusLabel = (status: string) => {
  return status === 'reserved' ? '已预约' : status === 'active' ? '可预约' : '已禁用'
}
const statusIcon = (status: string) => {
  return status === 'reserved' ? 'event_busy' : status === 'active' ? 'event_available' : 'block'
}
function refresh(){
  counter.value++
}
// 自习室数据
const rooms = apiGetAllRoomSeats(counter, displayDate) // 自动响应式更新

function onCellClick(roomId: number, seatcode: string, slotIdx: number) {
  const time = timeSlots[slotIdx]
  console.log(`点击：房间${roomId} - 座位${seatcode} - ${time}`)
  // 可触发预约弹窗或 API 调用
}

onMounted(() => {
  refresh()
})
</script>
