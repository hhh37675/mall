<template>
  <div class="glass-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="audit-container content-wrapper">
      <div class="page-header">
        <div class="header-content">
          <h2 class="glow-text">🛡️ 店铺入驻审核中心</h2>
          <p class="sub-text">严格把控平台商家质量，审核入驻申请，保障全站生态</p>
        </div>
      </div>

      <el-card class="glass-card audit-card" shadow="never">
        <el-table :data="pendingList" class="glass-table" style="width: 100%" v-loading="loading">
          <el-table-column prop="id" label="申请编号" width="100" align="center" />
          <el-table-column label="拟定店铺名称" width="250">
            <template #default="scope">
              <div class="shop-name-cell">
                <el-icon class="shop-icon"><Shop /></el-icon>
                <strong>{{ scope.row.shopName }}</strong>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="merchantNickname" label="申请人" width="180">
            <template #default="scope">
              <el-tag size="small" class="dark-tag">{{ scope.row.merchantNickname }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="当前状态" width="120" align="center">
            <template #default>
              <el-tag type="warning" effect="dark" round class="glow-tag-warning">待审核</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="申请时间" min-width="180" />

          <el-table-column label="操作" width="150" fixed="right" align="center">
            <template #default="scope">
              <el-button class="glass-btn-primary" size="small" @click="openDetail(scope.row)">
                审查详情
              </el-button>
            </template>
          </el-table-column>
          
          <template #empty>
            <el-empty description="太棒了，当前没有需要审核的入驻申请" class="dark-empty" />
          </template>
        </el-table>
      </el-card>

      <el-drawer
        v-model="drawerVisible"
        title="入驻申请详情评估"
        size="450px"
        destroy-on-close
        class="dark-drawer"
      >
        <template #default v-if="currentShop">
          <div class="drawer-content">
            <div class="info-section">
              <div class="section-title">👤 商家数字档案</div>
              <div class="merchant-profile">
                <el-avatar :size="60" :src="currentShop.merchantAvatar" class="avatar dark-avatar">
                  {{ currentShop.merchantNickname ? currentShop.merchantNickname.charAt(0) : '商' }}
                </el-avatar>
                <div class="merchant-info">
                  <div class="name">{{ currentShop.merchantNickname }}</div>
                  <div class="detail-item"><strong>UID:</strong> <span class="highlight">{{ currentShop.merchantUid }}</span></div>
                  <div class="detail-item"><strong>终端:</strong> {{ currentShop.merchantPhone }}</div>
                </div>
              </div>
            </div>

            <div class="info-section" style="margin-top: 35px;">
              <div class="section-title">🏪 商业规划蓝图</div>
              <div class="shop-details">
                <div class="detail-row">
                  <span class="label">拟定店名：</span>
                  <span class="value shop-title-highlight">{{ currentShop.shopName }}</span>
                </div>
                <div class="detail-row description-row">
                  <span class="label">经营范围及核心描述：</span>
                  <div class="desc-box">{{ currentShop.description }}</div>
                </div>
              </div>
            </div>
          </div>
        </template>

        <template #footer>
          <div class="drawer-footer">
            <el-button type="danger" size="large" class="glow-btn-danger" @click="handleReject(currentShop.id)">驳回申请</el-button>
            <el-button type="success" size="large" class="glow-btn-success" @click="handleApprove(currentShop.id)">✅ 批准营业</el-button>
          </div>
        </template>
      </el-drawer>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Shop } from '@element-plus/icons-vue'

const pendingList = ref([])
const loading = ref(false)

// 抽屉控制状态
const drawerVisible = ref(false)
const currentShop = ref(null)

// 获取待审核列表
const loadPendingShops = async () => {
  loading.value = true
  try {
    const res = await axios.get('http://localhost:8080/admin/shop/pending')
    if (res.data.code === 200) {
      pendingList.value = res.data.data
    }
  } catch (error) {
    ElMessage.error('获取待审核列表失败')
  } finally {
    loading.value = false
  }
}

// 打开详情抽屉
const openDetail = (shop) => {
  currentShop.value = shop
  drawerVisible.value = true
}

// 通过审核
const handleApprove = (id) => {
  ElMessageBox.confirm(`确定要批准【${currentShop.value.shopName}】的入驻吗？`, '最终确认', {
    confirmButtonText: '确定批准',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    const res = await axios.post(`http://localhost:8080/admin/shop/approve/${id}`)
    if (res.data.code === 200) {
      ElMessage.success('已批准该店铺营业！')
      drawerVisible.value = false
      loadPendingShops() 
    } else {
      ElMessage.error(res.data.msg)
    }
  }).catch(() => {})
}

