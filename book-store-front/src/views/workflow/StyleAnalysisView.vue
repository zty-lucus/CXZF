<template>
  <div class="style-analysis">
    <!-- 步骤条 -->
    <el-card>
      <el-steps :active="0" align-center>
        <el-step title="选择竞品" status="success" />
        <el-step title="风格分析" status="process" />
        <el-step title="拍照上传" />
        <el-step title="AI处理" />
        <el-step title="确认上传" />
      </el-steps>
    </el-card>

    <!-- 已选竞品 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>已选竞品 ({{ competitors.length }})</span>
          <el-button type="primary" :loading="analyzing" :disabled="competitors.length === 0" @click="handleAnalyze">
            开始风格分析
          </el-button>
        </div>
      </template>

      <el-row :gutter="16">
        <el-col v-for="item in competitors" :key="item.searchId" :span="6">
          <el-card shadow="hover" class="competitor-card">
            <el-image
              v-if="item.images?.length"
              :src="item.images[0]"
              fit="cover"
              style="width: 100%; height: 150px"
            />
            <el-empty v-else description="暂无图片" :image-size="40" />
            <h4 class="competitor-title">{{ item.title }}</h4>
            <div class="competitor-price">¥{{ item.price }}</div>
            <el-tag size="small">{{ platformLabel(item.sourcePlatform) }}</el-tag>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 分析结果 -->
    <el-card v-if="currentTask" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>风格分析结果</span>
          <el-tag :type="statusType(currentTask.status)">{{ statusText(currentTask.status) }}</el-tag>
        </div>
      </template>

      <!-- 分析中 -->
      <div v-if="currentTask.status === 0">
        <el-skeleton :rows="5" animated />
        <p style="text-align: center; color: #999; margin-top: 16px">AI正在分析竞品风格，请稍候...</p>
      </div>

      <!-- 分析完成 -->
      <div v-else-if="currentTask.status === 1">
        <el-alert title="风格分析完成" type="success" :closable="false" style="margin-bottom: 16px" />

        <el-row :gutter="20">
          <!-- 图片风格 -->
          <el-col :span="12">
            <el-card shadow="never">
              <template #header>图片构图风格</template>
              <div v-if="imageStyle">
                <el-descriptions :column="1" border>
                  <el-descriptions-item label="主流风格">{{ imageStyle.dominantStyle }}</el-descriptions-item>
                  <el-descriptions-item label="建议方案">{{ imageStyle.recommendedApproach }}</el-descriptions-item>
                </el-descriptions>
                <div style="margin-top: 12px">
                  <p><strong>关键趋势：</strong></p>
                  <el-tag v-for="trend in imageStyle.keyTrends" :key="trend" style="margin-right: 8px; margin-bottom: 8px">
                    {{ trend }}
                  </el-tag>
                </div>
              </div>
            </el-card>
          </el-col>

          <!-- 文案风格 -->
          <el-col :span="12">
            <el-card shadow="never">
              <template #header>文案风格</template>
              <div v-if="copyStyle">
                <el-descriptions :column="1" border>
                  <el-descriptions-item label="标题策略">{{ copyStyle.titleStrategy }}</el-descriptions-item>
                  <el-descriptions-item label="卖点提炼">{{ copyStyle.sellingPoints }}</el-descriptions-item>
                  <el-descriptions-item label="详情页结构">{{ copyStyle.detailPageStructure }}</el-descriptions-item>
                  <el-descriptions-item label="语气风格">{{ copyStyle.tone }}</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <div style="text-align: center; margin-top: 24px">
          <el-button type="primary" size="large" @click="goToPhotoUpload">
            下一步：上传我的商品照片
          </el-button>
        </div>
      </div>

      <!-- 分析失败 -->
      <div v-else-if="currentTask.status === 2">
        <el-result icon="error" title="分析失败" sub-title="请重试或选择其他竞品">
          <template #extra>
            <el-button type="primary" @click="handleAnalyze">重新分析</el-button>
          </template>
        </el-result>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { analyzeStyle, getWorkflowTask } from '@/api/modules/workflow'

const router = useRouter()

const competitors = ref<any[]>([])
const analyzing = ref(false)
const currentTask = ref<any>(null)
let pollTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  // 从 sessionStorage 读取选中的竞品
  const stored = sessionStorage.getItem('selectedCompetitors')
  if (stored) {
    try {
      competitors.value = JSON.parse(stored)
    } catch (e) {
      ElMessage.error('读取竞品数据失败')
    }
  }
  if (competitors.value.length === 0) {
    ElMessage.warning('未选择竞品，请先搜索并选择竞品')
  }
})

onUnmounted(() => {
  stopPolling()
})

const imageStyle = computed(() => {
  if (!currentTask.value?.styleReport) return null
  try {
    const report = JSON.parse(currentTask.value.styleReport)
    return report.imageStyle
  } catch { return null }
})

const copyStyle = computed(() => {
  if (!currentTask.value?.copyReport) return null
  try {
    const report = JSON.parse(currentTask.value.copyReport)
    return report.copyStyle
  } catch { return null }
})

function platformLabel(platform: string) {
  const labels: Record<string, string> = { taobao: '淘宝', tmall: '天猫', jd: '京东', pinduoduo: '拼多多' }
  return labels[platform] || platform
}

function statusType(status: number) {
  return status === 0 ? 'warning' : status === 1 ? 'success' : 'danger'
}

function statusText(status: number) {
  return status === 0 ? '分析中' : status === 1 ? '已完成' : '失败'
}

async function handleAnalyze() {
  if (competitors.value.length === 0) return
  analyzing.value = true
  try {
    const res = await analyzeStyle(JSON.stringify(competitors.value))
    currentTask.value = res.data
    sessionStorage.setItem('workflowTaskId', currentTask.value.id)
    startPolling(currentTask.value.id)
  } catch (e) {
    ElMessage.error('创建分析任务失败')
  } finally {
    analyzing.value = false
  }
}

function startPolling(taskId: number) {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const res = await getWorkflowTask(taskId)
      currentTask.value = res.data
      if (res.data.status !== 0) {
        stopPolling()
        if (res.data.status === 1) {
          ElMessage.success('风格分析完成！')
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

function goToPhotoUpload() {
  router.push('/workflow/style-process')
}
</script>

<style scoped lang="scss">
.style-analysis {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .competitor-card {
    margin-bottom: 16px;
    .competitor-title {
      font-size: 13px;
      margin: 8px 0 4px;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      overflow: hidden;
      line-height: 1.4;
    }
    .competitor-price {
      color: #f56c6c;
      font-weight: bold;
      margin-bottom: 4px;
    }
  }
}
</style>
