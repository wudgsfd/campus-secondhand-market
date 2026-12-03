<template>
  <div class="pagination-wrap" v-if="total > 0">
    <el-pagination
      background
      layout="prev, pager, next, total"
      :total="total"
      :current-page="pageNum"
      :page-size="pageSize"
      @current-change="onChange"
    />
  </div>
</template>

<script setup>
const props = defineProps({
  total: { type: Number, default: 0 },
  pageNum: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 }
})
const emit = defineEmits(['change'])
const onChange = (page) => emit('change', page)
</script>

<style scoped>
.pagination-wrap { display: flex; justify-content: center; margin-top: 20px; }
</style>
