<template>
  <div class="glass-page dashboard-container">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="content-wrapper">
      <div class="page-header">
        <h2 class="glow-text">📊 平台数据大屏</h2>
        <p class="sub-text">系统全局运营数据实时监控台</p>
      </div>

      <el-row :gutter="20" class="stat-cards">
        <el-col :span="6">
          <div class="glass-card stat-card blue">
            <div class="icon-box"><el-icon><User /></el-icon></div>
            <div class="data-box">
              <div class="title">总注册用户</div>
              <div class="value">{{ stats.userCount }} <span class="unit">人</span></div>
            </div>
          </div>
        </el-col>
        
        <el-col :span="6">
          <div class="glass-card stat-card green">
            <div class="icon-box"><el-icon><Goods /></el-icon></div>
            <div class="data-box">
              <div class="title">平台商品总数</div>
              <div class="value">{{ stats.productCount }} <span class="unit">件</span></div>
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="glass-card stat-card orange">
            <div class="icon-box"><el-icon><List /></el-icon></div>
            <div class="data-box">
              <div class="title">累计订单数</div>
              <div class="value">{{ stats.orderCount }} <span class="unit">笔</span></div>
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="glass-card stat-card red">
            <div class="icon-box"><el-icon><Money /></el-icon></div>
            <div class="data-box">
              <div class="title">累计总销售额</div>
              <div class="value"><span class="unit">¥</span> {{ stats.totalRevenue }}</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="chart-row">
        <el-col :span="16">
          <div class="glass-card chart-card">
            <h3 class="chart-title">📈 近7日销售额趋势</h3>
            <div id="lineChart" style="width: 100%; height: 350px;"></div>
          </div>
        </el-col>

        <el-col :span="8">
          <div class="glass-card chart-card">
            <h3 class="chart-title">🍩 商品分类占比</h3>
            <div id="pieChart" style="width: 100%; height: 350px;"></div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Goods, List, Money } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const stats = ref({
  userCount: 0,
  productCount: 0,
  orderCount: 0,
  totalRevenue: 0.00
})

onMounted(() => {
  fetchDataAndRenderCharts()
})

const fetchDataAndRenderCharts = async () => {
  try {
    const res = await axios.get('http://localhost:8080/admin/stats')
    if (res.data.code === 200) {
      const data = res.data.data
      stats.value.userCount = data.userCount
      stats.value.productCount = data.productCount
      stats.value.orderCount = data.orderCount
      stats.value.totalRevenue = data.totalRevenue.toFixed(2)

      initLineChart(data.dateList, data.salesData)
      initPieChart(data.pieData)
    } else {
      ElMessage.error('获取数据失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，无法连接服务器')
  }
}

// 绘制折线图
const initLineChart = (xData, yData) => {
  const chartDom = document.getElementById('lineChart')
  const myChart = echarts.init(chartDom)
  const option = {
    tooltip: { 
      trigger: 'axis',
      backgroundColor: 'rgba(15, 23, 42, 0.9)', // 悬浮框背景色
      borderColor: 'rgba(255,255,255,0.1)',
      textStyle: { color: '#cbd5e1' }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { 
      type: 'category', 
      boundaryGap: false, 
      data: xData,
      axisLabel: { color: '#94a3b8' }, // X轴文字颜色
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } } // X轴线颜色
    },
    yAxis: { 
      type: 'value',
      axisLabel: { color: '#94a3b8' }, // Y轴文字颜色
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } } // Y轴分割线颜色
    },
    series: [
      {
        name: '日销售额 (元)',
        type: 'line',
        smooth: true,
        lineStyle: { width: 4, color: '#3b82f6' }, // 线条颜色 (霓虹蓝)
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59,130,246,0.5)' },
            { offset: 1, color: 'rgba(59,130,246,0.0)' }
          ])
        },
        data: yData
      }
    ]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}

