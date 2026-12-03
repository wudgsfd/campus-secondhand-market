<template>
  <div class="order-page">
    <el-tabs v-model="activeStatus" @tab-change="onTab">
      <el-tab-pane label="全部" :name="''" />
      <el-tab-pane label="待付款" :name="0" />
      <el-tab-pane label="待确认收货" :name="1" />
      <el-tab-pane label="已完成" :name="2" />
      <el-tab-pane label="已取消" :name="3" />
    </el-tabs>

    <el-table :data="orders" stripe>
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">
          <div class="product-cell">
            <img :src="resolveImage(row.productImage)" class="thumb" />
            <span>{{ row.productTitle }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="买家" width="120">
        <template #default="{ row }">{{ row.buyerNickname }}</template>
      </el-table-column>
      <el-table-column label="成交价" width="110">
        <template #default="{ row }"><span class="price">¥{{ formatPrice(row.price) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">{{ ORDER_STATUS[row.status] }}</template>
      </el-table-column>
      <el-table-column label="下单时间" width="170">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button size="small" @click="chat(row.buyerId)">私信买家</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="!orders.length" class="empty">暂无订单</div>
    <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { mySellOrders } from '@/api/order'
import Pagination from '@/components/Pagination.vue'
import { ORDER_STATUS, formatPrice, formatTime, resolveImage } from '@/utils/format'

const router = useRouter()
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref('')

const load = async () => {
  const status = activeStatus.value === '' ? undefined : activeStatus.value
  const res = await mySellOrders({ status, pageNum: pageNum.value, pageSize: pageSize.value })
  orders.value = res.data.records || []
  total.value = res.data.total || 0
}
const onTab = () => { pageNum.value = 1; load() }
const onPage = (page) => { pageNum.value = page; load() }
const chat = (userId) => router.push({ path: '/user/messages', query: { peer: userId } })

onMounted(load)
</script>

<style scoped>
.product-cell { display: flex; align-items: center; gap: 10px; }
.thumb { width: 48px; height: 48px; border-radius: 8px; object-fit: cover; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
</style>
