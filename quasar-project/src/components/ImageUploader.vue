<template>
  <div class="q-pa-md">
    <q-uploader
      field-name="file"
      v-if="needCompression"
      label="上传图片"
      auto-upload
      :url=props.url
      :headers="uploadHeaders"
      @uploaded="onImgSuccess"
      @removed="deleteImageByFileName"
    />
  </div>
</template>

<script setup lang="ts">
import { useUserStore } from 'src/stores/userstore';
import { apiDeleteImageByPath } from 'src/utils/api_utils/image_api';
import { showSuccess } from 'src/utils/showmessage';
import { imgUploadUrl } from 'src/utils/basic_url';

const userStore = useUserStore();

const props = defineProps({
  needCompression: {
    type: Boolean,
    default: true,
  },
  maxWidthOrHeight: {
    type: Number,
    default: 800,
  },
  url: {
    type: String,
    default: imgUploadUrl,
  },
});

const imgSrc = defineModel('imgSrc', {
  type: String,
  default: '',
});
const emit = defineEmits(['onSuccess', 'onDelete']);
const uploadHeaders = [
  {
    name: 'Authorization',
    value: userStore.accessToken,
  },
];
// 删除逻辑
async function deleteImageByFileName() {
  const path = imgSrc.value;
  console.log('删除图片路径:', path);
  const res = await apiDeleteImageByPath(path);
  if (res) {
    showSuccess(deleteImageByFileName.name, res.data);
  }
  emit('onDelete');
}
function onImgSuccess(info: { xhr: { responseText: string } }) {
  console.log('上传成功:', info.xhr.responseText);
  try {
    const resObj = JSON.parse(info.xhr.responseText);
    console.log("resobj", resObj.data.url);
    // 可选：保留 onSuccess 事件用于提示或额外逻辑
    emit('onSuccess', resObj.data.url);
  } catch (error) {
    console.error('解析上传响应失败:', error);
  }
}
</script>
