<template>
  <q-page class="q-pa-md">
    <div class="q-mb-md row items-center no-wrap">
      <q-btn flat dense icon="arrow_back" class="q-mr-sm" @click="goBack" />
      <div class="text-h6">座位预约（ {{ seat_code }} , {{room_name}}）</div>
    </div>
    <q-expansion-item
      v-for="(date, idx) in daysRange"
      :key="idx"
      :label="formatDate(date)"
      expand-separator
      header-class="bg-grey-2 text-black"
      class="q-mb-md"
    >
      <q-card flat class="q-pa-sm" style="max-height: 400px; overflow-y: auto; padding-top: 20px">
        <div class="row q-col-gutter-md">
          <q-card
            v-for="slot in getSlots(date)"
            :key="slot.time"
            :class="{
              'bg-green-2': slot.status === 'available' && isSelected(date, slot),
              'bg-green-1': slot.status === 'available' && !isSelected(date, slot),
              'bg-yellow-2': slot.status === 'booked',
              'bg-grey-3': slot.status === 'disabled'
            }"
            class="col-6"
            clickable
            :disable="slot.status === 'booked'|| slot.status === 'disabled'"
            @click="toggleSelect(date, slot)"
          >
            <q-card-section>
              <div class="text-subtitle2">{{ slot.time }}</div>
              <div class="text-caption">
                {{
                  slot.status === 'booked' ? '已预约' :
                  slot.status === 'disabled' ? '不可预约' :
                  isSelected(date, slot) ? '已选中' :
                  '可预约'
                }}
              </div>
            </q-card-section>
          </q-card>
        </div>
      </q-card>
    </q-expansion-item>
    <q-separator />
    <q-expansion-item
      label="快捷选择时间段"
      expand-separator
      header-class="bg-blue-1 text-black"
      class="q-mb-md"
    >
      <q-card flat class="q-pa-sm">
        <div class="row q-col-gutter-sm" style="flex-wrap: wrap;">
          <q-chip
            v-for="time in allSlotTimes"
            :key="time"
            clickable
            color="primary"
            text-color="white"
            @click="selectTimeAcrossAllDates(time)"
          >
            {{ time }}
          </q-chip>
        </div>
      </q-card>
    </q-expansion-item>
    <div class="q-my-md">
      <div class="text-subtitle1">已选时段：</div>
      <div class="q-mt-sm row q-col-gutter-sm" style="flex-wrap: wrap;">
        <q-chip
          v-for="({ date, time }) in selectedSlotsFlat"
          :key="date + time"
          removable
          @remove="toggleSelect(new Date(date), { time, status: '' })"
          class="q-mr-sm q-mb-sm"
        >
          {{ date }} {{ time }}
        </q-chip>
      </div>
    </div>

    <q-btn
      label="提交预约"
      color="primary"
      @click="submitReservation"
    />
  </q-page>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch, watchEffect } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { apiGetSeatById, apiGetSeatStatusByDate } from 'src/utils/api_utils/seat_api'
import { apiCreateBulkReservation } from 'src/utils/api_utils/reservation_api'
import { useQuasar } from 'quasar'
interface TimeSlot {
  time: string
  status: string
}
const counter = ref(0)
const route = useRoute()
const router = useRouter()
const seatId = computed(() => Number(route.query.seat_id) || 0)
const seat_code = ref('')
const room_name = ref('')
const room_id = ref(0)
const $q = useQuasar()
// 时间段数据（响应式）
const slotsMap = reactive<Record<string, TimeSlot[]>>({})

