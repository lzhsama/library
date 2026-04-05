import axios from 'axios';
import { baseUrl } from '../basic_url';
import { useUserStore } from 'src/stores/userstore';
import { api } from 'src/boot/axios';
import qs from 'qs';
import { useRouter } from 'vue-router';
import { autoLogin } from './user_api';
let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();
export async function apiUploadReportImage(file: File, report_id: number) {
  const formData = new FormData();
  formData.append('file', file);
  const data = await api.post(`/report_images/uploadimage/${report_id}`, formData);
  console.log('上传报告图片成功', data.data);
  return data;
}
