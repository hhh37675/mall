<template>
  <div class="glass-page order-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="main-container">
      <div class="page-header">
        <h2 class="glow-text">🧾 我的订单</h2>
        <p class="sub-text">追踪您的每一次期待，记录每一份喜悦</p>
      </div>

      <div v-if="orderList.length > 0" class="order-list">
        <el-card v-for="order in orderList" :key="order.id" class="glass-card order-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-left">
                <span class="time">{{ formatDate(order.createTime) }}</span>
                <span class="no">订单号：{{ order.orderNo }}</span>
              </div>
              <el-tag :type="getStatusType(order.status)" effect="dark" class="dark-tag">{{ getStatusText(order.status) }}</el-tag>
            </div>
          </template>

          <div class="card-body">
            <div class="address-box">
              <div class="row">
                <el-icon class="icon-blue"><User /></el-icon>
                <span class="label">收货人：</span>
                <span class="val">{{ order.receiverName }} <span class="phone-hl">({{ order.receiverPhone }})</span></span>
              </div>
              <div class="row">
                <el-icon class="icon-purple"><Location /></el-icon>
                <span class="label">配送至：</span>
                <span class="val">{{ order.address }}</span>
              </div>
            </div>

            <div class="amount-box">
              <span class="amount-label">实付金额：</span>
              <span class="price">¥ {{ order.totalAmount }}</span>
            </div>
          </div>

          <div class="card-footer">
            <div v-if="order.status === 0" class="action-group">
              <span class="tips"><el-icon><Warning /></el-icon> 请尽快完成支付</span>
              <el-button link class="text-gray" @click="handleDelete(order.id)">取消订单</el-button>
              <el-button type="primary" class="glow-btn-pay" @click="handlePay(order.orderNo)">立即支付</el-button>
            </div>
            
            <div v-else class="action-group">
               <el-button type="danger" plain icon="Delete" class="glass-btn-danger" @click="handleDelete(order.id)">删除订单</el-button>
            </div>
          </div>
        </el-card>
      </div>

      <el-empty v-else description="您还没有产生任何交易记录" class="dark-empty">
        <el-button type="primary" class="glow-btn-pay" @click="$router.push('/')">去挑选好物</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Location, Delete, Warning } from '@element-plus/icons-vue'

const orderList = ref([])

const loadOrders = () => {
  const user = JSON.parse(localStorage.getItem('mall_user'))
  if (!user) return
  axios.get('http://localhost:8080/order/list', { params: { userId: user.id } })
    .then(res => {
      if (res.data.code === 200) {
        orderList.value = res.data.data
      }
    })
}

// 删除功能
const handleDelete = (orderId) => {
  ElMessageBox.confirm('确定要删除该订单吗？删除后无法恢复！', '警告', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    axios.get(`http://localhost:8080/order/delete?orderId=${orderId}`)
      .then(res => {
        if (res.data.code === 200) {
          ElMessage.success('删除成功')
          loadOrders() // 刷新列表
        } else {
          ElMessage.error(res.data.msg)
        }
      })
  }).catch(() => {})
}

// 支付功能 
const handlePay = (orderNo) => {
  axios.post(`http://localhost:8080/order/pay?orderNo=${orderNo}`).then(res => {
    if (res.data.code === 200) {
      // res.data.data 里面装的就是后端发来的那段支付宝 HTML 字符串
      const htmlString = res.data.data; 
      
      const div = document.createElement('div');
      div.innerHTML = htmlString;
      document.body.appendChild(div);
        
      // 触发支付宝自带表单的提交，自动跳转页面
      document.forms[document.forms.length - 1].submit(); 
    } else {
      ElMessage.error(res.data.msg); // 如果没拿成功，弹出后端报的错
    }
  }).catch(() => {
    ElMessage.error('网络请求失败');
  });
}

const formatDate = (str) => str ? str.replace('T', ' ') : ''
const getStatusText = (s) => s === 0 ? '待支付' : s === 1 ? '已发货/已支付' : '已完成'
const getStatusType = (s) => s === 0 ? 'danger' : s === 1 ? 'success' : 'info'

onMounted(() => loadOrders())
</script>

