<template>
  <div class="favorites-page">
    <h2>我的收藏</h2>
    <!-- 收藏列表 -->
    <div v-if="items.length" class="favorites-list">
      <div v-for="item in items" :key="item.id" class="favorite-item card">
        <img :src="item.product?.image" :alt="item.product?.name"
             @click="$router.push(`/product/${item.productId}`)"
             @error="e => e.target.src='https://placehold.co/400x400/f0f0f0/999?text='+encodeURIComponent((item.product?.name||'商品').slice(0,4))" />
        <div class="item-info">
          <div class="item-name" @click="$router.push(`/product/${item.productId}`)">
            {{ item.product?.name }}
          </div>
          <div class="item-price">¥{{ item.product?.price }}</div>
        </div>
        <button class="btn btn-danger" @click="removeItem(item.id, item.productId)">取消收藏</button>
      </div>
    </div>
    <!-- 空收藏提示 -->
    <div v-else-if="!loading" class="empty-favorites card">
      <p>暂无收藏商品</p>
      <router-link to="/" class="btn btn-primary">去逛逛</router-link>
    </div>
    <p v-else class="loading-text">加载中...</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'
import toast from '../utils/toast'

const items = ref([])
const loading = ref(true)

/** 加载收藏数据 */
const loadFavorites = async () => {
  loading.value = true
  try {
    const res = await api.getFavorites()
    items.value = res.data.code === 200 ? (res.data.data || []) : []
  } catch (e) {
    toast.error('加载收藏失败')
    items.value = []
  } finally {
    loading.value = false
  }
}

/** 取消收藏 */
const removeItem = async (id, productId) => {
  try {
    await api.removeFavorite(productId)
    items.value = items.value.filter(i => i.id !== id)
    toast.success('已取消收藏')
  } catch (e) {
    toast.error('取消收藏失败')
  }
}

onMounted(loadFavorites)
</script>

<style scoped>
.favorites-page h2 { margin-bottom: 24px; font-size: 20px; color: #222; }
.favorite-item { display: flex; align-items: center; gap: 20px; padding: 20px; margin-bottom: 12px; }
.favorite-item img { width: 90px; height: 90px; object-fit: cover; border-radius: 8px; cursor: pointer; background: #f8f8f8; }
.item-info { flex: 1; }
.item-name { font-size: 14px; cursor: pointer; line-height: 1.5; color: #333; }
.item-name:hover { color: #ff5000; }
.item-price { color: #ff5000; margin-top: 6px; font-weight: 500; }
.empty-favorites { text-align: center; padding: 80px; }
.empty-favorites p { color: #999; margin-bottom: 24px; font-size: 16px; }
.loading-text { text-align: center; color: #999; padding: 80px; }
</style>
