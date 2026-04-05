<template>
  <q-page class="q-pa-md">
    <div class="text-h6 q-mb-md">公告列表</div>

    <!-- 公告列表 -->
    <q-card v-for="announcement in pagedAnnouncements" :key="announcement.id" class="q-mb-md">
      <q-card-section>
        <div class="text-h6">{{ announcement.title }}</div>
        <div class="text-subtitle2 text-grey-6">
           {{ new Date(announcement.createTime).toLocaleDateString() }}
        </div>
        <div class="q-mt-sm">{{ announcement.content }}</div>
      </q-card-section>
    </q-card>
    <!-- 分页控件 -->
    <q-pagination
      v-if="totalPages > 1"
      v-model="page"
      :max="totalPages"
      boundary-numbers
      direction-links
      class="q-my-md"
    />
    <!-- 发布公告（仅管理员可见） -->
    <div v-if="role === 'ADMIN'" class="q-mt-lg">
      <div class="text-h6 q-mb-md">发布公告</div>
      <q-form @submit="submitAnnouncement">
        <q-input v-model="newAnnouncement.title" label="公告标题" filled class="q-mb-md" />
        <q-input v-model="newAnnouncement.content" label="公告内容" filled type="textarea" class="q-mb-md" />
        <q-btn type="submit" label="发布公告" color="primary" />
      </q-form>
    </div>
  </q-page>
</template>

<script setup lang="ts">
import { useUserStore } from 'src/stores/userstore'
import { apiCreateAnnouncement, apiGetAllAnnouncement } from 'src/utils/api_utils/announcement_api'
import { computed, onMounted, ref, watch } from 'vue'
import { useQuasar } from 'quasar'
const $q = useQuasar()
const userStore = useUserStore()
const role = ref(userStore.role)
const counter = ref(0)
// 分页控制
const page = ref(1)
const pageSize = computed(() => {
  return role.value === 'ADMIN' ? 3 : 5
})
// 计算总页数
const totalPages = computed(() =>
  sortedAnnouncements.value ? Math.ceil(sortedAnnouncements.value.length / pageSize.value) : 0
)
const {list:announcements,error} = apiGetAllAnnouncement(counter)
const sortedAnnouncements = computed(() =>
  announcements.value?.slice().sort((a, b) => new Date(b.createTime).getTime() - new Date(a.createTime).getTime())
)
// 当前页要显示的公告
const pagedAnnouncements = computed(() => {
  const start = (page.value - 1) * pageSize.value
  const end = start + pageSize.value
  return sortedAnnouncements.value?.slice(start, end) || []
})
// 新公告的模型
const newAnnouncement = ref({
  title: '',
  content: ''
})
function refresh(){
  counter.value++
}
// 提交发布的公告
async function submitAnnouncement() {
  if (newAnnouncement.value.title && newAnnouncement.value.content) {
    const newAnnouncementData = {
      ...newAnnouncement.value,
      ownerId: userStore.uuid,
    }
    const res = await apiCreateAnnouncement(newAnnouncementData)
    if (res) {
      $q.notify({
        type: 'positive',
        message: '公告发布成功',
      })
    } else {
      $q.notify({
        type: 'negative',
        message: '公告发布失败',
      })
    }
    newAnnouncement.value.title = ''
    newAnnouncement.value.content = ''
    refresh()
  } else {
    $q.notify({
      type: 'negative',
      message: '请填写完整的公告信息',
    })
  }
}
watch(() => userStore.role, (newRole) => {
  role.value = newRole
})
onMounted(() => {
  // 组件挂载后获取公告列表
  refresh()
})
</script>

<style scoped>
.q-page {
  max-width: 800px;
  margin: 0 auto;
}

.q-form {
  max-width: 600px;
  margin: 0 auto;
}

.q-card {
  transition: 0.3s;
}

.q-card:hover {
  transform: scale(1.02);
}
</style>
