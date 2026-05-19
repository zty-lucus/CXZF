<template>
  <div class="login-page">
    <!-- 背景层 -->
    <div class="bg-layer">
      <div class="bg-gradient"></div>
      <div class="bg-mesh"></div>
      <div class="bg-orb orb-1"></div>
      <div class="bg-orb orb-2"></div>
      <div class="bg-orb orb-3"></div>
      <div class="bg-orb orb-4"></div>
    </div>

    <!-- 主体 -->
    <div class="login-wrapper">
      <!-- 左侧品牌 -->
      <section class="brand-panel">
        <!-- 浮动粒子 -->
        <div class="particles">
          <span v-for="i in 15" :key="i" class="particle" :style="particleStyle(i)"></span>
        </div>
        <!-- 网格背景 -->
        <div class="brand-grid"></div>

        <div class="brand-inner">
          <!-- 品牌图标 + 文字 -->
          <div class="brand-top">
            <div class="brand-badge">
              <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
                <path d="M12 2L2 7l10 5 10-5-10-5z" fill="currentColor" opacity="0.9"/>
                <path d="M2 17l10 5 10-5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
                <path d="M2 12l10 5 10-5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" fill="none"/>
              </svg>
              <div class="badge-ring"></div>
              <div class="badge-ring ring-2"></div>
            </div>
            <div class="brand-wordmark">
              <span class="wm-char wm-1">淬</span>
              <span class="wm-char wm-2">星</span>
              <span class="wm-char wm-3">智</span>
              <span class="wm-char wm-4">辅</span>
            </div>
          </div>

          <!-- 标题逐字动画 -->
          <h1 class="brand-heading">
            <span class="heading-line">
              <span v-for="(ch, j) in '淬星智辅'" :key="'a'+j" class="char" :style="{ animationDelay: `${j * 0.06}s` }">{{ ch }}</span>
            </span>
            <span class="heading-line accent">
              <span v-for="(ch, j) in '智能上货平台'" :key="'b'+j" class="char" :style="{ animationDelay: `${0.3 + j * 0.06}s` }">{{ ch }}</span>
            </span>
          </h1>
          <p class="brand-desc">为电商卖家打造的 AI 驱动运营工具<br>让每一件商品都脱颖而出</p>

          <div class="stats-row">
            <div class="stat-item" v-for="(s, i) in stats" :key="s.label" :class="`stat-${s.color}`" :style="{ animationDelay: `${0.6 + i * 0.15}s` }">
              <span class="stat-value">{{ s.value }}</span>
              <span class="stat-label">{{ s.label }}</span>
            </div>
          </div>

          <div class="capabilities">
            <div class="cap-item" v-for="(c, i) in capabilities" :key="c.title" :class="`cap-${c.color}`" :style="{ animationDelay: `${0.8 + i * 0.1}s` }">
              <div class="cap-icon">
                <el-icon :size="20"><component :is="c.icon" /></el-icon>
              </div>
              <div class="cap-text">
                <strong>{{ c.title }}</strong>
                <span>{{ c.desc }}</span>
              </div>
              <div class="cap-shine"></div>
            </div>
          </div>
        </div>
      </section>

      <!-- 右侧登录 -->
      <section class="form-panel">
        <div class="form-inner">
          <div class="form-header">
            <div class="login-title-row">
              <img src="/logo.png" alt="logo" class="login-logo" />
              <h2>登录</h2>
            </div>
            <p>欢迎回来，请输入您的账号</p>
          </div>

          <el-form
            ref="formRef"
            :model="loginForm"
            :rules="rules"
            label-width="0"
            size="large"
            class="login-form"
          >
            <div class="input-group">
              <label class="input-label">用户名</label>
              <el-form-item prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入用户名"
                  prefix-icon="User"
                />
              </el-form-item>
            </div>

            <div class="input-group">
              <label class="input-label">密码</label>
              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  prefix-icon="Lock"
                  show-password
                  @keyup.enter="handleLogin"
                />
              </el-form-item>
            </div>

            <el-form-item>
              <el-button
                type="primary"
                :loading="loading"
                class="login-btn"
                @click="handleLogin"
              >
                <span v-if="!loading">登 录</span>
                <span v-else>登录中...</span>
              </el-button>
            </el-form-item>
          </el-form>

          <div class="form-footer">
            <a href="javascript:void(0)" @click="showResetDialog = true">忘记密码？</a>
            <span class="dot"></span>
            <router-link to="/register">注册新账号</router-link>
          </div>
        </div>

        <!-- 忘记密码弹窗 -->
        <el-dialog v-model="showResetDialog" title="重置密码" width="450px" :close-on-click-modal="false">
          <el-steps :active="resetStep" align-center style="margin-bottom: 20px">
            <el-step title="验证身份" />
            <el-step title="设置新密码" />
          </el-steps>

          <el-form v-if="resetStep === 0" :model="resetForm" label-width="80px">
            <el-form-item label="用户名">
              <el-input v-model="resetForm.username" placeholder="请输入注册时的用户名" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="resetForm.email" placeholder="请输入注册时的邮箱" />
            </el-form-item>
          </el-form>

          <el-form v-if="resetStep === 1" ref="resetFormRef" :model="resetConfirmForm" :rules="resetRules" label-width="80px">
            <el-form-item label="重置码">
              <el-input v-model="resetConfirmForm.resetCode" placeholder="请输入6位重置码" maxlength="6" />
              <div style="color: #909399; font-size: 12px; margin-top: 4px">重置码已发送（请查看后端日志），15分钟内有效</div>
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="resetConfirmForm.newPassword" type="password" show-password placeholder="6-50个字符" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="resetConfirmForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
            </el-form-item>
          </el-form>

          <template #footer>
            <el-button @click="showResetDialog = false">取消</el-button>
            <el-button v-if="resetStep === 0" type="primary" :loading="resetLoading" @click="handleRequestReset">获取重置码</el-button>
            <el-button v-if="resetStep === 1" type="primary" :loading="resetLoading" @click="handleConfirmReset">确认重置</el-button>
            <el-button v-if="resetStep === 1" @click="resetStep = 0">返回</el-button>
          </template>
        </el-dialog>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, markRaw } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/stores/modules/user'
