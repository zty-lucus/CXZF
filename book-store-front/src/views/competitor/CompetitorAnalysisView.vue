<template>
  <div class="competitor-analysis">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-row :gutter="16" align="middle">
        <el-col :span="10">
          <el-input
            v-model="keyword"
            placeholder="输入商品关键词进行竞品分析..."
            clearable
            @keyup.enter="handleAnalyze"
          />
        </el-col>
        <el-col :span="4">
          <el-select v-model="limit" placeholder="竞品数量">
            <el-option :value="3" label="3个竞品" />
            <el-option :value="5" label="5个竞品" />
            <el-option :value="8" label="8个竞品" />
            <el-option :value="10" label="10个竞品" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" :loading="analyzing" @click="handleAnalyze">
            开始竞品分析
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 分析结果 -->
    <el-card v-if="currentAnalysis" class="result-card">
      <template #header>
        <div class="card-header">
          <span>竞品分析结果: {{ currentAnalysis.keyword }}</span>
          <el-tag :type="statusType(currentAnalysis.status)">{{ statusText(currentAnalysis.status) }}</el-tag>
        </div>
      </template>

      <!-- 分析中状态 -->
      <div v-if="currentAnalysis.status === 0" class="analyzing-state">
        <el-steps :active="1" align-center>
          <el-step title="搜索竞品" status="process" />
          <el-step title="分析风格" status="wait" />
          <el-step title="生成报告" status="wait" />
        </el-steps>
        <el-skeleton :rows="5" animated style="margin-top: 20px" />
      </div>

      <!-- 分析完成 -->
      <div v-else-if="currentAnalysis.status === 1">
        <!-- 综合建议 -->
        <el-alert
          v-if="currentAnalysis.overallSuggestion"
          :title="'综合建议'"
          :description="currentAnalysis.overallSuggestion"
          type="success"
          :closable="false"
          style="margin-bottom: 20px"
        />

        <!-- 折叠面板 -->
        <el-collapse v-model="activeCollapse">
          <!-- 图片风格分析 -->
          <el-collapse-item title="图片风格分析" name="imageStyle">
            <div v-if="currentAnalysis.imageStyleSummary">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="主流风格">{{ currentAnalysis.imageStyleSummary.summary?.dominantStyle }}</el-descriptions-item>
                <el-descriptions-item label="建议方案">{{ currentAnalysis.imageStyleSummary.summary?.recommendedApproach }}</el-descriptions-item>
              </el-descriptions>
              <div style="margin-top: 10px">
                <el-tag v-for="trend in currentAnalysis.imageStyleSummary.summary?.keyTrends" :key="trend" style="margin-right: 8px">
                  {{ trend }}
                </el-tag>
              </div>
            </div>
          </el-collapse-item>

          <!-- 标题关键词策略 -->
          <el-collapse-item title="标题关键词策略" name="titleKeywords">
            <div v-if="currentAnalysis.titleKeywordSummary">
              <p><strong>高频关键词:</strong></p>
              <el-tag v-for="kw in currentAnalysis.titleKeywordSummary.highFrequencyKeywords" :key="kw" type="primary" style="margin-right: 8px; margin-bottom: 8px">
                {{ kw }}
              </el-tag>
              <p style="margin-top: 10px"><strong>建议标题:</strong> {{ currentAnalysis.titleKeywordSummary.recommendedTitle }}</p>
              <p><strong>关键词策略:</strong> {{ currentAnalysis.titleKeywordSummary.keywordStrategy }}</p>
            </div>
          </el-collapse-item>

          <!-- 定价分析 -->
          <el-collapse-item title="定价分析" name="pricing">
            <div v-if="currentAnalysis.pricingSummary">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="价格区间">¥{{ currentAnalysis.pricingSummary.minPrice }} - ¥{{ currentAnalysis.pricingSummary.maxPrice }}</el-descriptions-item>
                <el-descriptions-item label="平均价格">¥{{ currentAnalysis.pricingSummary.averagePrice }}</el-descriptions-item>
                <el-descriptions-item label="建议定价">{{ currentAnalysis.pricingSummary.recommendedRange }}</el-descriptions-item>
                <el-descriptions-item label="定价策略">{{ currentAnalysis.pricingSummary.strategy }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </el-collapse-item>

          <!-- 卖点分析 -->
          <el-collapse-item title="卖点分析" name="sellingPoints">
            <div v-if="currentAnalysis.sellingPointsSummary">
              <p><strong>共同卖点:</strong></p>
              <el-tag v-for="sp in currentAnalysis.sellingPointsSummary.commonPoints" :key="sp" style="margin-right: 8px; margin-bottom: 8px">{{ sp }}</el-tag>
              <p style="margin-top: 10px"><strong>差异化机会:</strong></p>
              <el-tag v-for="sp in currentAnalysis.sellingPointsSummary.differentiationOpportunities" :key="sp" type="warning" style="margin-right: 8px; margin-bottom: 8px">{{ sp }}</el-tag>
            </div>
          </el-collapse-item>

          <!-- 买家评价分析 -->
          <el-collapse-item title="买家评价分析" name="reviews">
            <div v-if="currentAnalysis.reviewHighlights">
              <p><strong>好评关键词:</strong></p>
              <el-tag v-for="kw in currentAnalysis.reviewHighlights.positiveKeywords" :key="kw" type="success" style="margin-right: 8px; margin-bottom: 8px">{{ kw }}</el-tag>
              <p style="margin-top: 10px"><strong>差评关键词:</strong></p>
              <el-tag v-for="kw in currentAnalysis.reviewHighlights.negativeKeywords" :key="kw" type="danger" style="margin-right: 8px; margin-bottom: 8px">{{ kw }}</el-tag>
              <p style="margin-top: 10px"><strong>改进建议:</strong> {{ currentAnalysis.reviewHighlights.suggestions }}</p>
            </div>
          </el-collapse-item>
        </el-collapse>

        <!-- 竞品列表 -->
        <h3 style="margin: 20px 0 10px">竞品列表 ({{ currentAnalysis.competitors?.length || 0 }})</h3>
        <el-row :gutter="16">
          <el-col v-for="comp in currentAnalysis.competitors" :key="comp.id" :span="8" style="margin-bottom: 16px">
            <el-card shadow="hover" class="competitor-card">
              <el-carousel v-if="comp.mainImageUrls?.length" height="180px" :interval="4000">
                <el-carousel-item v-for="(img, idx) in comp.mainImageUrls" :key="idx">
                  <el-image :src="img" fit="contain" style="width: 100%; height: 180px" />
                </el-carousel-item>
              </el-carousel>
              <h4 style="margin: 10px 0 5px; font-size: 14px; line-height: 1.4">{{ comp.title }}</h4>
              <div style="color: #f56c6c; font-size: 18px; font-weight: bold">¥{{ comp.price }}</div>
              <div style="color: #999; font-size: 12px; margin-top: 4px">
                销量: {{ comp.salesCount }} | 评分: {{ comp.rating }}
              </div>
              <div style="margin-top: 8px">
                <el-tag v-for="sp in comp.sellingPoints?.slice(0, 3)" :key="sp" size="small" style="margin-right: 4px; margin-bottom: 4px">{{ sp }}</el-tag>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 操作按钮 -->
        <div style="text-align: center; margin-top: 20px">
          <el-button type="primary" size="large" @click="goToImageEnhancement">
            使用此分析进行AI改图
          </el-button>
        </div>
      </div>

      <!-- 分析失败 -->
      <div v-else-if="currentAnalysis.status === 2">
        <el-result icon="error" title="分析失败" :sub-title="currentAnalysis.errorMessage">
          <template #extra>
            <el-button type="primary" @click="handleAnalyze">重新分析</el-button>
          </template>
        </el-result>
      </div>
    </el-card>

    <!-- 历史记录 -->
    <el-card v-if="analyses.length" class="history-card">
      <template #header>分析历史</template>
      <el-table :data="analyses" stripe>
        <el-table-column prop="keyword" label="关键词" />
        <el-table-column prop="competitorCount" label="竞品数量" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button size="small" @click="viewAnalysis(row.id)">查看</el-button>
            <el-popconfirm title="确定删除此分析记录?" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { createAnalysis, getAnalysis, listAnalyses, deleteAnalysis } from '@/api/modules/competitorAnalysis'

const route = useRoute()
const router = useRouter()

const keyword = ref('')
const limit = ref(5)
const analyzing = ref(false)
const currentAnalysis = ref<any>(null)
const analyses = ref<any[]>([])
const activeCollapse = ref(['imageStyle'])
let pollTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  loadAnalyses()
  // 如果从搜索页跳转过来带了关键词
  if (route.query.keyword) {
    keyword.value = route.query.keyword as string
  }
})

