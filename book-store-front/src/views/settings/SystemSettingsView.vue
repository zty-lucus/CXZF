<template>
  <div class="settings">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统设置</span>
          <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
        </div>
      </template>
      <el-form label-width="120px" style="max-width: 600px" v-loading="loading">
        <el-divider content-position="left">AI 配置</el-divider>
        <el-form-item label="AI 服务商">
          <el-select v-model="config.ai_provider" style="width: 100%" @change="handleProviderChange">
            <el-option label="DeepSeek" value="deepseek" />
            <el-option label="通义千问 (DashScope)" value="dashscope" />
          </el-select>
        </el-form-item>
        <el-form-item label="AI 模型">
          <el-select v-model="config.ai_model" style="width: 100%">
            <template v-if="config.ai_provider === 'deepseek'">
              <el-option label="DeepSeek Chat (通用对话)" value="deepseek-chat" />
              <el-option label="DeepSeek Reasoner (深度推理)" value="deepseek-reasoner" />
            </template>
            <template v-else>
              <el-option label="通义千问 Turbo (快速)" value="qwen-turbo" />
              <el-option label="通义千问 Plus (均衡)" value="qwen-plus" />
              <el-option label="通义千问 Max (最强)" value="qwen-max" />
            </template>
          </el-select>
        </el-form-item>
        <el-form-item label="API Key">
          <el-input v-model="config.ai_api_key" type="password" show-password :placeholder="config.ai_provider === 'deepseek' ? 'DeepSeek API Key' : 'DashScope API Key'" />
        </el-form-item>

        <el-divider content-position="left">淘宝配置</el-divider>
        <el-form-item label="App Key">
          <el-input v-model="config.taobao_app_key" placeholder="淘宝开放平台 App Key" />
        </el-form-item>
        <el-form-item label="App Secret">
          <el-input v-model="config.taobao_app_secret" type="password" show-password placeholder="淘宝开放平台 App Secret" />
        </el-form-item>

        <el-divider content-position="left">存储配置</el-divider>
        <el-form-item label="存储类型">
          <el-radio-group v-model="config.storage_type">
            <el-radio value="local">本地存储</el-radio>
            <el-radio value="minio" disabled>MinIO (暂不支持)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="存储路径">
          <el-input v-model="config.storage_path" placeholder="./uploads" />
        </el-form-item>

        <el-divider content-position="left">商品配置</el-divider>
        <el-form-item label="最大主图数">
          <el-input-number v-model.number="config.max_main_images" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="最大详情图数">
          <el-input-number v-model.number="config.max_detail_images" :min="1" :max="50" />
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getAllConfigs, batchUpdateConfigs } from '@/api/modules/systemConfig'

const loading = ref(false)
const saving = ref(false)

const config = reactive({
  ai_provider: 'deepseek',
  ai_model: 'deepseek-chat',
  ai_api_key: '',
  taobao_app_key: '',
  taobao_app_secret: '',
  storage_type: 'local',
  storage_path: './uploads',
  max_main_images: 5,
  max_detail_images: 20
})

const defaultModels: Record<string, string> = {
  deepseek: 'deepseek-chat',
  dashscope: 'qwen-turbo'
}

function handleProviderChange(provider: string) {
  config.ai_model = defaultModels[provider] || 'deepseek-chat'
}

async function loadConfigs() {
  loading.value = true
  try {
    const res = await getAllConfigs()
    const configs = res.data as any[]
    for (const item of configs) {
      const key = item.configKey
      if (key in config) {
        const val = item.configValue
        if (typeof config[key as keyof typeof config] === 'number') {
          (config as any)[key] = Number(val)
        } else {
          (config as any)[key] = val
        }
      }
    }
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  saving.value = true
  try {
    const configsToSave: Record<string, string> = {}
    for (const [key, value] of Object.entries(config)) {
      configsToSave[key] = String(value)
    }
    await batchUpdateConfigs(configsToSave)
    ElMessage.success('配置保存成功')
  } catch (e) {
    ElMessage.error('配置保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(() => loadConfigs())
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
