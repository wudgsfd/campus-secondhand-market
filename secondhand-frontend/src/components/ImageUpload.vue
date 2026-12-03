<template>
  <div class="image-upload">
    <div v-for="(img, index) in modelValue" :key="index" class="upload-item">
      <img :src="resolveImage(img)" alt="" />
      <span class="remove" @click="remove(index)">×</span>
    </div>
    <div v-if="modelValue.length < 6" class="upload-add" @click="trigger">
      <el-icon :size="22"><Plus /></el-icon>
      <span>上传图片</span>
    </div>
    <input ref="fileInput" type="file" accept="image/*" hidden @change="onChange" />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage } from '@/api/auth'
import { resolveImage } from '@/utils/format'

const props = defineProps({
  modelValue: { type: Array, default: () => [] }
})
const emit = defineEmits(['update:modelValue'])
const fileInput = ref(null)

const trigger = () => fileInput.value && fileInput.value.click()

const onChange = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  try {
    const res = await uploadImage(file)
    const list = [...props.modelValue, res.data]
    emit('update:modelValue', list)
  } catch (err) {
    ElMessage.error('上传失败')
  } finally {
    e.target.value = ''
  }
}

const remove = (index) => {
  const list = props.modelValue.filter((_, i) => i !== index)
  emit('update:modelValue', list)
}
</script>

<style scoped>
.image-upload { display: flex; flex-wrap: wrap; gap: 10px; }
.upload-item, .upload-add {
  width: 96px; height: 96px; border-radius: 8px; position: relative;
  border: 1px dashed var(--border); background: #fafbfc;
}
.upload-item img { width: 100%; height: 100%; object-fit: cover; border-radius: 8px; }
.remove {
  position: absolute; top: -6px; right: -6px; width: 20px; height: 20px;
  background: rgba(0, 0, 0, 0.65); color: #fff; border-radius: 50%;
  display: flex; align-items: center; justify-content: center; cursor: pointer; font-size: 14px;
}
.upload-add {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  gap: 4px; color: var(--text-light); cursor: pointer; font-size: 12px;
}
</style>