import { requestPasswordReset, confirmPasswordReset } from '@/api/modules/auth'
import { Search, DataAnalysis, Upload, Picture } from '@element-plus/icons-vue'

const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const stats = [
  { value: '10x', label: '上货效率提升', color: 'blue' },
  { value: 'AI', label: '智能图片处理', color: 'violet' },
  { value: '24h', label: '全天候可用', color: 'cyan' },
]

const capabilities = [
  { icon: markRaw(Search), title: '智能搜索', desc: '精准匹配热销商品', color: 'blue' },
  { icon: markRaw(DataAnalysis), title: '竞品分析', desc: '深度解析市场趋势', color: 'violet' },
  { icon: markRaw(Upload), title: '批量上传', desc: '一键铺货多店铺', color: 'emerald' },
  { icon: markRaw(Picture), title: 'AI 改图', desc: '自动生成主图素材', color: 'amber' },
]

function particleStyle(i: number) {
  const size = 3 + (i % 5) * 2
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${(i * 17 + 3) % 100}%`,
    top: `${(i * 23 + 7) % 100}%`,
    animationDuration: `${4 + (i % 5) * 2}s`,
    animationDelay: `${(i % 7) * 0.6}s`,
  }
}

// 忘记密码
const showResetDialog = ref(false)
const resetStep = ref(0)
const resetLoading = ref(false)
const resetFormRef = ref<FormInstance>()
const resetForm = reactive({ username: '', email: '' })
const resetConfirmForm = reactive({ username: '', resetCode: '', newPassword: '', confirmPassword: '' })

const validateConfirmReset = (_rule: any, value: string, callback: any) => {
  value !== resetConfirmForm.newPassword ? callback(new Error('两次输入的密码不一致')) : callback()
}

const resetRules: FormRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度6-50个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmReset, trigger: 'blur' }
  ]
}

const loginForm = reactive({ username: '', password: '' })

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    await userStore.login(loginForm)
    ElMessage.success('登录成功')
  } catch (e) {} finally {
    loading.value = false
  }
}

async function handleRequestReset() {
  if (!resetForm.username || !resetForm.email) { ElMessage.warning('请填写用户名和邮箱'); return }
  resetLoading.value = true
  try {
    await requestPasswordReset({ username: resetForm.username, email: resetForm.email })
    resetConfirmForm.username = resetForm.username
    resetStep.value = 1
    ElMessage.success('重置码已发送，请查看后端日志')
  } catch (e) {} finally { resetLoading.value = false }
}

async function handleConfirmReset() {
  const valid = await resetFormRef.value?.validate().catch(() => false)
  if (!valid) return
  resetLoading.value = true
  try {
    await confirmPasswordReset({ username: resetConfirmForm.username, resetCode: resetConfirmForm.resetCode, newPassword: resetConfirmForm.newPassword })
    ElMessage.success('密码重置成功，请使用新密码登录')
    showResetDialog.value = false; resetStep.value = 0
    resetForm.username = ''; resetForm.email = ''
    resetConfirmForm.resetCode = ''; resetConfirmForm.newPassword = ''; resetConfirmForm.confirmPassword = ''
  } catch (e) {} finally { resetLoading.value = false }
}
</script>

<style scoped lang="scss">
// ============ 大厂风格：极简、克制、精准、呼吸感 ============
// 灵感：Linear / Vercel / Stripe — 大量留白，微妙层次，精致细节

.login-page {
  width: 100%;
  height: 100vh;
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

// ---- 背景 ----
.bg-layer {
  position: absolute;
  inset: 0;
  z-index: 0;

  .bg-gradient {
    position: absolute;
    inset: 0;
    background:
      radial-gradient(ellipse 80% 50% at 50% -20%, rgba(99, 102, 241, 0.14), transparent),
      radial-gradient(ellipse 50% 40% at 85% 40%, rgba(236, 72, 153, 0.07), transparent),
      radial-gradient(ellipse 50% 40% at 15% 70%, rgba(16, 185, 129, 0.07), transparent),
      radial-gradient(ellipse 60% 40% at 20% 20%, rgba(245, 158, 11, 0.05), transparent),
      linear-gradient(180deg, #f8fafc 0%, #f1f5f9 50%, #e8eef6 100%);
  }

  .bg-mesh {
    position: absolute;
    inset: 0;
    background-image:
      linear-gradient(rgba(148, 163, 184, 0.06) 1px, transparent 1px),
      linear-gradient(90deg, rgba(148, 163, 184, 0.06) 1px, transparent 1px);
    background-size: 80px 80px;
    mask-image: radial-gradient(ellipse 70% 60% at 50% 50%, black, transparent);
  }

  .bg-orb {
    position: absolute;
    border-radius: 50%;
    filter: blur(90px);
    animation: orbDrift 20s ease-in-out infinite;
    &.orb-1 {
      width: 600px; height: 600px;
      top: -20%; left: 5%;
      background: rgba(99, 102, 241, 0.12);
    }
    &.orb-2 {
      width: 500px; height: 500px;
      bottom: -15%; right: 0%;
      background: rgba(236, 72, 153, 0.08);
      animation-delay: -7s;
      animation-duration: 25s;
    }
    &.orb-3 {
      width: 400px; height: 400px;
      top: 30%; left: 40%;
      background: rgba(16, 185, 129, 0.07);
      animation-delay: -14s;
      animation-duration: 30s;
    }
    &.orb-4 {
      width: 350px; height: 350px;
      top: 10%; right: 15%;
      background: rgba(245, 158, 11, 0.06);
      animation-delay: -10s;
      animation-duration: 28s;
    }
  }
}

// ---- 主容器 ----
.login-wrapper {
  position: relative;
  z-index: 1;
  display: flex;
  width: 100%;
  height: 100vh;
}

// ---- 左侧品牌（深色动态背景）----
.brand-panel {
  width: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 48px;
  position: relative;
  overflow: hidden;
  background: linear-gradient(195deg, #0f1724 0%, #152238 40%, #0d2137 100%);

  // 浮动粒子
  .particles {
    position: absolute;
    inset: 0;
    z-index: 0;
    pointer-events: none;
    .particle {
      position: absolute;
      border-radius: 50%;
      background: rgba(96, 165, 250, 0.45);
      box-shadow: 0 0 10px rgba(96, 165, 250, 0.3);
      animation: particleFloat 6s ease-in-out infinite;
    }
  }

  // 网格背景
  .brand-grid {
    position: absolute;
    inset: 0;
    background-image:
      linear-gradient(rgba(59, 130, 246, 0.05) 1px, transparent 1px),
      linear-gradient(90deg, rgba(59, 130, 246, 0.05) 1px, transparent 1px);
    background-size: 60px 60px;
    animation: gridDrift 25s linear infinite;
    z-index: 0;
  }

  .brand-inner {
    position: relative;
    z-index: 1;
    width: 100%;
    padding: 0 48px;

    // 品牌顶部：图标 + 艺术字
    .brand-top {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 32px;
    }

    .brand-badge {
      position: relative;
      width: 56px;
      height: 56px;
      min-width: 56px;
      background: linear-gradient(135deg, #6366f1, #3b82f6, #06b6d4);
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      box-shadow: 0 8px 32px rgba(99, 102, 241, 0.4);
      animation: badgeIn 0.6s cubic-bezier(0.22, 0.68, 0, 1.04) forwards, badgeFloat 4s ease-in-out infinite;
      opacity: 0;

      .badge-ring {
        position: absolute;
        inset: -8px;
        border-radius: 22px;
        border: 1.5px solid rgba(96, 165, 250, 0.35);
        animation: ringPulse 3s ease-in-out infinite;
        &.ring-2 {
          inset: -18px;
          border-radius: 28px;
          border-color: rgba(96, 165, 250, 0.15);
          animation-delay: 1.2s;
        }
      }
    }

    // 艺术字
    .brand-wordmark {
      display: flex;
      gap: 4px;

      .wm-char {
        font-size: 28px;
        font-weight: 800;
        letter-spacing: 2px;
        opacity: 0;
        animation: wmIn 0.6s ease forwards;
        background: linear-gradient(135deg, #fff 0%, rgba(255, 255, 255, 0.7) 100%);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        transition: background 0.4s ease, transform 0.3s ease;

        &:hover {
          background: linear-gradient(135deg, #60a5fa, #a78bfa, #34d399);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          transform: translateY(-2px) scale(1.05);
        }
      }

      .wm-1 { animation-delay: 0.1s; }
      .wm-2 { animation-delay: 0.2s; }
      .wm-3 { animation-delay: 0.3s; }
      .wm-4 { animation-delay: 0.4s; }
    }

    // 标题
    .brand-heading {
      font-size: 42px;
      font-weight: 700;
      line-height: 1.2;
      letter-spacing: -0.5px;
      color: #fff;
      margin-bottom: 20px;

      .heading-line {
        display: block;
        .char {
          display: inline-block;
          opacity: 0;
          animation: charIn 0.5s ease forwards;
        }
        &.accent .char {
          background: linear-gradient(135deg, #60a5fa, #34d399);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
        }
      }
    }

    .brand-desc {
      font-size: 15px;
      line-height: 1.7;
      color: rgba(255, 255, 255, 0.5);
      margin-bottom: 40px;
      opacity: 0;
      animation: fadeIn 0.6s ease 0.5s forwards;
    }

    // 数据指标
    .stats-row {
      display: flex;
      gap: 32px;
      margin-bottom: 44px;

      .stat-item {
        opacity: 0;
        animation: fadeIn 0.5s ease forwards;

        .stat-value {
          display: block;
          font-size: 28px;
          font-weight: 700;
          letter-spacing: -0.5px;
        }
        .stat-label {
          font-size: 12.5px;
          color: rgba(255, 255, 255, 0.4);
          margin-top: 2px;
        }
        &.stat-blue  .stat-value { color: #60a5fa; }
        &.stat-violet .stat-value { color: #a78bfa; }
        &.stat-cyan  .stat-value { color: #22d3ee; }
      }
    }

    // 能力卡片
    .capabilities {
      display: flex;
      flex-direction: column;
      gap: 10px;

      .cap-item {
        position: relative;
        display: flex;
        align-items: center;
        gap: 14px;
        padding: 14px 16px;
        border-radius: 12px;
        background: rgba(255, 255, 255, 0.04);
        border: 1px solid rgba(255, 255, 255, 0.06);
        backdrop-filter: blur(6px);
        overflow: hidden;
        opacity: 0;
        animation: capIn 0.5s ease forwards;
        transition: background 0.25s, border-color 0.25s, transform 0.25s;

        &.cap-blue {
          .cap-icon { background: rgba(59, 130, 246, 0.18); color: #60a5fa; }
          &:hover { border-color: rgba(59, 130, 246, 0.25); }
        }
        &.cap-violet {
          .cap-icon { background: rgba(139, 92, 246, 0.18); color: #a78bfa; }
          &:hover { border-color: rgba(139, 92, 246, 0.25); }
        }
        &.cap-emerald {
          .cap-icon { background: rgba(16, 185, 129, 0.18); color: #34d399; }
          &:hover { border-color: rgba(16, 185, 129, 0.25); }
        }
        &.cap-amber {
          .cap-icon { background: rgba(245, 158, 11, 0.18); color: #fbbf24; }
          &:hover { border-color: rgba(245, 158, 11, 0.25); }
        }

        .cap-icon {
          width: 40px;
          height: 40px;
          min-width: 40px;
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          transition: transform 0.25s;
        }

        .cap-text {
          display: flex;
          flex-direction: column;
          strong {
            font-size: 13.5px;
            font-weight: 600;
            color: rgba(255, 255, 255, 0.85);
          }
          span {
            font-size: 12px;
            color: rgba(255, 255, 255, 0.4);
            margin-top: 1px;
          }
        }

        // 悬停光效扫过
        .cap-shine {
          position: absolute;
          top: 0;
          left: -100%;
          width: 100%;
          height: 100%;
          background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.06), transparent);
          transition: left 0.5s ease;
        }

        &:hover {
          background: rgba(255, 255, 255, 0.08);
          transform: translateX(4px);
          .cap-icon { transform: scale(1.08); }
          .cap-shine { left: 100%; }
        }
      }
    }
  }
}

// ---- 右侧登录表单 ----
.form-panel {
  width: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 60px 48px;

  .form-inner {
    width: 100%;
    max-width: 340px;
    animation: formIn 0.6s cubic-bezier(0.22, 0.68, 0, 1.04) 0.2s forwards;
    opacity: 0;

    .form-header {
      margin-bottom: 36px;

      .login-title-row {
        display: flex;
        align-items: center;
        gap: 10px;
        margin-bottom: 6px;

        .login-logo {
          width: 36px;
          height: 36px;
          border-radius: 0;
          object-fit: cover;
          box-shadow: none;
          animation: logoFloat 3s ease-in-out infinite;
          transition: transform 0.3s ease;

          &:hover {
            transform: scale(1.15) rotate(-5deg);
          }
        }
      }

      h2 {
        font-size: 26px;
        font-weight: 700;
        color: #0f172a;
        letter-spacing: -0.3px;
      }
      p {
        font-size: 14px;
        color: #94a3b8;
        margin-top: 6px;
      }
    }

    .login-form {
      :deep(.el-form-item) {
        margin-bottom: 20px;
      }

      .input-group {
        .input-label {
          display: block;
          font-size: 13px;
          font-weight: 500;
          color: #475569;
          margin-bottom: 6px;
        }
      }

      :deep(.el-input__wrapper) {
        border-radius: 10px;
        box-shadow: 0 0 0 1.5px #e2e8f0 inset;
        background: #fff;
        padding: 4px 12px;
        transition: box-shadow 0.25s ease, background 0.25s ease;

        &:hover {
          box-shadow: 0 0 0 1.5px #cbd5e1 inset;
        }
        &.is-focus {
          box-shadow: 0 0 0 2px #6366f1 inset, 0 0 0 4px rgba(99, 102, 241, 0.1);
        }
      }
    }

    .login-btn {
      width: 100%;
      height: 46px;
      border-radius: 10px;
      font-size: 15px;
      font-weight: 600;
      letter-spacing: 2px;
      background: linear-gradient(135deg, #4f46e5, #3b82f6, #06b6d4);
      background-size: 200% 200%;
      animation: gradientShift 4s ease infinite;
      border: none;
      transition: transform 0.15s, box-shadow 0.2s;

      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 8px 24px rgba(79, 70, 229, 0.3);
      }
      &:active {
        transform: translateY(0);
        box-shadow: none;
      }
    }

    .form-footer {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      margin-top: 24px;
      font-size: 13px;
      color: #94a3b8;

      a {
        color: #6366f1;
        font-weight: 500;
        transition: color 0.2s;
        &:hover { color: #818cf8; }
      }
      .dot {
        width: 3px;
        height: 3px;
        border-radius: 50%;
        background: #cbd5e1;
      }
    }
  }
}

// ============ 动画 ============

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
}

@keyframes orbDrift {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -20px) scale(1.05); }
  66% { transform: translate(-20px, 15px) scale(0.95); }
}

@keyframes badgeIn {
  0% { opacity: 0; transform: scale(0.8) translateY(10px); }
  100% { opacity: 1; transform: scale(1) translateY(0); }
}

@keyframes badgeFloat {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-6px); }
}

@keyframes ringPulse {
  0%, 100% { opacity: 0.5; transform: scale(1); }
  50% { opacity: 0; transform: scale(1.15); }
}

@keyframes particleFloat {
  0%, 100% { transform: translate(0, 0) scale(1); opacity: 0.45; }
  25% { transform: translate(12px, -18px) scale(1.1); opacity: 0.75; }
  50% { transform: translate(-8px, -30px) scale(0.9); opacity: 0.55; }
  75% { transform: translate(16px, -12px) scale(1.05); opacity: 0.65; }
}

@keyframes gridDrift {
  0% { transform: translate(0, 0); }
  100% { transform: translate(60px, 60px); }
}

@keyframes lineIn {
  0% { opacity: 0; transform: translateY(16px); }
  100% { opacity: 1; transform: translateY(0); }
}

@keyframes fadeIn {
  0% { opacity: 0; transform: translateY(8px); }
  100% { opacity: 1; transform: translateY(0); }
}

@keyframes charIn {
  0% { opacity: 0; transform: translateY(12px); }
  100% { opacity: 1; transform: translateY(0); }
}

@keyframes wmIn {
  0% { opacity: 0; transform: translateY(16px) scale(0.8); filter: blur(4px); }
  100% { opacity: 1; transform: translateY(0) scale(1); filter: blur(0); }
}

@keyframes capIn {
  0% { opacity: 0; transform: translateX(-12px); }
  100% { opacity: 1; transform: translateX(0); }
}

@keyframes logoFloat {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  25% { transform: translateY(-5px) rotate(2deg); }
  50% { transform: translateY(-2px) rotate(-1.5deg); }
  75% { transform: translateY(-7px) rotate(1deg); }
}

@keyframes formIn {
  0% { opacity: 0; transform: translateY(20px); }
  100% { opacity: 1; transform: translateY(0); }
}

// ============ 响应式 ============

@media (max-width: 1024px) {
  .login-wrapper {
    flex-direction: column;
    overflow-y: auto;
  }
  .brand-panel {
    width: 100%;
    padding: 40px 32px;
    .brand-inner {
      padding: 0;
      .brand-heading { font-size: 30px; }
      .stats-row { gap: 24px; }
    }
  }
  .form-panel {
    width: 100%;
    padding: 40px 32px 60px;
    .form-inner { max-width: 400px; }
  }
}
</style>
