<template>
  <q-layout view="hHh Lpr lFf">
    <q-header elevated>
      <q-toolbar>
        <q-toolbar-title>
          图书馆座位预约系统 - 登录
        </q-toolbar-title>
      </q-toolbar>
    </q-header>
    <q-page-container>
      <q-page class="q-pa-md flex flex-center">
      <q-card style="width: 400px; max-width: 90vw;">
        <q-card-section>
          <div class="text-h6 text-center">账户登录</div>
        </q-card-section>

        <q-card-section class="q-gutter-md">
          <q-input
            filled
            v-model="LoginData.email"
            label="邮箱"
            placeholder="请输入邮箱"
            type="email"
            :dense="true"
            prepend-inner-icon="badge"
          />
          <q-input
            filled
            v-model="LoginData.password"
            label="密码"
            placeholder="请输入密码"
            type="password"
            :dense="true"
            prepend-inner-icon="lock"
          />
        </q-card-section>

        <q-card-actions align="center" class="q-pt-none">
          <q-btn color="primary" label="登录" @click="login" :loading="loading" />
        </q-card-actions>

        <q-card-section class="text-center q-pa-none q-mt-md">
          <q-btn flat label="没有账号？去注册" @click="gotoRegister" size="sm" color="primary" />
        </q-card-section>
      </q-card>
    </q-page>
    </q-page-container>
  </q-layout>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useQuasar } from 'quasar'
import { useUserStore } from 'src/stores/userstore'
import { apiLogin } from 'src/utils/api_utils/user_api'

const router = useRouter()
const $q = useQuasar()
const userStore = useUserStore()
const loading = ref(false)
const LoginData = reactive({
  email: userStore.email,
  password: userStore.getDecodedPwd,
});
async function gotoAnnouncement() {
  await router.push('/announcement')
  console.log('Redirected to announcement page')
}
async function login() {
  if (!LoginData.email || !LoginData.password) {
    $q.notify({ type: 'negative', message: '请填写邮箱和密码', position: 'top', timeout: 3000 })
    return
  }

  loading.value = true

  try {
    await apiLogin(LoginData)
    await gotoAnnouncement()
  } catch {
    // axios 拦截器已处理错误提示
  } finally {
    loading.value = false
  }
}

async function gotoRegister() {
  await router.push('/register')
  console.log('Redirected to register page')
}
</script>
