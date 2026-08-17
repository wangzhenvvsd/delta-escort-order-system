<template>
  <div>
    <div class="page-header">
      <h2>用户管理</h2>
      <p>管理所有注册用户</p>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索昵称/手机号" clearable style="width:240px;" @clear="search" @keyup.enter="search">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="userType" placeholder="角色筛选" clearable style="width:140px;" @change="search">
        <el-option label="全部" value="" />
        <el-option label="老板" value="BOSS" />
        <el-option label="打手" value="PLAYER" />
      </el-select>
      <el-button type="primary" @click="search">
        <el-icon><Search /></el-icon> 搜索
      </el-button>
    </div>

    <!-- 表格 -->
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="nickname" label="昵称" min-width="140" />
        <el-table-column prop="avatar" label="头像" width="80">
          <template #default="{ row }">
            <el-avatar :size="36" :src="row.avatar" />
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column label="余额" width="120">
          <template #default="{ row }">
            <el-button link type="primary" @click="showBalanceDialog(row)">
              ¥{{ row.balance || 0 }}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column label="角色" width="90">
          <template #default="{ row }">
            <el-tag :type="row.userType === 'BOSS' ? 'danger' : ''" size="small">
              {{ row.userType === 'BOSS' ? '老板' : '打手' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 0"
              active-text="正常"
              inactive-text="禁用"
              inline-prompt
              style="--el-switch-on-color: #13ce66;"
              @change="toggleStatus(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="170" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showBalanceDialog(row)">修改余额</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top:16px;text-align:right;">
        <el-pagination
          v-model:current-page="page"
          :page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 修改余额弹窗 -->
    <el-dialog v-model="balanceVisible" title="修改余额" width="380px" :close-on-click-modal="false">
      <el-form :model="balanceForm" label-width="80px">
        <el-form-item label="用户">
          <span>{{ balanceForm.nickname }}</span>
        </el-form-item>
        <el-form-item label="当前余额">
          <span style="color:#e6a23c;">¥{{ balanceForm.currentBalance }}</span>
        </el-form-item>
        <el-form-item label="新余额">
          <el-input-number v-model="balanceForm.newBalance" :min="0" :precision="2" style="width:200px;" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="balanceVisible = false">取消</el-button>
        <el-button type="primary" @click="saveBalance" :loading="savingBalance">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUsers, updateUserStatus, updateUserBalance } from '../api/index'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)
const keyword = ref('')
const userType = ref('')

// 余额弹窗
const balanceVisible = ref(false)
const savingBalance = ref(false)
const balanceForm = reactive({ id: 0, nickname: '', currentBalance: 0, newBalance: 0 })

const loadData = async () => {
  loading.value = true
  try {
    const res = await getUsers({ page: page.value, pageSize: pageSize.value, keyword: keyword.value, userType: userType.value })
    list.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

const search = () => {
  page.value = 1
  loadData()
}

const toggleStatus = async (row) => {
  const newStatus = row.status === 0 ? 1 : 0
  const text = newStatus === 1 ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定${text}该用户吗？`, '提示', { type: 'warning' })
    await updateUserStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(`${text}成功`)
  } catch { /* 取消或失败 */ }
}

const showBalanceDialog = (row) => {
  balanceForm.id = row.id
  balanceForm.nickname = row.nickname
  balanceForm.currentBalance = row.balance || 0
  balanceForm.newBalance = row.balance || 0
  balanceVisible.value = true
}

const saveBalance = async () => {
  savingBalance.value = true
  try {
    await updateUserBalance(balanceForm.id, balanceForm.newBalance)
    ElMessage.success('余额修改成功')
    balanceVisible.value = false
    loadData()
  } catch { /* ignore */ }
  finally { savingBalance.value = false }
}

onMounted(loadData)
</script>
