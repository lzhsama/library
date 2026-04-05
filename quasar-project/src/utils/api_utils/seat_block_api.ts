import axios from 'axios';
import { baseUrl } from '../basic_url';
import { api } from 'src/boot/axios';
import type { ApiError } from 'src/boot/axios';
import { showSuccess } from '../showmessage';
import { useRouter } from 'vue-router';
import { ref, watch } from 'vue';
import type { Ref } from 'vue';
import type { Block } from 'src/components/models';

let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();
export async function apiCreateBlcok(data: {
  seatId: number;
  reason: string;
}) {
  const res = await api.post('/blocks/create', data);
  if (res) {
    showSuccess('添加故障成功', apiCreateBlcok.name);
    return res.data;
  }
}
export function apiGetAllBlock(counter = ref<number>(0)): Ref<Block[]> {
  const list = ref<Block[]>([]);
  const watchData = [counter];
  watch(watchData, async () => {
    const res = await api.get('/blocks/getall');
    if (res) {
      list.value = res.data;
      console.log('获取所有故障成功', res.data);
    }
  });
  return list;
}
export async function apiUpdateBlockStatus(seatId: number, status: string) {
  const res = await api.post(`/blocks/update-status/${seatId}/${status}`);
  if (res) {
    showSuccess('更新故障状态成功', apiUpdateBlockStatus.name);
    return res.data;
  }
}
export async function apiDeleteBlock(seatId: number) {
  const res = await api.delete(`/blocks/delete/${seatId}`);
  if (res) {
    console.log(res.data);
    showSuccess('删除故障成功', apiDeleteBlock.name);
    return res.data;
  }
}