onUnmounted(() => {
  stopPolling()
})

async function loadAnalyses() {
  try {
    const res = await listAnalyses({ page: 1, size: 20 })
    analyses.value = res.data?.list || []
  } catch (e) {
    // ignore
  }
}

async function handleAnalyze() {
  if (!keyword.value.trim()) {
    ElMessage.warning('请输入关键词')
    return
  }
  analyzing.value = true
  try {
    const res = await createAnalysis({ keyword: keyword.value, limit: limit.value })
    currentAnalysis.value = res.data
    ElMessage.success('分析任务已创建')
    // 开始轮询结果
    startPolling(res.data.id)
  } catch (e) {
    ElMessage.error('创建分析任务失败')
  } finally {
    analyzing.value = false
  }
}

function startPolling(analysisId: number) {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const res = await getAnalysis(analysisId)
      currentAnalysis.value = res.data
      if (res.data.status !== 0) {
        stopPolling()
        if (res.data.status === 1) {
          ElMessage.success('竞品分析完成')
          loadAnalyses()
        }
      }
    } catch (e) {
      stopPolling()
    }
  }, 3000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

async function viewAnalysis(id: number) {
  try {
    const res = await getAnalysis(id)
    currentAnalysis.value = res.data
    if (res.data.status === 0) {
      startPolling(id)
    }
  } catch (e) {
    ElMessage.error('获取分析结果失败')
  }
}

async function handleDelete(id: number) {
  try {
    await deleteAnalysis(id)
    ElMessage.success('删除成功')
    if (currentAnalysis.value?.id === id) {
      currentAnalysis.value = null
    }
    loadAnalyses()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

function goToImageEnhancement() {
  router.push({ path: '/ai-image', query: { analysisId: currentAnalysis.value.id } })
}

function statusType(status: number) {
  return status === 0 ? 'warning' : status === 1 ? 'success' : 'danger'
}

function statusText(status: number) {
  return status === 0 ? '分析中' : status === 1 ? '已完成' : '失败'
}
</script>

<style scoped lang="scss">
.competitor-analysis {
  .search-card {
    margin-bottom: 20px;
  }
  .result-card {
    margin-bottom: 20px;
  }
  .history-card {
    margin-bottom: 20px;
  }
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .analyzing-state {
    padding: 20px 0;
  }
  .competitor-card {
    :deep(.el-carousel__item) {
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f7fa;
    }
  }
}
</style>
