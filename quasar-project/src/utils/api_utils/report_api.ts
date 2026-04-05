import axios from 'axios';
import { baseUrl } from '../basic_url';
import { useUserStore } from 'src/stores/userstore';
import { api } from 'src/boot/axios';
import type { ApiError } from 'src/boot/axios';
import { showSuccess } from '../showmessage';
import { useRouter } from 'vue-router';
import { ref, watch } from 'vue';
import type { Announcement } from 'src/components/models';
import { useQuasar } from 'quasar';

let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();
const $q = useQuasar();
export async function apiCreateReport(report: {
  seatCode: string;
  description: string;
  studyRoomId: number;
}) {
  userStore = useUserStore();
  const res = await api.post('/reports/create', report);
  if (res) {
    const data = res.data;
    if (data) {
      showSuccess('创建报告成功', apiCreateReport.name);
    }
    console.log('创建报告成功', res.data);
    return data;
  } else {
    console.error(apiCreateReport.name, '创建报告发生错误，服务端无响应');
  }
}
export function apiGetAllReports(counter = ref<number>(0)) {
  const list = ref<Report[] | null>(null);
  const error = ref<ApiError | null>(null);

  const watchData = [counter];

  watch(watchData, async () => {
    error.value = null;
    try {
      const data = await api.get('reports/getall');
      if (data?.data) {
        list.value = data.data;
        console.log(apiGetAllReports.name, data.data);
        showSuccess('获取报告成功', apiGetAllReports.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    }
  });
  return { list, error };
}
export function apiGetMyReported(counter = ref<number>(0)) {
  const list = ref<Report[] | null>(null);
  const watchData = [counter];
  watch(watchData, async () => {
    const data = await api.get('reports/reported/mine');
    if (data?.data) {
      list.value = data.data;
      console.log(apiGetAllReports.name, data.data);
      showSuccess('获取报告成功', apiGetAllReports.name);
    }
  });
  return list;
}
export function apiGetMyReport(counter = ref<number>(0)) {
  const list = ref<Report[] | null>(null);
  const watchData = [counter];
  watch(watchData, async () => {
    const data = await api.get('reports/mine');
    if (data?.data) {
      list.value = data.data;
      console.log(apiGetMyReport.name, data.data);
      showSuccess('获取报告成功', apiGetMyReport.name);
    }
  });
  return list;
}
export async function apiUpdateReportStatus(report_id: number, status: string) {
  userStore = useUserStore();
  const res = await api.post(`/reports/update-status/${report_id}/${status}`);
  if (res) {
    console.log('更新报告状态成功', res.data);
    return res?.data;
  } else {
    console.error(apiUpdateReportStatus.name, '更新报告状态发生错误，服务端无响应');
  }
}
export async function apiCheckReportCount() {
  const res = await api.get('/reports/count-reported/');
  if (res) {
    console.log('检查报告数量成功', res.data);
    return res?.data;
  } else {
    console.error(apiCheckReportCount.name, '检查报告数量发生错误，服务端无响应');
  }
}
