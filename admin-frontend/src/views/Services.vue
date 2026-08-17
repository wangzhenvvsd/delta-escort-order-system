<template>
  <div>
    <div class="page-header">
      <h2>服务管理</h2>
      <p>管理护航服务项目</p>
    </div>

    <div style="margin-bottom:16px;display:flex;align-items:center;gap:12px;">
      <el-button type="primary" @click="showAddDialog">
        <el-icon><Plus /></el-icon> 新增服务
      </el-button>
      <el-button
        type="danger"
        :disabled="selectedIds.length === 0"
        @click="handleBatchDelete"
      >
        <el-icon><Delete /></el-icon> 批量删除 {{ selectedIds.length > 0 ? '(' + selectedIds.length + ')' : '' }}
      </el-button>
    </div>

    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="name" label="服务名称" min-width="160" />
        <el-table-column label="分类" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ categoryMap[row.category] || row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="价格" width="100">
          <template #default="{ row }">
            <span style="color:#e6a23c;font-weight:600;">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="时长" width="90">
          <template #default="{ row }">{{ row.duration }}分钟</template>
        </el-table-column>
        <el-table-column prop="gameMode" label="游戏模式" width="120" />
        <el-table-column label="销量" width="80" prop="sales" />
        <el-table-column label="排序" width="70" prop="sortOrder" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              active-text="上架"
              inactive-text="下架"
              inline-prompt
              style="--el-switch-on-color: #13ce66;"
              @change="toggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showEditDialog(row)">编辑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑服务' : '新增服务'" width="560px" :close-on-click-modal="false">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="服务名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="form.category" style="width:100%;">
            <el-option label="护航" value="escort" />
            <el-option label="教学" value="coaching" />
            <el-option label="带打BOSS" value="boss" />
            <el-option label="任务" value="task" />
          </el-select>
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :precision="2" style="width:100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="时长(分钟)" prop="duration">
              <el-input-number v-model="form.duration" :min="0" style="width:100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="游戏模式" prop="gameMode">
          <el-input v-model="form.gameMode" placeholder="如：排位模式" />
        </el-form-item>
        <el-form-item label="服务图标" prop="icon">
          <div class="icon-upload-wrap">
            <div class="icon-upload-box" @click="triggerUpload" v-loading="uploading">
              <img v-if="form.icon" :src="form.icon" class="icon-preview-img" />
              <div v-else class="icon-upload-placeholder">
                <el-icon :size="28"><Plus /></el-icon>
                <span>上传图标</span>
              </div>
            </div>
            <input
              ref="fileInput"
              type="file"
              accept="image/*"
              style="display:none"
              @change="handleFileChange"
            />
            <div class="icon-upload-actions">
              <el-button type="primary" size="small" @click="triggerUpload" :loading="uploading">
                {{ form.icon ? '重新上传' : '选择图片' }}
              </el-button>
              <el-button v-if="form.icon" link type="danger" size="small" @click="form.icon = ''">
                移除图标
              </el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="排序值" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" style="width:140px;" />
        </el-form-item>
        <el-form-item label="服务描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="saveService">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getServices, createService, updateService, updateServiceStatus, deleteService, deleteBatchServices, uploadServiceImage } from '../api/index'
import { useAuthStore } from '../stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const categoryMap = { escort: '护航', coaching: '教学', boss: '带打BOSS', task: '任务' }
const loading = ref(false)
const list = ref([])
const selectedIds = ref([])

const handleSelectionChange = (rows) => {
  selectedIds.value = rows.map(r => r.id)
}

// 弹窗
const dialogVisible = ref(false)
const isEdit = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({
  id: null,
  name: '',
  category: 'escort',
  price: 0,
  duration: 0,
  gameMode: '',
  icon: '',
  sortOrder: 0,
  description: ''
})

const rules = {
  name: [{ required: true, message: '请输入服务名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }]
}

// 图片上传
const uploading = ref(false)
const fileInput = ref(null)

const triggerUpload = () => {
  fileInput.value?.click()
}

const handleFileChange = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const res = await uploadServiceImage(file)
    form.icon = res.data.url
    ElMessage.success('图标上传成功')
  } catch {
    // 错误已在拦截器中处理
  } finally {
    uploading.value = false
    event.target.value = '' // 清空 input，允许重复选择同一文件
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getServices()
    list.value = res.data.list
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

const resetForm = () => {
  form.id = null
  form.name = ''
  form.category = 'escort'
  form.price = 0
  form.duration = 0
  form.gameMode = ''
  form.icon = ''
  form.sortOrder = 0
  form.description = ''
  formRef.value?.clearValidate()
}

const showAddDialog = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  resetForm()
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.category = row.category
  form.price = row.price
  form.duration = row.duration
  form.gameMode = row.gameMode || ''
  form.icon = row.icon || ''
  form.sortOrder = row.sortOrder || 0
  form.description = row.description || ''
  dialogVisible.value = true
}

const saveService = () => {
  formRef.value?.validate(async valid => {
    if (!valid) return
    saving.value = true
    try {
      const data = { ...form }
      delete data.id
      if (isEdit.value) {
        await updateService(form.id, data)
        ElMessage.success('更新成功')
      } else {
        await createService(data)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      loadData()
    } catch { /* ignore */ }
    finally { saving.value = false }
  })
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateServiceStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  } catch { /* ignore */ }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该服务吗？此操作不可恢复', '警告', { type: 'error' })
    await deleteService(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch { /* ignore */ }
}

const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedIds.value.length} 项服务吗？此操作不可恢复`,
      '批量删除',
      { type: 'error', confirmButtonText: '确定删除', cancelButtonText: '取消' }
    )
    await deleteBatchServices(selectedIds.value)
    ElMessage.success('批量删除成功')
    selectedIds.value = []
    loadData()
  } catch { /* 取消或失败 */ }
}

onMounted(loadData)
</script>

<style scoped>
/* 图标上传组件 */
.icon-upload-wrap {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.icon-upload-box {
  width: 120px;
  height: 120px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #fafafa;
  transition: border-color 0.3s;
}

.icon-upload-box:hover {
  border-color: #409eff;
}

.icon-upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  color: #999;
  font-size: 13px;
}

.icon-preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.icon-upload-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>
