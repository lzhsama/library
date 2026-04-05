<template>
  <q-page class="q-pa-md flex flex-center column items-center">
    <!-- 最早预约卡片 -->
    <q-card
      v-if="!noValidReservation && reservation"
      class="q-pa-md q-mb-lg shadow-1 rounded-borders"
      style="max-width: 400px; width: 100%;"
    >
      <q-card-section>
        <div class="text-subtitle1 text-primary">📅 最近预约</div>
        <div class="q-mt-sm">
          🪑 {{ reservation.seat?.code || '未知座位' }}（{{ roomLabel(reservation.seat?.studyRoomId) }}）
        </div>
        <div class="text-caption text-grey q-mt-xs">
          ⏰ {{ formatTime(reservation.startTime) }} - {{ formatTime(reservation.endTime) }}
        </div>
      </q-card-section>
    </q-card>

    <!-- 无预约提示卡片 -->
    <q-card
      v-if="noValidReservation"
      class="q-pa-md q-mb-lg shadow-1 rounded-borders"
      style="max-width: 400px; width: 100%;"
    >
      <q-card-section class="text-center">
        <div class="text-subtitle1 text-grey-7">📋 暂无有效预约</div>
        <div class="text-caption text-grey-5 q-mt-xs">
          您今天没有有效的预约记录，请先预约座位后再进行签到
        </div>
      </q-card-section>
    </q-card>

    <!-- 签到卡片 -->
    <q-card
      class="q-pa-xl text-center shadow-2 rounded-borders"
      style="max-width: 400px; width: 100%;"
    >
      <q-card-section>
        <div class="text-h5">📍 今日签到</div>
        <div class="text-caption text-grey">{{ currentTime }}</div>
      </q-card-section>

      <q-separator />

      <q-card-section>
        <div class="q-gutter-sm q-mt-md">
          <q-btn
            color="primary"
            label="GPS签到"
            size="lg"
            unelevated
            :disable="checkedIn || noValidReservation"
            @click="signinWithLocation"
          />
          <q-btn
            color="secondary"
            label="快速签到"
            size="lg"
            unelevated
            :disable="checkedIn || noValidReservation"
            @click="signinSimple"
          />
        </div>
        <!-- 无预约时的提示信息 -->
        <div v-if="noValidReservation" class="q-mt-md text-center text-grey-7">
          <q-icon name="info" size="sm" class="q-mr-xs" />
          请先预约座位后再进行签到
        </div>
        <div v-if="message" class="q-mt-md text-subtitle1" :class="messageColor"
             :style="{ opacity: message ? 1 : 0, transition: 'opacity 0.5s ease-in-out' }">
          <q-icon :name="messageIcon" size="xs" class="q-mr-xs" />
          {{ message }}
        </div>
      </q-card-section>
    </q-card>

    <!-- 弹窗展示错误/消息 -->
    <q-dialog v-model="dialogVisible">
      <q-card class="q-px-md q-pt-md q-pb-lg">
        <q-card-section>
          <div class="text-h6">错误详情</div>
          <div class="q-mt-md">{{ detailMessage }}</div>
        </q-card-section>
        <q-card-actions>
          <q-btn flat label="关闭" @click="dialogVisible = false" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>
<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { date, useQuasar } from 'quasar'
import { apiGetEarliestReservation, apiSignInReservation, apiSignInReservationSimple } from 'src/utils/api_utils/reservation_api'
import type { Reservation } from 'src/components/models'

const currentTime = ref('')
const checkedIn = ref(false)
const message = ref('')
const messageColor = ref('text-positive')
const messageIcon = ref('check_circle')
const dialogVisible = ref(false)
const detailMessage = ref('')
const noValidReservation = ref(false)
const $q = useQuasar()

// 格式化当前时间
function updateTime() {
  currentTime.value = date.formatDate(new Date(), 'YYYY-MM-DD HH:mm:ss')
}

// 时间格式化
function formatTime(t: string | number | Date) {
  return date.formatDate(new Date(t), 'YYYY-MM-DD HH:mm')
}

// 房间编号转名称
function roomLabel(roomId: number | undefined) {
  const map: Record<number, string> = {
    1: '一号自习室',
    2: '二号自习室',
    3: '三号自习室',
    4: '四号自习室',
    5: '五号自习室'
  }
  return roomId ? map[roomId] || `房间 ${roomId}` : '未知房间'
}

