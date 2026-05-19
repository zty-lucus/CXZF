<template>
  <div class="upload-confirm">
    <!-- 步骤条 -->
    <el-card>
      <el-steps :active="4" align-center finish-status="success">
        <el-step title="选择竞品" status="success" />
        <el-step title="风格分析" status="success" />
        <el-step title="拍照上传" status="success" />
        <el-step title="AI处理" status="success" />
        <el-step title="确认上传" status="process" />
      </el-steps>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header>确认上传内容</template>

      <el-row :gutter="20">
        <!-- 左侧：商品图片 -->
        <el-col :span="12">
          <h4>商品图片</h4>
          <div v-if="generatedImages.length" class="image-preview">
            <el-image
              v-for="(img, idx) in generatedImages"
              :key="idx"
              :src="img"
              fit="contain"
              style="width: 150px; height: 150px; margin-right: 8px; margin-bottom: 8px; border: 1px solid #eee"
              :preview-src-list="generatedImages"
            />
          </div>
          <el-empty v-else description="暂无图片" />
        </el-col>

        <!-- 右侧：文案信息 -->
        <el-col :span="12">
          <h4>商品文案</h4>
          <el-form label-position="top">
            <el-form-item label="商品标题">
              <el-input v-model="copyData.title" />
            </el-form-item>
            <el-form-item label="卖点副标题">
              <el-input v-model="copyData.subTitle" />
            </el-form-item>
            <el-form-item label="详情页文案">
              <el-input v-model="copyData.description" type="textarea" :rows="6" />
            </el-form-item>
          </el-form>
        </el-col>
      </el-row>

      <el-divider />

      <!-- 选择目标平台 -->
      <h4>选择目标平台</h4>
      <el-radio-group v-model="targetPlatform" size="large">
        <el-radio-button value="taobao">上传到淘宝</el-radio-button>
        <el-radio-button value="tmall">上传到天猫</el-radio-button>
        <el-radio-button value="both">两个都上传</el-radio-button>
      </el-radio-group>

      <div style="text-align: center; margin-top: 30px">
        <el-button size="large" @click="router.back()">返回修改</el-button>
        <el-button type="primary" size="large" :loading="uploading" @click="handleUpload">
          确认上传
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getWorkflowTask, uploadToPlatform } from '@/api/modules/workflow'

const router = useRouter()
const uploading = ref(false)
const targetPlatform = ref('both')
const generatedImages = ref<string[]>([])
const copyData = ref({ title: '', subTitle: '', description: '' })
let taskId: number | null = null

onMounted(() => {
  const storedId = sessionStorage.getItem('workflowTaskId')
  if (storedId) {
    taskId = Number(storedId)
    loadTask()
  }
})

async function loadTask() {
  if (!taskId) return
  try {
    const res = await getWorkflowTask(taskId)
    const task = res.data
    if (task.generatedImages) {
      try { generatedImages.value = JSON.parse(task.generatedImages) } catch {}
    }
    if (task.generatedCopy) {
      try { Object.assign(copyData.value, JSON.parse(task.generatedCopy)) } catch {}
    }
  } catch (e) { /* ignore */ }
}

async function handleUpload() {
  if (!taskId) return
  uploading.value = true
  try {
    await uploadToPlatform(taskId, targetPlatform.value)
    ElMessage.success('上传任务已创建，请在上传历史中查看结果')
    router.push('/upload')
  } catch (e) {
    ElMessage.error('上传失败')
  } finally {
    uploading.value = false
  }
}
</script>

<style scoped lang="scss">
.upload-confirm {
  .image-preview {
    display: flex;
    flex-wrap: wrap;
  }
}
</style>
