<template>
  <div class="detail-page" v-if="product">
    <el-row :gutter="24">
      <el-col :span="12">
        <el-carousel v-if="images.length" height="420px" class="carousel">
          <el-carousel-item v-for="(img, i) in images" :key="i">
            <img :src="resolveImage(img)" class="carousel-img" />
          </el-carousel-item>
        </el-carousel>
        <el-image v-else :src="PLACEHOLDER" class="carousel-img" />
      </el-col>
      <el-col :span="12">
        <h1 class="title">{{ product.title }}</h1>
        <div class="price-row">
          <span class="price now">¥{{ formatPrice(product.price) }}</span>
          <span v-if="product.originalPrice" class="origin">¥{{ formatPrice(product.originalPrice) }}</span>
        </div>
        <div class="attrs">
          <div><span class="label">成色：</span>{{ CONDITION[product.condition] }}</div>
          <div><span class="label">地点：</span>{{ product.location || '校内面议' }}</div>
          <div><span class="label">分类：</span>{{ product.categoryName }}</div>
          <div><span class="label">浏览：</span>{{ product.viewCount }} · 收藏：{{ product.favoriteCount }}</div>
        </div>
        <div class="desc card">{{ product.description || '暂无描述' }}</div>

        <div class="seller card">
          <img :src="resolveImage(product.sellerAvatar)" class="avatar" />
          <div class="seller-info">
            <div class="nickname">{{ product.sellerNickname }}</div>
            <div class="text-muted">{{ product.sellerCollege || '校园用户' }}</div>
          </div>
          <el-button text @click="goSeller">进入主页</el-button>
        </div>

        <div class="actions">
          <el-button :type="isFavorited ? 'danger' : 'default'" @click="onFavorite">
            <el-icon><Star /></el-icon> {{ isFavorited ? '已收藏' : '收藏' }}
          </el-button>
          <el-button @click="openMessage">私信 TA</el-button>
          <el-button type="primary" @click="openBuy">立即购买</el-button>
          <el-button text type="warning" @click="reportVisible = true">举报</el-button>
        </div>
      </el-col>
    </el-row>

    <!-- 留言区 -->
    <el-card class="msg-card">
      <template #header>留言（{{ messages.length }}）</template>
      <div v-if="isLogin" class="msg-input">
        <el-input v-model="msgText" type="textarea" :rows="2" placeholder="友善留言…" />
        <el-button type="primary" class="msg-btn" @click="sendMessage">发表</el-button>
      </div>
      <div v-else class="text-muted">登录后可留言</div>
      <div v-for="m in messages" :key="m.id" class="msg-item">
        <img :src="resolveImage(m.avatar)" class="avatar" />
        <div class="msg-body">
          <div class="msg-meta"><span>{{ m.nickname }}</span><span class="text-muted">{{ formatTime(m.createTime) }}</span></div>
          <div class="msg-content">{{ m.content }}</div>
        </div>
      </div>
      <div v-if="!messages.length" class="text-muted">暂无留言，快来抢沙发</div>
    </el-card>

    <!-- 下单弹窗 -->
    <el-dialog v-model="buyVisible" title="确认下单" width="420px">
      <el-form :model="orderForm" label-position="top">
        <el-form-item label="联系人"><el-input v-model="orderForm.contactName" /></el-form-item>
        <el-form-item label="联系电话"><el-input v-model="orderForm.contactPhone" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="orderForm.remark" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="buyVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitOrder">提交订单</el-button>
      </template>
    </el-dialog>

    <!-- 举报弹窗 -->
    <el-dialog v-model="reportVisible" title="举报商品" width="420px">
      <el-form :model="reportForm" label-position="top">
        <el-form-item label="举报理由">
          <el-select v-model="reportForm.reason" style="width: 100%">
            <el-option label="色情违法" value="色情违法" />
            <el-option label="虚假信息" value="虚假信息" />
            <el-option label="诈骗" value="诈骗" />
            <el-option label="违禁品" value="违禁品" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="补充说明"><el-input v-model="reportForm.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reportVisible = false">取消</el-button>
        <el-button type="primary" @click="onSubmitReport">提交举报</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProductDetail, toggleFavorite, postProductMessage } from '@/api/product'
