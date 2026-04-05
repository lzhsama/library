<template>
  <q-page class="q-pa-md">
    <q-card class="q-pa-md q-mx-auto" style="max-width: 500px">
      <q-card-section>
        <div class="text-h6">🚨 举报无座人占座</div>
        <div class="text-caption text-grey">请上传现场照片并填写说明</div>
      </q-card-section>

      <q-card-section>
        <q-input
          v-model="seatCode"
          label="座位编号"
          filled
          dense
          hint="如 A001、B002 等"
        />
        <q-input
          v-model="roomid"
          label="房间编号"
          filled
          dense
          hint="如 1、2 等"
        />
        <q-file
         v-model="files"
         label="上传现场照片（可多选）"
         accept="image/*"
         multiple
         filled
         dense
         class="q-mt-md"
         :counter="true"
        >
        <template v-slot:prepend>
          <q-icon name="photo_camera" />
        </template>
        </q-file>
        <q-input
          v-model="description"
          type="textarea"
          label="情况说明（选填）"
          autogrow
          filled
          class="q-mt-md"
        />
      </q-card-section>

      <q-card-actions align="right">
        <q-btn label="提交举报" color="negative" :disable="!files" @click="submitReport" />
      </q-card-actions>
    </q-card>

    <q-dialog v-model="dialogVisible">
  <q-card style="min-width: 300px; max-width: 90vw">
    <q-card-section>
      <div class="text-h6 text-negative">举报提交成功 ✅</div>
      <div class="q-mt-md text-body2">
        <div><strong>座位编号：</strong>{{ seatCode }}</div>
        <div><strong>房间编号：</strong>{{ roomid }}</div>
        <div v-if="description"><strong>说明：</strong>{{ description }}</div>
        <div><strong>照片数：</strong>{{ files.length }} 张</div>
      </div>
    </q-card-section>

    <q-card-actions align="right">
      <q-btn flat label="关闭" color="primary" @click="closedialog()" />
    </q-card-actions>
  </q-card>
</q-dialog>

  </q-page>
</template>

<script setup lang="ts">
import { useQuasar } from 'quasar'
import { apiCreateReport } from 'src/utils/api_utils/report_api'
import { apiUploadReportImage } from 'src/utils/api_utils/report_image_api'
import { ref } from 'vue'

const seatCode = ref('')
const description = ref('')
const files = ref<File[]>([])
const dialogVisible = ref(false)
const roomid = ref(0)
const $q = useQuasar()
async function submitReport() {
  if (!files.value.length || !seatCode.value || !roomid.value) {
    $q.notify({ type: 'warning', message: '请填写完整信息并上传图片' })
    return
  }
  const reportData = {
    studyRoomId: roomid.value,
    seatCode: seatCode.value,
    description: description.value,
  }
  const res = await apiCreateReport(reportData)
  if (res) {
    const report_id = res.id
    let uploadSuccess = true
    for (const file of files.value) {
      try {
        await apiUploadReportImage(file, report_id)
      } catch (error) {
        uploadSuccess = false
        console.error('图片上传失败:', error)
      }
    }

    if (!uploadSuccess) {
      $q.notify({
        type: 'warning',
        message: '举报已提交，但部分图片上传失败',
      })
    }

    dialogVisible.value = true
  }
}
function closedialog() {
  dialogVisible.value = false
  seatCode.value = ''
  description.value = ''
  files.value = []
  roomid.value = 0
}
</script>
