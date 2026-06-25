<template>
  <div class="glass-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="add-product-container content-wrapper">
      <el-card class="glass-card add-card" shadow="never">
        <template #header>
          <div class="card-header">
            <span class="glow-text title">🚀 发布新商品 (数字资产)</span>
            <p class="sub-text">将您的优质商品发布至全站交易网络</p>
          </div>
        </template>

        <el-form :model="form" label-width="100px" class="product-form dark-form" size="large" label-position="left">
          <el-form-item label="商品图片">
            <el-upload
              class="product-uploader"
              action="http://localhost:8080/file/upload"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
            >
              <img v-if="form.imgUrl" :src="form.imgUrl" class="product-img-preview" />
              <div v-else class="upload-placeholder">
                <el-icon class="uploader-icon"><Plus /></el-icon>
                <span class="upload-text">点击上传主图</span>
              </div>
              
              <template #tip>
                <div class="el-upload__tip dark-tip">请上传 .jpg/png 格式图片，建议比例 1:1</div>
              </template>
            </el-upload>
          </el-form-item>

          <el-form-item label="商品名称">
            <el-input v-model="form.name" class="glass-input" placeholder="请输入极具吸引力的商品标题" />
          </el-form-item>

          <el-form-item label="商品分类">
            <el-select v-model="form.category" placeholder="请选择商品所属分类" class="glass-input" popper-class="dark-dropdown" style="width: 100%">
              <el-option label="数码电子 💻" value="数码电子" />
              <el-option label="服装配饰 👕" value="服装配饰" />
              <el-option label="食品生鲜 🍎" value="食品生鲜" />
              <el-option label="美妆护肤 💄" value="美妆护肤" />
              <el-option label="家居百货 🛋️" value="家居百货" />
              <el-option label="其他 📦" value="其他" />
            </el-select>
          </el-form-item>

          <el-form-item label="商品描述">
            <el-input 
              v-model="form.description" 
              type="textarea" 
              rows="4" 
              class="glass-input" 
              placeholder="详细描述商品的规格、成色、特点等信息" 
            />
          </el-form-item>

          <el-row :gutter="30">
            <el-col :span="12">
              <el-form-item label="商品价格">
                <el-input-number v-model="form.price" :precision="2" :step="0.1" :min="0" class="dark-input-number" style="width: 100%" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="库存数量">
                <el-input-number v-model="form.stock" :min="1" class="dark-input-number" style="width: 100%" />
              </el-form-item>
            </el-col>
          </el-row>

          <div class="form-actions">
            <el-button class="glass-btn" @click="$router.back()">取消返回</el-button>
            <el-button type="primary" class="glow-btn submit-btn" @click="submitProduct" :loading="loading">立即发布上架</el-button>
          </div>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const loading = ref(false)
const shopId = ref(null)

const form = ref({
  name: '',
  description: '',
  price: 0,
  stock: 1,
  imgUrl: '', 
  shopId: null,
  category: '' 
})

onMounted(async () => {
  const userStr = localStorage.getItem('mall_user')
  if (!userStr) return router.push('/')
  const user = JSON.parse(userStr)
  
  if (user.role !== 2) {
    ElMessage.error('非商家账号，无法发布商品')
    return router.push('/')
  }
  
  try {
    const res = await axios.get(`http://localhost:8080/shop/my?userId=${user.id}`)
    if (res.data.code === 200 && res.data.data) {
      form.value.shopId = res.data.data.id
    } else {
      ElMessage.warning('请先注册并开通店铺！')
      router.push('/shop/create')
    }
  } catch (e) {
    ElMessage.error('获取店铺信息失败')
  }
})

const beforeUpload = (file) => {
  const isImg = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type)
  if (!isImg) ElMessage.error('仅支持 JPG/PNG 格式图片')
  return isImg
}

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.value.imgUrl = res.data
    ElMessage.success('图片上传成功！')
  }
}

