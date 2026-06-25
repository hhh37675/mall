<template>
  <div class="glass-page address-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="main-content">
      <el-card shadow="never" class="glass-card card-box">
        <template #header>
          <div class="header-row">
            <h3 class="glow-text">📍 收货地址管理</h3>
            <el-button type="primary" class="glow-btn-small" icon="Plus" @click="openDialog({})">新增地址</el-button>
          </div>
        </template>

        <el-table :data="addressList" class="glass-table" empty-text="暂无地址，快去添加一个吧">
          <el-table-column prop="name" label="收货人" width="120" />
          <el-table-column prop="phone" label="手机号" width="150" />
          <el-table-column prop="detail" label="详细地址" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button link class="text-blue" icon="Edit" @click="openDialog(scope.row)">编辑</el-button>
              <el-button link class="text-red" icon="Delete" @click="handleDelete(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>

    <el-dialog v-model="dialogVisible" :title="form.id ? '✏️ 编辑地址' : '➕ 新增地址'" width="500px" class="dark-dialog" align-center>
      <el-form :model="form" label-width="80px">
        <el-form-item label="收货人">
          <el-input v-model="form.name" class="glass-input" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" class="glass-input" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="详细地址">
          <el-input v-model="form.detail" type="textarea" class="glass-input" placeholder="例如：XX小区5号楼101" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button class="glass-btn" @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" class="glow-btn" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'

const addressList = ref([])
const dialogVisible = ref(false)
const form = reactive({})

// 加载地址
const loadAddress = () => {
  const user = JSON.parse(localStorage.getItem('mall_user'))
  if (!user) return
  axios.get('http://localhost:8080/address/list', { params: { userId: user.id } })
    .then(res => {
      if (res.data.code === 200) {
        addressList.value = res.data.data
      }
    })
}

// 打开弹窗
const openDialog = (row) => {
  Object.assign(form, row) // 回显数据
  if (!row.id) {
    // 如果是新增，清空数据 (但保留 userId)
    form.id = null
    form.name = ''
    form.phone = ''
    form.detail = ''
  }
  dialogVisible.value = true
}

// 保存
const handleSave = () => {
  if (!form.name || !form.phone || !form.detail) {
    return ElMessage.warning('请填写完整信息')
  }
  
  const user = JSON.parse(localStorage.getItem('mall_user'))
  form.userId = user.id

  axios.post('http://localhost:8080/address/save', form).then(res => {
    if (res.data.code === 200) {
      ElMessage.success('保存成功')
      dialogVisible.value = false
      loadAddress()
    } else {
      ElMessage.error(res.data.msg)
    }
  })
}

// 删除
const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该地址吗？', '提示', { type: 'warning' }).then(() => {
    axios.get('http://localhost:8080/address/delete', { params: { id } }).then(res => {
      if (res.data.code === 200) {
        ElMessage.success('删除成功')
        loadAddress()
      }
    })
  })
}

onMounted(() => loadAddress())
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
.shape1 { width: 500px; height: 500px; background: #10b981; top: 10%; left: -100px; }
.shape2 { width: 600px; height: 600px; background: #3b82f6; bottom: -100px; right: -100px; }

.main-content { width: 1000px; margin: 0 auto; position: relative; z-index: 1; }

.header-row { display: flex; justify-content: space-between; align-items: center; }
.glow-text { font-size: 24px; background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; font-weight: 800; margin: 0; }

/* 玻璃态卡片 */
.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 20px; 
  box-shadow: 0 10px 30px rgba(0,0,0,0.2); 
}
:deep(.el-card__header) { border-bottom: 1px solid rgba(255,255,255,0.08); }
:deep(.el-card) { background: transparent; border: none; color: #fff; }

/* 表格透明化 */
:deep(.glass-table) { background: transparent !important; color: #f8fafc; }
:deep(.glass-table tr) { background: transparent !important; }
:deep(.glass-table th.el-table__cell) { background: rgba(255,255,255,0.05) !important; color: #cbd5e1; border-bottom: 1px solid rgba(255,255,255,0.1); }
:deep(.glass-table td.el-table__cell) { border-bottom: 1px solid rgba(255,255,255,0.05); }
:deep(.glass-table .el-table__row:hover > td) { background-color: rgba(255,255,255,0.02) !important; }
:deep(.glass-table .el-table__empty-text) { color: #94a3b8; }

/* 操作按钮霓虹色 */
.text-blue { color: #60a5fa !important; font-weight: bold; }
.text-blue:hover { color: #93c5fd !important; text-shadow: 0 0 8px rgba(96,165,250,0.5); }
.text-red { color: #ef4444 !important; font-weight: bold; }
.text-red:hover { color: #f87171 !important; text-shadow: 0 0 8px rgba(239,68,68,0.5); }

/* 按钮样式 */
.glow-btn-small { background: linear-gradient(135deg, #10b981, #059669); border: none; font-weight: bold; color: white; box-shadow: 0 4px 15px rgba(16, 185, 129, 0.4); border-radius: 8px; }
.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; padding: 0 30px; border-radius: 12px; font-weight: bold; color: white; box-shadow: 0 4px 15px rgba(59,130,246,0.4); }
.glass-btn { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.2); color: #fff; border-radius: 12px; }
.glass-btn:hover { background: rgba(255,255,255,0.1); color: #60a5fa; border-color: #60a5fa; }

/* --- 弹窗与输入框样式深度覆盖 --- */
:deep(.dark-dialog) { background: rgba(15, 23, 42, 0.95); backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.1); border-radius: 20px; }
:deep(.dark-dialog .el-dialog__title) { color: #fff; font-weight: bold; }
:deep(.el-form-item__label) { color: #cbd5e1; }
:deep(.glass-input .el-input__wrapper), :deep(.glass-input .el-textarea__inner) { background: rgba(255,255,255,0.05); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); color: #fff; border-radius: 8px; }
:deep(.glass-input .el-input__inner) { color: #fff; }
</style>