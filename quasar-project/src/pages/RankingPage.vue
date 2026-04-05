<template>
  <q-page padding>
    <div class="q-gutter-md">
      <!-- 筛选卡片 -->
      <q-card flat bordered class="q-pa-md">
        <div class="text-h6 q-mb-md">预约排行榜</div>
        <div class="row q-gutter-md items-end">
          <div class="col-auto">
            <q-input v-model="filters.keyword" label="搜索用户名/邮箱" dense filled debounce="300" style="width: 200px"
              :clearable="true" @clear="filters.keyword = ''"
            />
          </div>

          <div class="col-auto">
            <q-input v-model="dateRangeDisplay" label="日期范围" dense filled readonly style="width: 220px">
              <template v-slot:append>
                <q-icon name="event" />
              </template>
              <q-popup-proxy transition-show="scale" transition-hide="scale" ref="datePopup">
                <q-date
                  v-model="filters.dateRange"
                  range
                  mask="YYYY-MM-DD"
                  @update:model-value="updateDateRangeDisplay"
                />
              </q-popup-proxy>
            </q-input>
          </div>
          <div class="col-auto">
            <q-select
              v-model="selectedYear"
              :options="yearOptions"
              label="年份"
              dense filled style="width: 100px"
              @update:model-value="updateDateRangeByYearMonth"
            />
          </div>

          <div class="col-auto">
            <q-select
              v-model="selectedMonth"
              :options="monthOptions"
              option-value="value"
              option-label="label"
              emit-value
              map-options
              label="月份"
              dense filled style="width: 100px"
              @update:model-value="updateDateRangeByYearMonth"
            />
          </div>

          <div class="col-auto">
            <q-btn label="导出 Excel" icon="download" color="secondary" @click="exportToExcel" flat />
          </div>

          <div class="col-auto">
            <q-btn icon="refresh" round dense flat @click="refresh" label="重置"/>
          </div>
        </div>
      </q-card>

      <!-- 排行表格 -->
      <q-table
        class="q-mt-md"
        flat bordered square dense
        :rows="filteredRanking"
        :columns="columns"
        row-key="userId"
        :loading="rankingLoading"
        :rows-per-page-options="[10, 20, 50]"
        separator="horizontal"
      >
        <template v-slot:no-data>
          <div class="text-grey text-center q-pa-lg">
            <q-icon name="sentiment_dissatisfied" size="lg" />
            <div class="q-mt-sm">暂无符合条件的记录</div>
          </div>
        </template>
      </q-table>

      <!-- 错误提示 -->
      <div v-if="rankingError" class="q-mt-md">
        <q-banner class="text-white bg-negative" rounded>
          <template v-slot:avatar>
            <q-icon name="error" />
          </template>
          获取预约排名数据失败：{{ rankingError }}
        </q-banner>
      </div>
    </div>
  </q-page>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { exportFile, useQuasar } from 'quasar'
// 假设你已实现该接口
import { apiGetReservationRanking } from 'src/utils/api_utils/reservation_api'
import type{ RevervationRanking } from 'src/components/models'

const $q = useQuasar()
// 移除独立的loading变量，使用API返回的loading状态
const counter = ref(0)
// 年、月选项
const currentYear = new Date().getFullYear()

const filters = reactive({
  keyword: '',
  dateRange: { 
    from: `${currentYear}-01-01`,
    to: `${currentYear}-12-31`
    }
})
const startDate = ref(filters.dateRange.from + ' 00:00:00')
const endDate = ref(filters.dateRange.to + ' 23:59:59')
// 选中的年/月
const selectedYear = ref(new Date().getFullYear())
const selectedMonth = ref(0) // 0 表示全年

const yearOptions = Array.from({ length: 5 }, (_, i) => currentYear - i) // 近 5 年
const monthOptions = [
  { label: '全部', value: 0 },
  { label: '1月', value: 1 },
  { label: '2月', value: 2 },
  { label: '3月', value: 3 },
  { label: '4月', value: 4 },
  { label: '5月', value: 5 },
  { label: '6月', value: 6 },
  { label: '7月', value: 7 },
  { label: '8月', value: 8 },
  { label: '9月', value: 9 },
  { label: '10月', value: 10 },
  { label: '11月', value: 11 },
  { label: '12月', value: 12 },
]

