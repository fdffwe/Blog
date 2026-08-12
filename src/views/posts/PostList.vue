<template>
  <div class="post-list">
    <div class="page-header">
      <h2>文章管理</h2>
      <el-button type="primary" @click="createPost">
        <el-icon><Plus /></el-icon>
        写文章
      </el-button>
    </div>

    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="null" />
              <el-option label="草稿" :value="0" />
              <el-option label="已发布" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item label="仅看我的文章">
            <el-switch v-model="searchForm.onlyMine" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadPosts">搜索</el-button>
            <el-button @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <el-table :data="posts" v-loading="loading" style="width: 100%">
        <el-table-column prop="title" label="标题" min-width="200">
          <template #default="scope">
            <el-link @click="viewPost(scope.row)" type="primary">
              {{ scope.row.title }}
            </el-link>
          </template>
        </el-table-column>
        
        <el-table-column prop="authorName" label="作者" width="120" />
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="viewCount" label="浏览量" width="100" />
        
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" plain @click="viewPost(scope.row)">
              查看
            </el-button>
            <!-- 前端越权控制：仅文章作者或管理员显示编辑/删除（后端亦有兜底） -->
            <el-button
              v-if="isAdmin || scope.row.authorId === authStore.userInfo?.id"
              type="primary"
              size="small"
              @click="editPost(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="isAdmin || scope.row.authorId === authStore.userInfo?.id"
              type="danger"
              size="small"
              @click="deletePost(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadPosts"
          @current-change="loadPosts"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getPostList, deletePost as apiDeletePost } from '@/api/post'
import { useAuthStore } from '@/stores/auth'
import type { Post } from '@/types/api'

const router = useRouter()
const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userInfo?.role === 1)

const loading = ref(false)
const posts = ref<Post[]>([])

const searchForm = reactive({
  status: null as number | null,
  onlyMine: false
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

onMounted(() => {
  loadPosts()
})

const loadPosts = async () => {
  try {
    loading.value = true
    const params: { page: number; size: number; status?: number; authorId?: number } = {
      page: pagination.current,
      size: pagination.size
    }
    if (searchForm.status !== null) {
      params.status = searchForm.status
    }
    // 勾选「仅看我的文章」时按当前登录用户筛选
    if (searchForm.onlyMine && authStore.userInfo) {
      params.authorId = authStore.userInfo.id
    }

    const data = await getPostList(params)
    posts.value = data.records
    pagination.total = data.total
  } catch (error) {
    console.error('加载文章列表失败:', error)
    ElMessage.error('加载文章列表失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.status = null
  searchForm.onlyMine = false
  pagination.current = 1
  loadPosts()
}

const createPost = () => {
  router.push('/dashboard/posts/create')
}

const editPost = (post: any) => {
  router.push(`/dashboard/posts/edit/${post.id}`)
}

const viewPost = (post: any) => {
  // 跳转到文章详情页（任何登录用户均可查看公开文章完整内容）
  router.push(`/dashboard/posts/detail/${post.id}`)
}

const deletePost = async (post: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除文章「${post.title}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiDeletePost(post.id)
    ElMessage.success('删除成功')
    loadPosts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文章失败:', error)
      ElMessage.error('删除文章失败')
    }
  }
}

const getStatusType = (status: number) => {
  const typeMap: { [key: number]: string } = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: number) => {
  const textMap: { [key: number]: string } = {
    0: '草稿',
    1: '已发布',
    2: '已删除'
  }
  return textMap[status] || '未知'
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('zh-CN')
}
</script>

<style scoped>
.post-list {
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

.toolbar {
  margin-bottom: 20px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>