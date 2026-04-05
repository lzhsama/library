<template>
  <q-page padding>
    <div class="q-gutter-md">
      <!-- 顶部筛选卡片 -->
      <q-card flat bordered class="q-pa-md">
        <div class="text-h6 q-mb-md">预约管理</div>
        <div class="row q-gutter-md items-end">
          <div class="col-auto">
            <q-input v-model="filters.keyword" label="搜索用户名" dense filled debounce="300" style="width: 160px" />
          </div>

          <div class="col-auto">
            <q-select v-model="filters.status" :options="statusOptions" label="预约状态" dense filled emit-value map-options style="width: 130px" />
          </div>
          <div class="col-auto">
            <div @click="datePopup = true" class="cursor-pointer">
              <q-input
                v-model="dateDisplay"
                label="预约日期"
                dense
                filled
                readonly
                :input-style="{ pointerEvents: 'none' }"
                style="width: 160px"
              >
                <template v-slot:append>
                  <q-icon name="event" />
                </template>
                <q-popup-proxy v-model="datePopup" transition-show="scale" transition-hide="scale">
                  <q-date v-model="filters.date" mask="YYYY-MM-DD" @update:model-value="updateDateDisplay" />
                </q-popup-proxy>
              </q-input>
            </div>
          </div>

          <div class="col-auto">
            <q-btn label="导出 Excel" icon="download" color="secondary" @click="exportToExcel" flat />
          </div>

          <div class="col-auto">
            <q-btn round dense icon="refresh" @click="refresh" color="grey-6" flat />
          </div>
        </div>
      </q-card>

      <!-- 数据表格 -->
      <q-table
        class="q-mt-md"
        flat bordered square dense
        :rows="filteredReservations || []"
        :columns="columns"
        row-key="id"
        :loading="loading"
        v-model:pagination="pagination"
        :filter="filters.keyword"
        :rows-per-page-options="[5, 10, 20]"
        separator="horizontal"
      >
        <template v-slot:body="props">
          <q-tr :props="props">
            <q-td v-for="col in props.cols" :key="col.name" :props="props">
              <div
                v-if="col.name === 'status' || col.name === 'actions'"
                v-html="col.value"
                @click="col.name === 'actions' && handleActionClick(props.row)"
              />
              <div v-else>{{ col.value }}</div>
            </q-td>
          </q-tr>
        </template>

        <template v-slot:no-data>
          <div class="text-grey text-center q-pa-lg">
            <q-icon name="sentiment_dissatisfied" size="lg" />
            <div class="q-mt-sm">暂无符合条件的数据</div>
          </div>
        </template>
      </q-table>
    </div>

    <!-- 弹窗：预约详情 -->
    <q-dialog v-model="detailDialog">
      <q-card style="min-width: 500px; max-width: 90vw;">
        <q-card-section class="row items-center q-pb-none">
          <q-icon name="event_note" color="primary" class="q-mr-sm" />
          <div class="text-h6">预约详情</div>
        </q-card-section>

        <q-separator spaced />

        <q-card-section class="q-gutter-sm">
          <q-item-label><strong>用户名：</strong>{{ selected?.user.nickName }}</q-item-label>
          <q-item-label><strong>邮箱：</strong>{{ selected?.user.email }}</q-item-label>
          <q-item-label><strong>座位编号：</strong>{{ selected?.seat.code }}</q-item-label>
          <q-item-label><strong>时间：</strong>{{ selected?.startTime }} -{{ selected?.endTime }}</q-item-label>

          <q-select v-model="selectedStatus" :options="statusOptions.slice(1)" label="预约状态" dense filled emit-value map-options />
        </q-card-section>

        <q-separator spaced />

        <q-card-actions align="right">
          <q-btn flat label="取消" v-close-popup />
          <q-btn color="primary" label="保存" @click="saveStatus" unelevated />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>
<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { exportFile, useQuasar } from 'quasar'
import { apiGetAllReservations, apiUpDateReservationStatus } from 'src/utils/api_utils/reservation_api'
import type{ Reservation } from 'src/components/models'

const $q = useQuasar()

const filters = reactive({
  keyword: '',
  status: null,
  date: null as string | null
})

const datePopup = ref(false)
const dateDisplay = ref('')
function updateDateDisplay(date: string | null) {
  dateDisplay.value = date || ''
}
const counter = ref(0)
const {list:reservations,error} = apiGetAllReservations(counter)
const statusOptions = [
  { label: '全部', value: null },
  { label: '已预约', value: 'active' },
  { label: '已完成', value: 'completed' },
  { label: '已取消', value: 'cancelled' },
  { label: '缺席', value: 'absent' },
  { label:'迟到' ,value:'late' },
]
const roomOptions = [
  { label: '全部', value: '' },
  { label: '一号自习室', value: 1 },
  { label: '二号自习室', value: 2 },
  { label: '三号自习室', value: 3 },
  { label: '四号自习室', value: 4 },
  { label: '五号自习室', value: 5 },
]
const statusLabelMap = {
  active: '已预约',
  completed: '已完成',
  canceled: '已取消',
  absent:'缺席',
  late:'迟到',
}

