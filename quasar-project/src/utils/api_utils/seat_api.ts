import axios from 'axios';
import { baseUrl } from '../basic_url';
import { api } from 'src/boot/axios';
import type { ApiError } from 'src/boot/axios';
import { showSuccess } from '../showmessage';
import { useRouter } from 'vue-router';
import { ref, toValue, watch } from 'vue';
import type { Seat } from 'src/components/models';

let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();

export function apiGetSeatAvailability(
  counter = ref<number>(0),
  room_id = ref<number | null>(null),
  date = ref<string>(''),
  start_hour = ref<number | null>(null),
  end_hour = ref<number | null>(null),
) {
  const list = ref<Seat[] | null>(null);
  const error = ref<ApiError | null>(null);

  const watchData = [counter, room_id, date, start_hour, end_hour];

  watch(watchData, async () => {
    const roomIdValue = toValue(room_id);
    const dateValue = toValue(date);
    const startHourValue = toValue(start_hour);
    const endHourValue = toValue(end_hour);

    const params: Partial<{
      roomId: number;
      date: string;
      startHour: number;
      endHour: number;
    }> = {};

    if (roomIdValue) params.roomId = roomIdValue;
    if (dateValue) params.date = dateValue;
    if (startHourValue) params.startHour = startHourValue;
    if (endHourValue) params.endHour = endHourValue;

    error.value = null;
    console.log('获取座位参数', params);

    try {
      const data = await api.get('/seats/availability', { params });
      if (data?.data) {
        list.value = data.data;
        console.log(apiGetSeatAvailability.name, data.data);
        showSuccess('获取座位成功', apiGetSeatAvailability.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    }
  });

  return { list, error };
}
export async function apiCreateSeat(seat: {
  code: string | null;
  description: string | null;
  studyRoomId: number | null;
}) {
  const data = await api.post('/seats/create', seat);
  if (data?.data) {
    showSuccess('添加座位成功', apiCreateSeat.name);
    return Promise.resolve(data?.data);
  }
}
export async function apiDeleteSeat(seat_id: number) {
  const data = await api.delete(`/seats/delete/${seat_id}`);
  if (data?.data) {
    showSuccess('删除座位成功', apiDeleteSeat.name);
    return Promise.resolve(data?.data);
  }
}
export function apiGetSeatStatusByDate(
  counter = ref<number>(0),
  seat_id = ref<number | null>(null),
  date = ref<string>(''),
) {
  const list = ref([]);
  const error = ref<ApiError | null>(null);

  const watchData = [counter, date, seat_id];

  watch(watchData, async () => {
    try {
      const seatIdValue = toValue(seat_id);
      const dateValue = toValue(date);
      console.log(dateValue);
      const data = await api.get(`/seats/${seatIdValue}/${dateValue}/status`);
      if (data?.data) {
        list.value = data.data;
        console.log(apiGetSeatStatusByDate.name, data.data);
        showSuccess('获取座位状态成功', apiGetSeatStatusByDate.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    }
  });
  return { list, error };
}
export async function apiGetSeatById(seat_id: number) {
  const data = await api.get(`/seats/${seat_id}`);
  if (data?.data) {
    showSuccess('获取座位成功', apiGetSeatById.name);
    return data?.data;
  }
}
