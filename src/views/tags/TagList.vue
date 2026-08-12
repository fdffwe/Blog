<template>
  <div class="tag-list">
    <div class="page-header">
      <h2>标签管理</h2>
      <el-button type="primary" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon>
        新建标签
      </el-button>
    </div>

    <el-card>
      <el-table :data="tags" v-loading="loading" style="width: 100%">
        <el-table-column prop="name" label="标签名称" min-width="150">
          <template #default="scope">
            <el-tag :color="scope.row.color || '#409eff'" effect="dark">
              {{ scope.row.name }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="description" label="描述" min-width="200" />
        
        <el-table-column prop="color" label="颜色" width="120">
          <template #default="scope">
            <el-color-picker 
              v-model="scope.row.color" 
              size="small"
              @change="updateTagColor(scope.row)"
            />
          </template>
        </el-table-column>
        
        <el-table-column prop="sortOrder" label="排序" width="100" align="center" />
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="editTag(scope.row)">
              编辑
            </el-button>
            <el-button 
              type="danger" 
              size="small" 
              @click="deleteTag(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 创建/编辑标签对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="showCreateDialog"
      width="500px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="tagForm"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="tagForm.name" placeholder="请输入标签名称" />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="tagForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入标签描述（选填）"
          />
        </el-form-item>
        
        <el-form-item label="颜色" prop="color">
          <el-color-picker v-model="tagForm.color" />
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="tagForm.sortOrder" :min="0" :max="999" />
        </el-form-item>
        
        <el-form-item label="状态">
          <el-radio-group v-model="tagForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button type="primary" @click="submitTag" :loading="submitting">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getTagList, createTag, updateTag, deleteTag as apiDeleteTag } from '@/api/tag'
import type { Tag } from '@/types/api'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const tags = ref<Tag[]>([])
const showCreateDialog = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref()

const tagForm = reactive({
  name: '',
  description: '',
  color: '#409eff',
  sortOrder: 0,
  status: 1
})

const formRules = {
  name: [
    { required: true, message: '请输入标签名称', trigger: 'blur' },
    { max: 30, message: '标签名称不能超过30个字符', trigger: 'blur' }
  ]
}

const dialogTitle = computed(() => isEditing.value ? '编辑标签' : '新建标签')

onMounted(() => {
  loadTags()
})

const loadTags = async () => {
  try {
    loading.value = true
    const data = await getTagList(1)
    tags.value = data
  } catch (error) {
    console.error('加载标签列表失败:', error)
    ElMessage.error('加载标签列表失败')
  } finally {
    loading.value = false
  }
}

const editTag = (tag: any) => {
  isEditing.value = true
  editingId.value = tag.id
  Object.assign(tagForm, tag)
  showCreateDialog.value = true
}

const deleteTag = async (tag: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除标签「${tag.name}」吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await apiDeleteTag(tag.id)
    ElMessage.success('删除成功')
    loadTags()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除标签失败:', error)
      ElMessage.error('删除标签失败')
    }
  }
}

const updateTagColor = async (tag: any) => {
  try {
    await updateTag(tag)
    ElMessage.success('颜色更新成功')
  } catch (error) {
    console.error('更新标签颜色失败:', error)
    ElMessage.error('更新标签颜色失败')
    loadTags() // 重新加载恢复原色
  }
}

const submitTag = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitting.value = true
    
    if (isEditing.value && editingId.value) {
      await updateTag({ ...tagForm, id: editingId.value })
      ElMessage.success('更新成功')
    } else {
      await createTag(tagForm)
      ElMessage.success('创建成功')
    }
    
    showCreateDialog.value = false
    loadTags()
  } catch (error) {
    console.error('保存标签失败:', error)
    ElMessage.error('保存标签失败')
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  isEditing.value = false
  editingId.value = null
  formRef.value?.resetFields()
  Object.assign(tagForm, {
    name: '',
    description: '',
    color: '#409eff',
    sortOrder: 0,
    status: 1
  })
}

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleString('zh-CN')
}
</script>

<style scoped>
.tag-list {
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
</style>