  <template>
  <q-layout view="hHh Lpr lFf">
    <q-page-container>
      <q-page class="q-pa-md"  v-if="rank === 'restricted'">
        <!-- 信誉分不足提示 -->
          <q-banner
            dense
            class="bg-red-1 text-red-9 q-mb-md"
            rounded
          >
            <template v-slot:avatar>
              <q-icon name="warning" color="red-7" />
            </template>
            <div class="text-subtitle1">
              当前信誉分过低，暂时无法进行座位预约
            </div>
            <div class="text-caption text-grey-8 q-mt-xs">
              请通过按时出席、减少缺席等行为提高信誉分（≥80分）以恢复预约权限。
            </div>
          </q-banner>
      </q-page>
      <q-page class="q-pa-md" v-else>
        <!-- 顶部标题 -->
        <div class="text-h5 text-center q-mb-md">座位预约</div>
        <!-- 筛选区 -->
        <q-card flat bordered class="q-pa-md q-mb-lg filter-section">
          <div class="text-subtitle2 text-primary q-mb-sm filter-title">
            <q-icon name="filter_alt" class="q-mr-sm" />
            筛选条件
          </div>
          <div class="row q-col-gutter-md items-end filter-row">
            <q-col cols="12" sm="4">
              <q-select
                v-model="roomFilter"
                :options="roomOptions"
                emit-value map-options
                label="筛选自习室"
                dense filled class="rounded-borders responsive-select"
              />
            </q-col>

            <q-col cols="12" sm="4">
              <q-input
                v-model="filterDate"
                type="date"
                label="预约日期"
                dense filled class="rounded-borders responsive-select"
              />
            </q-col>

            <q-col cols="12" sm="4">
              <q-select
                v-model="filterTime"
                :options="timeOptions"
                label="小时段"
                dense filled class="rounded-borders responsive-select"
              />
            </q-col>
            <q-toggle
              v-if="rank == 'vip'"
              v-model="batchMode"
              label="批量预约模式"
              color="primary"
              left-label
              class="q-mt-sm batch-toggle"
            />
          </div>
        </q-card>
        <!-- 跳转到批量预约页按钮 -->

        <!-- 分隔线 -->
        <q-separator spaced />

        <!-- 座位列表 -->
        <div class="seats-container">
          <SeatCard
            v-for="(seat, index) in paginatedSeats"
            :key="`${seat.id}-${currentPage}-${index}`"
            :seat="seat"
            @reserve="reserveSeat"
            class="seat-card-item"
          />
        </div>

        <!-- 分页器 -->
        <div class="pagination-section q-mt-xl">
          <q-pagination
            :model-value="currentPage"
            :max="Math.ceil((seats?.length || 0) / pageSize)"
            max-pages="8"
            boundary-numbers
            class="text-center pagination-control"
            color="primary"
            @update:model-value="handlePageChange"
          />
        </div>

        <!-- 弹窗 -->
        <ReservationDialog
          v-model="dialogModel"
          :seat="selectedSeat"
          :date="filterDate"
          :start_hour="start_hour"
          :end_hour="end_hour"
          :room="roomFilter !== null ? roomOptions[roomFilter]?.label || '' : ''"
          @confirm="handleConfirm"
        />
      </q-page>
    </q-page-container>
  </q-layout>
</template>


  <script setup lang="ts">
  import { ref, computed, onMounted, onUnmounted, onBeforeUnmount, nextTick, watchEffect, watch } from 'vue'
  import { useQuasar } from 'quasar'
  import SeatCard from 'components/SeatCard.vue'
  import ReservationDialog from 'src/components/ReservationDialog.vue'
  import { apiGetSeatAvailability } from 'src/utils/api_utils/seat_api'
  import type { Seat } from 'src/components/models'
  import { apiCreateReservation } from 'src/utils/api_utils/reservation_api'
