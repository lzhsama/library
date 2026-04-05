<template>
  <q-layout view="hHh lpR fFf">

    <q-header elevated>
      <q-toolbar>
        <q-btn flat dense round icon="menu" @click="leftDrawerOpen = !leftDrawerOpen" />
        <q-toolbar-title>
          图书馆座位预约系统
        </q-toolbar-title>
        <q-btn flat label="退出" @click="logout" />
      </q-toolbar>
    </q-header>

    <q-drawer v-model="leftDrawerOpen"
        show-if-above
        :breakpoint="500"
        bordered
        class="bg-grey-3"
    >
    <q-scroll-area class="fit">
      <q-list>
        <q-item clickable v-ripple to="/announcement">
          <q-item-section avatar><q-icon name="announcement" /></q-item-section>
          <q-item-section>公告</q-item-section>
        </q-item>
        <q-item v-if="userStore.role ==='REGISTERED'" clickable v-ripple to="/sign-in">
          <q-item-section avatar><q-icon name="assignment_turned_in" /></q-item-section>
          <q-item-section>签到</q-item-section>
        </q-item>
        <q-item v-if="userStore.role ==='ADMIN'" clickable v-ripple to="/seat-reserved">
          <q-item-section avatar><q-icon name="list" /></q-item-section>
          <q-item-section>预约排班</q-item-section>
        </q-item>
        <q-item v-if="userStore.role ==='REGISTERED'" clickable v-ripple to="/reservation">
          <q-item-section avatar><q-icon name="event_seat" /></q-item-section>
          <q-item-section>预约座位</q-item-section>
        </q-item>
        <q-separator />
        <q-item  v-if="userStore.role ==='REGISTERED'" clickable v-ripple to="/my-reservations">
          <q-item-section avatar><q-icon name="assignment" /></q-item-section>
          <q-item-section>我的预约</q-item-section>
        </q-item>
         <q-item clickable v-ripple to="/my-report">
          <q-item-section avatar><q-icon name="zoom_in" /></q-item-section>
          <q-item-section>我的举报</q-item-section>
        </q-item>
        <q-item  v-if="userStore.role ==='REGISTERED'" clickable v-ripple to="/reported">
          <q-item-section avatar><q-icon name="mreporty" /></q-item-section>
          <q-item-section>被举报信息</q-item-section>
        </q-item>

        <q-item clickable v-ripple to="/my-profile">
          <q-item-section avatar><q-icon name="account_circle" /></q-item-section>
          <q-item-section>个人信息</q-item-section>
        </q-item>
        <q-item clickable v-ripple to="/report">
          <q-item-section avatar><q-icon name="report_problem" /></q-item-section>
          <q-item-section>检举</q-item-section>
        </q-item>
        <q-item v-if="userStore.role === 'ADMIN'" clickable v-ripple to="/admin/seats">
          <q-item-section avatar><q-icon name="chair" /></q-item-section>
          <q-item-section>座位管理</q-item-section>
        </q-item>

        <q-item v-if="userStore.role === 'ADMIN'" clickable v-ripple to="/admin/reservations">
          <q-item-section avatar><q-icon name="manage_accounts" /></q-item-section>
          <q-item-section>预约管理</q-item-section>
        </q-item>
        <q-item v-if="userStore.role === 'ADMIN'" clickable v-ripple to="/admin/report">
          <q-item-section avatar><q-icon name="description" /></q-item-section>
          <q-item-section>举报信息管理</q-item-section>
        </q-item>
        <q-item v-if="userStore.role === 'ADMIN'" clickable v-ripple to="/admin/block">
          <q-item-section avatar><q-icon name="privacy_tip" /></q-item-section>
          <q-item-section>座位故障管理</q-item-section>
        </q-item>
        <q-item v-if="userStore.role === 'ADMIN'" clickable v-ripple to="/reservation-stat">
          <q-item-section avatar><q-icon name="calculate" /></q-item-section>
          <q-item-section>预约数据统计</q-item-section>
        </q-item>
        <q-item v-if="userStore.role === 'ADMIN'" clickable v-ripple to="/reservation-rank">
          <q-item-section avatar><q-icon name="list" /></q-item-section>
          <q-item-section>预约排名</q-item-section>
        </q-item>
      </q-list>
    </q-scroll-area>
    </q-drawer>

    <q-page-container class="page-container">
      <router-view />
    </q-page-container>

  </q-layout>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { apiLogout,apiGetUserProfile } from 'src/utils/api_utils/user_api'
import { useUserStore } from 'src/stores/userstore'
const leftDrawerOpen = ref(false)
const router = useRouter()
const userStore = useUserStore()
async function gotoLogin() {
  await router.push('/login')
}
async function setUserProfile(){
  try {
    // 检查用户是否已登录和邮箱是否存在
    if (!userStore.isLogin || !userStore.email) {
      console.log('用户未登录或邮箱信息缺失，跳过获取用户信息');
      return;
    }

    const res = await apiGetUserProfile(userStore.email);
    if (res) {
      userStore.setUserProfile(res);
      console.log('用户信息已获取:', res);
    } else {
      console.warn('获取用户信息失败，返回数据为空');
      // 可以设置一个默认的用户信息或者显示错误提示
    }
  } catch (error) {
    console.error('获取用户信息时发生错误:', error);
    // 可以在这里显示用户友好的错误提示
  }
}
async function logout() {
  try {
    await apiLogout();
    console.log('登出处理完成');
  } catch (error) {
    console.error('登出过程中发生错误:', error);
  } finally {
    // 无论如何都要跳转到登录页面
    await gotoLogin();
  }
}
onMounted(async () => {
  await setUserProfile();
})
</script>

<style scoped>
/* 左侧抽屉样式，增加分界线 */
.drawer-style {
  background-color: #20ca39; /* 可以设置一个背景颜色，确保抽屉内容的清晰显示 */
}

/* 页面容器样式，确保右侧页面与分界线对齐 */
.page-container {
  padding-left: 16px; /* 给页面容器增加一些内边距 */
}
</style>
