<template>
  <div class="glass-page page-container">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="form-card">
      <el-card shadow="never" class="glass-card box-card">
        <template #header>
          <div class="card-header">
            <div class="icon-wrapper">
              <el-icon :size="30" color="#fff"><OfficeBuilding /></el-icon>
            </div>
            <div class="header-text">
              <span class="title">创建您的数字资产门店</span>
              <span class="subtitle">填写基本信息，立刻拥有自己的线上枢纽</span>
            </div>
          </div>
        </template>

        <el-form :model="form" label-position="top" size="large" class="dark-form">
          <el-form-item label="门店代号 (店铺名称)">
            <el-input 
              v-model="form.shopName" 
              placeholder="给店铺起个响亮的名字（如：未来科技自营店）" 
              :prefix-icon="House"
              class="glass-input"
            />
          </el-form-item>

          <el-form-item label="主营业务与简介">
            <el-input 
              v-model="form.description" 
              type="textarea" 
              :rows="4" 
              placeholder="主营什么？有什么特色？" 
              maxlength="100"
              show-word-limit
              class="glass-input dark-textarea"
            />
          </el-form-item>

          <el-form-item style="margin-top: 40px;">
            <el-button type="primary" class="glow-btn full-btn" @click="handleSubmit">
              初始化并开启门店
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, House } from '@element-plus/icons-vue'

const router = useRouter()
const form = reactive({ shopName: '', description: '' })

const handleSubmit = () => {
  if (!form.shopName) return ElMessage.warning('请输入店铺名称')

  const user = JSON.parse(localStorage.getItem('mall_user'))
  if (!user) return router.push('/login')

  const data = { ...form, merchantId: user.id }
  
  axios.post('http://localhost:8080/shop/create', data).then(res => {
    if (res.data.code === 200) {
      ElMessage.success('🎉 申请已提交核心网络，请等待中枢审核')
      router.push('/product/add')
    } else {
      ElMessage.error(res.data.msg)
    }
  })
}
</script>

<style scoped>
/* 全局暗黑设定 */
.glass-page { 
  min-height: calc(100vh - 64px); 
  background: transparent; 
  position: relative; 
  overflow: hidden; 
  color: #fff; 
}

/* 动态背景光晕 */
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 500px; height: 500px; background: #f59e0b; top: 10%; right: 10%; }
.shape2 { width: 600px; height: 600px; background: #ea580c; bottom: -100px; left: -100px; }

.page-container {
  display: flex;
  justify-content: center;
  padding-top: 80px;
}
.form-card { width: 500px; position: relative; z-index: 1; }

/* 玻璃态卡片 */
.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 20px; 
  box-shadow: 0 10px 40px rgba(0,0,0,0.3); 
}
:deep(.el-card) { background: transparent; border: none; color: #fff; }
:deep(.el-card__header) { border-bottom: 1px solid rgba(255,255,255,0.08); padding: 25px 30px; }
:deep(.el-card__body) { padding: 30px; }

/* 头部样式重构 */
.card-header { display: flex; align-items: center; gap: 20px; }
.icon-wrapper { 
  width: 55px; height: 55px; 
  background: linear-gradient(135deg, #f59e0b, #d97706); 
  border-radius: 14px; 
  display: flex; justify-content: center; align-items: center; 
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.4);
}
.header-text { display: flex; flex-direction: column; }
.title { font-size: 20px; font-weight: 900; color: #f8fafc; letter-spacing: 1px; }
.subtitle { font-size: 13px; color: #94a3b8; margin-top: 6px; }

/* 表单与输入框深度暗黑化 */
:deep(.el-form-item__label) { color: #cbd5e1; font-weight: bold; font-size: 14px; padding-bottom: 8px; }
:deep(.glass-input .el-input__wrapper), :deep(.glass-input .el-textarea__inner) { 
  background: rgba(255,255,255,0.04); 
  box-shadow: none; 
  border: 1px solid rgba(255,255,255,0.1); 
  color: #fff; 
  border-radius: 12px; 
  transition: all 0.3s;
}
:deep(.glass-input .el-input__inner) { color: #fff; }
:deep(.glass-input .el-input__wrapper.is-focus), :deep(.glass-input .el-textarea__inner:focus) { 
  border-color: #f59e0b; 
  box-shadow: 0 0 10px rgba(245, 158, 11, 0.2); 
  background: rgba(255,255,255,0.06);
}

/* textarea 右下角字数统计颜色 */
:deep(.dark-textarea .el-input__count) { background: transparent; color: #64748b; }

/* 发光按钮 */
.full-btn { width: 100%; border-radius: 12px; font-weight: bold; height: 50px; font-size: 16px; letter-spacing: 2px; }
.glow-btn { 
  background: linear-gradient(135deg, #f59e0b, #ea580c); 
  border: none; 
  box-shadow: 0 4px 20px rgba(245, 158, 11, 0.4); 
  color: white; 
  transition: 0.3s; 
}
.glow-btn:hover { 
  transform: translateY(-2px); 
  box-shadow: 0 8px 25px rgba(245, 158, 11, 0.6); 
  color: white; 
}
</style>