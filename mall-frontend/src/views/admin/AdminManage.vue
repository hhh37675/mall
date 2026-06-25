<template>
  <div class="glass-page admin-manage-container">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="content-wrapper">
      <div class="page-header">
        <h2 class="glow-text">🌐 全局数据控制台</h2>
        <p class="sub-text">管理全站用户与商品资产</p>
      </div>

      <div class="glass-card">
        <el-tabs v-model="activeTab" class="glass-tabs">
          
          <el-tab-pane label="👤 用户管理" name="users">
            <div class="toolbar">
              <el-input v-model="userKeyword" placeholder="搜索昵称或手机号..." class="glass-input search-input" clearable @clear="loadUsers">
                <template #append><el-button :icon="Search" @click="loadUsers" class="search-btn" /></template>
              </el-input>
            </div>
            
            <el-table :data="userList" class="glass-table" v-loading="loading">
              <el-table-column label="序号" width="80" align="center">
                <template #default="scope">
                  {{ (userPage - 1) * pageSize + scope.$index + 1 }}
                </template>
              </el-table-column>
              <el-table-column label="头像" width="80">
                <template #default="scope">
                  <el-avatar :size="40" :src="scope.row.avatar" class="dark-avatar">
                    {{ scope.row.nickname?.charAt(0) || 'U' }}
                  </el-avatar>
                </template>
              </el-table-column>
              <el-table-column prop="nickname" label="昵称" width="150" />
              <el-table-column prop="phone" label="手机" width="150">
                <template #default="scope"><span class="hl-code">{{ scope.row.phone }}</span></template>
              </el-table-column>
              <el-table-column prop="uid" label="数字UID" width="120" />
              <el-table-column label="身份" width="120">
                <template #default="scope">
                  <el-tag :type="getRoleType(scope.row.role)" effect="dark" class="dark-tag">{{ getRoleName(scope.row.role) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" fixed="right" min-width="150">
                <template #default="scope">
                  <el-button class="text-blue" link @click="openUserEdit(scope.row)">修改</el-button>
                  <el-button class="text-red" link @click="deleteUser(scope.row.id)" :disabled="scope.row.role === 1">封禁/删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination background layout="prev, pager, next" :total="userTotal" :page-size="pageSize" @current-change="onUserPageChange" class="dark-pagination" />
          </el-tab-pane>

          <el-tab-pane label="📦 商品管理" name="products">
            <div class="toolbar">
              <el-input v-model="productKeyword" placeholder="搜索商品名称..." class="glass-input search-input" clearable @clear="loadProducts">
                <template #append><el-button :icon="Search" @click="loadProducts" class="search-btn" /></template>
              </el-input>
            </div>

            <el-table :data="productList" class="glass-table" v-loading="loading">
              <el-table-column label="排序" width="80" align="center">
                <template #default="scope">
                  {{ (productPage - 1) * pageSize + scope.$index + 1 }}
                </template>
              </el-table-column>
              <el-table-column label="主图" width="100">
                <template #default="scope">
                  <el-image :src="scope.row.imgUrl" class="table-img" :preview-src-list="[scope.row.imgUrl]" preview-teleported />
                </template>
              </el-table-column>
              <el-table-column prop="name" label="商品名称" min-width="200" show-overflow-tooltip />
              
              <el-table-column label="所属商家" width="150">
                <template #default="scope">
                  <el-tag size="small" type="info" class="dark-tag">
                    {{ scope.row.shopName || '平台自营' }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="price" label="价格(元)" width="120">
                <template #default="scope"><span class="price-hl">¥ {{ scope.row.price }}</span></template>
              </el-table-column>
              <el-table-column prop="stock" label="库存" width="100" />
              <el-table-column label="操作" fixed="right" min-width="150">
                <template #default="scope">
                  <el-button class="text-blue" link @click="openProductEdit(scope.row)">修改</el-button>
                  <el-button class="text-red" link @click="deleteProduct(scope.row.id)">强制下架</el-button>
                </template>
              </el-table-column>
            </el-table>

            <el-pagination background layout="prev, pager, next" :total="productTotal" :page-size="pageSize" @current-change="onProductPageChange" class="dark-pagination" />
          </el-tab-pane>

        </el-tabs>
      </div>
    </div>

    <el-dialog v-model="userDialogVisible" title="🛡️ 覆写用户资料" width="400px" align-center destroy-on-close class="dark-dialog">
      <el-form :model="editingUser" label-width="80px" label-position="top">
        <el-form-item label="数字昵称">
          <el-input v-model="editingUser.nickname" class="glass-input" />
        </el-form-item>
        <el-form-item label="手机号码">
          <el-input v-model="editingUser.phone" class="glass-input" />
        </el-form-item>
        <el-form-item label="系统权限 (角色)">
          <el-select v-model="editingUser.role" class="glass-input" popper-class="dark-dropdown" style="width: 100%">
            <el-option label="尊贵买家 (0)" :value="0" />
            <el-option label="入驻商家 (2)" :value="2" />
            <el-option label="系统管理员 (1)" :value="1" disabled />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="glass-btn" @click="userDialogVisible = false">取消</el-button>
        <el-button type="primary" class="glow-btn" @click="submitUserEdit">执行覆写</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="productDialogVisible" title="📦 资产信息校准" width="500px" align-center destroy-on-close class="dark-dialog">
      <el-form :model="editingProduct" label-width="80px" label-position="top">
        <el-form-item label="资产名称">
          <el-input v-model="editingProduct.name" class="glass-input" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="价格">
              <el-input-number v-model="editingProduct.price" :precision="2" :step="1" class="dark-input-number" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存">
              <el-input-number v-model="editingProduct.stock" :min="0" class="dark-input-number" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="editingProduct.detail" rows="3" class="glass-input" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="glass-btn" @click="productDialogVisible = false">取消</el-button>
        <el-button type="primary" class="glow-btn" @click="submitProductEdit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

const activeTab = ref('users')
const loading = ref(false)
const pageSize = ref(8)

// --- 用户状态 ---
const userList = ref([])
const userTotal = ref(0)
const userPage = ref(1)
const userKeyword = ref('')
const userDialogVisible = ref(false)
const editingUser = ref({})

// --- 商品状态 ---
const productList = ref([])
const productTotal = ref(0)
const productPage = ref(1)
const productKeyword = ref('')
const productDialogVisible = ref(false)
const editingProduct = ref({})

// --- 工具函数 ---
const getRoleName = (role) => ({ 0: '买家', 1: '中枢(管理员)', 2: '商家' }[role] || '未知')
const getRoleType = (role) => ({ 0: 'info', 1: 'danger', 2: 'warning' }[role] || '')

// ================= 用户操作逻辑 =================
const loadUsers = async () => {
  loading.value = true
  try {
    const res = await axios.get(`http://localhost:8080/admin/system/users?current=${userPage.value}&size=${pageSize.value}&keyword=${userKeyword.value}`)
    if (res.data.code === 200) {
      userList.value = res.data.data.records
      userTotal.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const onUserPageChange = (val) => { 
  userPage.value = val
  loadUsers() 
}

const openUserEdit = (row) => { 
  editingUser.value = { ...row } // 完美的浅拷贝防污染
  userDialogVisible.value = true 
}

const submitUserEdit = async () => {
  try {
    const res = await axios.post('http://localhost:8080/admin/system/user/update', editingUser.value)
    if (res.data.code === 200) {
      ElMessage.success('用户权限覆盖成功')
      userDialogVisible.value = false
      loadUsers()
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (error) {
    ElMessage.error('服务器连接异常')
  }
}

const deleteUser = (id) => {
  ElMessageBox.confirm('数据抹除后无法恢复，且将断开该节点连接。是否继续？', '危险指令确认', { 
    type: 'error',
    confirmButtonText: '执行抹除',
    cancelButtonText: '中止',
    customClass: 'glass-message-box'
  }).then(async () => {
    const res = await axios.post(`http://localhost:8080/admin/system/user/delete/${id}`)
    if (res.data.code === 200) {
      ElMessage.success('节点抹除成功')
      loadUsers()
    } else {
      ElMessage.error(res.data.msg)
    }
  }).catch(() => {})
}

// ================= 商品操作逻辑 =================
const loadProducts = async () => {
  loading.value = true
  try {
    const res = await axios.get(`http://localhost:8080/admin/system/products?current=${productPage.value}&size=${pageSize.value}&keyword=${productKeyword.value}`)
    if (res.data.code === 200) {
      productList.value = res.data.data.records
      productTotal.value = res.data.data.total
    }
  } finally {
    loading.value = false
  }
}

const onProductPageChange = (val) => { 
  productPage.value = val
  loadProducts() 
}

const openProductEdit = (row) => { 
  editingProduct.value = { ...row }
  productDialogVisible.value = true 
}

const submitProductEdit = async () => {
  try {
    const res = await axios.post('http://localhost:8080/admin/system/product/update', editingProduct.value)
    if (res.data.code === 200) {
      ElMessage.success('资产参数修正完毕')
      productDialogVisible.value = false
      loadProducts()
    } else {
      ElMessage.error(res.data.msg)
    }
  } catch (error) {
    ElMessage.error('服务器连接异常')
  }
}

const deleteProduct = (id) => {
  ElMessageBox.confirm('强制下架将断开该资产的全局交易，是否继续？', '警告', { 
    type: 'warning',
    confirmButtonText: '强制执行',
    cancelButtonText: '取消',
    customClass: 'glass-message-box'
  }).then(async () => {
    const res = await axios.post(`http://localhost:8080/admin/system/product/delete/${id}`)
    if (res.data.code === 200) {
      ElMessage.success('资产已从全局网络下架')
      loadProducts()
    } else {
      ElMessage.error(res.data.msg)
    }
  }).catch(() => {})
}

// 监听 Tab 切换，按需加载数据
watch(activeTab, (val) => {
  if (val === 'users' && userList.value.length === 0) loadUsers()
  if (val === 'products' && productList.value.length === 0) loadProducts()
})

onMounted(loadUsers)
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
.shape1 { width: 500px; height: 500px; background: #ec4899; top: -100px; left: -100px; }
.shape2 { width: 600px; height: 600px; background: #3b82f6; bottom: -200px; right: -100px; }

.content-wrapper { position: relative; z-index: 1; width: 1200px; margin: 0 auto; }
.page-header { margin-bottom: 30px; }
.glow-text { font-size: 32px; background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; font-weight: 800; margin-bottom: 8px; margin-top: 0; }
.sub-text { color: #94a3b8; font-size: 15px; margin: 0; }

.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 20px; 
  padding: 30px; 
  min-height: 600px; 
  box-shadow: 0 10px 40px rgba(0,0,0,0.3);
}

/* Tabs 样式优化 */
:deep(.el-tabs__item) { color: #64748b; font-size: 16px; font-weight: bold; transition: 0.3s; }
:deep(.el-tabs__item.is-active) { color: #f8fafc; text-shadow: 0 0 10px rgba(255,255,255,0.3); }
:deep(.el-tabs__item:hover) { color: #cbd5e1; }
:deep(.el-tabs__nav-wrap::after) { background-color: rgba(255,255,255,0.1); }
:deep(.el-tabs__active-bar) { background-color: #3b82f6; box-shadow: 0 0 10px #3b82f6; }

/* 搜索栏暗黑化 */
.toolbar { margin: 25px 0; display: flex; gap: 15px; }
.search-input { width: 350px; }
:deep(.search-input .el-input__wrapper) { background: rgba(255,255,255,0.05); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); border-radius: 12px 0 0 12px; }
:deep(.search-input .el-input__inner) { color: #fff; }
:deep(.search-input .el-input-group__append) { background: rgba(59, 130, 246, 0.2); border: 1px solid rgba(59, 130, 246, 0.3); border-radius: 0 12px 12px 0; border-left: none; }
:deep(.search-btn) { color: #60a5fa !important; border: none !important; }
:deep(.search-btn:hover) { color: #fff !important; }

/* 表格暗黑透明化 */
:deep(.glass-table) { background: transparent !important; color: #f8fafc; margin-top: 10px; }
:deep(.glass-table tr) { background: transparent !important; }
:deep(.glass-table th.el-table__cell) { background: rgba(255,255,255,0.05) !important; color: #cbd5e1; border-bottom: 1px solid rgba(255,255,255,0.1); font-weight: bold; }
:deep(.glass-table td.el-table__cell) { border-bottom: 1px solid rgba(255,255,255,0.05); }
:deep(.glass-table .el-table__row:hover > td) { background-color: rgba(255,255,255,0.03) !important; }
:deep(.glass-table .el-table__empty-block) { background: transparent; }

/* 表格内小元素 */
.dark-avatar { border: 1px solid rgba(255,255,255,0.1); background: #1e293b; color: #cbd5e1; font-weight: bold; }
.hl-code { font-family: monospace; color: #94a3b8; }
.dark-tag { border: none; font-weight: bold; }
.price-hl { color: #10b981; font-weight: 900; font-family: monospace; font-size: 16px; }
.table-img { width: 50px; height: 50px; border-radius: 8px; object-fit: cover; border: 1px solid rgba(255,255,255,0.1); }

/* 操作按钮霓虹色 */
.text-blue { color: #60a5fa !important; font-weight: bold; transition: 0.3s; }
.text-blue:hover { color: #93c5fd !important; text-shadow: 0 0 8px rgba(96,165,250,0.5); }
.text-red { color: #ef4444 !important; font-weight: bold; transition: 0.3s; }
.text-red:hover { color: #f87171 !important; text-shadow: 0 0 8px rgba(239,68,68,0.5); }

/* 分页组件暗黑化 */
.dark-pagination { margin-top: 30px; justify-content: flex-end; }
:deep(.dark-pagination.el-pagination.is-background .el-pager li:not(.is-active)), 
:deep(.dark-pagination.el-pagination.is-background .btn-prev), 
:deep(.dark-pagination.el-pagination.is-background .btn-next) { 
  background-color: rgba(255,255,255,0.05); color: #94a3b8; border: 1px solid rgba(255,255,255,0.1); 
}
:deep(.dark-pagination.el-pagination.is-background .el-pager li.is-active) { background-color: #3b82f6; color: #fff; box-shadow: 0 0 10px rgba(59,130,246,0.5); }

/* --- 弹窗与表单暗黑重构 --- */
:deep(.dark-dialog) { background: rgba(15, 23, 42, 0.95); backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.1); border-radius: 20px; }
:deep(.dark-dialog .el-dialog__title) { color: #fff; font-weight: bold; font-size: 18px; }
:deep(.dark-dialog .el-form-item__label) { color: #cbd5e1; font-weight: bold; }

/* 文本/下拉输入框 */
:deep(.glass-input .el-input__wrapper), 
:deep(.glass-input .el-textarea__inner),
:deep(.glass-input .el-select__wrapper) { /* 👈 新增：针对 el-select 的外壳 */
  background: rgba(255,255,255,0.05); 
  box-shadow: none; 
  border: 1px solid rgba(255,255,255,0.1); 
  border-radius: 8px; 
  transition: 0.3s; 
}

/* 输入框内的文字颜色 */
:deep(.glass-input .el-input__inner),
:deep(.glass-input .el-select__placeholder) { /* 👈 新增：针对 el-select 的文字 */
  color: #fff; 
}

/* 聚焦时的发光效果 */
:deep(.glass-input .el-input__wrapper.is-focus), 
:deep(.glass-input .el-textarea__inner:focus),
:deep(.glass-input .el-select__wrapper.is-focused) { /* 👈 新增：针对 el-select 的聚焦状态 */
  border-color: #3b82f6; 
  box-shadow: 0 0 10px rgba(59, 130, 246, 0.2); 
  background: rgba(255,255,255,0.08); 
}

/* 计数器框 */
:deep(.dark-input-number .el-input__wrapper) { background: rgba(255,255,255,0.05); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); border-radius: 8px; }
:deep(.dark-input-number .el-input__inner) { color: #fff; font-weight: bold; }
:deep(.dark-input-number .el-input-number__decrease), :deep(.dark-input-number .el-input-number__increase) { background: rgba(255,255,255,0.1); color: #fff; border: none; }

/* 底部按钮 */
.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; border-radius: 8px; font-weight: bold; color: white; box-shadow: 0 4px 15px rgba(59,130,246,0.4); padding: 0 25px; transition: 0.3s; }
.glow-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(59,130,246,0.6); color: white;}
.glass-btn { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.2); color: #fff; border-radius: 8px; transition: 0.3s; }
.glass-btn:hover { background: rgba(255,255,255,0.1); color: #60a5fa; border-color: #60a5fa; }
</style>

<style>
/* ---------------- 1. 下拉菜单暗黑化 (对应 dark-dropdown) ---------------- */
.dark-dropdown {
  background: rgba(15, 23, 42, 0.95) !important;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

/* 下拉项文字颜色 */
.dark-dropdown .el-select-dropdown__item {
  color: #cbd5e1;
}

/* 鼠标悬浮时的背景色 */
.dark-dropdown .el-select-dropdown__item.hover,
.dark-dropdown .el-select-dropdown__item:hover {
  background-color: rgba(255, 255, 255, 0.08);
  color: #fff;
}

/* 选中项的样式 */
.dark-dropdown .el-select-dropdown__item.is-selected {
  color: #3b82f6;
  font-weight: bold;
  background-color: transparent;
}

/* 下拉框自带的小箭头变色 */
.dark-dropdown .el-popper__arrow::before {
  background: rgba(15, 23, 42, 0.95) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

/* ---------------- 2. MessageBox 确认框暗黑化---------------- */
.glass-message-box {
  background: rgba(15, 23, 42, 0.95) !important;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 20px !important;
  box-shadow: 0 10px 40px rgba(0,0,0,0.5) !important;
}

/* 标题和内容文字颜色 */
.glass-message-box .el-message-box__title {
  color: #fff !important;
  font-weight: bold;
}
.glass-message-box .el-message-box__content {
  color: #cbd5e1 !important;
}

/* 关闭按钮(右上角X)颜色 */
.glass-message-box .el-message-box__close {
  color: #94a3b8;
}
.glass-message-box .el-message-box__close:hover {
  color: #fff;
}

/* 取消按钮*/
.glass-message-box .el-button {
  background: rgba(255,255,255,0.05);
  border: 1px solid rgba(255,255,255,0.2);
  color: #fff;
  border-radius: 8px;
  transition: 0.3s;
}
.glass-message-box .el-button:hover {
  background: rgba(255,255,255,0.1);
  color: #60a5fa;
  border-color: #60a5fa;
}

/* 确认按钮 */
.glass-message-box .el-button--primary {
  background: linear-gradient(135deg, #3b82f6, #8b5cf6) !important;
  border: none !important;
  color: white !important;
  box-shadow: 0 4px 15px rgba(59,130,246,0.4) !important;
}
.glass-message-box .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(59,130,246,0.6) !important;
}
</style>