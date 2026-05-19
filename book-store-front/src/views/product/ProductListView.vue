<template>
  <div class="product-list">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>商品管理</span>
          <el-button type="primary" @click="$router.push('/product/add')">新增商品</el-button>
        </div>
      </template>

      <el-form :inline="true" class="filter-form">
        <el-form-item label="关键词">
          <el-input v-model="filter.keyword" placeholder="搜索商品标题" clearable @keyup.enter="loadProducts" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filter.status" placeholder="全部" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="待上传" :value="1" />
            <el-option label="已上传" :value="3" />
            <el-option label="上传失败" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadProducts">查询</el-button>
          <el-button @click="filter.keyword = ''; filter.status = undefined; loadProducts()">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="products" stripe v-loading="loading">
        <el-table-column type="selection" width="55" />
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
        <el-table-column prop="stockNum" label="库存" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/product/detail/${row.id}`)">查看</el-button>
            <el-button link type="primary" @click="$router.push(`/product/edit/${row.id}`)">编辑</el-button>
            <el-popconfirm title="确定删除该商品？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 16px; justify-content: flex-end"
        @current-change="loadProducts"
        @size-change="loadProducts"
      />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getProducts, deleteProduct } from '@/api/modules/product'

const products = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const pageSize = ref(20)
const total = ref(0)
const filter = reactive({ keyword: '', status: undefined as number | undefined })

function statusType(status: number) {
  const map: Record<number, string> = { 0: 'info', 1: 'warning', 2: '', 3: 'success', 4: 'danger' }
  return map[status] || 'info'
}

function statusText(status: number) {
  const map: Record<number, string> = { 0: '草稿', 1: '待上传', 2: '上传中', 3: '已上传', 4: '上传失败' }
  return map[status] || '未知'
}

async function loadProducts() {
  loading.value = true
  try {
    const res = await getProducts({
      page: page.value,
      size: pageSize.value,
      keyword: filter.keyword || undefined,
      status: filter.status
    })
    products.value = res.data?.list || []
    total.value = res.data?.total || 0
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleDelete(id: number) {
  try {
    await deleteProduct(id)
    ElMessage.success('删除成功')
    loadProducts()
  } catch (e) {
    // handled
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
.filter-form {
  margin-bottom: 16px;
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
