<template>
  <q-page class="q-pa-md">
    <q-card>
      <q-card-section class="row items-center justify-between">
        <div class="text-h6">座位管理</div>
        <q-btn color="primary" icon="add" label="添加座位" @click="openAddDialog" />
      </q-card-section>
    </q-card>

    <q-separator spaced />

    <div class="q-mt-md">
      <q-expansion-item
        v-for="room in rooms"
        :key="room.id"
        expand-separator
        header-class="text-subtitle1 text-weight-bold text-primary"
        class="q-mb-sm"
        icon="meeting_room"
        :label="room.name"
      >
        <q-card flat bordered class="q-pa-sm bg-grey-1">
          <div class="row q-col-gutter-sm">
            <q-chip
              v-for="seat in getSeatsByRoom(room.id)"
              :key="seat.id"
              icon="event_seat"
              :class="['seat-chip q-ma-xs', getSeatChipClass(seat.status)]"
              clickable
              @click="editSeat(seat)"
            >
              <div class="chip-content">
                <span class="text-truncate">座位 {{ seat.code }}</span>
                <span v-if="seat.status === 'disabled'" class="status-badge">禁用</span>
                <span v-else-if="seat.status === 'reserved'" class="status-badge">已预约</span>
                <q-btn dense flat icon="warning" class="fault-btn" @click.stop="openFaultDialog(seat)" />
                <q-btn dense flat icon="delete" class="delete-btn" @click.stop="requestDelete(seat.id)" />
              </div>
            </q-chip>
          </div>
        </q-card>
      </q-expansion-item>
    </div>

    <!-- 添加/编辑座位对话框 -->
    <q-dialog v-model="seatDialogVisible">
      <q-card style="min-width: 300px">
        <q-card-section>
          <div class="text-h6">{{ isEdit ? '编辑座位' : '添加座位' }}</div>
        </q-card-section>
        <q-card-section class="q-gutter-md">
          <q-input v-model.number="seatForm.studyRoomId" label="房间号" type="number" />
          <q-input v-model="seatForm.code" label="座位号" />
          <q-input v-model="description" label="描述" type="textarea" />
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="取消" v-close-popup />
          <q-btn color="primary" label="保存" @click="saveSeat" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- 故障登记 -->
    <q-dialog v-model="faultDialogVisible" persistent>
      <q-card style="min-width: 300px">
        <q-card-section>
          <div class="text-h6">登记座位故障</div>
        </q-card-section>
        <q-card-section class="q-gutter-md">
          <div>座位号: {{ faultSeat?.code }}</div>
          <q-input v-model="faultDescription" label="故障原因 / 备注" type="textarea" />
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="取消" v-close-popup @click="closeFaultDialog" />
          <q-btn color="negative" label="确认" @click="submitFault" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- 删除确认 -->
    <q-dialog v-model="confirmDeleteDialog" persistent>
      <q-card>
        <q-card-section class="text-h6">确认删除</q-card-section>
        <q-card-section>确定要删除这个座位吗？</q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="取消" color="primary" v-close-popup @click="cancelDelete" />
          <q-btn flat label="确认" color="negative" @click="confirmDelete" />
        </q-card-actions>
      </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useQuasar } from 'quasar'
import type { Seat } from 'src/components/models'
import { apiGetAllRoom } from 'src/utils/api_utils/room_api'
import { apiCreateSeat, apiDeleteSeat, apiGetSeatAvailability } from 'src/utils/api_utils/seat_api'
import { apiCreateBlcok } from 'src/utils/api_utils/seat_block_api'

interface SeatForm {
  id: number | null
  code: string | null
  studyRoomId: number | null
}

const $q = useQuasar()
const seatForm = ref<SeatForm>({ id: null, code: null, studyRoomId: null })
const description = ref('')
const counter = ref(0)

// 日期和时间范围参数
const selectedDate = ref(new Date().toISOString().split('T')[0])
const startHour = ref(8)
const endHour = ref(22)

const { list: seats } = apiGetSeatAvailability(counter, null, selectedDate, startHour, endHour)
const { list: rooms } = apiGetAllRoom(counter)

const seatDialogVisible = ref(false)
const isEdit = ref(false)
const confirmDeleteDialog = ref(false)
const seatToDelete = ref<number | null>(null)
const faultDialogVisible = ref(false)
const faultSeat = ref<Seat | null>(null)
const faultDescription = ref('')
const faultStartTime = ref<string>('')
const faultEndTime = ref<string>('')

const getSeatsByRoom = (roomId: number) =>
  seats.value ? seats.value.filter((seat: Seat) => seat.studyRoomId === roomId) : []

function getSeatChipClass(status: string) {
  switch (status) {
    case 'disabled':
      return 'seat-chip-disabled'
    case 'reserved':
      return 'seat-chip-reserved'
    default:
      return 'seat-chip-available'
  }
}

