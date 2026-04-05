<template>
  <q-page class="q-pa-md">
    <q-card class="q-pa-md">
      <q-card-section>
        <div class="text-h6">📋 我的预约</div>
      </q-card-section>
      <q-table :rows="sortedReservations" :columns="columns" row-key="id">
        <!-- 操作列插槽 -->
        <template v-slot:body-cell-action="props">
          <q-td :props="props">
            <q-btn
              flat
              label="编辑"
              color="primary"
              class="q-mr-sm"
              v-if="props.row.status === 'active'"
              @click="openDialog(props.row)"
            />
            <q-btn
              flat
              label="取消"
              color="negative"
              v-if="props.row.status === 'active'"
              @click="openCancelDialog(props.row)"
            />
          </q-td>
        </template>
      </q-table>

      <!-- 编辑弹窗 -->
      <q-dialog v-model="editdialogOpen" v-if="editingReservation">
        <q-card style="max-width: 600px; width: 100%">
          <q-card-section>
            <div class="text-h6">编辑预约</div>
          </q-card-section>

          <q-card-section>
            <q-form @submit.prevent="updateReservation">
              <q-input v-model="selectedDate" label="选择日期" type="date" class="q-mb-md" />
              <!-- 选择时间段 -->
              <q-select
                v-model="selectedTimeSlot"
                label="选择时间段"
                :options="timeSlotOptions"
                class="q-mb-md"
              />
            </q-form>
          </q-card-section>

          <q-card-actions align="right">
            <q-btn flat label="取消" color="secondary" @click="editdialogOpen = false" />
            <q-btn flat label="保存" color="primary" @click="updateReservation" />
          </q-card-actions>
        </q-card>
      </q-dialog>

      <!-- 取消确认弹窗 -->
      <q-dialog v-model="cancelDialogOpen" v-if="cancelTargetReservation">
        <q-card>
          <q-card-section>
            <div class="text-h6">确认取消预约</div>
          </q-card-section>

          <q-card-section>
            <div class="q-mb-sm">
              <div>房间号：{{ cancelTargetReservation.seat?.studyRoomId || '未知' }}</div>
              <div>座位号：{{ cancelTargetReservation.seat?.code || '未知' }}</div>
              <div>
                开始时间：{{ new Date(cancelTargetReservation.startTime).toLocaleString() }}
              </div>
              <div>结束时间：{{ new Date(cancelTargetReservation.endTime).toLocaleString() }}</div>
            </div>
            <div>是否确认取消该预约？</div>
          </q-card-section>

          <q-card-actions align="right">
            <q-btn flat label="关闭" color="secondary" @click="cancelDialogOpen = false" />
            <q-btn flat label="确认取消" color="negative" @click="confirmCancelReservation" />
          </q-card-actions>
        </q-card>
      </q-dialog>
    </q-card>
  </q-page>
</template>

<script setup lang="ts">
import { ref, onMounted, onActivated, computed } from 'vue';
import {
  apiGetMyReservation,
  apiUpdateRerservationTime,
  apiUpDateReservationStatus,
} from 'src/utils/api_utils/reservation_api';
import type { Reservation } from 'src/components/models';
import { useQuasar } from 'quasar';
import type { AxiosError } from 'axios';

