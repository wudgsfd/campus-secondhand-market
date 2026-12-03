<template>
  <div class="favorite-page">
    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
        <ProductCard :product="p" class="card-item" />
        <div class="ops">
          <el-button size="small" type="primary" @click="router.push(`/product/${p.id}`)">查看</el-button>
          <el-button size="small" type="danger" @click="onUnfavorite(p)">取消收藏</el-button>
        </div>
      </el-col>
    </el-row>
    <div v-if="!products.length" class="empty">还没有收藏任何商品</div>
    <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { myFavorites, toggleFavorite } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import Pagination from '@/components/Pagination.vue'

const router = useRouter()
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)

const load = async () => {
  const res = await myFavorites({ pageNum: pageNum.value, pageSize: pageSize.value })
  products.value = res.data.records || []
  total.value = res.data.total || 0
}
const onPage = (page) => { pageNum.value = page; load() }

const onUnfavorite = async (p) => {
  await toggleFavorite(p.id)
  ElMessage.success('已取消收藏')
  load()
}

onMounted(load)
</script>

<style scoped>
.card-item { margin-bottom: 8px; }
.ops { display: flex; gap: 6px; margin-bottom: 16px; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
</style>
