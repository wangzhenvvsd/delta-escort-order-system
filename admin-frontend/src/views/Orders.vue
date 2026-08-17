<template>
  <div>
    <div class="page-header">
      <h2>订单管理</h2>
      <p>查看所有订单详情</p>
    </div>

    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input v-model="keyword" placeholder="搜索订单号/服务名/用户" clearable style="width:260px;" @clear="search" @keyup.enter="search">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-select v-model="status" placeholder="订单状态" clearable style="width:150px;" @change="search">
        <el-option label="全部" value="" />
        <el-option label="待支付" value="pending" />
        <el-option label="待接单" value="paid" />
        <el-option label="进行中" value="accepted" />
        <el-option label="已完成" value="completed" />
        <el-option label="已取消" value="cancelled" />
      </el-select>
      <el-button type="primary" @click="search">
        <el-icon><Search /></el-icon> 搜索
      </el-button>
    </div>

    <!-- 表格 -->
    <el-card shadow="never">
      <el-table :data="list" v-loading="loading" stripe>
        <el-table-column label="订单编号" min-width="190">
          <template #default="{ row }">
            <span style="font-family: monospace; font-size: 13px;">{{ row.orderNo }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="serviceName" label="服务名称" min-width="140" />
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            <span style="color:#e6a23c;font-weight:600;">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="老板" width="110">
          <template #default="{ row }">
            {{ row.userNickname || '用户#' + row.userId }}
          </template>
        </el-table-column>
        <el-table-column label="打手" width="110">
          <template #default="{ row }">
            <template v-if="row.playerNickname">{{ row.playerNickname }}</template>
            <span v-else style="color:#999;">{{ row.status === 'paid' ? '待接单' : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusMap[row.status] || row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="大区" width="80" prop="gameRegion" />
        <el-table-column label="数量" width="60" prop="quantity" />
        <el-table-column prop="createdAt" label="创建时间" width="170" />
        <el-table-column label="操作" width="80" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="showDetail(row)">详情</el-button>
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

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="560px">
      <el-descriptions v-if="currentOrder" :column="2" border>
        <el-descriptions-item label="订单编号" :span="2">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="服务名称">{{ currentOrder.serviceName }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="statusTagType(currentOrder.status)" size="small">
            {{ statusMap[currentOrder.status] || currentOrder.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="单价">¥{{ currentOrder.unitPrice }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ currentOrder.quantity }}</el-descriptions-item>
        <el-descriptions-item label="总金额">
          <span style="color:#e6a23c;font-weight:600;">¥{{ currentOrder.totalAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="老板">{{ currentOrder.userNickname || '用户#' + currentOrder.userId }}</el-descriptions-item>
        <el-descriptions-item label="打手">{{ currentOrder.playerNickname || '-' }}</el-descriptions-item>
        <el-descriptions-item label="游戏大区">{{ currentOrder.gameRegion }}</el-descriptions-item>
        <el-descriptions-item label="游戏ID">{{ currentOrder.gameId }}</el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ currentOrder.contactInfo }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentOrder.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentOrder.updatedAt }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOrders, getOrderDetail } from '../api/index'
import { Search } from '@element-plus/icons-vue'

const statusMap = {
  pending: '待支付',
  paid: '待接单',
  accepted: '进行中',
  completed: '已完成',
  cancelled: '已取消',
  refunded: '已退款'
}

const statusTagType = (s) => {
  const map = { pending: 'info', paid: 'warning', accepted: '', completed: 'success', cancelled: 'danger', refunded: 'danger' }
  return map[s] || 'info'
}

const loading = ref(false)
const list = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(20)
const keyword = ref('')
const status = ref('')

// 详情弹窗
const detailVisible = ref(false)
const currentOrder = ref(null)

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOrders({ page: page.value, pageSize: pageSize.value, keyword: keyword.value, status: status.value })
    list.value = res.data.list
    total.value = res.data.total
  } catch (e) { /* ignore */ }
  finally { loading.value = false }
}

const search = () => {
  page.value = 1
  loadData()
}

const showDetail = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data
    detailVisible.value = true
  } catch { /* ignore */ }
}

onMounted(loadData)
</script>