// 发货
const submitProduct = async () => {
  if (!form.value.name || !form.value.imgUrl || !form.value.category) {
    return ElMessage.warning('请填写名称、分类并上传主图')
  }
  
  const userStr = localStorage.getItem('mall_user')
  if (!userStr) {
    ElMessage.error('未获取到身份令牌，请重新登录')
    return router.push('/login')
  }
  const user = JSON.parse(userStr)
  
  loading.value = true
  try {
    const res = await axios.post(`http://localhost:8080/product/add?operatorId=${user.id}`, form.value)
    if (res.data.code === 200) {
      ElMessage.success('商品上架成功！')
      router.push('/shop/my')
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (e) {
    ElMessage.error('发布失败，请检查后端接口')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.glass-page { min-height: calc(100vh - 64px); background: transparent; padding: 40px 0; position: relative; overflow: hidden; color: #fff; }
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 500px; height: 500px; background: #3b82f6; top: 10%; right: 10%; }
.shape2 { width: 600px; height: 600px; background: #8b5cf6; bottom: -100px; left: -100px; }
.add-product-container { width: 800px; margin: 0 auto; position: relative; z-index: 1; }

.glass-card { background: rgba(255, 255, 255, 0.03); backdrop-filter: blur(25px); border: 1px solid rgba(255, 255, 255, 0.08); border-radius: 20px; box-shadow: 0 10px 40px rgba(0,0,0,0.3); }
:deep(.el-card) { background: transparent; border: none; color: #fff; }
:deep(.el-card__header) { border-bottom: 1px solid rgba(255,255,255,0.08); padding: 25px 30px; }
:deep(.el-card__body) { padding: 40px 30px; }

.card-header { display: flex; flex-direction: column; }
.glow-text { font-size: 24px; background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; font-weight: 900; margin-bottom: 5px; }
.sub-text { color: #64748b; font-size: 14px; margin: 0; }

:deep(.el-form-item__label) { color: #cbd5e1; font-weight: bold; font-size: 15px; }

:deep(.glass-input .el-input__wrapper), 
:deep(.glass-input .el-textarea__inner),
:deep(.glass-input .el-select__wrapper),
:deep(.el-select.glass-input .el-input__wrapper) { 
  background: rgba(255,255,255,0.04) !important; 
  box-shadow: none !important; 
  border: 1px solid rgba(255,255,255,0.1) !important; 
  border-radius: 12px; 
  transition: all 0.3s;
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
  border-color: #3b82f6 !important; 
  box-shadow: 0 0 10px rgba(59, 130, 246, 0.2) !important; 
  background: rgba(255,255,255,0.06) !important;
}

/* 数字输入框暗黑化 */
:deep(.dark-input-number .el-input__wrapper) { background: rgba(255,255,255,0.04); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); border-radius: 12px; }
:deep(.dark-input-number .el-input__inner) { color: #fff; font-weight: bold; }
:deep(.dark-input-number .el-input-number__decrease), :deep(.dark-input-number .el-input-number__increase) { background: rgba(255,255,255,0.1); color: #fff; border: none; }
:deep(.dark-input-number .el-input-number__decrease:hover), :deep(.dark-input-number .el-input-number__increase:hover) { color: #60a5fa; }

/* 上传组件高级霓虹特效 */
:deep(.product-uploader .el-upload) { border: 1px dashed rgba(255,255,255,0.2); border-radius: 16px; cursor: pointer; position: relative; overflow: hidden; width: 180px; height: 180px; display: flex; justify-content: center; align-items: center; background: rgba(0,0,0,0.2); transition: all 0.3s ease; }
:deep(.product-uploader .el-upload:hover) { border-color: #3b82f6; box-shadow: 0 0 15px rgba(59,130,246,0.3); background: rgba(59,130,246,0.05); }
.upload-placeholder { display: flex; flex-direction: column; align-items: center; gap: 10px; }
.uploader-icon { font-size: 32px; color: #3b82f6; }
.upload-text { color: #64748b; font-size: 13px; font-weight: bold; }
.product-img-preview { width: 100%; height: 100%; object-fit: cover; }
.dark-tip { color: #64748b; margin-top: 8px; }

/* 底部操作栏 */
.form-actions { margin-top: 40px; padding-top: 25px; border-top: 1px solid rgba(255,255,255,0.08); display: flex; justify-content: flex-end; gap: 20px; }
.submit-btn { padding: 0 40px; font-size: 16px; letter-spacing: 1px; }

.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; border-radius: 12px; font-weight: bold; color: white; box-shadow: 0 4px 15px rgba(59,130,246,0.4); transition: 0.3s; }
.glow-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(59,130,246,0.6); }

.glass-btn { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.2); color: #fff; border-radius: 12px; padding: 0 30px; transition: 0.3s; }
.glass-btn:hover { background: rgba(255,255,255,0.1); color: #60a5fa; border-color: #60a5fa; }
</style>