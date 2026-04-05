<template>
  <q-page class="q-pa-md">
    <div class="text-h6 q-mb-md">自习室预约率统计</div>
    <div class="row q-col-gutter-md q-mb-lg justify-center">
      <!-- 左侧柱状图 -->
      <q-card class="col-12 col-md-6 col-lg-6 q-ma-sm " style="min-width: 400px; max-width: 48%;">
        <q-card-section class="q-pa-md">
          <div class="row items-center q-mb-sm">
            <div class="text-subtitle2">各自习室预约率</div>
              <q-input
                v-model="selectedDate"
                label="选择日期"
                outlined
                dense
                class="q-ml-auto"
                style="min-width: 200px"
                readonly
              >
                <q-popup-proxy cover transition-show="scale" transition-hide="scale">
                  <q-date v-model="selectedDate" mask="YYYY-MM-DD" @update:model-value="refersh" />
                </q-popup-proxy>
              </q-input>
          </div>
          <div
            id="chart-container"
            style="min-height: 400px; width: 100%"
          >
            <div v-if="usageLoading" class="flex flex-center" style="height: 400px;">
              <q-spinner-dots size="40px" color="primary" />
              <div class="q-ml-md">加载中...</div>
            </div>
            <div v-else-if="usageError" class="flex flex-center text-negative" style="height: 400px;">
              {{ usageError }}
            </div>
            <div v-else-if="!usageData.length" class="flex flex-center text-grey-6" style="height: 400px;">
              暂无数据
            </div>
          </div>
        </q-card-section>
      </q-card>

      <!-- 右侧折线图 -->
      <q-card class="col-12 col-md-6 col-lg-6 q-ma-sm" style="min-width: 400px; max-width: 48%;">
        <q-card-section class="q-pa-md">
          <div class="row items-center q-mb-sm">
            <div class="text-subtitle2">预约率趋势图 - {{ selectedRoomNameL }}</div>
            <q-select
              v-model="lineDays"
              :options="[7,30,90,180]"
              dense
              outlined
              label="近几天"
              class="q-ml-auto"
              style="width: 120px"
              @update:model-value="counterT++"
            />
          </div>
          <div
            id="line-chart"
            style="min-height: 400px; width: 100%"
          >
            <div v-if="trendLoading" class="flex flex-center" style="height: 400px;">
              <q-spinner-dots size="40px" color="primary" />
              <div class="q-ml-md">加载中...</div>
            </div>
            <div v-else-if="trendError" class="flex flex-center text-negative" style="height: 400px;">
              {{ trendError }}
            </div>
            <div v-else-if="!selectedRoomNameL" class="flex flex-center text-grey-6" style="height: 400px;">
              请先选择房间
            </div>
          </div>
        </q-card-section>
      </q-card>
      <!-- 所有时间段总体预约饼图 -->
      <q-card class="col-12 col-md-6 col-lg-6 q-ma-sm" style="min-width: 400px; max-width: 48%;">
        <q-card-section class="q-pa-md">
          <div class="row items-center q-mb-sm">
            <div class="text-subtitle2 q-mb-sm">各时间段总体预约分布</div>
            <q-select
              v-model="PieDays"
              :options="[7,30,90,180]"
              dense
              outlined
              label="近几天"
              class="q-ml-auto"
              style="width: 120px"
              @update:model-value="counterS++"
            />
          </div>
          <div id="pie-chart-all" style="height: 400px; width: 100%">
            <div v-if="timeSlotsLoading" class="flex flex-center" style="height: 400px;">
              <q-spinner-dots size="40px" color="primary" />
              <div class="q-ml-md">加载中...</div>
            </div>
            <div v-else-if="timeSlotsError" class="flex flex-center text-negative" style="height: 400px;">
              {{ timeSlotsError }}
            </div>
          </div>
        </q-card-section>
      </q-card>

      <!-- 特定房间的时间段预约饼图 -->
      <q-card class="col-12 col-md-6 col-lg-6 q-ma-sm" style="min-width: 400px; max-width: 48%;">
        <q-card-section class="q-pa-md">
          <div class="row items-center q-mb-sm">
            <div class="text-subtitle2 q-mb-sm">“{{ selectedRoomNameP }}” 各时间段预约情况</div>
            <q-select
              v-model="selectedRoomNameP"
              :options=roomOptions
              dense
              outlined
              label="自习室"
              class="q-ml-auto"
              style="width: 120px"
              @update:model-value="counterS++"
            />
            <div id="pie-chart-room" style="height: 400px; width: 100%">
              <div v-if="timeSlotsLoading" class="flex flex-center" style="height: 400px;">
                <q-spinner-dots size="40px" color="primary" />
                <div class="q-ml-md">加载中...</div>
              </div>
              <div v-else-if="timeSlotsError" class="flex flex-center text-negative" style="height: 400px;">
                {{ timeSlotsError }}
              </div>
              <div v-else-if="!selectedRoomNameP" class="flex flex-center text-grey-6" style="height: 400px;">
                请先选择房间
              </div>
            </div>
          </div>
        </q-card-section>
      </q-card>
    </div>
  </q-page>