const counter = ref(0)
// 获取并找出最早预约
const { reservation: reservation , error } = apiGetEarliestReservation(counter)

function refresh() {
  counter.value++
}

// 检查是否有有效的预约
function checkReservationStatus() {
  if (error.value) {
    const errorMessage = error.value?.apiMessage || ''
    console.log(errorMessage)
    noValidReservation.value = errorMessage.includes('没有有效的预约') || errorMessage.includes('no valid reservation')

    if (error.value && typeof error.value === 'object' && 'response' in error.value) {
      const axiosError = error.value as { response?: { data?: { code: number; message: string } } }
      if (axiosError.response?.data) {
        const { code, message } = axiosError.response.data
        if (code === 500 && message === '没有有效的预约') {
          noValidReservation.value = true
        }
      }
    }
  } else if (!reservation.value) {
    noValidReservation.value = true
  } else {
    noValidReservation.value = false
  }
}

// 获取当前位置信息
async function getCurrentPosition(): Promise<{userLatitude: number, userLongitude: number, accuracy?: number, provider?: string} | null> {
  return new Promise((resolve) => {
    if (!navigator.geolocation) {
      resolve(null)
      return
    }

    navigator.geolocation.getCurrentPosition(
      (position) => {
        resolve({
          userLatitude: position.coords.latitude,
          userLongitude: position.coords.longitude,
          accuracy: position.coords.accuracy,
          provider: 'GPS'
        })
      },
      (error) => {
        console.warn('获取位置失败:', error)
        resolve(null)
      },
      {
        enableHighAccuracy: true,
        timeout: 10000,
        maximumAge: 300000
      }
    )
  })
}

// GPS签到
async function signinWithLocation() {
  if (reservation.value) {
    try {
      message.value = '正在获取位置信息...'
      messageColor.value = 'text-info'
      messageIcon.value = 'location_on'

      const locationData = await getCurrentPosition()

      if (!locationData) {
        message.value = '无法获取位置信息，请检查GPS权限'
        messageColor.value = 'text-negative'
        messageIcon.value = 'error'
        return
      }

      const res = await apiSignInReservation(reservation.value.id, locationData)

      if ('detail' in res) {
        detailMessage.value = res.detail
        dialogVisible.value = true
        messageColor.value = 'text-negative'
        messageIcon.value = 'error'
      } else if ('message' in res) {
        message.value = res.message
        checkedIn.value = true

        if (res.status === 'completed') {
          messageColor.value = 'text-positive'
          messageIcon.value = 'check_circle'
        } else if (res.status === 'late') {
          messageColor.value = 'text-warning'
          messageIcon.value = 'access_time'
        } else {
          messageColor.value = 'text-negative'
          messageIcon.value = 'error'
        }
      }
    } catch (err: unknown) {
      const error = err as { apiMessage?: string }
      message.value = error.apiMessage || '请求失败'
      messageColor.value = 'text-negative'
      messageIcon.value = 'error'
    }
  } else {
    message.value = '无法签到，预约信息为空'
    messageColor.value = 'text-negative'
    messageIcon.value = 'error'
  }
  refresh()
}

// 快速签到
async function signinSimple() {
  if (reservation.value) {
    try {
      const res = await apiSignInReservationSimple(reservation.value.id)

      if ('detail' in res) {
        detailMessage.value = res.detail
        dialogVisible.value = true
        messageColor.value = 'text-negative'
        messageIcon.value = 'error'
      } else if ('message' in res) {
        message.value = res.message
        checkedIn.value = true

        if (res.status === 'completed') {
          messageColor.value = 'text-positive'
          messageIcon.value = 'check_circle'
        } else if (res.status === 'late') {
          messageColor.value = 'text-warning'
          messageIcon.value = 'access_time'
        } else {
          messageColor.value = 'text-negative'
          messageIcon.value = 'error'
        }
      }
    } catch (err) {
      message.value = '请求失败'
      messageColor.value = 'text-negative'
      messageIcon.value = 'error'
    }
  } else {
    message.value = '无法签到，预约信息为空'
    messageColor.value = 'text-negative'
    messageIcon.value = 'error'
  }
  refresh()
}

// 监听预约数据变化，检查预约状态
watch([reservation, error], () => {
  checkReservationStatus()
}, { immediate: true })

onMounted(() => {
  updateTime()
  setInterval(updateTime, 1000)
  refresh()
})
</script>
