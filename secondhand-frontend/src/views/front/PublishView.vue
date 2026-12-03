<template>
  <div class="publish-page">
    <el-card>
      <template #header>{{ isEdit ? '编辑商品' : '发布闲置' }}</template>
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" style="max-width: 640px">
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" maxlength="100" placeholder="一句话描述商品" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="现价（元）" prop="price">
              <el-input v-model="form.price" type="number" min="0.01" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原价（元，选填）">
              <el-input v-model="form.originalPrice" type="number" min="0" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="成色" prop="condition">
          <el-radio-group v-model="form.condition">
            <el-radio v-for="(label, val) in CONDITION" :key="val" :value="Number(val)">{{ label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="交易地点">
          <el-input v-model="form.location" maxlength="100" placeholder="如：东苑宿舍区" />
        </el-form-item>
        <el-form-item label="商品描述">
          <el-input v-model="form.description" type="textarea" :rows="5" maxlength="2000" />
        </el-form-item>
        <el-form-item label="商品图片（最多 6 张）">
          <ImageUpload v-model="form.images" />
        </el-form-item>
        <el-button type="primary" :loading="submitting" @click="onSubmit">{{ isEdit ? '保存修改' : '提交发布' }}</el-button>
        <el-button @click="router.back()">取消</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCategoryList } from '@/api/category'
import { publishProduct, updateProduct, getProductDetail } from '@/api/product'
import ImageUpload from '@/components/ImageUpload.vue'
import { CONDITION } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const formRef = ref(null)
const categories = ref([])
const submitting = ref(false)
const editId = route.query.id ? Number(route.query.id) : null
const isEdit = ref(!!editId)

const form = ref({
  categoryId: null,
  title: '',
  price: '',
  originalPrice: '',
  condition: 2,
  location: '',
  description: '',
  images: []
})

const rules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  condition: [{ required: true, message: '请选择成色', trigger: 'change' }]
}

const onMountedLoad = async () => {
  categories.value = (await getCategoryList()).data || []
  if (editId) {
    const res = await getProductDetail(editId)
    const d = res.data
    form.value = {
      categoryId: d.categoryId,
      title: d.title,
      price: d.price,
      originalPrice: d.originalPrice || '',
      condition: d.condition,
      location: d.location,
      description: d.description,
      images: d.images || []
    }
  }
}

const onSubmit = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateProduct(editId, form.value)
      ElMessage.success('修改已提交审核')
    } else {
      await publishProduct(form.value)
      ElMessage.success('发布成功，等待管理员审核')
    }
    router.push('/user/my-publish')
  } finally {
    submitting.value = false
  }
}

onMounted(onMountedLoad)
</script>

<style scoped>
.publish-page { max-width: 900px; }
</style>
