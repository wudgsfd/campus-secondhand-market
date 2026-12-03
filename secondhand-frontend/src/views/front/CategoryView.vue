<template>
  <div class="category-page">
    <aside class="side card">
      <div class="side-item" :class="{ active: !activeId }" @click="select(null)">全部分类</div>
      <div v-for="c in categories" :key="c.id" class="side-item" :class="{ active: activeId === c.id }" @click="select(c.id)">
        {{ c.name }}
      </div>
    </aside>
    <section class="content">
      <el-row :gutter="16">
        <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
          <ProductCard :product="p" class="card-item" />
        </el-col>
      </el-row>
      <div v-if="!products.length" class="empty">该分类暂无在售商品</div>
      <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getCategoryList } from '@/api/category'
import { getProductPage } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import Pagination from '@/components/Pagination.vue'

const route = useRoute()
const router = useRouter()
const categories = ref([])
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const activeId = ref(route.params.categoryId ? Number(route.params.categoryId) : null)

const load = async () => {
  const res = await getProductPage({
    categoryId: activeId.value || undefined,
    pageNum: pageNum.value,
    pageSize: pageSize.value
  })
  products.value = res.data.records || []
  total.value = res.data.total || 0
}

const select = (id) => {
  activeId.value = id
  pageNum.value = 1
  router.push({ path: id ? `/category/${id}` : '/category' })
  load()
}

const onPage = (page) => { pageNum.value = page; load() }

watch(() => route.params.categoryId, (val) => {
  activeId.value = val ? Number(val) : null
  pageNum.value = 1
  load()
})

onMounted(async () => {
  categories.value = (await getCategoryList()).data || []
  load()
})
</script>

<style scoped>
.category-page { display: flex; gap: 20px; }
.side { width: 180px; flex-shrink: 0; padding: 12px 0; }
.side-item { padding: 10px 20px; cursor: pointer; font-size: 14px; }
.side-item.active, .side-item:hover { color: var(--primary); background: #f1f4fb; }
.content { flex: 1; }
.card-item { margin-bottom: 16px; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
</style>