const statusColorMap = {
  active: 'blue-4',
  completed: 'green-5',
  canceled: 'red-4',
  absent: 'orange-5'
}

const columns = [
  { name: '用户名',
    label: '用户名',
    field: (row: Reservation) => row.user.nickName || '',
    align: 'left' as const
  },
  {
    name: 'room_name',
    label: '房间名',
    field: (row: Reservation) => row.seat?.studyRoomId || '',
    align: 'left'as const ,
    format: (_val: number) => {
      const room = roomOptions.find(r => r.value === _val)
      return room ? room.label : '未知房间'
    }
  },
  {
    name: 'seat_code',
    label: '座位编号',
    field: (row: Reservation) => row.seat?.code || '',
    align: 'center' as const
  },
  {
    name: 'date',
    label: '日期',
    field: (row: Reservation) => row.startTime,
    align: 'center' as const,
    format: (_val: string, row: Reservation) => row.startTime.split('T')[0],
    sortable: true,
    sortMethod: (a: string, b: string) => new Date(a).getTime() - new Date(b).getTime()
  },
  {
    name: 'time_slot',
    label: '时间段',
    field: (row: Reservation) => row.startTime,
    align: 'center' as const,
    format: (_val: string, row: Reservation) => `${row.startTime.slice(11, 16)} - ${row.endTime.slice(11, 16)}`,
    sortable: true,
    sortMethod: (a: string, b: string) => new Date(a).getTime() - new Date(b).getTime()
  },
  {
    name: 'status',
    label: '状态',
    field: 'status',
    align: 'center' as const,
    format: (val: string) => {
      const color = statusColorMap[val as keyof typeof statusColorMap] || 'grey';
      const label = statusLabelMap[val as keyof typeof statusLabelMap] || '未知状态';
      return `<div class="q-chip q-chip--dense text-white bg-${color}">${label}</div>`;
    }
  },
  {
    name: 'actions',
    label: '操作',
    field: 'id',
    align: 'center'as const,
    sortable: false,
    format: () => `<span class="text-primary cursor-pointer">查看</span>`
  }
];
const filteredReservations = computed(() => {
  if (!reservations.value) return []
  console.log(filters)
  return reservations.value.filter(r => {
    const keyword = filters.keyword.trim()
    const matchesKeyword =
      keyword === '' || (r.user.nickName && r.user.nickName.includes(keyword))
    const matchesStatus =
      filters.status === null || r.status === filters.status

    const matchesDate =
      !filters.date || r.startTime.startsWith(filters.date)

    return matchesKeyword && matchesStatus && matchesDate
  })
})
const loading = ref(false)
const pagination = ref({ page: 1, rowsPerPage: 10 })
const detailDialog = ref(false)
const selected = ref<null | Reservation>(null)
const selectedStatus = computed({
  get: () => selected.value?.status || '',
  set: (value: string) => { if (selected.value) selected.value.status = value }
})
function refresh() {
  counter.value++
  filters.date = ''
  filters.keyword = ''
  filters.status = null
  dateDisplay.value = ''
}
function handleActionClick(row: NonNullable<typeof reservations.value>[number]) {
  selected.value = { ...row }
  detailDialog.value = true
}

async function saveStatus() {
  const item = selected.value
  if (!item) return

  const res = await apiUpDateReservationStatus(item.id, item.status)
  if (res) {
    $q.notify({ type: 'positive', message: '修改预约状态成功' })
    // 更新本地列表
    const index = reservations.value ? reservations.value.findIndex(r => r.id === item.id) : -1
    if (index !== -1 && reservations.value) {
      reservations.value[index] = { ...item }
    }
  }
  detailDialog.value = false
}

function exportToExcel() {
  const bom = '\uFEFF'  // UTF-8 BOM 头
  const content = ['用户名,用户邮箱,用户uuid,座位,日期,时间段,状态']
  if (reservations.value) {
    reservations.value.forEach(r => {
      content.push(`${r.user.nickName},${r.user.email},${r.user.uuid},${r.seat.code},${r.startTime},${r.endTime},${statusLabelMap[r.status as keyof typeof statusLabelMap] || r.status}`)
    })
  }
  const csvContent = bom + content.join('\n')
  const status = exportFile('reservations.xlsx', csvContent, 'text/csv')
  if (!status) {
    $q.notify({ type: 'negative', message: '导出失败' })
  }
}
onMounted(()=>{
  refresh()
})
</script>
