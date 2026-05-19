<template>
  <div class="dashboard">
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-value">{{ stats.totalProducts }}</div>
          <div class="stat-label">商品总数</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card pending">
          <div class="stat-value">{{ stats.pendingCount }}</div>
          <div class="stat-label">待上传</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card success">
          <div class="stat-value">{{ stats.uploadedCount }}</div>
          <div class="stat-label">已上传</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card danger">
          <div class="stat-value">{{ stats.failedCount }}</div>
          <div class="stat-label">上传失败</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>最近商品</span>
          </template>
          <el-table :data="stats.recentProducts" stripe size="small">
            <el-table-column prop="title" label="商品标题" show-overflow-tooltip />
            <el-table-column prop="price" label="价格" width="100">
              <template #default="{ row }">¥{{ row.price }}</template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" style="width: 100%" @click="$router.push('/search')">AI商品搜索</el-button>
            <el-button type="success" style="width: 100%" @click="$router.push('/product/add')">手动新增商品</el-button>
            <el-button type="warning" style="width: 100%" @click="$router.push('/upload')">上传到淘宝</el-button>
            <el-button style="width: 100%" @click="$router.push('/taobao/auth')">淘宝授权管理</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted } from 'vue'
import { getProductStats } from '@/api/modules/product'

const stats = reactive({
  totalProducts: 0,
  pendingCount: 0,
  uploadedCount: 0,
  failedCount: 0,
  recentProducts: [] as any[]
})

function statusType(status: number) {
  const map: Record<number, string> = { 0: 'info', 1: 'warning', 2: '', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

function statusText(status: number) {
  const map: Record<number, string> = { 0: '草稿', 1: '待上传', 2: '上传中', 3: '已上传', 4: '上传失败' }
  return map[status] || '未知'
}

onMounted(async () => {
  try {
    const res = await getProductStats()
    if (res.data) Object.assign(stats, res.data)
  } catch (e) {
    // API not ready yet
  }
})
</script>

<style scoped lang="scss">
.dashboard {
  .stat-row {
    margin-bottom: 20px;
  }

  .stat-card {
    text-align: center;
    padding: 10px 0;

    .stat-value {
      font-size: 32px;
      font-weight: bold;
      color: #409eff;
    }

    &.pending .stat-value { color: #e6a23c; }
    &.success .stat-value { color: #67c23a; }
    &.danger .stat-value { color: #f56c6c; }

    .stat-label {
      font-size: 14px;
      color: #909399;
      margin-top: 8px;
    }
  }

  .quick-actions {
    display: flex;
    flex-direction: column;
    gap: 12px;

    .el-button {
      margin-left: 0;
      margin-top: 0;
    }
  }
}
</style>
