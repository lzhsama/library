import axios from 'axios';
import { baseUrl } from '../basic_url';
import { useUserStore } from 'src/stores/userstore';
import { api } from 'src/boot/axios';
import qs from 'qs';
import { showSuccess } from '../showmessage';
import { useRouter } from 'vue-router';
import { autoLogin } from './user_api';
let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();

export async function apiDeleteImageByPath(path: string) {
  console.log(apiDeleteImageByPath.name, path);
  if (path) {
    try {
      const data = await api.delete('/images/', {
        params: { path }
      });
      showSuccess(apiDeleteImageByPath.name, data.data);
      return Promise.resolve(data);
    } catch (error) {
      const login = await autoLogin(error as { status: number; message?: string });
      if (login) {
        const data = await api.delete('/images/', {
          params: { path }
        });
        showSuccess(apiDeleteImageByPath.name, data.data);
        return Promise.resolve(data);
      }
    }
  } else {
    console.error(apiDeleteImageByPath.name, '待删除文件path不能为空');
  }
}
