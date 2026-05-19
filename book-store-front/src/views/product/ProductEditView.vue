<template>
  <div class="product-edit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑商品' : '新增商品' }}</span>
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" style="max-width: 800px">
        <el-form-item label="商品标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入商品标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="副标题">
          <el-input v-model="form.subTitle" placeholder="商品卖点" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="原价">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="库存">
              <el-input-number v-model="form.stockNum" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品图片">
          <el-upload
            :action="`/api/v1/product/${productId}/image/upload`"
            :headers="uploadHeaders"
            :data="{ imageType: 1 }"
            list-type="picture-card"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            :file-list="mainImages"
            multiple
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="8" placeholder="商品详细描述（支持HTML）" />
        </el-form-item>

        <el-form-item label="来源平台">
          <el-select v-model="form.sourcePlatform" placeholder="选择来源平台" clearable>
            <el-option label="淘宝" value="taobao" />
            <el-option label="京东" value="jd" />
            <el-option label="拼多多" value="pinduoduo" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>

        <el-form-item label="来源链接">
          <el-input v-model="form.sourceUrl" placeholder="商品来源URL" />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import type { FormInstance, FormRules, UploadProps } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { createProduct, updateProduct, getProductDetail } from '@/api/modules/product'

const route = useRoute()
const router = useRouter()
const isEdit = computed(() => !!route.params.id)
const productId = computed(() => Number(route.params.id) || 0)
const formRef = ref<FormInstance>()
const saving = ref(false)
const mainImages = ref<any[]>([])

const form = reactive({
  title: '',
  subTitle: '',
  price: 0,
  originalPrice: 0,
  stockNum: 0,
  description: '',
  sourcePlatform: '',
  sourceUrl: ''
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入商品标题', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

function beforeUpload(file: File) {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) ElMessage.error('只能上传图片文件')
  if (!isLt5M) ElMessage.error('图片大小不能超过5MB')
  return isImage && isLt5M
}

function handleUploadSuccess(response: any) {
  if (response.code === 200) {
    mainImages.value.push({ url: response.data.storedUrl })
  }
}

async function handleSave() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    if (isEdit.value) {
      await updateProduct(productId.value, form)
      ElMessage.success('更新成功')
    } else {
      const res = await createProduct(form)
      ElMessage.success('创建成功')
      if (res.data?.id) {
        router.replace(`/product/edit/${res.data.id}`)
      }
    }
  } catch (e) {
    // handled
  } finally {
    saving.value = false
  }
}

onMounted(async () => {
  if (isEdit.value) {
    try {
      const res = await getProductDetail(productId.value)
      Object.assign(form, res.data)
      mainImages.value = (res.data.mainImageList || []).map((img: any) => ({ url: img.storedUrl }))
    } catch (e) {
      ElMessage.error('加载商品信息失败')
    }
  }
})
</script>

<style scoped lang="scss">
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