</template>

<script setup lang="ts">
import { nextTick, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import { apiGetUsageByDate, apiGetRoomUsageTrendByDay, apiGetTimeSlotsByDay } from 'src/utils/api_utils/use_api'
interface ExportRow {
  [key: string]: string | number;
}
// 每个时间段内的数据：key 是自习室名称，value 是预约数
type RoomUsageMap = Record<string, number>
// 整个时间段数据：key 是时间段字符串，value 是该时间段的房间预约数据
type TimeSlotUsageData = Record<string, RoomUsageMap>
// 状态变量
const selectedDate = ref(new Date().toISOString().split('T')[0])
const counter = ref(0)
const counterT = ref(0)
const counterS = ref(0)

// 使用改进后的API
const { data: usageData, loading: usageLoading, error: usageError } = apiGetUsageByDate(selectedDate, counter)
const selectedRoomNameL = ref('')
const selectedRoomNameP = ref('')
const lineDays = ref(7)
const PieDays = ref(7)
const roomOptions = ['1号自习室', '2号自习室', '3号自习室', '4号自习室', '5号自习室']
// 使用改进后的API
const { data: trendData, loading: trendLoading, error: trendError } = apiGetRoomUsageTrendByDay(lineDays, selectedRoomNameL, counterT)
// 使用改进后的API
const { data: timeSlotsData, loading: timeSlotsLoading, error: timeSlotsError } = apiGetTimeSlotsByDay(PieDays, counterS)
// 刷新接口数据
function refersh() {
  counter.value++
  counterT.value++
  counterS.value++
}
// 柱状图绘制
let barChart: echarts.ECharts | null = null
function drawBarChart() {
  const dom = document.getElementById('chart-container')
  if (!dom) return
  if (!barChart) {
    barChart = echarts.init(dom)
    window.addEventListener('resize', () => barChart?.resize())
  }

  const roomNames = usageData.value.map(room => room.roomName)
  const reservationRates = usageData.value.map(room =>
    (room.reservedSlots / room.totalSlots * 100).toFixed(1)
  )

  barChart.setOption({
    title: { text: '自习室预约率', left: 'center' },
    tooltip: {
      trigger: 'axis',
      formatter: (params: {name: string, value: number}[]) => params && params[0] ? `${params[0].name}: ${params[0].value}%` : ''
    },
    xAxis: { type: 'category', data: roomNames, axisLabel: { rotate: 30 } },
    yAxis: { type: 'value', max: 100, axisLabel: { formatter: '{value} %' } },
    series: [{
      type: 'bar',
      data: reservationRates,
      barWidth: '50%',
      itemStyle: { color: '#42b983' },
      label: {
        show: true,
        position: 'top',
        formatter: '{c}%'
      }
    }]
  })

  barChart.off('click')
  barChart.on('click', (params) => {
    selectedRoomNameL.value = params.name
    counterT.value++  // 触发折线图更新
  })
}

// 折线图绘制
let lineChart: echarts.ECharts | null = null
function drawLineChart(data: { date: string, rate: number }[]) {
  const dom = document.getElementById('line-chart')
  if (!dom) return
  if (!lineChart) {
    lineChart = echarts.init(dom)
    window.addEventListener('resize', () => lineChart?.resize())
  }

  lineChart.setOption({
    title: { text: '预约率变化趋势', left: 'center' },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: data.map(d => d.date),
      axisLabel: { rotate: 30 }
    },
    yAxis: {
      type: 'value',
      max: 100,
      axisLabel: { formatter: '{value}%' }
    },
    series: [{
      type: 'line',
      data: data.map(d => d.rate*100),
      smooth: true,
      itemStyle: { color: '#007BFF' },
      label: {
        show: true,
        position: 'top',
        formatter: '{c}%'
      }
    }]
  })
}
let pieChartAll: echarts.ECharts | null = null
let pieChartRoom: echarts.ECharts | null = null

