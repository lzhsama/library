<template>
  <q-page class="q-pa-md profile-page">
    <q-card class="q-pa-lg profile-card">

      <!-- 用户头像和昵称 -->
      <div class="text-center">
        <q-avatar size="100px" class="q-mb-md">
          <img :src=imageOssBaseUrl+user.avatar alt="头像" />
        </q-avatar>
        <div class="text-h5">{{ user.nickname }}</div>
        <div class="text-subtitle2 text-grey-6">{{ user.email }}</div>
      </div>

      <q-separator spaced />

      <!-- 用户详细信息 -->
      <q-list bordered class="q-mt-md">

        <q-item>
          <q-item-section avatar>
            <q-icon name="badge" />
          </q-item-section>
          <q-item-section>
            <q-item-label>用户名</q-item-label>
            <q-item-label caption>{{ user.nickname }}</q-item-label>
          </q-item-section>
        </q-item>

        <q-item>
          <q-item-section avatar>
            <q-icon name="email" />
          </q-item-section>
          <q-item-section>
            <q-item-label>邮箱</q-item-label>
            <q-item-label caption>{{ user.email }}</q-item-label>
          </q-item-section>
        </q-item>

        <q-item>
          <q-item-section avatar>
            <q-icon name="event" />
          </q-item-section>
          <q-item-section>
            <q-item-label>注册日期</q-item-label>
            <q-item-label caption>{{ user.registerDate }}</q-item-label>
          </q-item-section>
        </q-item>

        <q-item>
          <q-item-section avatar>
            <q-icon name="emoji_events" color="amber" />
          </q-item-section>
          <q-item-section>
            <q-item-label>当前积分</q-item-label>
            <q-item-label caption class="text-weight-bold text-primary">{{ user.score }} 分</q-item-label>
          </q-item-section>
        </q-item>

      </q-list>

      <q-btn
        class="q-mt-lg full-width"
        label="编辑资料"
        color="primary"
        outline
        @click="editProfile"
      />

    </q-card>
  </q-page>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from 'src/stores/userstore'
import { imageOssBaseUrl } from 'src/utils/basic_url'
import { apiGetUserProfile } from 'src/utils/api_utils/user_api'

const router = useRouter()
const userStore = useUserStore()
const uploaderView = ref(false)
// 从 userStore 中获取用户信息
const user = computed(() => ({
  nickname: userStore.nickname,
  email: userStore.email,
  avatar: userStore.avatar,
  score: userStore.score,
  registerDate: userStore.createTime || '未知', // 如果没有注册日期，显示 "未知"
}))

// 页面加载时获取最新的用户资料
onMounted(async () => {
  if (userStore.email) {
    const res = await apiGetUserProfile(userStore.email)
    if (res) {
      userStore.setUserProfile(res)
    }
  }
})
function changeUploaderView(){
  uploaderView.value = !uploaderView.value
}
async function gotoEditProfile() {
  await router.push('/edit-profile')
  console.log('跳转到编辑资料页面')
}

async function editProfile() {
  await gotoEditProfile()
}
</script>

<style scoped>
.profile-page {
  max-width: 500px;
  margin: 0 auto;
}

.profile-card {
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
</style>
