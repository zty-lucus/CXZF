<template>
  <div class="upload-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>上传商品</span>
          <el-button type="warning" :disabled="selectedIds.length === 0" :loading="batchUploading" @click="showPlatformDialog('batch')">
            批量上传 ({{ selectedIds.length }})
          </el-button>
        </div>
      </template>

      <el-alert
        title="选择状态为「草稿」或「待上传」的商品，点击「上传」选择目标平台即可自动完成图片上传和商品发布。"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      />

      <el-table
        :data="products"
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" :selectable="(row: any) => row.status !== 3" />
        <el-table-column label="商品" min-width="250">
          <template #default="{ row }">
            <div class="product-cell">
              <el-image
                v-if="row.mainImages?.length"
                :src="row.mainImages[0]"
                fit="cover"
                style="width: 50px; height: 50px; border-radius: 4px; flex-shrink: 0"
              />
              <span class="product-title">{{ row.title }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="price" label="价格" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status !== 3"
              type="primary"
              size="small"
              @click="showPlatformDialog('single', row.id)"
            >
              上传
            </el-button>
            <el-tag v-else type="success" size="small">已上传</el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="loadProducts"
      />
    </el-card>

    <!-- 平台选择对话框 -->
    <el-dialog v-model="platformDialogVisible" title="选择目标平台" width="400px">
      <p style="margin-bottom: 16px; color: #606266">请选择要上传到的平台：</p>
      <el-radio-group v-model="selectedPlatform" size="large" style="width: 100%">
        <el-radio-button value="taobao">淘宝店铺</el-radio-button>
        <el-radio-button value="tmall">天猫店铺</el-radio-button>
        <el-radio-button value="both">两个都上传</el-radio-button>
      </el-radio-group>
      <template #footer>
        <el-button @click="platformDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="uploading" @click="confirmUpload">确认上传</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getProducts } from '@/api/modules/product'
import { uploadSingle, uploadBatch } from '@/api/modules/upload'

const products = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const selectedIds = ref<number[]>([])
const uploading = ref(false)
const batchUploading = ref(false)

const platformDialogVisible = ref(false)
const selectedPlatform = ref('taobao')
let uploadMode: 'single' | 'batch' = 'single'
let singleProductId: number | null = null

function statusType(status: number) {
  const map: Record<number, string> = { 0: 'info', 1: 'warning', 2: '', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

function statusText(status: number) {
  const map: Record<number, string> = { 0: '草稿', 1: '待上传', 2: '上传中', 3: '已上传', 4: '上传失败' }
  return map[status] || '未知'
}

function handleSelectionChange(rows: any[]) {
  selectedIds.value = rows.map(r => r.id)
}

async function loadProducts() {
  loading.value = true
  try {
    const res = await getProducts({ page: page.value, size: pageSize.value })
    products.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

function showPlatformDialog(mode: 'single' | 'batch', productId?: number) {
  uploadMode = mode
  singleProductId = productId || null
  selectedPlatform.value = 'taobao'
  platformDialogVisible.value = true
}

async function confirmUpload() {
  const platform = selectedPlatform.value

  if (platform === 'both') {
    // 两个平台都上传
    uploading.value = true
    try {
      if (uploadMode === 'single' && singleProductId) {
        await uploadSingle(singleProductId, 'taobao')
        await uploadSingle(singleProductId, 'tmall')
        ElMessage.success('已上传到淘宝和天猫')
      } else {
        const res1 = await uploadBatch(selectedIds.value, 'taobao')
        const res2 = await uploadBatch(selectedIds.value, 'tmall')
        ElMessage.success('批量上传完成')
      }
      platformDialogVisible.value = false
      loadProducts()
    } catch (e) {
      ElMessage.error('上传失败')
    } finally {
      uploading.value = false
    }
  } else {
    // 单平台上传
    uploading.value = true
    try {
      if (uploadMode === 'single' && singleProductId) {
        await uploadSingle(singleProductId, platform)
        ElMessage.success('上传成功')
      } else {
        const res = await uploadBatch(selectedIds.value, platform)
        const results = res.data || []
        const successCount = results.filter((r: any) => !r.error).length
        const failCount = results.length - successCount
        ElMessage.success(`批量上传完成：成功${successCount}个，失败${failCount}个`)
      }
      platformDialogVisible.value = false
      loadProducts()
    } catch (e) {
      ElMessage.error('上传失败')
    } finally {
      uploading.value = false
    }
  }
}

onMounted(() => loadProducts())
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.product-title {
  font-size: 13px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
</style>