function refresh() {
  counter.value++
}

function openAddDialog() {
  isEdit.value = false
  seatForm.value = { id: null, code: null, studyRoomId: null }
  seatDialogVisible.value = true
}

function editSeat(seat: Seat) {
  isEdit.value = true
  seatForm.value = { ...seat }
  seatDialogVisible.value = true
}

function openFaultDialog(seat: Seat) {
  faultSeat.value = seat
  faultDescription.value = ''
  faultDialogVisible.value = true
}

function closeFaultDialog() {
  faultDialogVisible.value = false
  faultSeat.value = null
  faultDescription.value = ''
}

async function submitFault() {
  if (!faultDescription.value.trim()) {
    $q.notify({ type: 'negative', message: '请填写故障原因' })
    return
  }
  const data = {
    seatId: faultSeat.value?.id || 0,
    reason: faultDescription.value,
  }
  const res = await apiCreateBlcok(data)
  if(res){
    $q.notify({ type: 'positive', message: '添加故障成功' })
  }
  faultDialogVisible.value = false
  refresh()
}

async function saveSeat() {
  if (!seatForm.value.code || !seatForm.value.studyRoomId) {
    $q.notify({ type: 'negative', message: '请填写完整的座位号和房间号' })
    return
  }

  const seatData = { ...seatForm.value, description: description.value }
  const res = await apiCreateSeat(seatData)
  if(res){
    $q.notify({ type: 'positive', message: '添加座位成功' })
  }
  refresh()
  seatDialogVisible.value = false
}

function requestDelete(seatId: number) {
  seatToDelete.value = seatId
  confirmDeleteDialog.value = true
}

async function confirmDelete() {
  if (seatToDelete.value !== null) {
    const res = await apiDeleteSeat(seatToDelete.value)
    if(res){
      $q.notify({ type: 'positive', message: '删除座位成功' })
    }
    seatToDelete.value = null
    confirmDeleteDialog.value = false
    refresh()
  }
}

function cancelDelete() {
  seatToDelete.value = null
  confirmDeleteDialog.value = false
}

onMounted(() => {
  refresh()
})
</script>

<style scoped>
.q-expansion-item {
  border: 1px solid #ddd;
  border-radius: 12px;
  background-color: #f9f9f9;
  transition: all 0.3s ease;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
}
.q-expansion-item:hover {
  background-color: #f1f1f1;
}

.q-card.flat.bordered {
  border-radius: 12px;
  background-color: #ffffff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  padding: 12px;
}

/* 自适应网格布局，支持响应式列数 */
.q-card .row.q-col-gutter-sm {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 8px;
}

/* 座位 chip 样式 */
.seat-chip {
  width: 100%; /* ✅ 新增，强制占满 grid 单元宽度 */
  height: 42px;
  display: flex !important;
  align-items: center;
  justify-content: space-between;
  padding: 0 10px;
  border-radius: 8px;
  background-color: #e0f7fa;
  color: #006064;
  font-weight: 500;
  transition: background-color 0.2s ease;
  box-shadow: 0 0 0 1px #b2ebf2 inset;
}
.seat-chip:hover {
  background-color: #b2ebf2; /* hover 稍微加深 */
}

/* 可用状态 - 浅蓝 */
.seat-chip-available {
  background-color: #e0f7fa;
  color: #006064;
  box-shadow: 0 0 0 1px #b2ebf2 inset;
}

/* 已预约状态 - 橙色 */
.seat-chip-reserved {
  background-color: #fff3e0;
  color: #e65100;
  box-shadow: 0 0 0 1px #ffe0b2 inset;
}

/* 禁用状态 - 灰色 */
.seat-chip-disabled {
  background-color: #eceff1;
  color: #607d8b;
  box-shadow: 0 0 0 1px #cfd8dc inset;
  cursor: not-allowed;
}

/* 状态标签 */
.status-badge {
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  margin-left: 4px;
  background-color: rgba(0, 0, 0, 0.1);
}

/* chip 内容布局 */
.chip-content {
  display: flex;
  align-items: center;
  width: 100%;
  overflow: hidden;
}

/* 座位号 */
.chip-content span {
  flex: 1 1 auto;
  min-width: 0;
  font-size: 14px;
  white-space: normal; /* ✅ 从 nowrap 改为 normal 或移除，以允许换行 */
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 按钮样式 */
.fault-btn {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  margin-left: 4px;
  color: #f3aa01;
}

.delete-btn {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  margin-left: 4px;
  color: #d32f2f;
}
.fault-btn:hover,
.delete-btn:hover {
  background-color: rgba(211, 47, 47, 0.1);
  border-radius: 50%;
}
</style>
