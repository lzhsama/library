<!-- src/components/ReservationDialog.vue -->
<template>
  <q-dialog :model-value="modelValue" @update:model-value="updateModelValue">
    <q-card style="min-width: 320px; max-width: 420px;">
      <q-card-section class="text-center">
        <div class="text-h6">确认预约座位</div>
      </q-card-section>

      <q-separator />

      <q-card-section class="q-pt-sm q-px-md">
        <div class="q-mb-sm row items-center">
          <q-icon name="event_seat" class="q-mr-sm" color="primary" />
          <span>座位号：<strong>{{ seat?.code ?? '未知' }}</strong></span>
        </div>

        <div class="q-mb-sm row items-center">
          <q-icon name="meeting_room" class="q-mr-sm" color="primary" />
          <span>房间：<strong>{{ room || '未知房间' }}</strong></span>
        </div>

        <div class="q-mb-sm row items-center">
          <q-icon name="event" class="q-mr-sm" color="primary" />
          <span>日期：<strong>{{ date }}</strong></span>
        </div>

        <div class="q-mb-sm row items-center">
          <q-icon name="schedule" class="q-mr-sm" color="primary" />
          <span>时间段：
            <strong>{{ start_hour ?? '--' }}:00 - {{ end_hour ?? '--' }}:00</strong>
          </span>
        </div>
      </q-card-section>

      <q-separator />

      <q-card-actions align="right">
        <q-btn flat label="取消" color="grey" @click="cancel" />
        <q-btn flat label="确认预约" color="primary" @click="confirm" />
      </q-card-actions>
    </q-card>
  </q-dialog>
</template>

<script setup lang="ts">
import { defineProps, defineEmits } from 'vue'
import type { Seat } from 'src/components/models'

const props = defineProps({
  modelValue: Boolean,
  seat: {
    type: Object as () => Seat | null,
    required: false,
  },
  date: {
    type: String,
    default: '',
  },
  start_hour: {
    type: [Number, null],
    default: null,
  },
  end_hour: {
    type: [Number, null],
    default: null,
  },
  room: {
    type: String,
    default: '',
  },
})

const emit = defineEmits(['update:modelValue', 'confirm'])

function confirm() {
  emit('confirm')
  emit('update:modelValue', false)
}

function cancel() {
  emit('update:modelValue', false)
}

function updateModelValue(value: boolean) {
  emit('update:modelValue', value)
}
</script>