// 绘制饼图
const initPieChart = (pieData) => {
  const chartDom = document.getElementById('pieChart')
  const myChart = echarts.init(chartDom)
  const option = {
    tooltip: { 
      trigger: 'item', 
      formatter: '{a} <br/>{b}: {c}件 ({d}%)',
      backgroundColor: 'rgba(15, 23, 42, 0.9)',
      borderColor: 'rgba(255,255,255,0.1)',
      textStyle: { color: '#cbd5e1' }
    },
    legend: { 
      bottom: '0%', 
      left: 'center',
      textStyle: { color: '#94a3b8' } // 底部图例文字颜色
    },
    series: [
      {
        name: '商品分布',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#0f172a', // 扇形边框颜色
          borderWidth: 2
        },
        label: { show: false, position: 'center' },
        emphasis: {
          label: { show: true, fontSize: 20, fontWeight: 'bold', color: '#fff' }
        },
        labelLine: { show: false },
        data: pieData
      }
    ]
  }
  myChart.setOption(option)
  window.addEventListener('resize', () => myChart.resize())
}
</script>

<style scoped>
/* 全局暗黑背景设定 */
.glass-page { 
  min-height: 100vh; 
  background: #0f172a; 
  padding: 40px 0 60px 0; 
  position: relative; 
  overflow: hidden; 
  color: #fff; 
}

/* 动态背景光晕 */
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 500px; height: 500px; background: #3b82f6; top: -100px; left: -100px; }
.shape2 { width: 600px; height: 600px; background: #8b5cf6; bottom: -200px; right: -100px; }

.dashboard-container { width: 1200px; margin: 0 auto; }
.content-wrapper { position: relative; z-index: 1; }

.page-header { margin-bottom: 30px; }
.glow-text { font-size: 28px; background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; font-weight: 800; margin-bottom: 8px; }
.sub-text { color: #64748b; font-size: 15px; margin: 0; }

/* 玻璃态卡片通用样式 */
.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 16px; 
  box-shadow: 0 4px 15px rgba(0,0,0,0.1);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

/* 顶部数据卡片特有样式 */
.stat-cards { margin-bottom: 30px; }
.stat-card {
  padding: 24px;
  display: flex;
  align-items: center;
}
.stat-card:hover { 
  transform: translateY(-5px); 
  box-shadow: 0 10px 30px rgba(0,0,0,0.3); 
  border-color: rgba(255,255,255,0.15); 
}

.icon-box {
  width: 60px; height: 60px;
  border-radius: 16px;
  display: flex; justify-content: center; align-items: center;
  font-size: 28px; color: #fff; margin-right: 20px;
  box-shadow: 0 4px 15px rgba(0,0,0,0.2);
}
/* 渐变图标背景 */
.blue .icon-box { background: linear-gradient(135deg, #3b82f6, #2563eb); box-shadow: 0 0 15px rgba(59,130,246,0.3); }
.green .icon-box { background: linear-gradient(135deg, #10b981, #059669); box-shadow: 0 0 15px rgba(16,185,129,0.3); }
.orange .icon-box { background: linear-gradient(135deg, #f59e0b, #d97706); box-shadow: 0 0 15px rgba(245,158,11,0.3); }
.red .icon-box { background: linear-gradient(135deg, #ef4444, #dc2626); box-shadow: 0 0 15px rgba(239,68,68,0.3); }

.data-box .title { font-size: 14px; color: #94a3b8; margin-bottom: 8px; font-weight: bold; }
.data-box .value { font-size: 28px; font-weight: 900; color: #f8fafc; line-height: 1; font-family: monospace; }
.data-box .unit { font-size: 14px; font-weight: normal; color: #64748b; }

/* 图表卡片 */
.chart-card {
  padding: 24px;
  height: 100%;
}
.chart-title { font-size: 18px; color: #e2e8f0; margin-top: 0; margin-bottom: 20px; font-weight: 600; display: flex; align-items: center; gap: 8px; }
</style>