<style scoped>
/* 全局暗黑背景设定 */
.glass-page { 
  min-height: calc(100vh - 64px); 
  background: transparent; 
  padding: 40px 0; 
  position: relative; 
  overflow: hidden; 
  color: #fff; 
}

/* 动态背景光晕 */
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 500px; height: 500px; background: #3b82f6; top: -100px; right: -100px; }
.shape2 { width: 600px; height: 600px; background: #ec4899; bottom: 10%; left: -100px; }

.main-container { width: 1000px; margin: 0 auto; position: relative; z-index: 1; }

.page-header { margin-bottom: 30px; }
.glow-text { font-size: 32px; background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; font-weight: 900; margin-bottom: 8px; margin-top: 0; }
.sub-text { color: #64748b; font-size: 15px; margin: 0; }

.order-list { display: flex; flex-direction: column; gap: 20px; }

/* 玻璃态卡片 */
.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 16px; 
  transition: all 0.3s ease;
}
.glass-card:hover { border-color: rgba(59, 130, 246, 0.4); box-shadow: 0 10px 30px rgba(0,0,0,0.2); transform: translateY(-2px); }

/* 卡片内部样式重写 */
:deep(.el-card) { background: transparent; border: none; color: #fff; }
:deep(.el-card__header) { border-bottom: 1px solid rgba(255,255,255,0.08); padding: 15px 20px; }
:deep(.el-card__body) { padding: 20px; }

.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-left { display: flex; align-items: center; gap: 15px; }
.time { font-weight: bold; color: #f8fafc; font-size: 15px; }
.no { color: #64748b; font-size: 13px; font-family: monospace; }
.dark-tag { border: none; font-weight: bold; letter-spacing: 1px; }

/* 收货地址框暗黑化 */
.address-box { 
  background: rgba(0, 0, 0, 0.2); 
  border: 1px solid rgba(255,255,255,0.05); 
  padding: 15px 20px; 
  border-radius: 12px; 
  margin-bottom: 20px; 
}
.row { display: flex; align-items: center; margin-bottom: 10px; color: #cbd5e1; font-size: 14px; }
.row:last-child { margin-bottom: 0; }
.icon-blue { color: #3b82f6; margin-right: 10px; font-size: 16px; }
.icon-purple { color: #8b5cf6; margin-right: 10px; font-size: 16px; }
.label { color: #64748b; margin-right: 5px; width: 70px; }
.val { font-weight: 500; color: #e2e8f0; }
.phone-hl { color: #94a3b8; font-family: monospace; }

.amount-box { text-align: right; font-size: 16px; display: flex; justify-content: flex-end; align-items: flex-end; gap: 10px; }
.amount-label { color: #94a3b8; margin-bottom: 4px; }
.price { color: #10b981; font-size: 28px; font-weight: 900; font-family: monospace; text-shadow: 0 0 10px rgba(16, 185, 129, 0.3); }

/* 底部操作栏 */
.card-footer { display: flex; justify-content: flex-end; align-items: center; border-top: 1px solid rgba(255,255,255,0.08); padding-top: 15px; margin-top: 20px; }
.action-group { display: flex; align-items: center; gap: 15px; }
.tips { color: #ef4444; font-size: 13px; display: flex; align-items: center; gap: 5px; margin-right: 10px; }

.text-gray { color: #94a3b8; }
.text-gray:hover { color: #f8fafc; }

/* 按钮特调 */
.glow-btn-pay { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; font-weight: bold; border-radius: 8px; padding: 0 25px; box-shadow: 0 4px 15px rgba(59,130,246,0.3); color: white; transition: 0.3s; }
.glow-btn-pay:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(59,130,246,0.5); color: white; }

.glass-btn-danger { background: rgba(239, 68, 68, 0.1); border: 1px solid rgba(239, 68, 68, 0.3); color: #ef4444; border-radius: 8px; transition: 0.3s; }
.glass-btn-danger:hover { background: rgba(239, 68, 68, 0.2); color: #f87171; border-color: #f87171; }

:deep(.dark-empty .el-empty__description p) { color: #94a3b8; font-size: 15px; }
</style>