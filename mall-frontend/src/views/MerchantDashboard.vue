<template>
  <div class="merchant-page">
    <div class="dashboard-container">
      <div class="page-header">
        <h2 class="title">🏪 商家工作台</h2>
        <p class="sub-text">店铺核心数据与实时订单监控</p>
      </div>

      <el-row :gutter="20" class="stat-cards">
        <el-col :span="8">
          <div class="pro-card stat-card">
            <div class="icon-wrapper blue"><el-icon><Goods /></el-icon></div>
            <div class="data-box">
              <div class="label">在售商品数</div>
              <div class="value">{{ stats.productCount }} <span class="unit">件</span></div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="8">
          <div class="pro-card stat-card">
            <div class="icon-wrapper orange"><el-icon><List /></el-icon></div>
            <div class="data-box">
              <div class="label">店铺总订单</div>
              <div class="value">{{ stats.orderCount }} <span class="unit">笔</span></div>
            </div>
          </div>
        </el-col>

        <el-col :span="8">
          <div class="pro-card stat-card">
            <div class="icon-wrapper green"><el-icon><Money /></el-icon></div>
            <div class="data-box">
              <div class="label">店铺总营收</div>
              <div class="value"><span class="unit">¥</span> {{ stats.totalRevenue }}</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="chart-row">
        <el-col :span="24">
          <div class="pro-card chart-card">
            <div class="card-header">
              <h3 class="card-title">📉 本店近7日销售趋势</h3>
            </div>
            <div id="merchantLineChart" style="width: 100%; height: 320px;"></div>
          </div>
        </el-col>
      </el-row>

      <el-row class="order-table-row">
        <el-col :span="24">
          <div class="pro-card table-card">
            <div class="card-header">
              <h3 class="card-title">📦 最近订单明细</h3>
            </div>
            <el-table :data="recentOrders" class="pro-table" style="width: 100%" empty-text="暂无订单数据">
              
              <el-table-column type="expand">
                <template #default="scope">
                  <div class="expand-items-container">
                    <el-table :data="scope.row.items" class="inner-table" size="small" :show-header="false">
                      <el-table-column width="70">
                        <template #default="itemScope">
                          <el-image :src="itemScope.row.imgUrl" class="item-img" fit="cover" />
                        </template>
                      </el-table-column>
                      <el-table-column prop="productName" label="商品" min-width="200" />
                      <el-table-column width="150" align="right">
                        <template #default="itemScope">
                          <span class="price-text">¥{{ itemScope.row.price }}</span>
                          <span style="color: #64748b; margin-left: 8px;">× {{ itemScope.row.quantity }}</span>
                        </template>
                      </el-table-column>
                    </el-table>
                  </div>
                </template>
              </el-table-column>

              <el-table-column prop="orderNo" label="订单编号" min-width="200" />
              <el-table-column prop="receiverName" label="收货人" width="120" />
              <el-table-column prop="totalAmount" label="订单金额">
                <template #default="scope">
                  <span class="price-text">¥{{ scope.row.totalAmount }}</span>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template #default="scope">
                  <el-tag :type="getStatusType(scope.row.status)" effect="dark" size="small">
                    {{ getStatusText(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="下单时间" min-width="180" />
              <el-table-column label="操作" width="120" fixed="right">
                <template #default="scope">
                  <el-button size="small" type="primary" v-if="scope.row.status === 1">已发货</el-button>
                  <el-button size="small" type="info" link v-else>详情</el-button>
                </template>
              </el-table-column>
            </el-table>
            

          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { Goods, List, Money } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const stats = ref({
  productCount: 0,
  orderCount: 0,
  totalRevenue: '0.00'
})

const recentOrders = ref([])

onMounted(() => {
  fetchMerchantData()
})

const fetchMerchantData = async () => {
  const user = JSON.parse(localStorage.getItem('mall_user'))
  if (!user) return

  try {
    const statsRes = await axios.get('http://localhost:8080/merchant/stats', { params: { userId: user.id } })
    if (statsRes.data.code === 200) {
      const data = statsRes.data.data
      stats.value.productCount = data.productCount
      stats.value.orderCount = data.orderCount
      stats.value.totalRevenue = data.totalRevenue.toFixed(2)
      
      // 确保 DOM 渲染完毕后再初始化图表，防止白屏
      nextTick(() => {
        initChart(data.dateList, data.salesData)
      })
    }

    const orderRes = await axios.get('http://localhost:8080/merchant/orders', { params: { userId: user.id } })
    if (orderRes.data.code === 200) {
      recentOrders.value = orderRes.data.data
    }
  } catch (error) {
    ElMessage.error('获取商家数据失败')
  }
}

const getStatusText = (s) => s === 0 ? '待支付' : s === 1 ? '已发货' : s === 2 ? '已发货' : '已完成'
const getStatusType = (s) => s === 0 ? 'danger' : s === 1 ? 'primary' : s === 2 ? 'primary' : 'success'

const initChart = (xData, yData) => {
  const chartDom = document.getElementById('merchantLineChart')
  if (!chartDom) return
  
  const myChart = echarts.init(chartDom)
  const option = {
    tooltip: { 
      trigger: 'axis', 
      backgroundColor: '#1e293b', 
      borderColor: '#334155',
      textStyle: { color: '#f8fafc' } 
    },
    grid: { left: '2%', right: '3%', bottom: '2%', top: '15%', containLabel: true },
    xAxis: { 
      type: 'category', 
      data: xData,
      axisLabel: { color: '#64748b', fontSize: 12 },
      axisLine: { lineStyle: { color: '#334155' } },
      axisTick: { show: false }
    },
    yAxis: { 
      type: 'value',
      axisLabel: { color: '#64748b', fontSize: 12 },
      splitLine: { lineStyle: { color: '#1e293b', type: 'dashed' } }
    },
    series: [{
      name: '营业额 (元)',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      itemStyle: { color: '#3b82f6' },
      lineStyle: { color: '#3b82f6', width: 3 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(59, 130, 246, 0.2)' },
          { offset: 1, color: 'rgba(59, 130, 246, 0)' }
        ])
      },
      data: yData
    }]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}
</script>

<style scoped>
/* 全局纯净暗色背景 */
.merchant-page { 
  min-height: calc(100vh - 64px); 
  background: #0f172a; /* 与 App.vue 保持一致的底色 */
  padding: 30px 0; 
  color: #f8fafc; 
}

.dashboard-container { 
  width: 1200px; 
  margin: 0 auto; 
}

/* 头部样式 */
.page-header { margin-bottom: 24px; }
.title { font-size: 22px; color: #f8fafc; margin: 0 0 6px 0; font-weight: 600; letter-spacing: 0.5px; }
.sub-text { color: #64748b; font-size: 14px; margin: 0; }

/* 专业级卡片样式：去毛玻璃，纯色+细边框 */
.pro-card { 
  background: #1e293b; 
  border: 1px solid #334155; 
  border-radius: 8px; 
  padding: 24px; 
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
.pro-card:hover { border-color: #475569; box-shadow: 0 4px 12px rgba(0,0,0,0.2); }

/* 统计数据卡片 */
.stat-cards { margin-bottom: 20px; }
.stat-card { display: flex; align-items: center; }

.icon-wrapper { 
  width: 50px; height: 50px; 
  border-radius: 10px; 
  display: flex; justify-content: center; align-items: center; 
  font-size: 22px; margin-right: 16px; 
}
/* 柔和的纯色背景，不再用高对比渐变 */
.blue { background: rgba(59, 130, 246, 0.15); color: #60a5fa; }
.orange { background: rgba(245, 158, 11, 0.15); color: #fbbf24; }
.green { background: rgba(16, 185, 129, 0.15); color: #34d399; }

.data-box .label { font-size: 13px; color: #94a3b8; margin-bottom: 4px; }
.data-box .value { font-size: 28px; font-weight: 700; color: #f8fafc; line-height: 1.2; font-family: 'Helvetica Neue', Arial, sans-serif; }
.data-box .unit { font-size: 14px; color: #64748b; font-weight: normal; }

/* 图表与表格通用头部 */
.chart-card, .table-card { margin-bottom: 20px; padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.card-title { font-size: 16px; margin: 0; font-weight: 600; color: #e2e8f0; }

/* 深度定制 Element Plus 表格的暗色主题 */
:deep(.pro-table) {
  background-color: transparent !important;
  --el-table-border-color: #334155;
  --el-table-header-bg-color: #0f172a;
  --el-table-header-text-color: #94a3b8;
  --el-table-text-color: #cbd5e1;
  --el-table-row-hover-bg-color: #2dd4bf0a; /* 极淡的 hover 颜色 */
}
:deep(.pro-table th.el-table__cell) { font-weight: 500; border-bottom: 1px solid #334155 !important; }
:deep(.pro-table td.el-table__cell) { border-bottom: 1px solid #1e293b !important; }
:deep(.pro-table tr) { background-color: transparent !important; }
:deep(.pro-table::before) { display: none; } /* 去除表格底部自带白线 */

.price-text { color: #38bdf8; font-weight: 600; font-family: monospace; font-size: 15px; }

/* 展开行的商品明细样式 */
.expand-items-container {
  padding: 10px 40px 10px 60px;
  background-color: #0f172a; /* 和最底层背景融为一体 */
  border-radius: 4px;
}
.item-img {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  border: 1px solid #334155;
}
/* ================= 展开行的商品明细样式修复 ================= */
.expand-items-container {
  padding: 15px 40px 15px 60px;
  background-color: #0f172a; /* 和最底层背景融为一体 */
  border-radius: 8px;
  margin: 8px 0;
  box-shadow: inset 0 2px 10px rgba(0, 0, 0, 0.2);
}

.item-img {
  width: 44px;
  height: 44px;
  border-radius: 6px;
  border: 1px solid #334155;
  object-fit: cover;
}

/* 深度强制覆盖内部表格的白色背景和文字颜色 */
:deep(.inner-table) {
  background-color: transparent !important;
  color: #cbd5e1 !important; /* 浅灰文字 */
}

/* 去除子表格的所有行背景 */
:deep(.inner-table tr) { 
  background-color: transparent !important; 
}
:deep(.inner-table td.el-table__cell) { 
  background-color: transparent !important;
  border-bottom: 1px dashed #334155 !important; /* 改为虚线分隔更柔和 */
  padding: 8px 0 !important;
}

/* Hover 悬浮 */
:deep(.inner-table.el-table--enable-row-hover .el-table__body tr:hover > td.el-table__cell) {
  background-color: rgba(255, 255, 255, 0.02) !important;
}

/* 去除最后一行的底部虚线 */
:deep(.inner-table tr:last-child td.el-table__cell) { 
  border-bottom: none !important; 
}

/* 隐藏子表格底部的白色分割线 */
:deep(.inner-table::before) {
  display: none !important;
}
/* ================= 解决展开行外围的“白边”和“白框” ================= */

/* 1. 强制覆盖 Element Plus 默认的展开包裹层单元格 */
:deep(td.el-table__expanded-cell) {
  background-color: #0f172a !important; /* 强制背景和我们的暗色一致 */
  padding: 0 !important; /* 彻底去除默认内边距，消灭露出的白边 */
  border-bottom: 1px solid #1e293b !important; /* 边框改暗 */
}

/* 2. 修复主行 Hover 时，展开区域连带泛白的问题 */
:deep(.pro-table tbody tr:hover > td.el-table__expanded-cell) {
  background-color: #0f172a !important;
}

/* 3. 修复鼠标直接悬浮在展开区域时的泛白问题 */
:deep(td.el-table__expanded-cell:hover) {
  background-color: #0f172a !important;
}
</style>