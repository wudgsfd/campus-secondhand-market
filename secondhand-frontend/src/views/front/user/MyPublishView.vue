<template>
  <div class="my-publish">
    <el-tabs v-model="activeStatus" @tab-change="onTab">
      <el-tab-pane label="全部" :name="''" />
      <el-tab-pane label="待审核" :name="0" />
      <el-tab-pane label="在售" :name="1" />
      <el-tab-pane label="已售出" :name="2" />
      <el-tab-pane label="已下架" :name="3" />
      <el-tab-pane label="审核驳回" :name="4" />
    </el-tabs>

    <el-row :gutter="16">
      <el-col v-for="p in products" :key="p.id" :xs="12" :sm="8" :md="6">
        <ProductCard :product="p" class="card-item" />
        <div class="ops">
          <el-button size="small" @click="router.push(`/product/${p.id}`)">查看</el-button>
          <el-button size="small" type="primary" @click="router.push(`/publish?id=${p.id}`)">编辑</el-button>
          <el-button v-if="p.status === 1" size="small" @click="onOffShelf(p)">下架</el-button>
          <el-button v-if="p.status !== 2" size="small" type="danger" @click="onDelete(p)">删除</el-button>
        </div>
      </el-col>
    </el-row>
    <div v-if="!products.length" class="empty">暂无相关商品</div>
    <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { myProducts, offShelfProduct, deleteProduct } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import Pagination from '@/components/Pagination.vue'

const router = useRouter()
const products = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(12)
const activeStatus = ref('')

const load = async () => {
  const status = activeStatus.value === '' ? undefined : activeStatus.value
  const res = await myProducts({ status, pageNum: pageNum.value, pageSize: pageSize.value })
  products.value = res.data.records || []
  total.value = res.data.total || 0
}

const onTab = () => { pageNum.value = 1; load() }
const onPage = (page) => { pageNum.value = page; load() }

const onOffShelf = async (p) => {
  await ElMessageBox.confirm('确认下架该商品？', '提示', { type: 'warning' })
  await offShelfProduct(p.id)
  ElMessage.success('已下架')
  load()
}

const onDelete = async (p) => {
  await ElMessageBox.confirm('确认删除该商品？删除后不可恢复', '提示', { type: 'warning' })
  await deleteProduct(p.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.card-item { margin-bottom: 8px; }
.ops { display: flex; gap: 6px; flex-wrap: wrap; margin-bottom: 16px; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
</style>
