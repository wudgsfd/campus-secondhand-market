<template>
  <div class="home">
    <el-card v-if="notices.length" class="notice-card">
      <div class="notice-title"><el-icon><Bell /></el-icon> 平台公告</div>
      <el-scrollbar height="64px">
        <div v-for="n in notices" :key="n.id" class="notice-item">
          <span class="notice-dot">·</span>
          <span>{{ n.title }}</span>
          <span class="text-muted notice-time">{{ formatTime(n.createTime) }}</span>
        </div>
      </el-scrollbar>
    </el-card>

    <div class="section-title">商品分类</div>
    <div class="category-grid">
      <div v-for="c in categories" :key="c.id" class="category-item" @click="router.push(`/category/${c.id}`)">
        <img :src="c.icon" alt="" class="cat-icon" />
        <span>{{ c.name }}</span>
      </div>
    </div>

    <div class="section-title">最新上架</div>
    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6" :lg="4">
        <ProductCard :product="p" class="card-item" />
      </el-col>
    </el-row>
    <div v-if="!products.length" class="empty">暂无在售商品</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getNoticeList } from '@/api/notice'
import { getCategoryList } from '@/api/category'
import { getProductPage } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import { formatTime } from '@/utils/format'

const router = useRouter()
const notices = ref([])
const categories = ref([])
const products = ref([])

onMounted(async () => {
  const [n, c, p] = await Promise.all([getNoticeList(), getCategoryList(), getProductPage({ pageNum: 1, pageSize: 12 })])
  notices.value = n.data || []
  categories.value = c.data || []
  products.value = p.data?.records || []
})
</script>

<style scoped>
.notice-card { margin-bottom: 20px; }
.notice-title { font-weight: 600; margin-bottom: 8px; display: flex; align-items: center; gap: 6px; }
.notice-item { display: flex; gap: 6px; line-height: 24px; font-size: 14px; }
.notice-dot { color: var(--primary); }
.notice-time { margin-left: auto; font-size: 12px; }
.section-title { font-size: 18px; font-weight: 700; margin: 24px 0 16px; }
.category-grid { display: grid; grid-template-columns: repeat(8, 1fr); gap: 16px; }
.category-item {
  display: flex; flex-direction: column; align-items: center; gap: 8px;
  cursor: pointer; font-size: 14px;
}
.cat-icon { width: 56px; height: 56px; border-radius: 16px; background: #f1f4fb; }
.card-item { margin-bottom: 16px; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
@media (max-width: 900px) { .category-grid { grid-template-columns: repeat(4, 1fr); } }
</style>
