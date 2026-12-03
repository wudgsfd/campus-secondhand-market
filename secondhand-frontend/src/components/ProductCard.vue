<template>
  <div class="product-card" @click="goDetail">
    <div class="cover">
      <img :src="resolveImage(product.images && product.images[0])" alt="" />
      <span v-if="product.status === 2" class="sold-tag">已售出</span>
      <span v-else-if="product.status === 3" class="off-tag">已下架</span>
    </div>
    <div class="info">
      <div class="title">{{ product.title }}</div>
      <div class="meta">
        <span class="price">¥{{ formatPrice(product.price) }}</span>
        <span class="condition">{{ CONDITION[product.condition] }}</span>
      </div>
      <div class="seller">
        <img :src="resolveImage(product.sellerAvatar)" class="avatar" />
        <span>{{ product.sellerNickname }}</span>
        <span class="location text-muted" v-if="product.location">{{ product.location }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { formatPrice, CONDITION, resolveImage } from '@/utils/format'

const props = defineProps({
  product: { type: Object, required: true }
})
const router = useRouter()
const goDetail = () => router.push(`/product/${props.product.id}`)
</script>

<style scoped>
.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  transition: transform 0.15s, box-shadow 0.15s;
}
.product-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}
.cover { position: relative; aspect-ratio: 1 / 1; background: #eef1f6; }
.cover img { width: 100%; height: 100%; object-fit: cover; }
.sold-tag, .off-tag {
  position: absolute; top: 8px; left: 8px;
  background: rgba(0, 0, 0, 0.6); color: #fff;
  font-size: 12px; padding: 2px 8px; border-radius: 4px;
}
.off-tag { background: rgba(107, 114, 128, 0.85); }
.info { padding: 10px 12px; }
.title {
  font-size: 14px; line-height: 1.4; height: 2.8em; overflow: hidden;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical;
}
.meta { display: flex; align-items: center; gap: 8px; margin: 6px 0; }
.condition { font-size: 12px; color: var(--text-light); }
.seller { display: flex; align-items: center; gap: 6px; font-size: 12px; color: var(--text-light); }
.avatar { width: 20px; height: 20px; border-radius: 50%; object-fit: cover; }
.location { margin-left: auto; }
</style>
