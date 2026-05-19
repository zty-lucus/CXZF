<template>
  <div class="callback-page">
    <el-card style="width: 500px">
      <el-result v-if="success" icon="success" title="授权成功" :sub-title="`${platformName}账号 ${nick} 授权成功`">
        <template #extra>
          <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
          <el-button @click="$router.push('/taobao/auth')">查看授权</el-button>
        </template>
      </el-result>
      <el-result v-else-if="error" icon="error" title="授权失败" :sub-title="errorMsg">
        <template #extra>
          <el-button @click="$router.push('/taobao/auth')">重新授权</el-button>
        </template>
      </el-result>
      <el-result v-else icon="info" title="正在处理授权...">
        <template #extra>
          <el-button loading>处理中</el-button>
        </template>
      </el-result>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import request from '@/utils/request'

const route = useRoute()
const success = ref(false)
const error = ref(false)
const errorMsg = ref('')
const nick = ref('')

const platform = computed(() => {
  return route.path.includes('tmall') ? 'tmall' : 'taobao'
})

const platformName = computed(() => {
  return platform.value === 'tmall' ? '天猫' : '淘宝'
})

onMounted(async () => {
  const code = route.query.code as string
  if (!code) {
    error.value = true
    errorMsg.value = '缺少授权码'
    return
  }

  try {
    const prefix = platform.value === 'tmall' ? '/tmall' : '/taobao'
    const res = await request.get<any, any>(`${prefix}/auth/callback`, { params: { code } })
    success.value = true
    nick.value = res.data?.nick || ''
  } catch (e: any) {
    error.value = true
    errorMsg.value = e.message || '授权处理失败'
  }
})
</script>

<style scoped lang="scss">
.callback-page {
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
</style>
