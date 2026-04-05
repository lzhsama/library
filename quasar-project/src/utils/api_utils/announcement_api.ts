import axios from 'axios';
import { baseUrl } from '../basic_url';
import { useUserStore } from 'src/stores/userstore';
import { api } from 'src/boot/axios';
import type { ApiError } from 'src/boot/axios';
import { showSuccess } from '../showmessage';
import { useRouter } from 'vue-router';
import { ref, watch } from 'vue';
import type { Announcement } from 'src/components/models';

let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();
export function apiGetAllAnnouncement(counter = ref<number>(0)) {
  const list = ref<Announcement[] | null>(null);
  const error = ref<ApiError | null>(null);

  const watchData = [counter];

  watch(watchData, async () => {
    error.value = null;
    try {
      const data = await api.get('announcements/getall');
      if (data?.data) {
        list.value = data.data;
        console.log(apiGetAllAnnouncement.name, data.data);
        showSuccess('获取公告成功', apiGetAllAnnouncement.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    }
  });
  return { list, error };
}
export async function apiCreateAnnouncement(announcement: {
  title: string;
  content: string;
  ownerId: string;
}) {
  userStore = useUserStore();
  const res = await api.post('/announcements/create', announcement);
  if (res) {
    console.log('创建公告成功', res.data);
    return Promise.resolve(res?.data);
  } else {
    console.error(apiCreateAnnouncement.name, '创建公告发生错误，服务端无响应');
  }
}