// 选中的时段（按日期存储）
const selectedSlots = ref<Record<string, TimeSlot[]>>({})
const roomOptions = [
  { label: '全部', value: '' },
  { label: '一号自习室', value: 1 },
  { label: '二号自习室', value: 2 },
  { label: '三号自习室', value: 3 },
  { label: '四号自习室', value: 4 },
  { label: '五号自习室', value: 5 }
]
const allSlotTimes = [
  '08:00-09:00', '09:00-10:00', '10:00-11:00', '11:00-12:00',
  '12:00-13:00', '13:00-14:00', '14:00-15:00', '15:00-16:00',
  '16:00-17:00', '17:00-18:00', '18:00-19:00', '19:00-20:00'
]
// 快捷选择函数：点击某时间段后，在所有日期中勾选该时段（如果可用）
function selectTimeAcrossAllDates(time: string) {
  const unavailableDates: string[] = []
  daysRange.forEach((date) => {
    const slot = getSlots(date).find((s) => s.time === time && s.status === 'available')
    if (slot) {
      toggleSelect(date, slot)
    } else {
      unavailableDates.push(formatDate(date))
    }
  })
  if (unavailableDates.length > 0) {
    $q.notify({
      type: 'warning',
      message: `${time} 在以下日期已被预订：${unavailableDates.join('、')}`,
      position: 'top',
      timeout: 3000
    })
  }
}
// 展平后的预约数据
const selectedSlotsFlat = computed(() =>
  Object.entries(selectedSlots.value).flatMap(([date, slots]) =>
    slots.map((s) => ({ date, time: s.time }))
  )
)
const formatDate = (date: Date) => date.toISOString().split('T')[0]
// 生成未来 7 天的日期数组
const today = new Date()
const daysRange = Array.from({ length: 7 }, (_, i) => {
  const d = new Date()
  d.setDate(today.getDate() + i)
  return d
})
// 绑定每个日期的时间段数据
daysRange.forEach((date) => {
  const dateStr = formatDate(date)
  const dateStrRef = ref(dateStr)
  const { list } = apiGetSeatStatusByDate(counter, seatId, dateStrRef)
  watchEffect(() => {
    slotsMap[dateStr] = list.value ?? [];
  });
})
// 页面刷新用
function refresh() {
  counter.value++
}

// 返回上一页
function goBack() {
  router.back()
}
function getSlots(date: Date): TimeSlot[] {
  return slotsMap[formatDate(date)??""] ?? []
}
// 判断是否选中某时段
function isSelected(date: Date, slot: TimeSlot) {
  const dateStr = formatDate(date) || ''
  return (selectedSlots.value[dateStr] || []).some((s) => s.time === slot.time)
}

// 选中 / 取消选中
function toggleSelect(date: Date, slot: TimeSlot) {
  const dateStr = formatDate(date) ?? ''
  const list = selectedSlots.value[dateStr] || []
  const index = list.findIndex((s) => s.time === slot.time)

  if (index >= 0) {
    list.splice(index, 1)
    if (list.length === 0) {
      delete selectedSlots.value[dateStr]
    } else {
      selectedSlots.value[dateStr] = [...list]
    }
  } else {
    selectedSlots.value[dateStr] = [...list, slot]
  }
}
// 提交预约
async function submitReservation() {
  if(selectedSlotsFlat.value.length === 0) {
    $q.notify({
      type: 'negative',
      message: '请至少选择一个时段'
    })
    return
  }
  const res = await apiCreateBulkReservation(seatId.value, room_id.value, selectedSlotsFlat.value)
  if (res) {
    const { created, failed } = res

    if (created && created.length > 0) {
      $q.notify({
        type: 'positive',
        message: `成功创建 ${created.length} 个预约`,
        position: 'top',
        timeout: 3000
      })
    }

    if (failed && failed.length > 0) {
      const reasons = failed.map((f: { date: string; time: string; reason: string }) =>
        `${f.date} ${f.time}: ${f.reason}`
      ).join('\n')
      $q.notify({
        type: 'negative',
        message: `${failed.length} 个预约失败`,
        caption: reasons,
        position: 'top',
        timeout: 5000
      })
    }

    if ((!created || created.length === 0) && (!failed || failed.length === 0)) {
      $q.notify({
        type: 'warning',
        message: '批量预约完成',
        position: 'top',
        timeout: 3000
      })
    }
  }
  refresh()
}

onMounted(async() => {
  refresh()
  const res = await apiGetSeatById(seatId.value)
  if (res) {
    seat_code.value = res.code
    room_id.value = res.studyRoomId
    room_name.value = roomOptions[res.studyRoomId]?.label|| ''
  }
})
</script>
