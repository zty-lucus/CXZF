<template>
  <div class="profile-page">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 个人信息 -->
      <el-tab-pane label="个人信息" name="info">
        <el-form :model="profileForm" label-width="80px" style="max-width: 500px">
          <el-form-item label="头像">
            <div class="avatar-section">
              <el-avatar :size="80" :src="profileForm.avatar" icon="User" />
              <el-upload
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :http-request="handleAvatarUpload"
                accept="image/*"
              >
                <el-button size="small" style="margin-left: 16px">更换头像</el-button>
              </el-upload>
            </div>
          </el-form-item>
          <el-form-item label="用户名">
            <el-input :model-value="profileForm.username" disabled />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="注册时间">
            <el-input :model-value="profileForm.createTime" disabled />
          </el-form-item>
          <el-form-item label="上次登录">
            <el-input :model-value="profileForm.lastLoginTime ? `${profileForm.lastLoginTime} (${profileForm.lastLoginIp || ''})` : '无'" disabled />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="saving" @click="handleSaveProfile">保存修改</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 修改密码 -->
      <el-tab-pane label="修改密码" name="password">
        <el-form
          ref="passwordFormRef"
          :model="passwordForm"
          :rules="passwordRules"
          label-width="100px"
          style="max-width: 500px"
        >
          <el-form-item label="原密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="6-50个字符" />
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="changingPassword" @click="handleChangePassword">确认修改</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import type { FormInstance, FormRules, UploadRequestOptions } from 'element-plus'
import { getProfile, updateProfile, uploadAvatar, changePassword } from '@/api/modules/auth'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
const activeTab = ref('info')
const saving = ref(false)
const changingPassword = ref(false)
const passwordFormRef = ref<FormInstance>()

const profileForm = reactive({
  username: '',
  nickname: '',
  email: '',
  avatar: '',
  lastLoginTime: '',
  lastLoginIp: '',
  createTime: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const passwordRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度6-50个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

onMounted(() => {
  loadProfile()
})

async function loadProfile() {
  try {
    const res = await getProfile()
    Object.assign(profileForm, res.data || res)
  } catch (e) {
    // ignore
  }
}

async function handleSaveProfile() {
  saving.value = true
  try {
    await updateProfile({
      nickname: profileForm.nickname,
      email: profileForm.email
    })
    // 更新 store 中的昵称
    if (userStore.userInfo) {
      userStore.userInfo.nickname = profileForm.nickname
    }
    ElMessage.success('个人信息已更新')
  } catch (e) {
    ElMessage.error('更新失败')
  } finally {
    saving.value = false
  }
}

function beforeAvatarUpload(file: File) {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像图片不能超过 2MB')
    return false
  }
  return true
}

async function handleAvatarUpload(options: UploadRequestOptions) {
  try {
    const res = await uploadAvatar(options.file as File)
    profileForm.avatar = res.data || res
    if (userStore.userInfo) {
      userStore.userInfo.avatar = profileForm.avatar
    }
    ElMessage.success('头像上传成功')
  } catch (e) {
    ElMessage.error('头像上传失败')
  }
}

async function handleChangePassword() {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    changingPassword.value = true
    try {
      await changePassword({
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
      ElMessage.success('密码修改成功，请重新登录')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      // 修改密码后需要重新登录
      userStore.logout()
    } catch (e) {
      ElMessage.error('密码修改失败')
    } finally {
      changingPassword.value = false
    }
  })
}
</script>

<style scoped lang="scss">
.profile-page {
  max-width: 800px;
}
.avatar-section {
  display: flex;
  align-items: center;
}
</style>