function drawPieAllTimeSlots() {
  const dom = document.getElementById('pie-chart-all')
  if (!dom) return
  if (!pieChartAll) {
    pieChartAll = echarts.init(dom)
    window.addEventListener('resize', () => pieChartAll?.resize())
  }

  const rawData = timeSlotsData.value?.[0] || {}  // 从新接口中取
  const data = Object.entries(rawData).map(([time, roomMap]) => {
    const total = Object.values(roomMap).reduce((a, b) => a + Number(b), 0)
    return { name: time, value: total }
  })

  pieChartAll.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      type: 'pie',
      radius: '60%',
      center: ['50%', '50%'],
      data,
      label: { formatter: '{b}: {c} ({d}%)' }
    }]
  })
}

function drawPieRoomTimeSlots() {
  const dom = document.getElementById('pie-chart-room')
  if (!dom) return
  if (!pieChartRoom) {
    pieChartRoom = echarts.init(dom)
    window.addEventListener('resize', () => pieChartRoom?.resize())
  }

  const rawData = timeSlotsData.value?.[0] || {}
  const data: { name: string; value: number }[] = []

  for (const [time, roomMap] of Object.entries(rawData)) {
  const value = roomMap[selectedRoomNameP.value]
  if (typeof value === 'number') {
    data.push({ name: time, value })
  }
}

  pieChartRoom.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      type: 'pie',
      radius: '60%',
      center: ['50%', '50%'],
      data,
      label: { formatter: '{b}: {c} ({d}%)' }
    }]
  })
}
// 初次加载：刷新柱状图，选择第一个房间
watch(() => usageData.value, () => {
  if (usageData.value.length > 0 && usageData.value[0]) {
    selectedRoomNameL.value = usageData.value[0].roomName
    selectedRoomNameP.value = usageData.value[0].roomName
    counterT.value++
  }
})
// 柱状图：监听 list 更新
watch(() => usageData.value, async () => {
  await nextTick()
  drawBarChart()
})
//饼图（总体时间段预约）：监听 timeSlotsData 更新
watch(() => timeSlotsData.value, async () => {
  await nextTick()
  drawPieAllTimeSlots()
})
//饼图（单个房间时间段预约）：监听 selectedRoomNameP 或 timeSlotsData 更新
watch([() => selectedRoomNameP.value, () => timeSlotsData.value], async () => {
  await nextTick()
  drawPieRoomTimeSlots()
})
// 折线图：监听 trend 更新
watch(() => trendData.value, async (newTrend) => {
  if (newTrend && newTrend.length > 0) {
    await nextTick()
    drawLineChart(newTrend)
  }
})
onMounted(() => {
  refersh()
})
</script>
