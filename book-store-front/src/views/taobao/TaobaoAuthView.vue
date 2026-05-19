<template>
  <div class="taobao-auth">
    <el-card>
      <template #header>
        <span>店铺授权管理</span>
      </template>

      <el-row :gutter="20">
        <!-- 淘宝店铺授权 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <div class="platform-header">
                <span>淘宝店铺</span>
                <el-tag :type="taobaoAuth.authorized ? 'success' : 'info'">
                  {{ taobaoAuth.authorized ? '已授权' : '未授权' }}
                </el-tag>
              </div>
            </template>

            <div v-if="taobaoAuth.authorized">
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="店铺昵称">{{ taobaoAuth.nick }}</el-descriptions-item>
                <el-descriptions-item label="Token状态">
                  <el-tag :type="taobaoAuth.tokenValid ? 'success' : 'danger'" size="small">
                    {{ taobaoAuth.tokenValid ? '有效' : '已过期' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="过期时间">{{ taobaoAuth.expire }}</el-descriptions-item>
              </el-descriptions>
              <div style="margin-top: 12px">
                <el-button type="primary" size="small" :loading="refreshingTaobao" @click="handleRefresh('taobao')">刷新Token</el-button>
                <el-popconfirm title="确定取消淘宝授权？" @confirm="handleRevoke('taobao')">
                  <template #reference>
                    <el-button type="danger" size="small">取消授权</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>
            <div v-else style="text-align: center; padding: 20px">
              <el-button type="primary" :loading="authorizingTaobao" @click="handleAuth('taobao')">
                授权淘宝店铺
              </el-button>
            </div>
          </el-card>
        </el-col>

        <!-- 天猫店铺授权 -->
        <el-col :span="12">
          <el-card shadow="never">
            <template #header>
              <div class="platform-header">
                <span>天猫店铺</span>
                <el-tag :type="tmallAuth.authorized ? 'success' : 'info'">
                  {{ tmallAuth.authorized ? '已授权' : '未授权' }}
                </el-tag>
              </div>
            </template>

            <div v-if="tmallAuth.authorized">
              <el-descriptions :column="1" border size="small">
                <el-descriptions-item label="店铺昵称">{{ tmallAuth.nick }}</el-descriptions-item>
                <el-descriptions-item label="Token状态">
                  <el-tag :type="tmallAuth.tokenValid ? 'success' : 'danger'" size="small">
                    {{ tmallAuth.tokenValid ? '有效' : '已过期' }}
                  </el-tag>
                </el-descriptions-item>
                <el-descriptions-item label="过期时间">{{ tmallAuth.expire }}</el-descriptions-item>
              </el-descriptions>
              <div style="margin-top: 12px">
                <el-button type="primary" size="small" :loading="refreshingTmall" @click="handleRefresh('tmall')">刷新Token</el-button>
                <el-popconfirm title="确定取消天猫授权？" @confirm="handleRevoke('tmall')">
                  <template #reference>
                    <el-button type="danger" size="small">取消授权</el-button>
                  </template>
                </el-popconfirm>
              </div>
            </div>
            <div v-else style="text-align: center; padding: 20px">
              <el-button type="primary" :loading="authorizingTmall" @click="handleAuth('tmall')">
                授权天猫店铺
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { getAuthUrl, getAuthStatus, refreshAuth, revokeAuth } from '@/api/modules/taobaoAuth'

const authorizingTaobao = ref(false)
const authorizingTmall = ref(false)
const refreshingTaobao = ref(false)
const refreshingTmall = ref(false)

const taobaoAuth = reactive({
  authorized: false,
  nick: '',
  expire: '',
  tokenValid: false
})

const tmallAuth = reactive({
  authorized: false,
  nick: '',
  expire: '',
  tokenValid: false
})

async function loadStatus() {
  try {
    const [taobaoRes, tmallRes] = await Promise.all([
      getAuthStatus('taobao'),
      getAuthStatus('tmall')
    ])
    Object.assign(taobaoAuth, taobaoRes.data)
    Object.assign(tmallAuth, tmallRes.data)
  } catch (e) {
    // handled
  }
}

async function handleAuth(platform: string) {
  const loading = platform === 'taobao' ? authorizingTaobao : authorizingTmall
  loading.value = true
  try {
    const res = await getAuthUrl(platform)
    window.open(res.data.authUrl, '_blank')
    ElMessage.info('请在弹出的页面中完成授权，授权完成后刷新此页面')
  } catch (e) {
    ElMessage.error('获取授权链接失败')
  } finally {
    loading.value = false
  }
}

async function handleRefresh(platform: string) {
  const loading = platform === 'taobao' ? refreshingTaobao : refreshingTmall
  loading.value = true
  try {
    await refreshAuth(platform)
    ElMessage.success('Token刷新成功')
    loadStatus()
  } catch (e) {
    ElMessage.error('Token刷新失败')
  } finally {
    loading.value = false
  }
}

async function handleRevoke(platform: string) {
  try {
    await revokeAuth(platform)
    ElMessage.success('已取消授权')
    loadStatus()
  } catch (e) {
    ElMessage.error('取消授权失败')
  }
}

onMounted(() => loadStatus())
</script>

<style scoped lang="scss">
.platform-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
