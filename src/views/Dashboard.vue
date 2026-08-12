<template>
  <Layout>
    <template #default>
      <div class="dashboard">
        <el-row :gutter="20" class="stats-row">
          <el-col :span="6">
            <el-card class="stats-card">
              <div class="stats-content">
                <div class="stats-icon posts-icon">
                  <el-icon><Document /></el-icon>
                </div>
                <div class="stats-info">
                  <div class="stats-number">{{ stats.postsCount }}</div>
                  <div class="stats-label">文章总数</div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="6">
            <el-card class="stats-card">
              <div class="stats-content">
                <div class="stats-icon categories-icon">
                  <el-icon><Folder /></el-icon>
                </div>
                <div class="stats-info">
                  <div class="stats-number">{{ stats.categoriesCount }}</div>
                  <div class="stats-label">分类数量</div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="6">
            <el-card class="stats-card">
              <div class="stats-content">
                <div class="stats-icon tags-icon">
                  <el-icon><PriceTag /></el-icon>
                </div>
                <div class="stats-info">
                  <div class="stats-number">{{ stats.tagsCount }}</div>
                  <div class="stats-label">标签数量</div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="6">
            <el-card class="stats-card">
              <div class="stats-content">
                <div class="stats-icon views-icon">
                  <el-icon><View /></el-icon>
                </div>
                <div class="stats-info">
                  <div class="stats-number">{{ stats.totalViews }}</div>
                  <div class="stats-label">总浏览量</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" class="chart-row">
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <span>最近文章</span>
              </template>
              <div class="recent-posts">
                <div v-for="post in recentPosts" :key="post.id" class="post-item">
                  <div class="post-title">{{ post.title }}</div>
                  <div class="post-meta">
                    <span>{{ formatDate(post.createTime) }}</span>
                    <span class="post-status" :class="getStatusClass(post.status)">
                      {{ getStatusText(post.status) }}
                    </span>
                  </div>
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <span>快速操作</span>
              </template>
              <div class="quick-actions">
                <el-button type="primary" @click="goToCreatePost">
                  <el-icon><Plus /></el-icon>
                  写文章
                </el-button>
                <el-button v-if="isAdmin" type="success" @click="goToCategories">
                  <el-icon><FolderAdd /></el-icon>
                  管理分类
                </el-button>
                <el-button v-if="isAdmin" type="warning" @click="goToTags">
                  <el-icon><PriceTag /></el-icon>
                  管理标签
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </template>
  </Layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import Layout from '@/components/Layout.vue'
import { Document, Folder, PriceTag, View, Plus, FolderAdd } from '@element-plus/icons-vue'
import { getPostList } from '@/api/post'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import type { Post } from '@/types/api'

const router = useRouter()
const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userInfo?.role === 1)

const stats = ref({
  postsCount: 0,
  categoriesCount: 0,
  tagsCount: 0,
  totalViews: 0
})

const recentPosts = ref<Post[]>([])

onMounted(async () => {
  await loadDashboardData()
})

const loadDashboardData = async () => {
  try {
    // 加载文章列表（total 为文章总数，records 为最近文章）
    const posts = await getPostList({ page: 1, size: 5 })
    recentPosts.value = posts.records
    stats.value.postsCount = posts.total
    stats.value.totalViews = posts.records.reduce((sum: number, post: any) => sum + (post.viewCount || 0), 0)
    
    // 加载分类数量
    const categories = await getCategoryList(1)
    stats.value.categoriesCount = categories.length
    
    // 加载标签数量
    const tags = await getTagList(1)
    stats.value.tagsCount = tags.length
  } catch (error) {
    console.error('加载仪表板数据失败:', error)
  }
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const getStatusText = (status: number) => {
  const statusMap: { [key: number]: string } = {
    0: '草稿',
    1: '已发布',
    2: '已删除'
  }
  return statusMap[status] || '未知'
}

const getStatusClass = (status: number) => {
  const classMap: { [key: number]: string } = {
    0: 'status-draft',
    1: 'status-published',
    2: 'status-deleted'
  }
  return classMap[status] || ''
}

const goToCreatePost = () => {
  router.push('/dashboard/posts/create')
}

const goToCategories = () => {
  router.push('/dashboard/categories')
}

const goToTags = () => {
  router.push('/dashboard/tags')
}
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.stats-row {
  margin-bottom: 20px;
}

.stats-card {
  border-radius: 8px;
}

.stats-content {
  display: flex;
  align-items: center;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: white;
}

.posts-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.categories-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.tags-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.views-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  line-height: 1;
}

.stats-label {
  color: #666;
  font-size: 14px;
  margin-top: 4px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 8px;
}

.recent-posts {
  max-height: 300px;
  overflow-y: auto;
}

.post-item {
  padding: 12px 0;
  border-bottom: 1px solid #eee;
}

.post-item:last-child {
  border-bottom: none;
}

.post-title {
  font-weight: 500;
  margin-bottom: 4px;
  color: #333;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

.post-status {
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 11px;
}

.status-draft {
  background: #f0f0f0;
  color: #666;
}

.status-published {
  background: #e7f5e7;
  color: #52c41a;
}

.status-deleted {
  background: #fff2f0;
  color: #ff4d4f;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.quick-actions .el-button {
  justify-content: flex-start;
  width: 100%;
}
</style>