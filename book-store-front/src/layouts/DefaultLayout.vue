<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <div
      class="layout-aside"
      :class="{ collapsed: !sidebarOpen }"
      @mouseenter="isHovering = true"
      @mouseleave="isHovering = false"
    >
      <!-- Logo -->
      <div class="logo">
        <div class="logo-icon">
          <el-icon :size="22"><Shop /></el-icon>
        </div>
        <div class="logo-text">
          <span class="logo-title">淬星智辅</span>
          <span class="logo-sub">Taobao Assistant</span>
        </div>
      </div>

      <!-- 菜单 -->
      <nav class="aside-nav">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
        >
          <el-icon class="nav-icon"><component :is="item.icon" /></el-icon>
          <span class="nav-label">{{ item.label }}</span>
          <span class="nav-indicator"></span>
        </router-link>
      </nav>

      <!-- 底部光效 -->
      <div class="aside-glow"></div>
    </div>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="appStore.toggleSidebar()">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo?.avatar" icon="User" />
              <span class="username">{{ userStore.userInfo?.nickname || '用户' }}</span>
              <el-tag v-if="userStore.isAdmin" size="small" type="danger" effect="dark" style="margin-left: 4px">管理员</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 内容区 -->
      <el-main class="layout-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, ref, markRaw } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'
