<template>
  <q-layout view="hHh Lpr lFf">
    <q-header elevated>
      <q-toolbar>
        <q-toolbar-title>
          图书馆座位预约系统 - 注册
        </q-toolbar-title>
      </q-toolbar>
    </q-header>
    <q-page-container>
      <q-page class="q-pa-md flex flex-center">
        <q-card style="width: 400px; max-width: 90vw;">
          <q-card-section>
            <div class="text-h6 text-center">账户注册</div>
          </q-card-section>

          <q-card-section class="q-gutter-md">
            <q-input
              filled
              v-model="username"
              label="用户名"
              placeholder="请输入用户名"
              :dense="true"
              prepend-inner-icon="badge"
            />
            <q-input
              filled
              v-model="RegisterData.email"
              label="邮箱"
              placeholder="请输入邮箱"
              type="email"
              :dense="true"
              prepend-inner-icon="badge"
            />
            <q-input
              filled
              v-model="RegisterData.password"
              label="密码"
              placeholder="请输入密码"
              type="password"
              :dense="true"
              prepend-inner-icon="lock"
            />
            <q-input
              filled
              v-model="confirmPassword"
              label="确认密码"
              placeholder="请再次输入密码"
              type="password"
              :dense="true"
              prepend-inner-icon="lock"
            />
          </q-card-section>

          <q-card-actions align="center" class="q-pt-none">
            <q-btn color="primary" label="注册" @click="register" />
          </q-card-actions>

          <q-card-section class="text-center q-pa-none q-mt-md">
            <q-btn flat label="已有账号？去登录" @click="gotoLogin" size="sm" color="primary" />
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
import { apiRegister } from 'src/utils/api_utils/user_api'
const $q = useQuasar()
const router = useRouter()
const confirmPassword = ref('')
const username=ref('')
async function gotoAnnouncement(){
  await router.push('/announcement')
}
const RegisterData = reactive({
  email: "",
  password: "",
  is_active : true,
  is_superuser : false,
  is_verified :false,
})
async function register() {
  if (!username.value || !RegisterData.password ||!RegisterData.email||!confirmPassword.value) {
    $q.notify({ type: 'negative', message: '请填写所有字段' })
    return
  }
  if (RegisterData.password !== confirmPassword.value) {
    $q.notify({ type: 'negative', message: '两次输入的密码不一致' })
    return
  }

  const registerData = {
    email: RegisterData.email,
    password: RegisterData.password,
    nickname: username.value
  };

  const res = await apiRegister(registerData)
  if(res){
    await gotoAnnouncement() // 注册成功直接跳转
  }
}

async function gotoLogin() {
  await router.push('/login')
}
</script>
