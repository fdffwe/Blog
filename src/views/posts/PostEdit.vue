<template>
  <div class="post-form">
    <div class="page-header">
      <h2>编辑文章</h2>
      <div class="header-actions">
        <el-button @click="saveDraft">存为草稿</el-button>
        <el-button type="primary" @click="publishPost">发布</el-button>
      </div>
    </div>

    <el-card v-loading="loading">
      <el-form
        ref="formRef"
        :model="postForm"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="标题" prop="title">
          <el-input v-model="postForm.title" placeholder="请输入文章标题" size="large" />
        </el-form-item>

        <el-form-item label="摘要" prop="summary">
          <el-input
            v-model="postForm.summary"
            type="textarea"
            :rows="3"
            placeholder="请输入文章摘要（选填）"
          />
        </el-form-item>

        <el-form-item label="封面" prop="coverImage">
          <el-input v-model="postForm.coverImage" placeholder="请输入封面图片URL（选填）" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="postForm.categoryId" placeholder="请选择分类" clearable>
                <el-option
                  v-for="category in categories"
                  :key="category.id"
                  :label="category.name"
                  :value="category.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="postForm.status">
                <el-radio :label="0">草稿</el-radio>
                <el-radio :label="1">发布</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="置顶">
              <el-switch v-model="postForm.isTop" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="允许评论">
              <el-switch v-model="postForm.allowComment" :active-value="1" :inactive-value="0" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="内容" prop="content">
          <div class="editor-container">
            <textarea
              v-model="postForm.content"
              placeholder="请输入文章内容（支持Markdown格式）"
              class="markdown-editor"
              rows="20"
            ></textarea>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPostDetail, updatePost } from '@/api/post'
import { getCategoryList } from '@/api/category'
import { useAuthStore } from '@/stores/auth'
import type { Category } from '@/types/api'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const formRef = ref()

const loading = ref(false)
const postForm = reactive({
  id: null as number | null,
  title: '',
  content: '',
  summary: '',
  coverImage: '',
  categoryId: null as number | null,
  status: 0,
  isTop: 0,
  allowComment: 1
})

const categories = ref<Category[]>([])

const formRules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { max: 200, message: '标题不能超过200个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入文章内容', trigger: 'blur' }
  ]
}

onMounted(async () => {
  const postId = Number(route.params.id)
  if (postId) {
    await loadPost(postId)
    await loadCategories()
  }
})

const loadPost = async (id: number) => {
  try {
    loading.value = true
    const post = await getPostDetail(id)
    // 权限校验：非作者且非管理员无权编辑（后端亦有兜底）
    if (post.authorId !== authStore.userInfo?.id && authStore.userInfo?.role !== 1) {
      ElMessage.error('无权编辑该文章')
      router.push('/dashboard/posts')
      return
    }
    Object.assign(postForm, post)
  } catch (error) {
    console.error('加载文章失败:', error)
    ElMessage.error('加载文章失败')
    router.push('/dashboard/posts')
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const data = await getCategoryList(1)
    categories.value = data
  } catch (error) {
    console.error('加载分类列表失败:', error)
    ElMessage.error('加载分类列表失败')
  }
}

const saveDraft = async () => {
  postForm.status = 0
  await submitForm()
}

const publishPost = async () => {
  postForm.status = 1
  await submitForm()
}

const submitForm = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (postForm.id) {
      await updatePost({ ...postForm, id: postForm.id })
      ElMessage.success('更新成功')
      router.push('/dashboard/posts')
    }
  } catch (error) {
    console.error('保存文章失败:', error)
    ElMessage.error('保存文章失败')
  }
}
</script>

<style scoped>
.post-form {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  color: #333;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.editor-container {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.markdown-editor {
  width: 100%;
  padding: 12px;
  border: none;
  outline: none;
  resize: vertical;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
  font-size: 14px;
  line-height: 1.5;
}
</style>