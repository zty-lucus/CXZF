<template>
  <div class="upload-history">
    <el-card>
      <template #header>
        <span>上传历史</span>
      </template>

      <el-form :inline="true" style="margin-bottom: 16px">
        <el-form-item label="状态">
          <el-select v-model="filterStatus" placeholder="全部" clearable>
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadHistory">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="history" stripe v-loading="loading">
        <el-table-column prop="productId" label="商品ID" width="100" />
        <el-table-column prop="taobaoNumIid" label="淘宝商品ID" width="150">
          <template #default="{ row }">
            {{ row.taobaoNumIid || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="uploadStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.uploadStatus === 1 ? 'success' : row.uploadStatus === 2 ? 'danger' : 'warning'" size="small">
              {{ row.uploadStatus === 1 ? '成功' : row.uploadStatus === 2 ? '失败' : '上传中' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="errorMessage" label="错误信息" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="color: #f56c6c">{{ row.errorMessage || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="uploadTime" label="上传时间" width="170" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-popconfirm title="确定删除该记录？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="loadHistory"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getUploadHistory, deleteUploadHistory } from '@/api/modules/upload'

const history = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const filterStatus = ref<number | undefined>(undefined)

async function loadHistory() {
  loading.value = true
  try {
    const res = await getUploadHistory({
      status: filterStatus.value,
      page: page.value,
      size: pageSize.value
    })
    history.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await deleteUploadHistory(id)
    ElMessage.success('删除成功')
    loadHistory()
  } catch (e) {
    // handled
  }
}

onMounted(() => loadHistory())
</script>
