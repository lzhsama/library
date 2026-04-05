<template>
  <router-view />
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useUserStore } from 'src/stores/userstore'
import { useRouter } from 'vue-router'
import { apiVerifyToken } from 'src/utils/api_utils/user_api'

const userStore = useUserStore()
const router = useRouter()

// 应用启动时的认证检查
async function checkAuthStatus() {
  try {
    // 如果用户存储中有登录状态，验证token是否仍然有效
    if (userStore.isLogin && userStore.accessToken) {
      console.log('应用启动：检查用户认证状态...')
      // 尝试验证token有效性
      await apiVerifyToken()
      console.log('Token有效，用户保持登录状态')
    } else {
      console.log('用户未登录或无token')
      // 如果没有登录状态，确保路由守卫会处理跳转
      if (!userStore.isLogin) {
        // 如果当前不在登录页面，路由守卫会处理
        const currentRoute = router.currentRoute.value
        if (currentRoute.name !== 'login' && currentRoute.name !== 'register') {
          await router.push({ name: 'login' })
        }
      }
    }
  } catch (error) {
    console.log('Token已过期，清除登录状态')
    // 如果token无效，清除登录状态
    userStore.setLoginState(false)
    userStore.clearTokens()
    userStore.setUserProfile({})
    // 跳转到登录页面
    await router.push({ name: 'login' })
  } finally {
    // 标记初始化完成
    userStore.setInitialized(true)
  }
}

onMounted(async () => {
  await checkAuthStatus()
})
</script>