import { useRouter } from 'vue-router'
import { useUserStore } from 'src/stores/userstore'
import { apiGetUserRank } from 'src/utils/api_utils/user_api'
import { apiCheckReportCount } from 'src/utils/api_utils/report_api'
  const router = useRouter()
  const useUser = useUserStore()
  // 基础状态
  const $q = useQuasar()
  const counter = ref(0)
  const currentPage = ref(1)
  const pageSize = 20
  const rank = ref('')
  // 筛选项
  const roomFilter = ref<number | null>(null)
  const filterDate = ref('')
  const filterTime = ref('')

  // 预约弹窗
  const dialogModel = ref(false)
  const selectedSeat = ref<Seat | null>(null)

  // 小时段解析
  const start_hour = computed<number | null>(() => {
    if (!filterTime.value.includes('-')) return null
    const [start] = filterTime.value.split('-')
    if (!start || !start.includes(':')) return null
    const hour = Number(start.split(':')[0])
    return isNaN(hour) ? null : hour
  })
  const end_hour = computed<number | null>(() => {
    if (!filterTime.value.includes('-')) return null
    const [, end] = filterTime.value.split('-')
    if (!end || !end.includes(':')) return null
    const hour = Number(end.split(':')[0])
    return isNaN(hour) ? null : hour
  })

  // 获取数据
  const { list: seats, error} = apiGetSeatAvailability(counter, roomFilter, filterDate, start_hour, end_hour)

  // 优化分页计算，避免每次都重新计算整个数组
  const paginatedSeats = computed(() => {
    if (!seats.value || seats.value.length === 0) return []

    const start = (currentPage.value - 1) * pageSize
    const end = start + pageSize

    // 使用更高效的数组切片方式
    return seats.value.slice(start, end)
  })

  // 监听页面变化，添加防抖优化
  let pageChangeTimeout: NodeJS.Timeout | null = null
  const handlePageChange = (newPage: number) => {
    if (pageChangeTimeout) {
      clearTimeout(pageChangeTimeout)
    }

    // 在移动端使用更长的防抖时间，避免快速滑动时的频繁触发
    const debounceTime = window.innerWidth <= 768 ? 150 : 50

    pageChangeTimeout = setTimeout(() => {
      currentPage.value = newPage
      pageChangeTimeout = null
    }, debounceTime)
  }

  // 优化筛选条件变化时的页面重置
  watch([roomFilter, filterDate, filterTime], () => {
    // 使用nextTick确保DOM更新后再重置页面
    void nextTick(() => {
      currentPage.value = 1
    })
  }, { deep: true })

  // 房间、时间选项
  const roomOptions = [
    { label: '全部', value: '' },
    { label: '一号自习室', value: 1 },
    { label: '二号自习室', value: 2 },
    { label: '三号自习室', value: 3 },
    { label: '四号自习室', value: 4 },
    { label: '五号自习室', value: 5 }
  ]
  const timeOptions = [
    '08:00-09:00', '09:00-10:00', '10:00-11:00', '11:00-12:00', '12:00-13:00',
    '13:00-14:00', '14:00-15:00', '15:00-16:00', '16:00-17:00', '17:00-18:00',
    '18:00-19:00', '19:00-20:00'
  ]
  const todayStr = new Date().toISOString().slice(0, 10); // 'YYYY-MM-DD'
  const batchMode = ref(false)
  async function goToBatchReservation(seat: Seat) {
    try {
      await router.push({
         name: 'batch-reservation',
         query: {
        seat_id: seat.id,
        date: todayStr
      }
         }) // 推荐加 await
    } catch (err) {
      $q.notify({
        type: 'negative',
        message: '跳转失败，请重试'
      })
      console.error('路由跳转失败', err)
    }
  }
  async function gotoSeatReserved(seat_id:number){
    try {
      await router.push({
         name:'seat-reserved',
         query:{
           seat_id: seat_id,
           date: todayStr
         }
      })
    } catch (err) {
      $q.notify({
        type: 'negative',
        message: '跳转失败，请重试'
      })
      console.error('路由跳转失败', err)
    }
  }
  // 方法
  async function reserveSeat(seat: Seat) {
    if(useUser.role == 'ADMIN') {
       await gotoSeatReserved(seat.id)
    }else{
      if (batchMode.value) {
    // 批量预约模式：跳转页面
        await goToBatchReservation(seat)
      }else{
        if(roomFilter.value === null|| filterDate.value === '' || filterTime.value === '') {
          $q.notify({
            type: 'negative',
            message: '请先选择自习室、日期和时间段',
          })
          return
        }
        // 普通预约模式：打开弹窗
        selectedSeat.value = seat
        dialogModel.value = true
        console.log(roomFilter.value, filterDate.value, filterTime.value)
      }
    }
  }
  async function handleConfirm() {
    const reservationdata = {
      seatId: selectedSeat.value?.id ?? 0, // 默认值为 0
      roomId: roomFilter.value ?? 0, // 默认值为 0
      date: filterDate.value,
      startHour: start_hour.value ?? 0, // 默认值为 0
      endHour: end_hour.value ?? 0 // 默认值为 0
    };
  const res = await apiCreateReservation(reservationdata);
  if (res) {
    dialogModel.value = false
  }
  console.log('预约结果:', res);
  refresh()
}

  function refresh() {
    counter.value++
  }
  watch(batchMode, async (val) => {
    if (val) {
      const res = await apiCheckReportCount()  // 请求近 7 天举报数
      const recentReportCount = res.report_count
      if (recentReportCount >= 3) {
        batchMode.value = false
        $q.notify({
          type: 'negative',
          message: '由于您在近 4 天内被举报次数较多，已被限制使用批量预约功能'
        })
      }
    }
  })
  // 清理定时器，防止内存泄漏
  const cleanup = () => {
    if (pageChangeTimeout) {
      clearTimeout(pageChangeTimeout)
      pageChangeTimeout = null
    }
  }

  onMounted(async () => {
    rank.value = await apiGetUserRank()
    refresh()
    console.log('预约页面加载完成')
  })

  // 组件卸载时清理资源
  onUnmounted(() => {
    cleanup()
  })

  // 页面卸载时清理资源
  onBeforeUnmount(() => {
    cleanup()
  })
  </script>

