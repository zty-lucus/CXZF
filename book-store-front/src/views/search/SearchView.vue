<template>
  <div class="search-page">
    <!-- 搜索区域 -->
    <el-card>
      <template #header>
        <span>AI 商品搜索</span>
      </template>
      <el-row :gutter="16">
        <el-col :span="14">
          <el-input
            v-model="keyword"
            placeholder="输入商品关键词，AI 智能搜索..."
            size="large"
            clearable
            @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="3">
          <el-select v-model="platform" placeholder="全部平台" clearable size="large">
            <el-option label="淘宝" value="taobao" />
            <el-option label="天猫" value="tmall" />
            <el-option label="京东" value="jd" />
            <el-option label="拼多多" value="pinduoduo" />
          </el-select>
        </el-col>
        <el-col :span="3">
          <el-button type="primary" size="large" :loading="loading" style="width: 100%" @click="handleSearch">
            AI 搜索
          </el-button>
        </el-col>
        <el-col :span="4">
          <el-button size="large" style="width: 100%" @click="showUrlDialog = true">
            URL 采集
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 搜索结果 -->
    <div v-if="results.length > 0" class="search-results">
      <div class="results-header">
        <span>找到 {{ results.length }} 个商品</span>
        <el-button
          type="warning"
          :disabled="selectedItems.length === 0"
          @click="handleAnalyzeSelected"
        >
          分析选中竞品 ({{ selectedItems.length }})
        </el-button>
      </div>
      <el-row :gutter="16">
        <el-col v-for="item in results" :key="item.searchId" :span="8">
          <el-card shadow="hover" class="result-card" :class="{ 'selected-card': isSelected(item) }">
            <!-- 竞品选择复选框 -->
            <div class="select-checkbox">
              <el-checkbox v-model="item._selected" @change="toggleSelect(item)" />
            </div>
            <!-- 图片轮播 -->
            <el-carousel v-if="item.images?.length" :interval="5000" height="200px" indicator-position="outside">
              <el-carousel-item v-for="(img, idx) in item.images" :key="idx">
                <el-image :src="img" fit="cover" style="width: 100%; height: 200px" />
              </el-carousel-item>
            </el-carousel>
            <el-empty v-else description="暂无图片" :image-size="60" />

            <div class="result-info">
              <h4 class="result-title">{{ item.title }}</h4>
              <p v-if="item.subTitle" class="result-subtitle">{{ item.subTitle }}</p>
              <div class="result-price">
                <span class="price">¥{{ item.price }}</span>
                <span v-if="item.originalPrice" class="original-price">¥{{ item.originalPrice }}</span>
              </div>
              <div v-if="item.category" class="result-category">
                <el-tag size="small" type="info">{{ item.category }}</el-tag>
              </div>
              <div v-if="item.sourcePlatform" class="result-platform">
                <el-tag size="small">{{ platformLabel(item.sourcePlatform) }}</el-tag>
              </div>
              <div class="result-actions">
                <el-button type="primary" size="small" :loading="collectingId === item.searchId" @click="handleCollect(item)">
                  收藏到商品库
                </el-button>
                <el-button type="warning" size="small" @click="handleCompetitorAnalysis(item)">
                  竞品分析
                </el-button>
                <el-button v-if="item.sourceUrl" size="small" @click="openSource(item.sourceUrl)">
                  查看原文
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 搜索中 -->
    <el-card v-if="loading" class="loading-card">
      <el-skeleton :rows="5" animated />
    </el-card>

    <!-- URL采集弹窗 -->
    <el-dialog v-model="showUrlDialog" title="URL 采集" width="500px">
      <el-input v-model="collectUrl" placeholder="输入商品链接，AI 自动提取商品信息" size="large" />
      <template #footer>
        <el-button @click="showUrlDialog = false">取消</el-button>
        <el-button type="primary" :loading="collectLoading" @click="handleUrlCollect">开始采集</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { aiSearch, urlCollect, collectResult } from '@/api/modules/search'
import { useRouter } from 'vue-router'

