<template>
  <div class="search-page">
    <el-card class="filter-card">
      <el-form inline @submit.prevent>
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="商品标题" clearable style="width: 180px" />
        </el-form-item>
        <el-form-item label="价格">
          <el-input v-model="query.priceMin" placeholder="最低" style="width: 90px" />
          <span class="sep">~</span>
          <el-input v-model="query.priceMax" placeholder="最高" style="width: 90px" />
        </el-form-item>
        <el-form-item label="成色">
          <el-select v-model="query.condition" placeholder="全部" clearable style="width: 120px">
            <el-option v-for="(label, val) in CONDITION" :key="val" :label="label" :value="Number(val)" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-select v-model="query.sort" style="width: 140px">
            <el-option label="最新发布" value="newest" />
            <el-option label="价格从低到高" value="price_asc" />
            <el-option label="价格从高到低" value="price_desc" />
          </el-select>
        </el-form-item>
        <el-button type="primary" @click="search">查询</el-button>
      </el-form>
    </el-card>

    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
        <ProductCard :product="p" class="card-item" />
      </el-col>
    </el-row>
    <div v-if="!products.length" class="empty">没有符合条件的商品</div>
    <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { getProductPage } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import Pagination from '@/components/Pagination.vue'
import { CONDITION } from '@/utils/format'

const route = useRoute()
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const query = ref({ keyword: '', priceMin: '', priceMax: '', condition: null, sort: 'newest' })

const load = async () => {
  const res = await getProductPage({ ...query.value, pageNum: pageNum.value, pageSize: pageSize.value })
  products.value = res.data.records || []
  total.value = res.data.total || 0
}

const search = () => { pageNum.value = 1; load() }
const onPage = (page) => { pageNum.value = page; load() }

watch(() => route.query.keyword, (val) => { query.value.keyword = val || ''; search() })

onMounted(() => {
  query.value.keyword = route.query.keyword || ''
  load()
})
</script>

<style scoped>
.filter-card { margin-bottom: 16px; }
.card-item { margin-bottom: 16px; }
.sep { margin: 0 6px; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
</style>
