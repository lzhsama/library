import axios from 'axios';
import { baseUrl } from '../basic_url';
import { useUserStore } from 'src/stores/userstore';
import { api } from 'src/boot/axios';
import type { ApiError } from 'src/boot/axios';
import { showSuccess } from '../showmessage';
import { useRouter } from 'vue-router';
import { ref, watch } from 'vue';
import type { Reservation } from 'src/components/models';
import type { RevervationRanking, SignInLocationData } from 'src/components/models';

let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();
export async function apiCreateReservation(reservation: {
  seatId: number;
  roomId: number;
  date: string;
  startHour: number;
  endHour: number;
}) {
  userStore = useUserStore();
  const res = await api.post('/reservations/create/', reservation);
  if (res) {
    console.log('创建预约成功', res.data);
    return Promise.resolve(res?.data);
  } else {
    console.error(apiCreateReservation.name, '创建预约发生错误，服务端无响应');
  }
}
export function apiGetMyReservation(counter = ref<number>(0)) {
  const list = ref<Reservation[] | null>(null);
  const error = ref<ApiError | null>(null);
  const isLoading = ref(false);

  const watchData = [counter];

  watch(watchData, async () => {
    isLoading.value = true;
    error.value = null;
    try {
      const data = await api.get('reservations/me');
      if (data?.data) {
        list.value = data.data;
        console.log(apiGetMyReservation.name, data.data);
        showSuccess('获取座位成功', apiGetMyReservation.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    } finally {
      isLoading.value = false;
    }
  });
  return { list, error, isLoading };
}
export function apiGetEarliestReservation(counter = ref<number>(0)) {
  const reservation = ref<Reservation | null>(null);
  const error = ref<ApiError | null>(null);

  const watchData = [counter];

  watch(watchData, async () => {
    error.value = null;
    try {
      const response = await api.get('reservations/earliest');

      if (response?.data) {
        reservation.value = response.data;
        console.log(apiGetEarliestReservation.name, response.data);
        showSuccess('获取座位成功', apiGetEarliestReservation.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    }
  });
  return { reservation, error };
}
export async function apiUpDateReservationStatus(reservation_id: number, status: string) {
  userStore = useUserStore();
  const res = await api.post(`/reservations/update-status/${reservation_id}/${status}`);
  if (res) {
    console.log('更新预约状态成功', res.data);
    return Promise.resolve(res?.data);
  } else {
    console.error(apiUpDateReservationStatus.name, '更新预约状态发生错误，服务端无响应');
  }
}
export async function apiUpdateRerservationTime(data: {
  id: number;
  date: string;
  startHour: number;
  endHour: number;
}) {
  const userStore = useUserStore();
  const res = await api.post(`/reservations/update-time/`, data);
  if (res) {
    console.log('更新预约时间成功', res.data);
    return res.data;
  } else {
    throw new Error('更新预约时间发生错误，服务端无响应');
  }
}

export async function apiSignInReservation(reservation_id: number, locationData?: SignInLocationData) {
  userStore = useUserStore();
  const requestData = locationData ? locationData : {};
  const res = await api.post(`/reservations/sign-in/${reservation_id}`, requestData);
  if (res && res.data) {
    console.log('签到预约成功', res.data);
    return res.data;
  } else {
    console.error(apiSignInReservation.name, '签到发生错误，服务端无响应');
    return null;
  }
}
export async function apiSignInReservationSimple(reservation_id: number) {
  userStore = useUserStore();
  const res = await api.post(`/reservations/sign-in-simple/${reservation_id}`);
  if (res && res.data) {
    console.log('简单签到预约成功', res.data);
    return res.data;
  } else {
    console.error(apiSignInReservationSimple.name, '简单签到发生错误，服务端无响应');
    return null;
  }
}
export function apiGetAllReservations(counter = ref<number>(0)) {
  const list = ref<Reservation[] | null>(null);
  const error = ref<ApiError | null>(null);

  const watchData = [counter];

  watch(watchData, async () => {
    error.value = null;
    try {
      const data = await api.get('reservations/getall');
      if (data?.data) {
        list.value = data.data;
        console.log(apiGetAllReservations.name, data.data);
        showSuccess('获取预约成功', apiGetAllReservations.name);
      }
    } catch (err) {
      error.value = err as ApiError;
    }
  });
  return { list, error };
}
export async function apiCreateBulkReservation(
  seatId: number,
  roomId: number,
  timeList: {
    date: string;
    time: string;
  }[],
) {
  const requestData = {
    seatId,
    roomId,
    timeList
  };
  const res = await api.post('/reservations/bulk-create/', requestData);
  if (res) {
    console.log('批量创建预约成功', res.data);
    return res.data;
  } else {
    throw new Error('批量创建预约发生错误，服务端无响应');
  }
}
export function apiGetReservationRanking(
  counter = ref<number>(0),
  startDate = ref<string>(''),
  endDate = ref<string>(''),
) {
  const list = ref<RevervationRanking[]>([]);
  const loading = ref(false);
  const error = ref<ApiError | null>(null);

  const watchData = [counter, startDate, endDate];

  watch(watchData, async () => {
    if (!startDate.value || !endDate.value) {
      console.warn('Invalid date parameters for apiGetReservationRanking:', {
        startDate: startDate.value,
        endDate: endDate.value
      });
      list.value = [];
      return;
    }

    const dateRegex = /^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/;
    if (!dateRegex.test(startDate.value) || !dateRegex.test(endDate.value)) {
      console.warn('Invalid date format for apiGetReservationRanking. Expected: YYYY-MM-DD HH:mm:ss');
      list.value = [];
      return;
    }

    loading.value = true;
    error.value = null;

    try {
      console.log('Fetching reservation ranking data:', {
        startDate: startDate.value,
        endDate: endDate.value
      });

      const data = await api.get('/reservations/ranking/by-date', {
        params: {
          startDate: startDate.value,
          endDate: endDate.value,
        },
      });

      if (data?.data) {
        if (Array.isArray(data.data)) {
          list.value = data.data.map(item => ({
            userId: item.userId || item.userid || '',
            nickname: item.nickname || '',
            email: item.email || '',
            total: item.total || 0,
            completed: item.completed || 0,
            absent: item.absent || 0,
            late: item.late || 0,
            active: item.active || 0,
          }));
          console.log('Successfully loaded reservation ranking:', list.value.length, 'records');
          console.log('获取预约排名成功', apiGetReservationRanking.name);
        } else {
          throw new Error('Invalid response format: expected array');
        }
      } else {
        throw new Error('No data received from server');
      }
    } catch (err) {
      console.error('Failed to fetch reservation ranking:', err);
      list.value = [];
      error.value = err as ApiError;
    } finally {
      loading.value = false;
    }
  }, { immediate: false });

  return {
    data: list,
    loading,
    error,
    refetch: () => {
      counter.value++;
    }
  };
}

