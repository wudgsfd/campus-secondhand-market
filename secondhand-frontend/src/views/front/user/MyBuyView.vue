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
      <el-table-column label="成交价" width="110">
        <template #default="{ row }"><span class="price">¥{{ formatPrice(row.price) }}</span></template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">{{ ORDER_STATUS[row.status] }}</template>
      </el-table-column>
      <el-table-column label="下单时间" width="170">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="{ row }">
          <el-button v-if="row.status === 0" size="small" type="primary" @click="onPay(row)">付款</el-button>
          <el-button v-if="row.status === 0" size="small" @click="onCancel(row)">取消</el-button>
          <el-button v-if="row.status === 1" size="small" type="primary" @click="onConfirm(row)">确认收货</el-button>
          <el-button v-if="row.status === 2 && !row.reviewed" size="small" @click="openReview(row)">评价</el-button>
          <el-button v-if="row.status === 1 || row.status === 2" size="small" @click="chat(row.sellerId)">私信卖家</el-button>
        </template>
      </el-table-column>
    </el-table>
    <div v-if="!orders.length" class="empty">暂无订单</div>
    <Pagination :total="total" :page-num="pageNum" :page-size="pageSize" @change="onPage" />

    <el-dialog v-model="reviewVisible" title="评价订单" width="420px">
      <el-form label-position="top">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.score" :max="5" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { myBuyOrders, payOrder, confirmOrder, cancelOrder } from '@/api/order'
import { submitReview } from '@/api/review'
import Pagination from '@/components/Pagination.vue'
import { ORDER_STATUS, formatPrice, formatTime, resolveImage } from '@/utils/format'

const router = useRouter()
const orders = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const activeStatus = ref('')

const reviewVisible = ref(false)
const reviewForm = ref({ orderId: null, score: 5, content: '' })

const load = async () => {
  const status = activeStatus.value === '' ? undefined : activeStatus.value
  const res = await myBuyOrders({ status, pageNum: pageNum.value, pageSize: pageSize.value })
  orders.value = res.data.records || []
  total.value = res.data.total || 0
}
const onTab = () => { pageNum.value = 1; load() }
const onPage = (page) => { pageNum.value = page; load() }

const onPay = async (row) => {
  await ElMessageBox.confirm('确认模拟付款该订单？', '付款', { type: 'info' })
  await payOrder(row.id)
  ElMessage.success('付款成功')
  load()
}
const onConfirm = async (row) => {
  await ElMessageBox.confirm('确认已收到商品？', '确认收货', { type: 'warning' })
  await confirmOrder(row.id)
  ElMessage.success('已确认收货')
  load()
}
const onCancel = async (row) => {
  await ElMessageBox.confirm('确认取消该订单？', '取消订单', { type: 'warning' })
  await cancelOrder(row.id)
  ElMessage.success('订单已取消')
  load()
}
const openReview = (row) => {
  reviewForm.value = { orderId: row.id, score: 5, content: '' }
  reviewVisible.value = true
}
const onSubmitReview = async () => {
  await submitReview(reviewForm.value)
  ElMessage.success('评价成功')
  reviewVisible.value = false
  load()
}
const chat = (userId) => router.push({ path: '/user/messages', query: { peer: userId } })

onMounted(load)
</script>

<style scoped>
.product-cell { display: flex; align-items: center; gap: 10px; }
.thumb { width: 48px; height: 48px; border-radius: 8px; object-fit: cover; }
.empty { text-align: center; color: var(--text-light); padding: 40px 0; }
</style>