const $q = useQuasar();
const counter = ref(0);
const editdialogOpen = ref(false);
const cancelDialogOpen = ref(false);
const editingReservation = ref<Reservation | null>(null);
const cancelTargetReservation = ref<Reservation | null>(null);
const selectedDate = ref<string>(''); // 例如 '2025-05-11'
const selectedTimeSlot = ref<string | null>(null);
// 打开编辑弹窗
// 房间选项
const roomOptions = [
  { label: '全部', value: '' },
  { label: '一号自习室', value: 1 },
  { label: '二号自习室', value: 2 },
  { label: '三号自习室', value: 3 },
  { label: '四号自习室', value: 4 },
  { label: '五号自习室', value: 5 },
];
const timeSlotOptions = [
  '08:00-09:00',
  '09:00-10:00',
  '10:00-11:00',
  '11:00-12:00',
  '12:00-13:00',
  '13:00-14:00',
  '14:00-15:00',
  '15:00-16:00',
  '16:00-17:00',
  '17:00-18:00',
  '18:00-19:00',
  '19:00-20:00',
];
// 表格列定义
const columns = [
  {
    name: 'seat_code',
    label: '座位号',
    field: (row: { seat: { code: string } }) => row.seat?.code,
    align: 'center' as const,
  },
  {
    name: 'room_id',
    label: '房间号',
    field: (row: { seat: { studyRoomId: number } }) => row.seat?.studyRoomId,
    format: (val: number) => {
      const found = roomOptions.find((option) => option.value === val);
      return found ? found.label : val;
    },
    align: 'center' as const,
  },
  {
    name: 'start_time',
    label: '开始时间',
    field: 'startTime',
    format: (val: string | number | Date) => new Date(val).toLocaleString(),
    align: 'center' as const,
  },
  {
    name: 'end_time',
    label: '结束时间',
    field: 'endTime',
    format: (val: string | number | Date) => new Date(val).toLocaleString(),
    align: 'center' as const,
  },
  {
    name: 'status',
    label: '状态',
    field: 'status',
    format: (val: string) =>
      ({ active: '已预约', canceled: '已取消', completed: '已完成', late: '迟到', absent: '缺席' })[
        val
      ] || val,
    align: 'center' as const,
  },
  {
    name: 'action',
    label: '操作',
    field: 'action',
    align: 'center' as const,
  },
];

const { list: reservations, error, isLoading } = apiGetMyReservation(counter);
const sortedReservations = computed(() => {
  return (reservations.value || []).slice().sort((a, b) => {
    return new Date(a.startTime).getTime() - new Date(b.startTime).getTime();
  });
});
// 小时段解析
const start_hour = computed<number | null>(() => {
  if (!selectedTimeSlot.value || !selectedTimeSlot.value.includes('-')) return null;
  const [start] = selectedTimeSlot.value.split('-');
  if (!start || !start.includes(':')) return null;
  const hour = Number(start.split(':')[0]);
  return isNaN(hour) ? null : hour;
});
const end_hour = computed<number | null>(() => {
  if (!selectedTimeSlot.value || !selectedTimeSlot.value.includes('-')) return null;
  const [, end] = selectedTimeSlot.value.split('-');
  if (!end || !end.includes(':')) return null;
  const hour = Number(end.split(':')[0]);
  return isNaN(hour) ? null : hour;
});
function refresh() {
  counter.value++;
}
function openDialog(row: Reservation) {
  editingReservation.value = { ...row };
  // 提取年月日
  const start = new Date(row.startTime);
  selectedDate.value = start.toISOString().slice(0, 10); // 'YYYY-MM-DD'
  // 提取小时段（例如从 '08:00:00' 取 '08:00-09:00'）
  const hour = start.getHours();
  selectedTimeSlot.value = `${String(hour).padStart(2, '0')}:00-${String(hour + 1).padStart(2, '0')}:00`;
  editdialogOpen.value = true;
}

// 打开取消确认弹窗
function openCancelDialog(row: Reservation) {
  cancelTargetReservation.value = { ...row };
  cancelDialogOpen.value = true;
}

// 确认取消预约
async function confirmCancelReservation() {
  if (!cancelTargetReservation.value) return;
  try {
    const res = await apiUpDateReservationStatus(cancelTargetReservation.value.id, 'canceled');
    if(res){
      $q.notify({ type: 'positive', message: '取消预约成功' })
    }
    console.log('已确认取消:', cancelTargetReservation.value.id);
    cancelDialogOpen.value = false;
    refresh();
  } catch (err) {
    console.error('取消失败', err);
  }
}

// 更新预约信息（发送到后端）
async function updateReservation() {
  const updatedReservation = {
    id: editingReservation.value?.id ?? 0, // 默认值为 0
    date: selectedDate.value,
    startHour: start_hour.value ?? 0, // 默认值为 0
    endHour: end_hour.value ?? 0, // 默认值为 0
  };
  try {
    const res = await apiUpdateRerservationTime(updatedReservation);
    if(res){
      $q.notify({ type: 'positive', message: '更新预约成功' })
    }
    editdialogOpen.value = false;
    refresh();
  } catch (err) {
    console.error('更新失败', err);
  }
}
onMounted(refresh);
onActivated(refresh);
</script>

<style scoped>
.q-table td {
  vertical-align: middle;
}
</style>