// 驳回审核
const handleReject = (id) => {
  ElMessageBox.confirm('确认驳回该店铺的申请吗？', '警告', {
    confirmButtonText: '狠心驳回',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await axios.post(`http://localhost:8080/admin/shop/reject/${id}`)
    if (res.data.code === 200) {
      ElMessage.success('已驳回该申请！')
      drawerVisible.value = false
      loadPendingShops() 
    } else {
      ElMessage.error(res.data.msg)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadPendingShops()
})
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

/* 动态背景光晕  */
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 500px; height: 500px; background: #ef4444; top: 5%; right: 10%; }
.shape2 { width: 600px; height: 600px; background: #3b82f6; bottom: -100px; left: -100px; }

.audit-container { width: 1200px; margin: 0 auto; position: relative; z-index: 1; }

.page-header { margin-bottom: 30px; display: flex; justify-content: space-between; align-items: flex-end; }
.glow-text { font-size: 32px; background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; font-weight: 800; margin-bottom: 8px; margin-top: 0;}
.sub-text { color: #94a3b8; font-size: 15px; margin: 0; }

/* 玻璃态卡片 */
.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 20px; 
  box-shadow: 0 10px 40px rgba(0,0,0,0.3); 
}
:deep(.el-card) { background: transparent; border: none; color: #fff; }
:deep(.el-card__body) { padding: 25px; }

/* 表格暗黑透明化 */
:deep(.glass-table) { background: transparent !important; color: #f8fafc; }
:deep(.glass-table tr) { background: transparent !important; }
:deep(.glass-table th.el-table__cell) { background: rgba(255,255,255,0.05) !important; color: #cbd5e1; border-bottom: 1px solid rgba(255,255,255,0.1); font-weight: bold; }
:deep(.glass-table td.el-table__cell) { border-bottom: 1px solid rgba(255,255,255,0.05); }
:deep(.glass-table .el-table__row:hover > td) { background-color: rgba(255,255,255,0.03) !important; }

.shop-name-cell { display: flex; align-items: center; gap: 8px; color: #60a5fa; font-size: 15px; }
.shop-icon { font-size: 18px; }
.dark-tag { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.1); color: #cbd5e1; }
.glow-tag-warning { border: none; box-shadow: 0 0 10px rgba(245, 158, 11, 0.5); }

.glass-btn-primary { background: rgba(59,130,246,0.1); border: 1px solid rgba(59,130,246,0.3); color: #60a5fa; border-radius: 8px; transition: 0.3s; }
.glass-btn-primary:hover { background: rgba(59,130,246,0.2); color: #93c5fd; }

:deep(.dark-empty .el-empty__description p) { color: #94a3b8; }

/* --- 抽屉(Drawer) 深度暗黑重构 --- */
:deep(.dark-drawer) { background: rgba(15, 23, 42, 0.95) !important; backdrop-filter: blur(25px); border-left: 1px solid rgba(255,255,255,0.1); }
:deep(.dark-drawer .el-drawer__header) { color: #fff; font-weight: bold; font-size: 18px; border-bottom: 1px solid rgba(255,255,255,0.08); margin-bottom: 0; padding: 20px 25px; }
:deep(.dark-drawer .el-drawer__body) { padding: 25px; }
:deep(.dark-drawer .el-drawer__footer) { border-top: 1px solid rgba(255,255,255,0.08); padding: 20px 25px; }

.drawer-content { padding: 0; }
.section-title { font-size: 16px; font-weight: bold; color: #cbd5e1; margin-bottom: 15px; padding-bottom: 8px; border-bottom: 1px dashed rgba(255,255,255,0.1); display: flex; align-items: center; gap: 5px; }

.merchant-profile { display: flex; gap: 20px; align-items: center; background: rgba(255,255,255,0.03); padding: 20px; border-radius: 12px; border: 1px solid rgba(255,255,255,0.05); }
.dark-avatar { border: 2px solid rgba(255,255,255,0.1); background: #1e293b; color: #fff; }
.merchant-info .name { font-size: 18px; font-weight: bold; color: #f8fafc; margin-bottom: 8px; }
.merchant-info .detail-item { font-size: 13px; color: #94a3b8; margin-bottom: 4px; }
.highlight { font-family: monospace; color: #60a5fa; font-weight: bold; font-size: 14px; }

.shop-details { background: transparent; padding: 5px 0; }
.detail-row { margin-bottom: 18px; font-size: 14px; }
.detail-row .label { color: #94a3b8; display: inline-block; width: 140px; }
.shop-title-highlight { font-size: 18px; font-weight: bold; color: #10b981; }
.description-row { display: flex; flex-direction: column; gap: 10px; }
.desc-box { background: rgba(0,0,0,0.3); padding: 15px; border-radius: 12px; color: #cbd5e1; line-height: 1.6; min-height: 80px; border: 1px inset rgba(255,255,255,0.05); }

/* 底部操作按钮 */
.drawer-footer { display: flex; gap: 20px; }
.drawer-footer .el-button { flex: 1; border-radius: 12px; font-weight: bold; height: 45px; font-size: 15px; border: none; transition: 0.3s; }
.glow-btn-danger { background: rgba(239, 68, 68, 0.1); border: 1px solid rgba(239, 68, 68, 0.3) !important; color: #ef4444; }
.glow-btn-danger:hover { background: rgba(239, 68, 68, 0.2); color: #f87171; border-color: #f87171 !important; transform: translateY(-2px); }
.glow-btn-success { background: linear-gradient(135deg, #10b981, #059669); color: white; box-shadow: 0 4px 15px rgba(16, 185, 129, 0.3); }
.glow-btn-success:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(16, 185, 129, 0.5); }
</style>