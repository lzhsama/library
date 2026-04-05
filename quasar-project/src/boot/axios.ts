import { defineBoot } from '#q-app/wrappers';
import axios, { AxiosHeaders, type AxiosInstance, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios';
import { Notify } from 'quasar';
import { useUserStore } from 'src/stores/userstore';
import { baseUrl } from 'src/utils/basic_url';
import type { Router } from 'vue-router';
import { apiRefreshToken } from 'src/utils/api_utils/user_api';


type ApiEnvelope<T = unknown> = {
  code: number;
  message: string;
  data: T;
};

type AxiosResponseWithMeta<T = unknown> = AxiosResponse<T> & {
  apiCode?: number;
  apiMessage?: string;
  _originalPayload?: ApiEnvelope;
};

// 扩展 Error 类型，添加业务错误信息
interface ApiError extends Error {
  apiCode?: number;
  apiMessage?: string;
}

function isApiEnvelope(payload: unknown): payload is ApiEnvelope {
  return (
    typeof payload === 'object' &&
    payload !== null &&
    'code' in payload &&
    'message' in payload &&
    'data' in payload
  );
}

declare module 'vue' {
  interface ComponentCustomProperties {
    $axios: AxiosInstance;
    $api: AxiosInstance;
    $refreshApi: AxiosInstance;
  }
}

let routerInstance: Router | null = null;

// 刷新锁：防止多个请求同时触发 token 刷新
let isRefreshing = false;
// 等待刷新的请求队列
type RefreshSubscriber = {
  originalRequest: InternalAxiosRequestConfig & { _retry?: boolean };
  resolve: (value: unknown) => void;
  reject: (reason?: unknown) => void;
};
let subscribers: RefreshSubscriber[] = [];

function subscribeTokenRefresh(sub: RefreshSubscriber) {
  subscribers.push(sub);
}

function onTokenRefreshed(newToken: string) {
  subscribers.forEach(({ originalRequest, resolve, reject }) => {
    try {
      originalRequest.headers = AxiosHeaders.from(originalRequest.headers);
      originalRequest.headers.set('authorization', newToken);
      resolve(api(originalRequest));
    } catch (e) {
      reject(e);
    }
  });
  subscribers = [];
}

function onTokenRefreshFailed(err: unknown) {
  subscribers.forEach(({ reject }) => reject(err));
  subscribers = [];
}

const api = axios.create({
  baseURL:  baseUrl,
  timeout: 10000,
});
const refreshApi = axios.create({
  baseURL: baseUrl,
  timeout: 10000,
});
async function gotoLogin() {
  if (routerInstance) {
    await routerInstance.push({ name: 'login' });
    console.log('Navigated to login page');
  } else {
    // 降级方案：使用window.location
    window.location.href = '/login';
    console.log('使用降级方案导航到登录页');
  }
}
// 请求拦截器
api.interceptors.request.use(
  (config) => {
    const userStore = useUserStore()
    if (!config.headers?.Authorization && userStore.accessToken) {
      config.headers['authorization'] = userStore.accessToken  // 使用accessToken
    }
    return config
  },
  (error) => {
    return Promise.reject(error instanceof Error ? error : new Error(String(error)));
  }
)

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    const payload = response.data;
      response.data = payload.data;
    return response;
  },
  async(error) => {
    const userStore = useUserStore();
    const originalRequest = error.config;

    // 如果是401错误且有refresh token，尝试刷新token
    if (error.response && error.response.status === 401 && userStore.refreshToken && !originalRequest._retry) {
      originalRequest._retry = true; // 防止无限重试

      // 如果已经有刷新请求在进行中，将当前请求加入等待队列
      if (isRefreshing) {
        console.log('已有刷新请求在进行中，加入等待队列...');
        return new Promise((resolve, reject) => {
          subscribeTokenRefresh({ originalRequest, resolve, reject });
        });
      }

      isRefreshing = true; // 开始刷新，锁定

      try {
        console.log('Access token过期，尝试刷新token...');
        await apiRefreshToken();

        // 如果刷新成功，使用新的access token重试原请求
        if (userStore.accessToken) {
          console.log('Token刷新成功，重试原请求...');
          // 通知所有等待的请求
          onTokenRefreshed(userStore.accessToken);
          originalRequest.headers['authorization'] = userStore.accessToken;
          return api(originalRequest);
        }
      } catch (refreshError) {
        console.error('Token刷新失败:', refreshError);
        // 刷新失败：清空并拒绝所有等待队列，避免请求一直挂起
        onTokenRefreshFailed(refreshError);
        // 刷新失败逻辑已在 user_api.ts 中处理（直接跳转登录）
        return Promise.reject(refreshError instanceof Error ? refreshError : new Error(String(refreshError)));
      } finally {
        isRefreshing = false; // 刷新完成，释放锁
      }
    }

    // 处理其他401错误（没有refresh token的情况）
    if (error.response && error.response.status === 401) {
      // 如果没有refresh token或已经尝试过刷新，直接跳转登录
      userStore.reset();
      Notify.create({
        type: 'negative',
        message: '登录已过期，请重新登录',
        position: 'top',
        timeout: 3000
      });
      try {
        await gotoLogin();
      } catch (gotoError) {
        console.error('导航到登录页失败:', gotoError);
      }
    }

    // 处理403 Forbidden错误
    if (error.response && error.response.status === 403) {
      const errorMsg = error.response.data?.message || '权限不足，无法访问该资源';
      Notify.create({
        type: 'negative',
        message: errorMsg,
        position: 'top',
        timeout: 3000
      });
    }

    // 处理404 Not Found错误
    if (error.response && error.response.status === 404||error.response.status === 400) {
      const errorMsg = error.response.data?.message || '请求的资源不存在';
      Notify.create({
        type: 'warning',
        message: errorMsg,
        position: 'top',
        timeout: 3000
      });
    }

    // 处理其他HTTP错误（非200，且返回了业务错误码的情况）
    if (error.response) {
      const responseData = error.response.data;
      // 检查是否是 {code, message, data} 结构
      if (responseData && typeof responseData === 'object' && 'message' in responseData) {
        const errorMsg = responseData.message;
        const errorCode = responseData.code;

        // 将错误信息附加到 error 对象上，方便业务代码获取
        error.apiCode = errorCode;
        error.apiMessage = errorMsg;
      }
    }

    return Promise.reject(error instanceof Error ? error : new Error(String(error)));
  }
);

export default defineBoot(({ app, router }) => {
  app.config.globalProperties.$axios = axios;
  app.config.globalProperties.$api = api;
  app.config.globalProperties.$refreshApi = refreshApi;
  routerInstance = router;
});

export { api };
export { refreshApi };
export type { ApiError };
