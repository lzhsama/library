<template>
  <q-page class="q-pa-md">
    <q-card class="q-pa-md">
      <q-card-section>
        <div class="text-h6">📋 举报信息管理</div>
      </q-card-section>

      <q-table
        :rows="reports||[]"
        :columns="columns"
        row-key="id"
        flat
        dense
        separator="horizontal"
      >
        <template v-slot:body-cell-actions="props">
            <q-td align="center">
                <div class="row justify-center items-center">
                <q-btn
                    dense
                    flat
                    color="primary"
                    icon="visibility"
                    @click="viewDetail(props.row)"
                    label="查看"
                />
                <q-btn
                    v-if="props.row.status === 'pending'"
                    dense
                    flat
                    color="positive"
                    icon="check_circle"
                    @click="askStatusUpdate(props.row, 'resolved')"
                    label="完成"
                    class="q-ml-sm"
                />
                <q-btn
                    v-if="props.row.status === 'pending'"
                    dense
                    flat
                    color="negative"
                    icon="cancel"
                    @click="askStatusUpdate(props.row, 'rejected')"
                    label="拒绝"
                    class="q-ml-sm"
                />
                </div>
            </q-td>
        </template>
      </q-table>
    </q-card>

    <!-- 举报详情对话框 -->
    <q-dialog v-model="detailDialog">
      <q-card style="min-width: 400px; max-width: 90vw">
        <q-card-section>
          <div class="text-h6">举报详情</div>
        </q-card-section>
        <q-card-section>
          <div><strong>说明：</strong>{{ description || '（无）' }}</div>
          <div class="q-mt-md"><strong>图片：</strong></div>
          <div class="row q-col-gutter-sm q-mt-sm">
            <q-img
              v-for="(detailimage,index) in detailImages"
              :key="detailimage.id"
              :src="imageOssBaseUrl+String(detailimage.url)"
              style="width: 100px; height: 100px"
              spinner-color="primary"
              class="rounded-borders"
              :alt="'举报图片' + (index + 1)"
              @click="viewImage(imageOssBaseUrl + String(detailimage.url))"
            />
          </div>
        </q-card-section>
        <q-card-actions align="right">
          <q-btn flat label="关闭" @click="detailDialog = false" />
        </q-card-actions>
      </q-card>
    </q-dialog>

    <!-- 图片放大预览 -->
    <q-dialog v-model="imageDialog">
      <q-img :src="previewImage" style="max-width: 90vw; max-height: 90vh" />
    </q-dialog>
    <q-dialog v-model="confirmDialog">
        <q-card>
            <q-card-section class="row items-center q-pa-sm">
                <q-icon name="warning" color="warning" size="md" class="q-mr-sm" />
                <div class="text-subtitle1">
                    确认将该举报标记为{{ confirmStatus === 'resolved' ? '"完成"' : '"拒绝"' }}？
                </div>
                </q-card-section>

                <q-card-actions align="right">
                <q-btn flat label="取消" v-close-popup />
                <q-btn color="primary" label="确认" @click="confirmUpdateStatus" />
            </q-card-actions>
        </q-card>
    </q-dialog>
  </q-page>
</template>

<script setup lang="ts">
import { apiGetAllReports, apiUpdateReportStatus } from 'src/utils/api_utils/report_api'
import { ref, onMounted } from 'vue'
import type { Report,ReportImage } from 'src/components/models'
import { imageOssBaseUrl } from 'src/utils/basic_url'
import { useQuasar } from 'quasar'
const detailDialog = ref(false)
const $q = useQuasar()
const imageDialog = ref(false)
const previewImage = ref('')
const detailImages = ref<ReportImage[]>()
const description = ref('')
const confirmDialog = ref(false)
const confirmStatus = ref<'resolved' | 'rejected' | null>(null)
const selectedReport = ref<Report | null>(null)
const roomOptions = [
  { label: '全部', value: '' },
  { label: '一号自习室', value: 1 },
  { label: '二号自习室', value: 2 },
  { label: '三号自习室', value: 3 },
  { label: '四号自习室', value: 4 },
  { label: '五号自习室', value: 5 },
]
const statusLabelMap = {
  pending: '进行中',
  resolved: '已完成',
  rejected: '已拒绝',
}
const columns = [
  { name: 'id', label: '编号', field: 'id', sortable: true ,align:'center' as const},
  { name:' nickname',label:'用户名',
    field:(row:Report)=>row.reporter.nickname
  },
  { name: 'room_name',
    label: '房间名称',
    field: (row:Report)=> row.roomId,
    format: (val: number) => {
      const room = roomOptions.find((room) => room.value === val)
      return room ? room.label : '未知房间'
    },
    align:'center' as const
  },
  { name: 'seat_code', label: '座位编号', field: (row:Report)=>row.seat.code ,align:'center' as const},
  { name:'reported_nickname',label:'被举报用户名',
    field:(row:Report)=>row.reportedNickname,
    align:'center' as const
  },
  { name: 'created_at', label: '创建时间', field: 'createTime',
    format: (val: string) => {
    const date = new Date(val)
    const yyyy = date.getFullYear()
    const mm = String(date.getMonth() + 1).padStart(2, '0')
    const dd = String(date.getDate()).padStart(2, '0')
    const hh = String(date.getHours()).padStart(2, '0')
    const min = String(date.getMinutes()).padStart(2, '0')
    return `${yyyy}-${mm}-${dd} ${hh}:${min}`
  },
    sortable: true ,
    align:'center' as const},
  { name: 'status', label: '状态',
    field: 'status',
    format: (val: keyof typeof statusLabelMap) => {
    const status = statusLabelMap[val]
    return status ? status : '未知状态'
    },
    align:'center' as const
  },
  { name: 'actions', label: '操作', field: 'actions' ,align:'center' as const},
]
const counter = ref(0)
const { list:reports, error } =  apiGetAllReports(counter)

 function viewDetail(row: Report) {
  description.value = row.description
  detailImages.value=row.reportImages
  detailDialog.value = true
  console.log(detailImages.value)
}
function refresh() {
  counter.value++
}
function askStatusUpdate(row: Report, status: 'resolved' | 'rejected') {
  selectedReport.value = row
  confirmStatus.value = status
  confirmDialog.value = true
}
function viewImage(url: string) {
  previewImage.value = url
  console.log('点击图片URL：', previewImage.value)
  imageDialog.value = true
}
async function confirmUpdateStatus() {
  if (!selectedReport.value || !confirmStatus.value) return
  const res = await apiUpdateReportStatus(selectedReport.value.id, confirmStatus.value)
  if(res){
    $q.notify({ type: 'positive', message: '更新举报状态成功' })
  }
  confirmDialog.value = false
  refresh()
}
onMounted(()=>{
    refresh()
})
</script>