const router = useRouter()
const keyword = ref('')
const platform = ref('')
const loading = ref(false)
const results = ref<any[]>([])
const collectingId = ref('')
const showUrlDialog = ref(false)
const collectUrl = ref('')
const collectLoading = ref(false)
const selectedItems = ref<any[]>([])

function platformLabel(platform: string) {
  const labels: Record<string, string> = {
    taobao: '淘宝',
    tmall: '天猫',
    jd: '京东',
    pinduoduo: '拼多多'
  }
  return labels[platform] || platform
}

function isSelected(item: any) {
  return selectedItems.value.some(s => s.searchId === item.searchId)
}

function toggleSelect(item: any) {
  const idx = selectedItems.value.findIndex(s => s.searchId === item.searchId)
  if (idx >= 0) {
    selectedItems.value.splice(idx, 1)
  } else {
    selectedItems.value.push(item)
  }
}

function handleAnalyzeSelected() {
  if (selectedItems.value.length === 0) return
  // 将选中的竞品数据存入 sessionStorage，供风格分析页使用
  sessionStorage.setItem('selectedCompetitors', JSON.stringify(selectedItems.value))
  router.push('/workflow/style-analysis')
}

async function handleSearch() {
  if (!keyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  loading.value = true
  results.value = []
  try {
    const res = await aiSearch({
      keyword: keyword.value,
      platform: platform.value || undefined,
      limit: 6
    })
    results.value = res.data || []
    if (results.value.length === 0) {
      ElMessage.info('未找到相关商品')
    }
  } catch (e) {
    ElMessage.error('AI搜索失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

async function handleCollect(item: any) {
  collectingId.value = item.searchId
  try {
    const res = await collectResult({
      searchResultId: item.searchId
    })
    ElMessage.success('收藏成功')
    if (res.data?.id) {
      router.push(`/product/edit/${res.data.id}`)
    }
  } catch (e) {
    ElMessage.error('收藏失败')
  } finally {
    collectingId.value = ''
  }
}

async function handleUrlCollect() {
  if (!collectUrl.value.trim()) {
    ElMessage.warning('请输入商品链接')
    return
  }
  collectLoading.value = true
  try {
    const res = await urlCollect({ url: collectUrl.value })
    results.value = [res.data]
    showUrlDialog.value = false
    collectUrl.value = ''
    ElMessage.success('采集成功')
  } catch (e) {
    ElMessage.error('URL采集失败')
  } finally {
    collectLoading.value = false
  }
}

function openSource(url: string) {
  window.open(url, '_blank')
}

function handleCompetitorAnalysis(item: any) {
  router.push({ path: '/competitor', query: { keyword: item.title || keyword.value } })
}
</script>

<style scoped lang="scss">
.search-results {
  margin-top: 20px;
}

.results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-size: 14px;
  color: #606266;
}

.loading-card {
  margin-top: 20px;
}

.result-card {
  margin-bottom: 16px;
  transition: transform 0.2s;
  position: relative;

  &.selected-card {
    border-color: #409eff;
    box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
  }

  &:hover {
    transform: translateY(-2px);
  }

  .select-checkbox {
    position: absolute;
    top: 8px;
    left: 8px;
    z-index: 10;
    background: rgba(255, 255, 255, 0.9);
    border-radius: 4px;
    padding: 2px 4px;
  }

  .result-info {
    padding-top: 12px;

    .result-title {
      font-size: 14px;
      color: #303133;
      margin-bottom: 4px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      line-height: 1.4;
    }

    .result-subtitle {
      font-size: 12px;
      color: #909399;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .result-price {
      margin-bottom: 8px;

      .price {
        font-size: 20px;
        color: #f56c6c;
        font-weight: bold;
      }

      .original-price {
        font-size: 12px;
        color: #c0c4cc;
        text-decoration: line-through;
        margin-left: 8px;
      }
    }

    .result-category,
    .result-platform {
      margin-bottom: 6px;
    }

    .result-actions {
      margin-top: 12px;
      display: flex;
      gap: 8px;
    }
  }
}
</style>