<style scoped>
.q-page {
  max-width: 1200px;
  margin: 0 auto;
}

.rounded-borders {
  border-radius: 8px;
}

.text-primary {
  color: #027be3;
}

.q-separator {
  margin: 24px 0;
}
.responsive-select {
  width: 300px;
  min-width: 180px;
  max-width: 100%;
}

/* ========== 桌面端默认样式 ========== */
/* 确保桌面端使用正常的flex布局 */
.seats-container {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
  padding: 0;
}

.seat-card-item {
  width: 120px;
  height: 120px;
  flex: 0 0 auto;
}

/* ========== 移动端性能优化 ========== */
@media (max-width: 768px) {
  /* 启用GPU加速，提升滚动性能 */
  .seats-container {
    transform: translateZ(0);
    backface-visibility: hidden;
    perspective: 1000px;
  }

  .seat-card-item {
    transform: translateZ(0);
    will-change: transform;
  }

  /* 优化卡片渲染 */
  .my-card {
    contain: layout style paint;
    transform: translateZ(0);
  }
}

/* ========== 手机端专用样式 (max-width: 768px) ========== */
@media (max-width: 768px) {
  /* 筛选区域移动端优化 */
  .filter-section {
    padding: 12px !important;
    margin-bottom: 12px !important;
  }

  .filter-title {
    font-size: 0.9rem !important;
    margin-bottom: 8px !important;
  }

  .filter-row {
    gap: 8px !important;
  }

  .batch-toggle {
    margin-top: 8px !important;
    padding: 4px 0;
  }

  /* 座位列表移动端优化 - 极度紧凑的布局 */
  .seats-container {
    display: grid !important;
    grid-template-columns: repeat(4, 1fr) !important; /* 强制四列网格 */
    gap: 4px !important;
    padding: 0 2px !important;
    justify-items: center !important;
  }

  .seat-card-item {
    width: 100% !important;
    max-width: 85px !important;
    min-width: 75px !important;
  }

  /* 分页器移动端优化 */
  .pagination-section {
    margin-top: 16px !important;
    padding: 8px;
  }

  .pagination-control {
    transform: scale(0.9);
    transform-origin: center;
  }

  /* 页面标题移动端优化 */
  .text-h5 {
    font-size: 1.25rem !important;
    margin-bottom: 8px !important;
  }

  /* 信誉分提示移动端优化 */
  .q-banner {
    padding: 8px 12px !important;
    margin-bottom: 8px !important;
  }

  .q-banner .text-subtitle1 {
    font-size: 0.85rem !important;
    line-height: 1.3 !important;
  }

  .q-banner .text-caption {
    font-size: 0.75rem !important;
    line-height: 1.2 !important;
  }

  /* 页面容器移动端优化 */
  .q-page {
    padding: 8px !important;
  }

  /* 分隔线移动端优化 */
  .q-separator {
    margin: 12px 0 !important;
  }
}

/* 超小屏幕优化 (max-width: 400px) */
@media (max-width: 400px) {
  .seats-container {
    grid-template-columns: repeat(4, 1fr) !important; /* 超小屏幕也保持四列 */
    gap: 3px !important;
    padding: 0 2px !important;
  }

  .seat-card-item {
    max-width: 75px !important;
    min-width: 65px !important;
  }
}

</style>
