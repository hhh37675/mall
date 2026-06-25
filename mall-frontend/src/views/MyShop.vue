<template>
  <div class="glass-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="my-shop-container">
      <div class="page-header">
        <h2 class="glow-text"><el-icon><Shop /></el-icon> 我的店铺管理</h2>
      </div>

      <el-card class="glass-card shop-card" shadow="never">
        <div v-if="shopInfo && shopInfo.status === 1">
          <div class="shop-header">
            <div class="shop-info">
              <h3>{{ shopInfo.shopName }}</h3>
              <p>{{ shopInfo.description }}</p>
            </div>
            <el-button type="primary" class="glow-btn" icon="Plus" @click="$router.push('/product/add')">发布新商品</el-button>
          </div>

          <el-divider class="dark-divider">店铺在售商品</el-divider>

          <el-table :data="myProducts" class="glass-table" style="width: 100%">
            <el-table-column type="index" label="序号" width="80" align="center" />
            <el-table-column label="商品图" width="100">
              <template #default="scope">
                <img :src="scope.row.imgUrl" class="table-img" />
              </template>
            </el-table-column>
            <el-table-column prop="name" label="商品名称" min-width="180" show-overflow-tooltip />
            <el-table-column prop="price" label="价格" width="100">
              <template #default="scope">
                <span class="price-text">¥ {{ scope.row.price }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="stock" label="库存" width="80" />
            
            <el-table-column label="操作" width="160" fixed="right" align="center">
              <template #default="scope">
                <el-button link class="text-blue" icon="Edit" @click="openEditDialog(scope.row)">修改</el-button>
                <el-button link class="text-red" icon="Delete" @click="handleDelete(scope.row.id)">下架</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div v-else-if="shopInfo && shopInfo.status === 0" class="status-box">
          <el-result icon="info" title="店铺审核中" sub-title="您的入驻申请正在被系统管理员审核，请耐心等待1-2个工作日。">
            <template #extra>
              <el-button class="glass-btn" @click="$router.push('/')">先去首页逛逛</el-button>
            </template>
          </el-result>
        </div>

        <div v-else-if="shopInfo && shopInfo.status === 2" class="status-box">
          <el-result icon="error" title="审核被驳回" sub-title="抱歉，您的店铺申请不符合平台规范，已被管理员驳回。">
            <template #extra>
              <el-button type="primary" class="glow-btn" @click="$router.push('/shop/create')">修改信息并重新提交</el-button>
            </template>
          </el-result>
        </div>

        <div v-else class="status-box">
          <el-empty description="您还没有开通店铺哦" class="dark-empty">
            <el-button type="primary" class="glow-btn" @click="$router.push('/shop/create')">立即免费入驻</el-button>
          </el-empty>
        </div>
      </el-card>

      <el-dialog v-model="editDialogVisible" title="🔧 修改商品参数" width="500px" align-center destroy-on-close class="dark-dialog">
        <el-form :model="editForm" label-width="80px" label-position="top">
          <el-form-item label="商品主图">
            <el-upload
              class="edit-uploader"
              action="http://localhost:8080/file/upload"
              :show-file-list="false"
              :on-success="handleEditUploadSuccess"
              :before-upload="beforeEditUpload"
            >
              <img v-if="editForm.imgUrl" :src="editForm.imgUrl" class="edit-img-preview" />
              <div v-else class="upload-placeholder">
                <el-icon class="uploader-icon"><Plus /></el-icon>
                <span class="upload-text">点击更新图片</span>
              </div>
            </el-upload>
          </el-form-item>

          <el-form-item label="商品名称">
            <el-input v-model="editForm.name" class="glass-input" />
          </el-form-item>

          <el-form-item label="商品分类">
            <el-select v-model="editForm.category" placeholder="请选择商品所属分类" class="glass-input" popper-class="dark-dropdown">
              <el-option label="数码电子 💻" value="数码电子" />
              <el-option label="服装配饰 👕" value="服装配饰" />
              <el-option label="食品生鲜 🍎" value="食品生鲜" />
              <el-option label="美妆护肤 💄" value="美妆护肤" />
              <el-option label="家居百货 🛋️" value="家居百货" />
              <el-option label="其他 📦" value="其他" />
            </el-select>
          </el-form-item>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="售价 (¥)">
                <el-input-number v-model="editForm.price" :precision="2" :step="1" class="dark-input-number" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="当前库存">
                <el-input-number v-model="editForm.stock" :min="0" class="dark-input-number" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="详细描述">
            <el-input type="textarea" v-model="editForm.detail" rows="3" class="glass-input dark-textarea" />
          </el-form-item>
        </el-form>
        
        <template #footer>
          <el-button class="glass-btn" @click="editDialogVisible = false">取消</el-button>
          <el-button type="primary" class="glow-btn" @click="submitEdit" :loading="submitLoading">保存修改</el-button>
        </template>
      </el-dialog>

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Shop, Plus, Edit, Delete } from '@element-plus/icons-vue'

const currentUser = ref(null)
const shopInfo = ref(null)
const myProducts = ref([])

