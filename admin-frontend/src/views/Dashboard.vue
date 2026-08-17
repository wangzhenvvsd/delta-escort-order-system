<template>
  <div>
    <div class="page-header">
      <h2>仪表盘</h2>
      <p>系统数据概览</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">👥</div>
        <div class="stat-info">
          <div class="stat-value">{{ data.totalUsers }}</div>
          <div class="stat-label">总用户数</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb, #f5576c);">👔</div>
        <div class="stat-info">
          <div class="stat-value">{{ data.bossCount }}</div>
          <div class="stat-label">老板</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe, #00f2fe);">⚔️</div>
        <div class="stat-info">
          <div class="stat-value">{{ data.playerCount }}</div>
          <div class="stat-label">打手</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #fa709a, #fee140);">📦</div>
        <div class="stat-info">
          <div class="stat-value">{{ data.totalServices }}</div>
          <div class="stat-label">服务项目</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #a18cd1, #fbc2eb);">📋</div>
        <div class="stat-info">
          <div class="stat-value">{{ data.totalOrders }}</div>
          <div class="stat-label">总订单</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #ff9a9e, #fecfef);">💰</div>
        <div class="stat-info">
          <div class="stat-value">¥{{ formatMoney(data.totalRevenue) }}</div>
          <div class="stat-label">总营收</div>
        </div>
      </div>
    </div>

    <!-- 订单状态分布 -->
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span style="font-weight: 600;">订单状态分布</span>
          </template>
          <div v-if="loading" style="text-align:center;padding:40px;">
            <el-icon class="is-loading" :size="32"><Loading /></el-icon>
          </div>
          <div v-else style="height:240px;" ref="orderChartRef"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <span style="font-weight: 600;">用户角色分布</span>
          </template>
          <div v-if="loading" style="text-align:center;padding:40px;">
            <el-icon class="is-loading" :size="32"><Loading /></el-icon>
          </div>
          <div v-else style="height:240px;" ref="userChartRef"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getDashboard } from '../api/index'
import { Loading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'

const loading = ref(true)
const orderChartRef = ref(null)
const userChartRef = ref(null)

const data = reactive({
  totalUsers: 0,
  bossCount: 0,
  playerCount: 0,
  totalServices: 0,
  onlineServices: 0,
  totalOrders: 0,
  pendingOrders: 0,
  paidOrders: 0,
  acceptedOrders: 0,
  completedOrders: 0,
  totalRevenue: 0
})

function formatMoney(val) {
  return Number(val || 0).toFixed(2)
}

onMounted(async () => {
  try {
    const res = await getDashboard()
    Object.assign(data, res.data)
  } catch (e) { /* ignore */ }
  finally { loading.value = false }

  // 渲染订单状态图表
  if (orderChartRef.value) {
    const chart = echarts.init(orderChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie',
        radius: ['45%', '75%'],
        center: ['50%', '45%'],
        label: { show: false },
        data: [
          { value: data.pendingOrders, name: '待支付', itemStyle: { color: '#909399' } },
          { value: data.paidOrders, name: '待接单', itemStyle: { color: '#e6a23c' } },
          { value: data.acceptedOrders, name: '进行中', itemStyle: { color: '#409eff' } },
          { value: data.completedOrders, name: '已完成', itemStyle: { color: '#67c23a' } }
        ]
      }]
    })
  }

  // 渲染用户角色图表
  if (userChartRef.value) {
    const chart = echarts.init(userChartRef.value)
    chart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      series: [{
        type: 'pie',
        radius: ['45%', '75%'],
        center: ['50%', '45%'],
        label: { show: false },
        data: [
          { value: data.bossCount, name: '老板', itemStyle: { color: '#f5576c' } },
          { value: data.playerCount, name: '打手', itemStyle: { color: '#4facfe' } }
        ]
      }]
    })
  }
})
</script>