import { createOrder } from '@/api/order'
import { submitReport } from '@/api/report'
import { useUserStore } from '@/store/user'
import { formatPrice, formatTime, CONDITION, resolveImage, PLACEHOLDER } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isLogin = computed(() => userStore.isLogin)

const product = ref(null)
const messages = ref([])
const images = ref([])
const isFavorited = ref(false)
const msgText = ref('')

const buyVisible = ref(false)
const submitting = ref(false)
const orderForm = ref({ contactName: '', contactPhone: '', remark: '' })

const reportVisible = ref(false)
const reportForm = ref({ reason: '', description: '' })

const load = async () => {
  const res = await getProductDetail(route.params.id)
  product.value = res.data
  messages.value = res.data.messages || []
  images.value = res.data.images || []
  isFavorited.value = !!res.data.isFavorited
}

const onFavorite = async () => {
  if (!isLogin.value) { router.push('/login'); return }
  const res = await toggleFavorite(product.value.id)
  isFavorited.value = res.data
  ElMessage.success(isFavorited.value ? '已收藏' : '已取消收藏')
  load()
}

const openMessage = () => {
  if (!isLogin.value) { router.push('/login'); return }
  router.push({ path: '/user/messages', query: { peer: product.value.sellerId } })
}

const goSeller = () => router.push(`/seller/${product.value.sellerId}`)

const openBuy = () => {
  if (!isLogin.value) { router.push('/login'); return }
  orderForm.value = { contactName: userStore.user?.nickname || '', contactPhone: userStore.user?.phone || '', remark: '' }
  buyVisible.value = true
}

const submitOrder = async () => {
  submitting.value = true
  try {
    await createOrder({ productId: product.value.id, ...orderForm.value })
    ElMessage.success('下单成功，请在“我的买入”中付款')
    buyVisible.value = false
    router.push('/user/my-buy')
  } finally {
    submitting.value = false
  }
}

const sendMessage = async () => {
  if (!msgText.value.trim()) return
  await postProductMessage({ productId: product.value.id, content: msgText.value.trim() })
  msgText.value = ''
  ElMessage.success('留言已发布')
  load()
}

const onSubmitReport = async () => {
  if (!reportForm.value.reason) { ElMessage.warning('请选择举报理由'); return }
  await submitReport({ productId: product.value.id, ...reportForm.value })
  ElMessage.success('举报已提交，管理员将尽快处理')
  reportVisible.value = false
  reportForm.value = { reason: '', description: '' }
}

onMounted(load)
</script>

<style scoped>
.detail-page { padding-bottom: 24px; }
.carousel-img { width: 100%; height: 100%; object-fit: cover; border-radius: 12px; }
.title { font-size: 22px; margin: 8px 0 16px; }
.price-row { display: flex; align-items: baseline; gap: 12px; margin-bottom: 16px; }
.price.now { font-size: 28px; }
.origin { color: var(--text-light); text-decoration: line-through; }
.attrs { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; margin-bottom: 16px; font-size: 14px; }
.label { color: var(--text-light); }
.desc { padding: 16px; margin-bottom: 16px; line-height: 1.7; }
.seller { display: flex; align-items: center; gap: 12px; padding: 14px 16px; margin-bottom: 16px; }
.avatar { width: 40px; height: 40px; border-radius: 50%; object-fit: cover; }
.seller-info { flex: 1; }
.nickname { font-weight: 600; }
.actions { display: flex; gap: 12px; }
.msg-card { margin-top: 24px; }
.msg-input { display: flex; gap: 12px; margin-bottom: 16px; }
.msg-btn { align-self: flex-end; }
.msg-item { display: flex; gap: 10px; padding: 12px 0; border-bottom: 1px solid var(--border); }
.msg-item .avatar { width: 32px; height: 32px; }
.msg-meta { display: flex; gap: 10px; font-size: 13px; margin-bottom: 4px; }
.msg-content { font-size: 14px; }
</style>
