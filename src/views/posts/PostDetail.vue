<template>
  <div class="post-detail">
    <el-card v-if="post" v-loading="loading">
      <!-- 文章头部 -->
      <div class="post-header">
        <h2 class="post-title">{{ post.title }}</h2>
        <div class="post-meta">
          <span>作者：{{ post.authorName || '未知' }}</span>
          <span>发布于：{{ formatDate(post.createTime) }}</span>
          <span>浏览：{{ post.viewCount }}</span>
          <span>评论：{{ post.commentCount }}</span>
        </div>
        <!-- 仅作者本人或管理员显示编辑/删除按钮（前端控制，后端亦有兜底） -->
        <div v-if="canEdit" class="post-actions">
          <el-button type="primary" size="small" @click="goEdit">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete">删除</el-button>
        </div>
      </div>

      <el-divider />

      <!-- 文章内容（Markdown 原文，暂按纯文本保留换行展示） -->
      <div class="post-content">{{ post.content }}</div>

      <!-- 评论区 -->
      <el-divider content-position="left">评论（{{ comments.length }}）</el-divider>

      <!-- 评论输入框 -->
      <div class="comment-editor">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          maxlength="500"
          show-word-limit
          :placeholder="canComment ? '写下你的评论...' : '该文章已关闭评论'"
          :disabled="!canComment"
        />
        <div class="comment-submit">
          <el-button
            type="primary"
            :loading="submitting"
            :disabled="!canComment"
            @click="submitComment"
          >
            发表评论
          </el-button>
          <el-tag v-if="!canComment" type="info" size="small">该文章已关闭评论</el-tag>
        </div>
      </div>

      <!-- 评论列表 -->
      <div v-if="comments.length > 0" class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <span class="comment-author">{{ comment.authorName }}</span>
            <span class="comment-header-right">
              <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
              <!-- 管理员或评论作者本人可删除（前端控制显示，后端亦有权限兜底） -->
              <el-button
                v-if="canDeleteComment(comment)"
                type="danger"
                size="small"
                link
                @click="handleDeleteComment(comment)"
              >
                删除
              </el-button>
            </span>
          </div>
          <div class="comment-content">
            <template v-if="comment.replyToUserName">
              回复 <span class="reply-to">@{{ comment.replyToUserName }}</span>：
            </template>
            {{ comment.content }}
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无评论，快来抢沙发~" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getPostDetail, deletePost } from '@/api/post'
import { addComment, getCommentsByArticleId, deleteComment } from '@/api/comment'
import { useAuthStore } from '@/stores/auth'
import type { Post, Comment } from '@/types/api'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const loading = ref(false)
const post = ref<Post | null>(null)
const comments = ref<Comment[]>([])
const commentContent = ref('')
const submitting = ref(false)

// 是否可编辑/删除：文章作者本人或管理员
const canEdit = computed(() => {
  if (!post.value) return false
  return authStore.userInfo?.role === 1 || post.value.authorId === authStore.userInfo?.id
})

// 是否可评论：文章开启了评论
const canComment = computed(() => {
  return !!post.value && post.value.allowComment === 1
})

// 是否可删除该评论：管理员或评论作者本人
const canDeleteComment = (comment: Comment) => {
  return authStore.userInfo?.role === 1 || comment.userId === authStore.userInfo?.id
}

onMounted(async () => {
  const postId = Number(route.params.id)
  if (!postId) return
  await loadPost(postId)
  await loadComments(postId)
})

const loadPost = async (id: number) => {
  try {
    loading.value = true
    post.value = await getPostDetail(id)
  } catch (error) {
    console.error('加载文章失败:', error)
    router.push('/dashboard/posts')
  } finally {
    loading.value = false
  }
}

const loadComments = async (articleId: number) => {
  try {
    comments.value = await getCommentsByArticleId(articleId)
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  if (!post.value) return
  try {
    submitting.value = true
    await addComment({
      articleId: post.value.id,
      content: commentContent.value.trim()
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    await loadComments(post.value.id)
  } catch (error) {
    console.error('发表评论失败:', error)
  } finally {
    submitting.value = false
  }
}

const goEdit = () => {
  if (!post.value) return
  router.push(`/dashboard/posts/edit/${post.value.id}`)
}

const handleDelete = async () => {
  if (!post.value) return
  try {
    await ElMessageBox.confirm(`确定要删除文章「${post.value.title}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePost(post.value.id)
    ElMessage.success('删除成功')
    router.push('/dashboard/posts')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除文章失败:', error)
    }
  }
}

const handleDeleteComment = async (comment: Comment) => {
  if (!post.value) return
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    // 后端返回实际删除数（含子回复），据此同步文章评论数，避免重复拉取文章导致浏览量虚增
    const deletedCount = await deleteComment(comment.id)
    ElMessage.success('评论已删除')
    post.value.commentCount = Math.max(0, (post.value.commentCount || 0) - deletedCount)
    await loadComments(post.value.id)
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除评论失败:', error)
    }
  }
}

const formatDate = (dateString?: string) => {
  return dateString ? new Date(dateString).toLocaleString('zh-CN') : ''
}
</script>

<style scoped>
.post-detail {
  padding: 20px;
}

.post-title {
  margin: 0 0 12px;
  color: #333;
  font-size: 24px;
}

.post-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  color: #999;
  font-size: 13px;
}

.post-actions {
  margin-top: 16px;
}

.post-content {
  white-space: pre-wrap;
  word-break: break-word;
  line-height: 1.8;
  color: #444;
}

.comment-editor {
  margin-bottom: 24px;
}

.comment-submit {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 6px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.comment-header-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-author {
  font-weight: 600;
  color: #409eff;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-content {
  font-size: 14px;
  color: #333;
  white-space: pre-wrap;
  word-break: break-word;
}

.reply-to {
  color: #409eff;
}
</style>