const editDialogVisible = ref(false)
const submitLoading = ref(false)
const editForm = ref({})

onMounted(() => {
  const str = localStorage.getItem('mall_user')
  if (str) {
    currentUser.value = JSON.parse(str)
    loadShopInfo()
  }
})

const loadShopInfo = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/shop/my?userId=${currentUser.value.id}`)
    if (res.data.code === 200 && res.data.data) {
      shopInfo.value = res.data.data
      if (shopInfo.value.status === 1) {
        loadMyProducts(shopInfo.value.id)
      }
    }
  } catch (e) {
    console.error(e)
  }
}

const loadMyProducts = async (shopId) => {
  try {
    const res = await axios.get(`http://localhost:8080/product/list?shopId=${shopId}`)
    if (res.data.code === 200) {
      myProducts.value = res.data.data.records ? res.data.data.records : res.data.data
    }
  } catch (e) {
    console.error(e)
  }
}

// =================== 商品下架删除逻辑 ===================
const handleDelete = (id) => {
  ElMessageBox.confirm('商品下架后将无法恢复，确认执行操作吗？', '确认', {
    confirmButtonText: '确认下架',
    cancelButtonText: '取消',
    type: 'error',
    customClass: 'glass-msg-box'
  }).then(async () => {
    try {
      const res = await axios.get(`http://localhost:8080/product/delete?id=${id}`)
      if (res.data.code === 200) {
        ElMessage.success('商品已成功下架！')
        loadMyProducts(shopInfo.value.id) 
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (e) {
      ElMessage.error('服务器连接异常')
    }
  }).catch(() => {})
}

const openEditDialog = (row) => {
  editForm.value = { ...row } 
  editDialogVisible.value = true
}

const handleEditUploadSuccess = (res) => {
  if (res.code === 200) {
    editForm.value.imgUrl = res.data
    ElMessage.success('主图更新成功！')
  }
}

const beforeEditUpload = (file) => {
  const isImg = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  if (!isImg) ElMessage.error('仅支持 JPG/PNG 格式图片')
  return isImg
}

const submitEdit = async () => {
  if (!editForm.value.name || !editForm.value.imgUrl) {
    return ElMessage.warning('商品名称和主图不能为空')
  }
  
  submitLoading.value = true
  try {
    const res = await axios.post('http://localhost:8080/product/update', editForm.value)
    if (res.data.code === 200) {
      ElMessage.success('商品信息修改成功！')
      editDialogVisible.value = false
      loadMyProducts(shopInfo.value.id) 
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (e) {
    ElMessage.error('服务器连接异常')
  } finally {
    submitLoading.value = false
  }
}
</script>

<style scoped>
.glass-page { min-height: calc(100vh - 64px); background: transparent; padding: 40px 0; position: relative; overflow: hidden; color: #fff; }
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 500px; height: 500px; background: #f59e0b; top: 10%; left: -100px; }
.shape2 { width: 600px; height: 600px; background: #8b5cf6; bottom: -100px; right: -100px; }

.my-shop-container { width: 1000px; margin: 0 auto; position: relative; z-index: 1; }

.page-header h2 { display: flex; align-items: center; gap: 10px; margin-bottom: 25px; margin-top: 0; }
.glow-text { font-size: 28px; background: linear-gradient(to right, #fff, #fcd34d); -webkit-background-clip: text; color: transparent; font-weight: 800; }

.glass-card { background: rgba(255, 255, 255, 0.03); backdrop-filter: blur(25px); border: 1px solid rgba(255, 255, 255, 0.08); border-radius: 20px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); min-height: 400px; }
:deep(.el-card) { background: transparent; border: none; color: #fff; }

.shop-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; padding: 10px 0; }
.shop-info h3 { margin: 0 0 8px 0; font-size: 24px; color: #f8fafc; font-weight: bold; }
.shop-info p { margin: 0; color: #94a3b8; font-size: 14px; }

:deep(.el-divider) { background-color: rgba(255,255,255,0.1); margin: 30px 0; }
:deep(.dark-divider .el-divider__text.is-center) { background: #0f172a; color: #94a3b8; font-weight: bold; padding: 0 20px; }

.glow-btn { background: linear-gradient(135deg, #f59e0b, #d97706); border: none; padding: 0 30px; border-radius: 12px; font-weight: bold; color: white; box-shadow: 0 4px 15px rgba(245, 158, 11, 0.4); transition: 0.3s; }
.glow-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(245, 158, 11, 0.6); }
.glass-btn { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.2); color: #fff; border-radius: 12px; transition: 0.3s; }
.glass-btn:hover { background: rgba(255,255,255,0.1); color: #fcd34d; border-color: #fcd34d; }

:deep(.glass-table) { background: transparent !important; color: #f8fafc; }
:deep(.glass-table tr) { background: transparent !important; }
:deep(.glass-table th.el-table__cell) { background: rgba(255,255,255,0.05) !important; color: #cbd5e1; border-bottom: 1px solid rgba(255,255,255,0.1); }
:deep(.glass-table td.el-table__cell) { border-bottom: 1px solid rgba(255,255,255,0.05); }
:deep(.glass-table .el-table__row:hover > td) { background-color: rgba(255,255,255,0.02) !important; }

.table-img { width: 60px; height: 60px; border-radius: 8px; object-fit: cover; border: 1px solid rgba(255,255,255,0.1); }
.price-text { color: #10b981; font-weight: bold; font-family: monospace; font-size: 16px; }
.text-blue { color: #60a5fa !important; font-weight: bold; transition: 0.3s; }
.text-blue:hover { color: #93c5fd !important; text-shadow: 0 0 8px rgba(96,165,250,0.5); }
.text-red { color: #ef4444 !important; font-weight: bold; transition: 0.3s; margin-left: 10px; }
.text-red:hover { color: #f87171 !important; text-shadow: 0 0 8px rgba(239,68,68,0.5); }

:deep(.dark-dialog) { background: rgba(15, 23, 42, 0.95); backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.1); border-radius: 20px; }
:deep(.dark-dialog .el-dialog__title) { color: #fff; font-weight: bold; font-size: 18px; }
:deep(.dark-dialog .el-form-item__label) { color: #cbd5e1; font-weight: bold; }

:deep(.glass-input .el-input__wrapper), 
:deep(.glass-input .el-textarea__inner),
:deep(.glass-input .el-select__wrapper),
:deep(.el-select.glass-input .el-input__wrapper) { 
  background: rgba(255,255,255,0.05) !important; 
  box-shadow: none !important; 
  border: 1px solid rgba(255,255,255,0.1) !important; 
  border-radius: 8px; 
  transition: 0.3s; 
}

:deep(.glass-input .el-input__inner),
:deep(.glass-input .el-select__placeholder),
:deep(.glass-input .el-select__wrapper.is-filterable .el-select__input) { 
  color: #fff !important; 
  -webkit-text-fill-color: #fff !important;
}

:deep(.glass-input .el-input__wrapper.is-focus), 
:deep(.glass-input .el-textarea__inner:focus),
:deep(.glass-input .el-select__wrapper.is-focused),
:deep(.el-select.glass-input .el-input__wrapper.is-focus) { 
  border-color: #f59e0b !important; 
  box-shadow: 0 0 10px rgba(245, 158, 11, 0.2) !important; 
  background: rgba(255,255,255,0.08) !important; 
}

:deep(.dark-input-number .el-input__wrapper) { background: rgba(255,255,255,0.05); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); border-radius: 8px; }
:deep(.dark-input-number .el-input__inner) { color: #fff; font-weight: bold; }
:deep(.dark-input-number .el-input-number__decrease), :deep(.dark-input-number .el-input-number__increase) { background: rgba(255,255,255,0.1); color: #fff; border: none; }

:deep(.edit-uploader .el-upload) { border: 1px dashed rgba(255,255,255,0.2); border-radius: 12px; cursor: pointer; position: relative; overflow: hidden; width: 120px; height: 120px; display: flex; justify-content: center; align-items: center; background: rgba(0,0,0,0.2); transition: all 0.3s ease; }
:deep(.edit-uploader .el-upload:hover) { border-color: #f59e0b; background: rgba(245, 158, 11, 0.05); }
.upload-placeholder { display: flex; flex-direction: column; align-items: center; gap: 8px; }
.uploader-icon { font-size: 24px; color: #f59e0b; }
.upload-text { color: #94a3b8; font-size: 12px; font-weight: bold; }
.edit-img-preview { width: 100%; height: 100%; object-fit: cover; }

.status-box { padding: 60px 0; }
:deep(.el-result__title p) { color: #f8fafc; font-size: 22px; font-weight: bold; }
:deep(.el-result__subtitle p) { color: #94a3b8; }
:deep(.dark-empty .el-empty__description p) { color: #94a3b8; }
</style>

<style>
/* 消息弹窗整体暗黑毛玻璃 */
.glass-msg-box {
  background: rgba(15, 23, 42, 0.95) !important;
  backdrop-filter: blur(25px) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 16px !important;
  box-shadow: 0 10px 40px rgba(0,0,0,0.5) !important;
}

/* 标题和内容文字颜色 */
.glass-msg-box .el-message-box__title {
  color: #f8fafc !important;
  font-weight: bold;
}
.glass-msg-box .el-message-box__content {
  color: #cbd5e1 !important;
}

/* 默认按钮 (取消) */
.glass-msg-box .el-message-box__btns .el-button {
  background: rgba(255,255,255,0.05) !important;
  border: 1px solid rgba(255,255,255,0.2) !important;
  color: #fff !important;
  border-radius: 8px !important;
  transition: all 0.3s;
}
.glass-msg-box .el-message-box__btns .el-button:hover {
  background: rgba(255,255,255,0.1) !important;
  color: #cbd5e1 !important;
}

/* Primary 按钮 */
.glass-msg-box .el-message-box__btns .el-button--primary {
  background: linear-gradient(135deg, #ef4444, #dc2626) !important;
  border: none !important;
  color: white !important;
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.3) !important;
}
.glass-msg-box .el-message-box__btns .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.5) !important;
  color: white !important;
}
</style>