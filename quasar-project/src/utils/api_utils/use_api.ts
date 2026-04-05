import axios from 'axios';
import { baseUrl } from '../basic_url';
import { useUserStore } from 'src/stores/userstore';
import { api } from 'src/boot/axios';
import type { ApiError } from 'src/boot/axios';
import { useRouter } from 'vue-router';
import { ref, watch } from 'vue';
import type { Ref } from 'vue';
import type {
  Reservation,
  TimeSlotUsageData,
  UsageByDate,
  UsageTrendByDate,
} from 'src/components/models';
import qs from 'qs';
let userStore;
const url = baseUrl;
axios.defaults.baseURL = url;
const router = useRouter();

export function apiGetUsageByDate(date: Ref<string>, counter: Ref<number>) {
  const list = ref<UsageByDate[]>([]);
  const loading = ref(false);
  const error = ref<ApiError | null>(null);

  const watchData = [date, counter];
  watch(watchData, async () => {
    if (!date.value || !/^\d{4}-\d{2}-\d{2}$/.test(date.value)) {
      console.warn('Invalid date format for apiGetUsageByDate:', date.value);
      return;
    }

    loading.value = true;
    error.value = null;

    try {
      console.log('Fetching usage data for date:', date.value);
      const res = await api.get(`/use/by_date/${date.value}`);
      if (res?.data) {
        if (Array.isArray(res.data)) {
          list.value = res.data.map(item => ({
            roomId: item.roomId || 0,
            roomName: item.roomName || '',
            reservedSlots: item.reservedSlots || 0,
            totalSlots: item.totalSlots || 0
          }));
          console.log('Successfully loaded usage data:', list.value.length, 'rooms');
        } else {
          throw new Error('Invalid response format: expected array');
        }
      } else {
        throw new Error('No data received from server');
      }
    } catch (err) {
      console.log('Failed to fetch usage data:', err);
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
export function apiGetRoomUsageTrendByDay(
  days = ref<number>(),
  room_name = ref<string>(),
  counter = ref<number>(),
) {
  const list = ref<UsageTrendByDate[]>([]);
  const loading = ref(false);
  const error = ref<ApiError | null>(null);

  const watchData = [days, room_name, counter];
  watch(watchData, async () => {
    if (!days.value || days.value <= 0) {
      console.warn('Invalid days parameter for apiGetRoomUsageTrendByDay:', days.value);
      return;
    }

    if (!room_name.value || room_name.value.trim() === '') {
      console.warn('Invalid room_name parameter for apiGetRoomUsageTrendByDay:', room_name.value);
      list.value = [];
      return;
    }

    loading.value = true;
    error.value = null;

    try {
      console.log('Fetching trend data for room:', room_name.value, 'days:', days.value);
      const res = await api.get(`/use/trend/by_date/${days.value}/${encodeURIComponent(room_name.value)}`);
      if (res?.data) {
        if (Array.isArray(res.data)) {
          list.value = res.data.map(item => ({
            date: item.date || '',
            rate: typeof item.rate === 'number' ? item.rate : 0
          }));
          console.log('Successfully loaded trend data:', list.value.length, 'records');
        } else {
          throw new Error('Invalid response format: expected array');
        }
      } else {
        throw new Error('No data received from server');
      }
    } catch (err) {
      console.error('Failed to fetch trend data:', err);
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
export function apiGetTimeSlotsByDay(days = ref<number>(), counter = ref<number>()) {
  const list = ref<TimeSlotUsageData[]>([]);
  const loading = ref(false);
  const error = ref<ApiError | null>(null);

  const watchData = [days, counter];
  watch(watchData, async () => {
    if (!days.value || days.value <= 0) {
      console.warn('Invalid days parameter for apiGetTimeSlotsByDay:', days.value);
      return;
    }

    loading.value = true;
    error.value = null;

    try {
      console.log('Fetching time slots data for days:', days.value);
      const res = await api.get(`/use/slots/${days.value}`);
      if (res?.data) {
        if (typeof res.data === 'object' && res.data !== null) {
          list.value = [res.data];
          console.log('Successfully loaded time slots data');
        } else {
          throw new Error('Invalid response format: expected object');
        }
      } else {
        throw new Error('No data received from server');
      }
    } catch (err) {
      console.error('Failed to fetch time slots data:', err);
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
