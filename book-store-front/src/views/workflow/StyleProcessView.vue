<template>
  <div class="style-process">
    <!-- 步骤条 -->
    <el-card>
      <el-steps :active="currentStep + 1" align-center>
        <el-step title="选择竞品" status="success" />
        <el-step title="风格分析" status="success" />
        <el-step title="拍照上传" :status="currentStep === 0 ? 'process' : 'success'" />
        <el-step title="AI处理" :status="currentStep === 1 ? 'process' : currentStep >= 2 ? 'success' : 'wait'" />
        <el-step title="确认上传" :status="currentStep === 2 ? 'process' : 'wait'" />
      </el-steps>
    </el-card>

    <!-- Step 0: 上传照片 -->
    <el-card v-if="currentStep === 0" style="margin-top: 20px">
      <template #header>上传您的商品照片</template>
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
      <div style="text-align: center; margin-top: 20px">
        <el-button type="primary" size="large" :loading="uploading" :disabled="!selectedFile" @click="handleUpload">
          开始AI处理
        </el-button>
      </div>
    </el-card>

    <!-- Step 1: AI处理中 -->
    <el-card v-if="currentStep === 1" style="margin-top: 20px">
      <template #header>AI处理中</template>
      <el-progress :percentage="progressPercent" style="margin-bottom: 20px" />
      <p style="text-align: center; color: #666">{{ statusMessage }}</p>
      <el-skeleton :rows="4" animated style="margin-top: 20px" />
    </el-card>

    <!-- Step 2: 结果确认 -->
    <el-card v-if="currentStep === 2 && currentTask" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>AI生成结果</span>
          <div>
            <el-button @click="handleReprocess">重新生成</el-button>
            <el-button @click="currentStep = 0">重新拍照</el-button>
            <el-button type="primary" @click="handleConfirm">确认使用</el-button>
          </div>
        </div>
      </template>

      <el-row :gutter="20">
        <!-- 左侧：图片对比 -->
        <el-col :span="12">
          <h4>原图 vs AI生成</h4>
          <el-row :gutter="12">
            <el-col :span="12">
              <div class="image-card">
                <p class="image-label">原图</p>
                <el-image :src="currentTask.userImageUrl" fit="contain" style="width: 100%; height: 200px; background: #f5f7fa" />
              </div>
            </el-col>
            <el-col v-for="(img, idx) in generatedImages" :key="idx" :span="12">
              <div class="image-card">
                <p class="image-label">生成结果 {{ idx + 1 }}</p>
                <el-image :src="img" fit="contain" style="width: 100%; height: 200px; background: #f5f7fa" />
              </div>
            </el-col>
          </el-row>
        </el-col>

        <!-- 右侧：文案 -->
        <el-col :span="12">
          <h4>AI生成文案（可编辑）</h4>
          <el-form label-position="top">
            <el-form-item label="商品标题">
              <el-input v-model="generatedCopy.title" maxlength="60" show-word-limit />
            </el-form-item>
            <el-form-item label="卖点副标题">
              <el-input v-model="generatedCopy.subTitle" />
            </el-form-item>
            <el-form-item label="详情页文案">
              <el-input v-model="generatedCopy.description" type="textarea" :rows="8" />
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { UploadFilled } from '@element-plus/icons-vue'
import { getWorkflowTask, uploadAndProcess, confirmResult } from '@/api/modules/workflow'
import { uploadImage } from '@/api/modules/productImage'

const router = useRouter()

const currentStep = ref(0)
const selectedFile = ref<File | null>(null)
const uploading = ref(false)
const currentTask = ref<any>(null)
const generatedCopy = ref({ title: '', subTitle: '', description: '' })
let pollTimer: ReturnType<typeof setInterval> | null = null
let taskId: number | null = null

const generatedImages = computed(() => {
  if (!currentTask.value?.generatedImages) return []
  try { return JSON.parse(currentTask.value.generatedImages) } catch { return [] }
})

const progressPercent = computed(() => {
  if (!currentTask.value) return 0
  if (currentTask.value.generatedImages) return 100
  if (currentTask.value.userImageUrl) return 60
  return 30
})

const statusMessage = computed(() => {
  if (!currentTask.value) return ''
  if (currentTask.value.generatedImages) return '处理完成！'
  if (currentTask.value.userImageUrl) return '正在生成商品图片和文案...'
  return '准备中...'
})

onMounted(() => {
  const storedId = sessionStorage.getItem('workflowTaskId')
  if (storedId) {
    taskId = Number(storedId)
    loadTask()
  }
})

onUnmounted(() => stopPolling())

function handleFileChange(file: any) {
  selectedFile.value = file.raw
}

async function loadTask() {
  if (!taskId) return
  try {
    const res = await getWorkflowTask(taskId)
    const task = res.data
    currentTask.value = task
    if (task.generatedCopy) {
      try { Object.assign(generatedCopy.value, JSON.parse(task.generatedCopy)) } catch {}
    }
    if (task.status === 0 && !task.generatedImages) {
      currentStep.value = 1
      startPolling(taskId!)
    } else if (task.generatedImages) {
      currentStep.value = 2
    }
  } catch (e) { /* ignore */ }
}

async function handleUpload() {
  if (!selectedFile.value || !taskId) return
  uploading.value = true
  try {
    // 先上传图片到服务器
    const uploadRes = await uploadImage(0, selectedFile.value)
    const imageUrl = uploadRes.data.url

    // 触发AI处理
    const res = await uploadAndProcess(taskId, imageUrl)
    currentTask.value = res.data
    currentStep.value = 1
    startPolling(taskId!)
  } catch (e) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}

function startPolling(id: number) {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const res = await getWorkflowTask(id)
      const task = res.data
      currentTask.value = task
      if (task.generatedImages) {
        stopPolling()
        currentStep.value = 2
        if (task.generatedCopy) {
          try { Object.assign(generatedCopy.value, JSON.parse(task.generatedCopy)) } catch {}
        }
        ElMessage.success('AI处理完成！')
      }
    } catch (e) { stopPolling() }
  }, 3000)
}

function stopPolling() {
  if (pollTimer) { clearInterval(pollTimer); pollTimer = null }
}

async function handleConfirm() {
  if (!taskId) return
  try {
    await confirmResult(taskId, true)
    ElMessage.success('已确认，进入上传环节')
    router.push('/workflow/upload-confirm')
  } catch (e) {
    ElMessage.error('确认失败')
  }
}

async function handleReprocess() {
  if (!taskId) return
  try {
    await confirmResult(taskId, false, '用户要求重新生成')
    currentStep.value = 1
    startPolling(taskId)
    ElMessage.info('正在重新生成...')
  } catch (e) {
    ElMessage.error('重新生成失败')
  }
}
</script>

<style scoped lang="scss">
.style-process {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .upload-area {
    width: 100%;
  }
  .image-card {
    margin-bottom: 12px;
    .image-label {
      text-align: center;
      font-size: 13px;
      color: #606266;
      margin-bottom: 4px;
    }
  }
}
</style>
