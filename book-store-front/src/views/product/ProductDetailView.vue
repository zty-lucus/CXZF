<template>
  <div class="product-detail">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>商品详情</span>
          <div>
            <el-button type="primary" @click="$router.push(`/product/edit/${route.params.id}`)">编辑</el-button>
            <el-button @click="$router.back()">返回</el-button>
          </div>
        </div>
      </template>

      <el-descriptions :column="2" border v-loading="loading">
        <el-descriptions-item label="商品标题" :span="2">{{ product.title }}</el-descriptions-item>
        <el-descriptions-item label="副标题" :span="2">{{ product.subTitle || '-' }}</el-descriptions-item>
        <el-descriptions-item label="价格">
          <span style="color: #f56c6c; font-weight: bold">¥{{ product.price }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="原价">¥{{ product.originalPrice || '-' }}</el-descriptions-item>
        <el-descriptions-item label="库存">{{ product.stockNum }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusType(product.status)">{{ statusText(product.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="来源平台">{{ product.sourcePlatform || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ product.createTime }}</el-descriptions-item>
        <el-descriptions-item label="商品描述" :span="2">
          <div style="white-space: pre-wrap">{{ product.description || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 主图 -->
      <el-divider content-position="left">主图</el-divider>
      <div class="image-list">
        <el-image
          v-for="img in product.mainImageList"
          :key="img.id"
          :src="img.storedUrl"
          fit="cover"
          style="width: 120px; height: 120px; margin-right: 10px; border-radius: 4px"
          :preview-src-list="[img.storedUrl]"
        />
        <el-empty v-if="!product.mainImageList?.length" description="暂无主图" :image-size="60" />
      </div>

      <!-- 详情图 -->
      <el-divider content-position="left">详情图</el-divider>
      <div class="image-list">
        <el-image
          v-for="img in product.detailImageList"
          :key="img.id"
          :src="img.storedUrl"
          fit="cover"
          style="width: 120px; height: 120px; margin-right: 10px; border-radius: 4px"
          :preview-src-list="[img.storedUrl]"
        />
        <el-empty v-if="!product.detailImageList?.length" description="暂无详情图" :image-size="60" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getProductDetail } from '@/api/modules/product'

const route = useRoute()
const loading = ref(false)
const product = reactive<any>({})

function statusType(status: number) {
  const map: Record<number, string> = { 0: 'info', 1: 'warning', 2: '', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

function statusText(status: number) {
  const map: Record<number, string> = { 0: '草稿', 1: '待上传', 2: '上传中', 3: '已上传', 4: '上传失败' }
  return map[status] || '未知'
}

onMounted(async () => {
  loading.value = true
  try {
    const res = await getProductDetail(Number(route.params.id))
    Object.assign(product, res.data)
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.image-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 10px;
}
</style>
