<template>
  <q-page padding>
    <div class="q-gutter-md">
      <!-- 顶部筛选卡片 -->
      <q-card flat bordered class="q-pa-md">
        <div class="text-h6 q-mb-md">座位故障管理</div>
        <div class="row q-gutter-md items-end">
          <div class="col-auto">
            <q-select
              dense filled
              v-model="filter.status"
              :options="statusOptions"
              emit-value
              map-options
              label="状态筛选"
              style="width: 120px"
              clearable
             />
          </div>
          <div class="col-auto">
            <q-input
              dense filled debounce="300"
              v-model="filter.keyword"
              label="搜索座位 / 房间"
              clearable
              style="width: 200px"
                >
              <template #append>
              <q-icon name="search" />
              </template>
            </q-input>
          </div>
        </div>
      </q-card>
      <q-table
        :rows="filteredFaults||[]"
        :columns="columns"
        row-key="id"
        flat bordered
        class="q-mt-sm"
      >
        <template #body-cell-status="props">
          <q-td :props="props">
            <q-chip :color="props.row.status === 'pending' ? 'orange' : 'green'" text-color="white" size="sm">
              {{ statusLabel(props.row.status) }}
            </q-chip>
          </q-td>
        </template>

        <template #body-cell-actions="props">
          <q-td :props="props">
            <q-btn
                flat round dense icon="check" color="positive"
                @click="confirmResolve(props.row)" v-if="props.row.status === 'active'"
                title="标记为已处理"
            />
            <q-btn
              flat round dense icon="delete" color="negative"
              @click="confirmDelete(props.row)"
              title="删除记录"
            />
          </q-td>
        </template>
      </q-table>
    </div>
    <!-- 删除确认弹窗 -->
      <q-dialog v-model="deleteDialog">
        <q-card>
          <q-card-section class="text-h6">确认删除</q-card-section>
          <q-card-section>你确定要删除这条故障记录吗？</q-card-section>
          <q-card-actions align="right">
            <q-btn flat label="取消" v-close-popup />
            <q-btn flat label="确认" color="negative" @click="deleteFault" />
          </q-card-actions>
        </q-card>
      </q-dialog>
      <!-- 标记为已处理确认弹窗 -->
      <q-dialog v-model="resolveDialog">
          <q-card>
              <q-card-section class="text-h6">确认操作</q-card-section>
              <q-card-section>你确定要将该故障标记为“已处理”吗？</q-card-section>
              <q-card-actions align="right">
              <q-btn flat label="取消" v-close-popup />
              <q-btn flat label="确认" color="positive" @click="resolveFault" />
              </q-card-actions>
          </q-card>
      </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import type {Ref} from 'vue'
import { useQuasar } from 'quasar'
import type{ Block } from 'src/components/models'
import { apiDeleteBlock, apiGetAllBlock, apiUpdateBlockStatus } from 'src/utils/api_utils/seat_block_api'
import dayjs from 'dayjs'
const $q = useQuasar()
const counter = ref(0)
const blocks: Ref<Block[]> = apiGetAllBlock(counter)
const resolveDialog = ref(false)
const faultToResolve = ref<Block | null>(null)
const filter = ref({
  status: null,
  keyword: '',
})
  const roomOptions = [
    { label: '全部', value: '' },
    { label: '1号自习室', value: 1 },
    { label: '2号自习室', value: 2 },
    { label: '3号自习室', value: 3 },
    { label: '4号自习室', value: 4 },
    { label: '5号自习室', value: 5 }
  ]
const statusOptions = [
  { label: '待处理', value: 'active' },
  { label: '已处理', value: 'fixed' },
]

const columns = [
  {
    name: 'seat',
    label: '座位号',
    field: (row: Block) => row.seat.code,
    align: 'left' as const,
  },
  {
    name: 'room',
    label: '房间',
    field: (row: Block) => roomOptions.find(r => r.value === row.seat.studyRoomId)?.label || '',
    align: 'left' as const,
  },
  {
    name: 'reason',
    label: '故障原因',
    field: 'reason',
    align: 'left' as const,
  },
  {
    name: 'time',
    label: '报告时间',
    field: (row: Block) => dayjs(row.createTime).format('YYYY-MM-DD HH:mm'),
    align: 'left' as const,
  },
  {
    name: 'status',
    label: '状态',
    field: 'status',
    align: 'center' as const,
  },
  {
    name: 'actions',
    label: '操作',
    field: 'actions',
    align: 'center' as const,
  },
]

const statusLabel = (status: string) => status === 'active' ? '待处理' : '已处理'

const filteredFaults = computed(() => {
  return blocks.value?.filter((fault: Block) => {
    const matchStatus = !filter.value.status || fault.status === filter.value.status
    const keyword = (filter.value.keyword ?? '').toLowerCase()
     // 加空值判断
    const seatCode = fault.seat?.code ?? ''
    const roomLabel = roomOptions.find(r => r.value === fault.seat?.studyRoomId)?.label ?? ''

    const matchKeyword =
      seatCode.toLowerCase().includes(keyword) || roomLabel.toLowerCase().includes(keyword)
    return matchStatus && matchKeyword
  })
})

const deleteDialog = ref(false)
const faultToDelete = ref<Block | null>(null)

function confirmDelete(row: Block) {
  faultToDelete.value = row
  deleteDialog.value = true
}
function refresh(){
    counter.value++
}
async function deleteFault() {
  const res = await apiDeleteBlock(faultToDelete.value?.seat.id||0)
  if(res){
    $q.notify({ type: 'positive', message: '删除故障成功' })
  }
  deleteDialog.value = false
  refresh()
}

function confirmResolve(row: Block) {
  faultToResolve.value = row
  resolveDialog.value = true
}

async function resolveFault() {
  const res = await apiUpdateBlockStatus(faultToResolve.value?.seat.id||0,'fixed')
  if(res){
    $q.notify({ type: 'positive', message: '标记为已处理成功' })
  }
  resolveDialog.value = false
  refresh()
}
onMounted(()=>{
   refresh()
})
</script>

