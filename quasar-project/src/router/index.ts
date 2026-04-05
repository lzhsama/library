import { defineRouter } from '#q-app/wrappers';
import {
  createMemoryHistory,
  createRouter,
  createWebHashHistory,
  createWebHistory,
} from 'vue-router';
import routes from './routes';
import { useUserStore } from 'src/stores/userstore';

export default defineRouter(function (/* { store, ssrContext } */) {
  const createHistory = process.env.SERVER
    ? createMemoryHistory
    : (process.env.VUE_ROUTER_MODE === 'history' ? createWebHistory : createWebHashHistory);

  const Router = createRouter({
    scrollBehavior: () => ({ left: 0, top: 0 }),
    routes,
    history: createHistory(process.env.VUE_ROUTER_BASE),
  });

  let isInitializing = true;

  // 添加全局路由守卫
  Router.beforeEach(async (to, from, next) => {
    const userStore = useUserStore();

    // 等待应用初始化完成（包括用户状态恢复和token验证）
    if (isInitializing || !userStore.isInitialized) {
      // 等待初始化完成，最多等待2秒
      let waitCount = 0;
      while (!userStore.isInitialized && waitCount < 20) {
        await new Promise(resolve => setTimeout(resolve, 100));
        waitCount++;
      }
      isInitializing = false;
    }

    // 检查用户是否已登录
    const isLoggedIn = userStore.isLogin && userStore.accessToken;

    if (!isLoggedIn && to.name !== 'login' && to.name !== 'register') {
      // 如果未登录且访问的不是登录或注册页面，重定向到登录页面
      console.log('用户未登录，重定向到登录页面');
      next({ name: 'login' });
    } else if (isLoggedIn && (to.name === 'login' || to.name === 'register')) {
      // 如果已登录但访问登录或注册页面，重定向到首页
      console.log('用户已登录，重定向到首页');
      next({ name: 'announcement' });
    } else {
      // 已登录或访问的是登录/注册页面，继续导航
      next();
    }
  });

  return Router;
});
