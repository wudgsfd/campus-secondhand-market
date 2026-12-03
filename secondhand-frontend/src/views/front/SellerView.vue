<template>
  <div class="seller-page">
    <el-card class="seller-head">
      <img :src="resolveImage(head.avatar)" class="avatar" />
      <div class="info">
        <div class="nickname">{{ head.nickname || '校园用户' }}</div>
        <div class="text-muted">{{ head.college || '校内用户' }} · 在售 {{ total }} 件商品</div>
      </div>
    </el-card>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
        <ProductCard :product="p" class="card-item" />
      </el-col>
    </el-row>
    <div v-if="!products.length" class="empty">该用户暂无在售商品</div>
    <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { sellerProducts } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import Pagination from '@/components/Pagination.vue'
import { resolveImage } from '@/utils/format'

const route = useRoute()
const sellerId = route.params.sellerId || route.query.seller
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const head = ref({ nickname: '', avatar: null, college: '' })

const load = async () => {
  const res = await sellerProducts(sellerId, { pageNum: pageNum.value, pageSize: pageSize.value })
  products.value = res.data.records || []
  total.value = res.data.total || 0
  if (products.value.length) {
    const p = products.value[0]
    head.value = { nickname: p.sellerNickname, avatar: p.sellerAvatar, college: p.sellerCollege }
  }
}
const onPage = (page) => { pageNum.value = page; load() }
onMounted(load)
</script>

<style scoped>
.seller-head { display: flex; align-items: center; gap: 16px; padding: 20px; }
.avatar { width: 64px; height: 64px; border-radius: 50%; object-fit: cover; }
.nickname { font-size: 18px; font-weight: 700; }
.card-item { margin-bottom: 16px; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
</style>
