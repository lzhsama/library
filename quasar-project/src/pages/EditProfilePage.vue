<template>
  <q-page class="q-pa-md edit-profile-page">
    <q-card class="q-pa-lg">

      <div class="text-h5 text-center q-mb-lg">编辑个人资料</div>

      <q-form @submit="submitForm" class="q-gutter-md">

        <!-- 头像上传 -->
        <div class="text-center q-mb-md">
          <q-avatar size="100px" class="q-mb-sm">
            <img :src="imageOssBaseUrl+renameData.avatar" alt="头像" />
          </q-avatar>
          <q-btn label="更换头像" flat @click="changeAvatar" color="primary" />
        </div>
        <ImageUploader
          v-if="uploaderView"
          v-model:img-src="renameData.avatar"
          @onSuccess="onAvatarUploadSuccess"
          @onDelete="onAvatarDelete"
          />
        <!-- 输入框：昵称 -->
        <q-input
          v-model="renameData.nickName"
          label="昵称"
          outlined
          dense
          :rules="[val => !!val || '请输入昵称']"
        />

        <!-- 输入框：邮箱 -->
        <q-input
          v-model="renameData.email"
          label="邮箱"
          type="email"
          outlined
          dense
          :rules="[val => !!val || '请输入邮箱']"
        />

        <!-- 提交按钮 -->
        <q-btn
          label="保存"
          type="submit"
          color="primary"
          class="full-width q-mt-md"
        />
      </q-form>

    </q-card>
  </q-page>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'
import { useUserStore } from 'src/stores/userstore'
import ImageUploader from 'src/components/ImageUploader.vue'
import { imageOssBaseUrl } from 'src/utils/basic_url'
import { url } from 'inspector'
import { apiModifyUserProfile } from 'src/utils/api_utils/user_api'
import { apiDeleteImageByPath } from 'src/utils/api_utils/image_api'

const $q = useQuasar()
const router = useRouter()
const userStore = useUserStore()
const uploaderView = ref(false)
const renameData = reactive({
  nickName:"",  // 修改为与后端一致的驼峰命名
  email:'',
  avatar:""
})

function changeAvatar() {
  uploaderView.value = !uploaderView.value
  console.log('头像上传组件:', uploaderView.value)
}

async function gotoMyProfile() {
  // 跳转到个人资料页
  await router.push('/my-profile')
  console.log('跳转到个人资料页')
}

async function submitForm() {
  // 更新 userStore 中的数据
  await apiModifyUserProfile(renameData)
  $q.notify({ type: 'positive', message: '资料已保存！' })
  await gotoMyProfile()
}
// 头像上传成功的回调
async function onAvatarUploadSuccess(url: string) {
  try {
    // 如果有旧头像，先删除旧头像
    const oldAvatar = userStore.avatar
    if (oldAvatar && oldAvatar.trim() !== '') {
      console.log('删除旧头像:', oldAvatar)
      await apiDeleteImageByPath(oldAvatar)
    }
    // 更新为新头像
    renameData.avatar = url // 更新表单中的头像
    console.log('新头像URL:', renameData.avatar)
    userStore.setAvatar(url) // 同步更新userstore
    $q.notify({ type: 'positive', message: '头像上传并保存成功！' })
  } catch (error) {
    console.error('保存头像失败:', error)
    // 即使保存失败，也更新前端状态（用户可以看到新头像）
    renameData.avatar = url
    userStore.setAvatar(url)
    $q.notify({ type: 'warning', message: '头像上传成功，但保存失败，请稍后重试！' })
  }
}

// 头像删除的回调
function onAvatarDelete() {
  renameData.avatar = '' // 清空表单中的头像
  userStore.setAvatar('') // 立即更新userstore，保持同步
  $q.notify({ type: 'info', message: '头像已删除！' })
}
onMounted(() => {
  // 初始化表单数据
  renameData.nickName = userStore.nickname
  renameData.email = userStore.email
  renameData.avatar = userStore.avatar
})
</script>

<style scoped>
.edit-profile-page {
  max-width: 500px;
  margin: 0 auto;
}

.q-card {
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
</style>