// 使用改进后的API
const { data: rankingData, loading: rankingLoading, error: rankingError } = apiGetReservationRanking(counter, startDate, endDate)
const dateRangeDisplay = ref('')
function updateDateRangeDisplay() {
  if (filters.dateRange) {
    const { from, to } = filters.dateRange
    dateRangeDisplay.value = `${from} ~ ${to}`
  } else {
    dateRangeDisplay.value = ''
  }
}
function refresh(){
    filters.keyword = ''
    dateRangeDisplay.value = ''
      // 新增的 reset 部分：
    selectedYear.value = new Date().getFullYear()
    console.log('重置年份:', selectedYear.value)
    selectedMonth.value = 0

    // 因为你希望 dateRangeDisplay 也和 selectedYear/Month 一致，手动触发更新
    updateDateRangeByYearMonth()
}
function refreshweb(){
  counter.value++
}
// 更新日期范围
function updateDateRangeByYearMonth() {
  
  const year = selectedYear.value
  const month = selectedMonth.value
  console.log(`更新日期范围: ${year}-${month}`)
  if (month === 0) {
    // 全年
    filters.dateRange = {
      from: `${year}-01-01`,
      to: `${year}-12-31`
    }
    console.log('设置为全年:', filters.dateRange)
  } else {
    const start = new Date(year, month - 1, 1)
    const end = new Date(year, month, 0) // 当月最后一天
    
    const formatDate = (d: Date) => d.toISOString().slice(0, 10)

    filters.dateRange = {
      from: formatDate(start),
      to: formatDate(end)
    }
  }
  updateDateRangeDisplay()
}
const filteredRanking = computed(() => {
  if (!rankingData.value) return []
  const keyword = filters.keyword.trim()
  return [...rankingData.value]
    .filter(item =>
      !filters.keyword ||
      (item.nickname && item.nickname.includes(keyword)) ||
      (item.email && item.email.includes(keyword))
    )
    .sort((a, b) => b.total - a.total)
    .map((item, index) => ({
      ...item,
      rank: index + 1
    }))
})

const columns = [
  { name: 'rank', label: '排名', align: 'center' as const,field: 'rank',},
  { name: 'nickname', label: '用户名', field: 'nickname', align: 'left' as const},
  { name: 'email', label: '邮箱', field: 'email', align: 'left' as const},
  { name: 'total', label: '预约次数', field: 'total', align: 'center' as const, sortable: true },
  { name: 'completed', label: '完成', field: 'completed', align: 'center' as const},
  { name: 'absent', label: '缺席', field: 'absent', align: 'center' as const},
  {
    name: 'rate',
    label: '完成率',
    field: (row:RevervationRanking) => `${Math.round((row.completed / (row.total || 1)) * 100)}%`,
    align: 'center'as const,
    sortable: true,
  }
]

function exportToExcel() {
  const bom = '\uFEFF'
  const content = ['用户名,邮箱,预约次数,完成,缺席,完成率']
  filteredRanking.value.forEach(r => {
    const rate = `${Math.round((r.completed / (r.total || 1)) * 100)}%`
    content.push(`${r.nickname},${r.email},${r.total},${r.completed},${r.absent},${rate}`)
  })
  const status = exportFile('reservation_ranking.csv', bom + content.join('\n'), 'text/csv')
  if (!status) {
    $q.notify({ type: 'negative', message: '导出失败' })
  }
}
watch(() => filters.dateRange, val => {
  startDate.value = val.from + ' 00:00:00'
  endDate.value = val.to + ' 23:59:59'
})

onMounted(() => {
  console.log("rankingData",rankingData.value)
  refreshweb()
  updateDateRangeDisplay()
})
</script>
