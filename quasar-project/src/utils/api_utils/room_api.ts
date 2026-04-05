import axios from 'axios';
import { baseUrl } from '../basic_url';
import { useUserStore } from 'src/stores/userstore';
import { api } from 'src/boot/axios';
import type { ApiError } from 'src/boot/axios';
import { showSuccess } from '../showmessage';
import { useRouter } from 'vue-router';
import { ref, watch } from 'vue';
import type { Room, RoomShow } from 'src/components/models';

let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();
export function apiGetAllRoom(counter = ref<number>(0)) {
  const list = ref<Room[] | null>(null);
  const error = ref<ApiError | null>(null);

  const watchData = [counter];

  watch(watchData, async () => {
    error.value = null;
    try {
      const data = await api.get('rooms/getall');
      if (data?.data) {
        list.value = data.data;
        console.log(apiGetAllRoom.name, data.data);
        showSuccess('获取房间成功', apiGetAllRoom.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    }
  });
  return { list, error };
}
export function apiGetAllRoomSeats(counter = ref<number>(0), date = ref<string | undefined>('')) {
  const list = ref<RoomShow[] | null>(null);
  const watchData = [counter, date];
  watch(watchData, async () => {
    const data = await api.get(`rooms/get_all_room_seats_status/${date.value}`);
    if (data?.data) {
      list.value = data.data;
      console.log(apiGetAllRoomSeats.name, data.data);
      showSuccess('获取房间成功', apiGetAllRoomSeats.name);
    }
  });
  return list;
}