import { useAppStore } from '@/stores/modules/app'
import {
  Monitor, Search, Goods, Upload, Clock,
  Folder, Link, Setting, Fold, Expand,
  DataAnalysis, Picture, Shop
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()
const isCollapse = computed(() => appStore.sidebarCollapsed)
const isHovering = ref(false)
const sidebarOpen = computed(() => !isCollapse.value || isHovering.value)

const menuItems = computed(() => {
  const items = [
    { path: '/dashboard', icon: markRaw(Monitor), label: '工作台' },
    { path: '/search', icon: markRaw(Search), label: 'AI商品搜索' },
    { path: '/competitor', icon: markRaw(DataAnalysis), label: '竞品分析' },
    { path: '/ai-image', icon: markRaw(Picture), label: 'AI改图' },
    { path: '/product', icon: markRaw(Goods), label: '商品管理' },
    { path: '/upload', icon: markRaw(Upload), label: '上传商品' },
    { path: '/history', icon: markRaw(Clock), label: '上传历史' },
    { path: '/category', icon: markRaw(Folder), label: '分类管理' },
    { path: '/taobao/auth', icon: markRaw(Link), label: '店铺授权' },
  ]
  if (userStore.isAdmin) {
    items.push({ path: '/settings', icon: markRaw(Setting), label: '系统设置' })
  }
  return items
})

function handleCommand(command: string) {
  if (command === 'logout') {
    userStore.logout()
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

// ============ 侧边栏 ============
.layout-aside {
  position: relative;
  width: 220px;
  min-width: 220px;
  background: linear-gradient(195deg, #1a2332 0%, #152035 40%, #101c2e 100%);
  overflow: hidden;
  will-change: min-width, width;
  transition: min-width 0.32s cubic-bezier(0.22, 0.68, 0, 1.04),
              width 0.32s cubic-bezier(0.22, 0.68, 0, 1.04);
  transform: translateZ(0);
  backface-visibility: hidden;

  &.collapsed {
    width: 68px;
    min-width: 68px;
  }

  // ---- Logo ----
  .logo {
    height: 64px;
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 0 16px;
    position: relative;
    z-index: 1;

    .logo-icon {
      width: 36px;
      height: 36px;
      min-width: 36px;
      background: linear-gradient(135deg, #3b82f6, #6366f1);
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
      box-shadow: 0 4px 14px rgba(59, 130, 246, 0.35);
      transition: box-shadow 0.3s ease;

      &:hover {
        box-shadow: 0 4px 20px rgba(59, 130, 246, 0.5);
      }
    }

    .logo-text {
      display: flex;
      flex-direction: column;
      line-height: 1.3;
      white-space: nowrap;
      overflow: hidden;
      max-width: 140px;
      opacity: 1;
      transform: translateX(0);
      transition: max-width 0.3s cubic-bezier(0.22, 0.68, 0, 1.04),
                  opacity 0.2s ease,
                  transform 0.25s ease;
      transition-delay: 0.08s;

      .logo-title {
        font-size: 15px;
        font-weight: 700;
        color: #fff;
        letter-spacing: 1px;
      }

      .logo-sub {
        font-size: 10px;
        color: rgba(255, 255, 255, 0.35);
        letter-spacing: 0.3px;
      }
    }
  }

  &.collapsed .logo .logo-text {
    max-width: 0;
    opacity: 0;
    transform: translateX(-8px);
    transition-delay: 0s;
  }

  // ---- 菜单 ----
  .aside-nav {
    display: flex;
    flex-direction: column;
    gap: 2px;
    padding: 8px 10px;
    height: calc(100vh - 64px);
    overflow-y: auto;
    overflow-x: hidden;
    position: relative;
    z-index: 1;

    .nav-item {
      position: relative;
      display: flex;
      align-items: center;
      gap: 12px;
      height: 44px;
      padding: 0 12px;
      border-radius: 10px;
      color: rgba(255, 255, 255, 0.55);
      text-decoration: none;
      cursor: pointer;
      white-space: nowrap;
      overflow: hidden;
      transition: color 0.2s ease, background 0.2s ease;

      .nav-icon {
        font-size: 18px;
        min-width: 18px;
        transition: transform 0.2s ease;
      }

      .nav-label {
        font-size: 13.5px;
        letter-spacing: 0.3px;
        overflow: hidden;
        max-width: 160px;
        opacity: 1;
        transform: translateX(0);
        transition: max-width 0.3s cubic-bezier(0.22, 0.68, 0, 1.04),
                    opacity 0.2s ease,
                    transform 0.25s ease;
        transition-delay: 0.06s;
      }

      // 激活指示条
      .nav-indicator {
        position: absolute;
        left: 0;
        top: 50%;
        transform: translateY(-50%) scaleY(0);
        width: 3px;
        height: 20px;
        background: linear-gradient(180deg, #3b82f6, #6366f1);
        border-radius: 0 3px 3px 0;
        transition: transform 0.25s cubic-bezier(0.22, 0.68, 0, 1.04);
      }

      &:hover {
        color: rgba(255, 255, 255, 0.9);
        background: rgba(255, 255, 255, 0.06);
        .nav-icon { transform: scale(1.08); }
      }

      &.active {
        color: #fff;
        background: linear-gradient(135deg, rgba(59, 130, 246, 0.18), rgba(99, 102, 241, 0.12));
        .nav-indicator { transform: translateY(-50%) scaleY(1); }
        .nav-icon { color: #60a5fa; }
      }
    }
  }

  // 折叠态：标签文字收起
  &.collapsed .aside-nav .nav-item {
    .nav-label {
      max-width: 0;
      opacity: 0;
      transform: translateX(-6px);
      transition-delay: 0s;
    }
  }

  // 底部装饰光效
  .aside-glow {
    position: absolute;
    bottom: -60px;
    left: 50%;
    transform: translateX(-50%);
    width: 180px;
    height: 120px;
    background: radial-gradient(ellipse, rgba(59, 130, 246, 0.08) 0%, transparent 70%);
    pointer-events: none;
    z-index: 0;
  }
}

// ============ 顶部栏 ============
.layout-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.06);
  padding: 0 20px;

  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;

    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: #909399;
      transition: color 0.2s, transform 0.2s;
      &:hover {
        color: #409eff;
        transform: scale(1.1);
      }
    }
  }

  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      .username {
        font-size: 14px;
        color: #333;
      }
    }
  }
}

// ============ 内容区 ============
.layout-main {
  background-color: #f0f2f5;
  padding: 20px;
}
</style>
