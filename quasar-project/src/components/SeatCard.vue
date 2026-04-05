<template>
  <q-card
    class="my-card"
    :class="{
      'bg-green-3': seat.status === 'available',
      'bg-orange-3': seat.status === 'reserved',
      'bg-grey-5': seat.status === 'disabled'
    }"
    style="width: 120px; height: 120px; cursor: pointer; display: flex; flex-direction: column; justify-content: space-between; overflow: hidden;"
    @click="handleClick"
  >
    <q-card-section
      class="text-center"
      :class="$q.screen.lt.md ? 'q-pa-none' : 'q-pa-xs'"
      style="flex: 1; display: flex; flex-direction: column; justify-content: center;"
    >
      <div class="text-h6" style="line-height: 1.2;">{{ seat.code }}</div>
      <div class="text-subtitle2" style="line-height: 1.2;">{{ statusText }}</div>
      <div class="text-caption text-grey-7 q-mt-xs room-info" style="line-height: 1.2; font-size: 12px;">
        <span class="room-full">房间：{{ roomName }}</span>
        <span class="room-short">房间：{{ roomNameShort }}</span>
      </div>
    </q-card-section>
    <div :class="$q.screen.lt.md ? 'q-pa-none' : 'q-pa-xs'" class="text-center">
      <q-icon :name="iconName" :size="$q.screen.lt.md ? '16px' : '28px'" />
    </div>
  </q-card>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import type { Seat } from 'src/components/models';

const props = defineProps<{ seat: Seat }>();
const emit = defineEmits(['reserve']);

function handleClick() {
  if (props.seat.status === 'available') {
    emit('reserve', props.seat);
  }
}

const statusText = computed(() => {
  switch (props.seat.status) {
    case 'available': return '空闲';
    case 'reserved': return '已预约';
    case 'disabled': return '禁用';
    default: return '';
  }
});

const iconName = computed(() => {
  switch (props.seat.status) {
    case 'available': return 'event_seat';
    case 'reserved': return 'lock';
    case 'disabled': return 'do_not_disturb';
    default: return 'event_seat';
  }
});
const roomName = computed(() => {
  const roomMap: Record<number, string> = {
    1: '一号自习室',
    2: '二号自习室',
    3: '三号自习室',
    4: '四号自习室',
    5: '五号自习室',
  }
  return roomMap[props.seat.studyRoomId] ?? '未知房间'
})

// 移动端简化的房间名称
const roomNameShort = computed(() => {
  const roomMap: Record<number, string> = {
    1: '1号室',
    2: '2号室',
    3: '3号室',
    4: '4号室',
    5: '5号室',
  }
  return roomMap[props.seat.studyRoomId] ?? '未知'
})
</script>

<style scoped>
.my-card {
  transition: 0.2s ease-out;
}

/* 移动端减少动画，提升性能 */
@media (max-width: 768px) {
  .my-card {
    transition: none;
  }

  .my-card:hover {
    transform: none;
  }

  /* 禁用hover效果，提升触摸性能 */
  .my-card:active {
    transform: scale(0.98);
    transition: 0.1s ease-out;
  }
}

@media (min-width: 769px) {
  .my-card:hover {
    transform: scale(1.05);
  }
}

/* 移动端紧凑布局 */
@media (max-width: 768px) {
  .my-card {
    width: 85px !important;
    height: 85px !important;
  }

  /* 移动端文字优化 - 极度紧凑 */
  .text-h6 {
    font-size: 0.75rem !important;
    line-height: 1 !important;
    margin-bottom: 2px !important;
  }

  .text-subtitle2 {
    font-size: 0.6rem !important;
    line-height: 1 !important;
    margin-bottom: 2px !important;
  }

  .text-caption {
    font-size: 7px !important;
    line-height: 1 !important;
  }

  /* 移动端图标缩小 */
  .q-icon {
    font-size: 16px !important;
  }

  /* 移动端完全隐藏房间信息，只显示座位号和状态 */
  .room-info {
    display: none !important;
  }
}

/* 超小屏幕进一步优化 */
@media (max-width: 400px) {
  .my-card {
    width: 75px !important;
    height: 75px !important;
  }

  .text-h6 {
    font-size: 0.75rem !important;
  }

  .text-subtitle2 {
    font-size: 0.6rem !important;
  }

  .text-caption {
    font-size: 7px !important;
  }

  .q-icon {
    font-size: 14px !important;
  }

  /* 超小屏幕也隐藏房间信息 */
  .room-info {
    display: none !important;
  }
}

/* 桌面端显示完整房间名称 */
@media (min-width: 769px) {
  .room-short {
    display: none !important;
  }

  .room-full {
    display: inline !important;
  }
}
</style>
