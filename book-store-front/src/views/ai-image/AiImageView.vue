<template>
  <div class="ai-image-page">
    <!-- 步骤条 -->
    <el-card>
      <el-steps :active="currentStep" align-center finish-status="success">
        <el-step title="上传照片" />
        <el-step title="AI处理" />
        <el-step title="选择结果" />
      </el-steps>
    </el-card>

    <!-- Step 1: 上传配置 -->
    <el-card v-if="currentStep === 0" style="margin-top: 20px">
      <template #header>上传商品照片</template>

      <el-upload
        drag
        :auto-upload="false"
        :on-change="handleFileChange"
        :limit="1"
        accept="image/*"
        class="upload-area"
      >
        <el-icon size="48"><UploadFilled /></el-icon>
        <div style="margin-top: 8px">拖拽或点击上传商品照片</div>
        <template #tip>
          <div style="color: #999; font-size: 12px">支持 JPG/PNG 格式，建议白底或简单场景实拍</div>
        </template>
      </el-upload>

      <el-divider />

      <el-form label-width="100px">
        <el-form-item label="目标风格">
          <el-radio-group v-model="selectedStyle">
            <el-radio-button value="white_bg">白底图</el-radio-button>
            <el-radio-button value="lifestyle">场景图</el-radio-button>
            <el-radio-button value="gradient">渐变背景</el-radio-button>
            <el-radio-button value="custom">自定义</el-radio-button>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="竞品参考">
          <el-select v-model="analysisId" placeholder="选择竞品分析参考(可选)" clearable style="width: 100%">
            <el-option v-for="a in analyses" :key="a.id" :label="a.keyword" :value="a.id" />
          </el-select>
          <div style="color: #999; font-size: 12px; margin-top: 4px">关联竞品分析后，AI会参考竞品图片风格</div>
        </el-form-item>

        <el-form-item v-if="selectedStyle === 'custom'" label="自定义描述">
          <el-input
            v-model="customPrompt"
            type="textarea"
            :rows="3"
            placeholder="描述想要的图片风格，如：产品放在木桌上，旁边有绿植，暖色调..."
          />
        </el-form-item>

        <el-form-item label="关联商品">
          <el-select v-model="productId" placeholder="选择商品(可选)" clearable filterable style="width: 100%">
            <el-option v-for="p in products" :key="p.id" :label="p.title" :value="p.id" />
          </el-select>
          <div style="color: #999; font-size: 12px; margin-top: 4px">关联后可直接将生成图片应用为商品主图</div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" size="large" :loading="uploading" :disabled="!selectedFile" @click="handleUpload">
            开始AI改图
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Step 2: 处理中 -->
    <el-card v-if="currentStep === 1" style="margin-top: 20px">
      <template #header>AI处理中</template>
      <el-progress :percentage="progressPercent" :status="progressStatus" style="margin-bottom: 20px" />
      <p style="text-align: center; color: #666">{{ statusMessage }}</p>
      <el-skeleton :rows="4" animated style="margin-top: 20px" />
    </el-card>

    <!-- Step 3: 结果展示 -->
    <el-card v-if="currentStep === 2 && currentTask" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>AI 生成结果</span>
          <el-button
            type="primary"
            :disabled="selectedResults.length === 0"
            @click="handleApply"
          >
            应用选中图片到商品 ({{ selectedResults.length }})
          </el-button>
        </div>
      </template>

      <!-- 对比展示 -->
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="image-compare-card">
            <h4>原图</h4>
            <el-image :src="currentTask.originalImageUrl" fit="contain" style="width: 100%; height: 200px; background: #f5f7fa" />
          </div>
        </el-col>
        <el-col :span="6">
          <div class="image-compare-card">
            <h4>抠图结果</h4>
            <el-image
              :src="currentTask.removedBgUrl"
              fit="contain"
              style="width: 100%; height: 200px; background: repeating-conic-gradient(#ccc 0% 25%, #fff 0% 50%) 50% / 20px 20px"
            />
          </div>
        </el-col>
        <el-col :span="12">
          <h4>生成结果 (点击选择)</h4>
          <el-checkbox-group v-model="selectedResults">
            <div class="results-grid">
              <div
                v-for="result in currentTask.results"
                :key="result.id"
                class="result-item"
                :class="{ selected: selectedResults.includes(result.id) }"
                @click="toggleResult(result.id)"
              >
                <el-image :src="result.resultImageUrl" fit="contain" style="width: 100%; height: 180px" />
                <el-tag size="small" style="margin-top: 4px">{{ styleLabel(result.styleType) }}</el-tag>
              </div>
            </div>
          </el-checkbox-group>
        </el-col>
      </el-row>
    </el-card>

    <!-- 任务历史 -->
    <el-card v-if="tasks.length" style="margin-top: 20px">
      <template #header>改图历史</template>
      <el-table :data="tasks" stripe>
        <el-table-column label="原图" width="80">
          <template #default="{ row }">
            <el-image :src="row.originalImageUrl" style="width: 50px; height: 50px" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="targetStyle" label="风格" width="100">
          <template #default="{ row }">
            {{ styleLabel(row.targetStyle) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="taskStatusType(row.status)" size="small">{{ taskStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button size="small" @click="viewTask(row.id)">查看</el-button>
            <el-popconfirm title="确定删除?" @confirm="handleDeleteTask(row.id)">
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
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { UploadFilled } from '@element-plus/icons-vue'
import { uploadAndCreateTask, getTask, listTasks, selectResults, deleteTask } from '@/api/modules/aiImage'
import { listAnalyses } from '@/api/modules/competitorAnalysis'
import { getProducts } from '@/api/modules/product'

const route = useRoute()

const currentStep = ref(0)
const selectedFile = ref<File | null>(null)
const selectedStyle = ref('white_bg')
const customPrompt = ref('')
const analysisId = ref<number | undefined>(undefined)
const productId = ref<number | undefined>(undefined)
const uploading = ref(false)
const currentTask = ref<any>(null)
const selectedResults = ref<number[]>([])
const tasks = ref<any[]>([])
const analyses = ref<any[]>([])
const products = ref<any[]>([])
let pollTimer: ReturnType<typeof setInterval> | null = null

const progressPercent = computed(() => {
  if (!currentTask.value) return 0
  const s = currentTask.value.status
  if (s === 0) return 10
  if (s === 1) return 40
  if (s === 2) return 70
  return 100
})

const progressStatus = computed(() => {
  if (!currentTask.value) return ''
  return currentTask.value.status === 4 ? 'exception' : ''
})

const statusMessage = computed(() => {
  if (!currentTask.value) return ''
  const messages: Record<number, string> = {
    0: '准备中...',
    1: '正在进行AI抠图，请稍候...',
    2: '正在生成商品主图，请稍候...',
    3: '处理完成！',
    4: '处理失败: ' + (currentTask.value.errorMessage || '未知错误')
  }
  return messages[currentTask.value.status] || ''
})

onMounted(() => {
  loadTasks()
  loadAnalyses()
  loadProducts()
  if (route.query.analysisId) {
    analysisId.value = Number(route.query.analysisId)
  }
})

onUnmounted(() => {
  stopPolling()
})

async function loadTasks() {
  try {
    const res = await listTasks({ page: 1, size: 20 })
    tasks.value = res.data?.list || []
  } catch (e) { /* ignore */ }
}

async function loadAnalyses() {
  try {
    const res = await listAnalyses({ page: 1, size: 50 })
    analyses.value = res.data?.list || []
  } catch (e) { /* ignore */ }
}

async function loadProducts() {
  try {
    const res = await getProducts({ page: 1, size: 100 })
    products.value = res.data?.list || []
  } catch (e) { /* ignore */ }
}

function handleFileChange(file: any) {
  selectedFile.value = file.raw
}

async function handleUpload() {
  if (!selectedFile.value) {
    ElMessage.warning('请先上传照片')
    return
  }
  uploading.value = true
  try {
    const res = await uploadAndCreateTask(selectedFile.value, {
      productId: productId.value,
      analysisId: analysisId.value,
      targetStyle: selectedStyle.value,
      customPrompt: customPrompt.value
    })
    currentTask.value = res.data
    currentStep.value = 1
    ElMessage.success('任务已创建，AI处理中...')
    startPolling(res.data.id)
  } catch (e) {
    ElMessage.error('创建任务失败')
  } finally {
    uploading.value = false
  }
}

function startPolling(taskId: number) {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const res = await getTask(taskId)
      currentTask.value = res.data
      if (res.data.status >= 3) {
        stopPolling()
        if (res.data.status === 3) {
          currentStep.value = 2
          ElMessage.success('AI处理完成！')
          loadTasks()
        } else {
          ElMessage.error('AI处理失败')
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

function toggleResult(id: number) {
  const idx = selectedResults.value.indexOf(id)
  if (idx >= 0) {
    selectedResults.value.splice(idx, 1)
  } else {
    selectedResults.value.push(id)
  }
}

async function handleApply() {
  if (!currentTask.value || selectedResults.value.length === 0) return
  try {
    await selectResults({
      taskId: currentTask.value.id,
      selectedResultIds: selectedResults.value,
      applyToProduct: !!productId.value
    })
    ElMessage.success('已应用到商品')
    loadTasks()
  } catch (e) {
    ElMessage.error('应用失败')
  }
}

async function viewTask(taskId: number) {
  try {
    const res = await getTask(taskId)
    currentTask.value = res.data
    currentStep.value = res.data.status >= 3 ? 2 : 1
    if (res.status < 3) {
      startPolling(taskId)
    }
    selectedResults.value = []
  } catch (e) {
    ElMessage.error('获取任务失败')
  }
}

async function handleDeleteTask(taskId: number) {
  try {
    await deleteTask(taskId)
    ElMessage.success('删除成功')
    if (currentTask.value?.id === taskId) {
      currentTask.value = null
      currentStep.value = 0
    }
    loadTasks()
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

function styleLabel(style: string) {
  const labels: Record<string, string> = {
    white_bg: '白底图',
    lifestyle: '场景图',
    gradient: '渐变背景',
    custom: '自定义'
  }
  return labels[style] || style
}

function taskStatusType(status: number) {
  if (status === 3) return 'success'
  if (status === 4) return 'danger'
  return 'warning'
}

function taskStatusText(status: number) {
  const texts: Record<number, string> = { 0: '待处理', 1: '抠图中', 2: '生成中', 3: '已完成', 4: '失败' }
  return texts[status] || '未知'
}
</script>

<style scoped lang="scss">
.ai-image-page {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .upload-area {
    width: 100%;
  }
  .image-compare-card {
    h4 {
      margin-bottom: 8px;
      text-align: center;
    }
  }
  .results-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  .result-item {
    border: 2px solid transparent;
    border-radius: 8px;
    padding: 8px;
    cursor: pointer;
    text-align: center;
    transition: border-color 0.2s;
    background: #f5f7fa;

    &:hover {
      border-color: #409eff;
    }
    &.selected {
      border-color: #409eff;
      background: #ecf5ff;
    }
  }
}
</style>
