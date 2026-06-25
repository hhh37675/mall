<template>
  <div class="glass-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="profile-container">
      <el-card class="glass-card profile-card" shadow="never">
        <div class="profile-banner">
          <div class="banner-overlay"></div>
          <h2 class="banner-title"><el-icon><UserFilled /></el-icon> 账号设置中心</h2>
        </div>

        <div class="profile-layout">
          <div class="avatar-section">
            <div class="avatar-wrapper">
              <el-avatar :size="130" :src="form.avatar || defaultAvatar" class="user-avatar">
                {{ form.nickname ? form.nickname.charAt(0) : 'U' }}
              </el-avatar>
              <el-upload
                class="avatar-uploader"
                action="http://localhost:8080/file/upload"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
              >
                <div class="camera-btn"><el-icon><Camera /></el-icon></div>
              </el-upload>
            </div>
            <div class="role-tag">{{ getRoleName(form.role) }}</div>
            <div class="uid-display">
              <span class="uid-label">数字身份 UID</span>
              <div class="uid-box">
                <span class="uid-text">{{ form.uid || '未分配' }}</span>
                <el-icon class="copy-icon" @click="copyUid"><CopyDocument /></el-icon>
              </div>
            </div>
          </div>

          <div class="form-section">
            <div class="section-title">基础资料</div>
            <el-form :model="form" label-width="90px" label-position="left" size="large">
              <el-form-item label="用户昵称">
                <el-input v-model="form.nickname" placeholder="设置一个好听的名字" class="glass-input" />
              </el-form-item>
              <el-form-item label="电子邮箱">
                <el-input v-model="form.email" placeholder="绑定邮箱接收通知" class="glass-input">
                  <template #prefix><el-icon><Message /></el-icon></template>
                </el-input>
              </el-form-item>

              <div class="section-title" style="margin-top: 40px;">账户资产</div>
              <div class="security-card balance-card">
                <div class="sec-left">
                  <el-icon class="shield-icon" style="color: #10b981;"><Wallet /></el-icon>
                  <div class="sec-info">
                    <div class="sec-title">商城余额</div>
                    <div class="sec-desc">当前可用：<span class="balance-text">￥{{ form.balance || '0.00' }}</span></div>
                  </div>
                </div>
                <div class="balance-actions">
                  <el-button plain size="small" class="glass-btn-primary" @click="showRechargeDialog = true">充 值</el-button>
                  <el-button plain size="small" class="glass-btn-danger" @click="showWithdrawDialog = true">提 现</el-button>
                </div>
              </div>

              <div class="section-title" style="margin-top: 40px;">安全凭证</div>
              
              <div class="security-card">
                <div class="sec-left">
                  <el-icon class="shield-icon"><Phone /></el-icon>
                  <div class="sec-info">
                    <div class="sec-title">安全登录手机</div>
                    <div class="sec-desc">当前绑定：<span class="hl-text">{{ maskPhone(form.phone) }}</span></div>
                  </div>
                </div>
                <el-button plain size="small" class="glass-btn-small" @click="showPhoneDialog = true">修改手机</el-button>
              </div>

              <div class="security-card">
                <div class="sec-left">
                  <el-icon class="shield-icon" style="color: #f59e0b;"><Lock /></el-icon>
                  <div class="sec-info">
                    <div class="sec-title">登录密码</div>
                    <div class="sec-desc">建议定期更换密码以保障账号安全</div>
                  </div>
                </div>
                <el-button plain size="small" class="glass-btn-warning" @click="showPassDialog = true">重置密码</el-button>
              </div>

              <div class="action-bar">
                <el-button type="primary" class="save-btn" :loading="loading" @click="saveProfile">保存资料修改</el-button>
              </div>
            </el-form>
          </div>
        </div>
      </el-card>

      <el-dialog v-model="showRechargeDialog" title="余额充值" width="400px" align-center class="dark-dialog" destroy-on-close>
        <el-form label-position="top">
          <el-form-item label="充值金额 (元)">
            <el-input v-model="rechargeAmount" type="number" class="glass-input" placeholder="请输入充值金额" />
          </el-form-item>
          <p class="tip-text" style="color:#60a5fa;">* 将通过支付宝安全收银台进行支付</p>
        </el-form>
        <template #footer>
          <el-button class="glass-btn" @click="showRechargeDialog = false">取消</el-button>
          <el-button type="primary" class="glow-btn" :loading="payLoading" @click="handleRecharge">前往支付宝</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showWithdrawDialog" title="余额提现" width="400px" align-center class="dark-dialog" destroy-on-close>
        <el-form label-position="top">
          <el-form-item label="提现金额 (元)">
            <el-input v-model="withdrawAmount" type="number" class="glass-input" placeholder="请输入提现金额" />
          </el-form-item>
          <el-form-item label="支付宝账号">
            <el-input v-model="alipayAccount" class="glass-input" placeholder="手机号或邮箱(沙箱买家账号)" />
          </el-form-item>
          <el-form-item label="真实姓名">
  <el-input v-model="realName" class="glass-input" placeholder="请输入支付宝实名姓名" />
</el-form-item>
        </el-form>
        <template #footer>
          <el-button class="glass-btn" @click="showWithdrawDialog = false">取消</el-button>
          <el-button type="primary" class="glow-btn" :loading="payLoading" @click="handleWithdraw">确认提现</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showPhoneDialog" title="修改登录手机号" width="400px" align-center class="dark-dialog" destroy-on-close>
        <el-form label-position="top">
          <el-form-item label="新手机号码">
            <el-input v-model="newPhone" class="glass-input" placeholder="请输入新的11位手机号" maxlength="11" />
          </el-form-item>
          <p class="tip-text">注意：修改后请使用新手机号登录</p>
        </el-form>
        <template #footer>
          <el-button class="glass-btn" @click="showPhoneDialog = false">取消</el-button>
          <el-button type="primary" class="glow-btn" @click="handleUpdatePhone">确认修改</el-button>
        </template>
      </el-dialog>

      <el-dialog v-model="showPassDialog" title="重置登录密码" width="400px" align-center class="dark-dialog" destroy-on-close>
        <el-form label-position="top">
          <el-form-item label="旧密码">
            <el-input v-model="passForm.oldPassword" type="password" show-password class="glass-input" placeholder="输入当前使用的密码" />
          </el-form-item>
          <el-form-item label="新密码">
            <el-input v-model="passForm.newPassword" type="password" show-password class="glass-input" placeholder="设置6-18位新密码" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button class="glass-btn" @click="showPassDialog = false">取消</el-button>
          <el-button type="primary" class="glow-btn" @click="handleUpdatePass">提交修改</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
// 钱包图标
import { UserFilled, CopyDocument, Camera, Lock, Message, Phone, Wallet } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const loading = ref(false)
const payLoading = ref(false)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 基础表单
const form = ref({ id: '', uid: '', nickname: '', phone: '', email: '', avatar: '', role: 0, balance: 0.00 })

// 资产相关
const showRechargeDialog = ref(false)
const showWithdrawDialog = ref(false)
const rechargeAmount = ref('')
const withdrawAmount = ref('')
const alipayAccount = ref('')

// 修改手机号/密码相关
const showPhoneDialog = ref(false)
const newPhone = ref('')
const showPassDialog = ref(false)
const passForm = reactive({ oldPassword: '', newPassword: '' })

const realName = ref('沙箱环境'); // 沙箱测试默认为“沙箱环境”

// 获取最新用户信息 (刷新余额等)
const fetchUserInfo = async () => {
  const str = localStorage.getItem('mall_user')
  if (str) {
    const localUser = JSON.parse(str)
    form.value = localUser // 先用本地数据垫底展示
    try {
      // 从后端获取最新信息（如果有单独获取信息的接口可以替换）
      // 这里为了简便，假设你后端登录返回的数据包含最新余额
      // 如果你后端还没有 /user/info 接口，你可以暂时省略这里的重新拉取
      const res = await axios.get(`http://localhost:8080/user/info?id=${localUser.id}`)
      if (res.data.code === 200) {
        form.value = res.data.data
        localStorage.setItem('mall_user', JSON.stringify(form.value))
      }
    } catch (e) {
      console.log('拉取最新用户信息失败，使用本地缓存')
    }
  }
}

onMounted(() => {
  fetchUserInfo()
})

const getRoleName = (role) => {
  const roles = { 0: '尊贵买家', 1: '系统管理员', 2: '入驻商家' }
  return roles[role] || '注册用户'
}

const maskPhone = (p) => p ? String(p).replace(/(\d{3})\d{4}(\d{4})/, '$1****$2') : '未绑定'

const copyUid = () => {
  navigator.clipboard.writeText(form.value.uid)
  ElMessage.success('UID已复制')
}

// 发起充值
const handleRecharge = async () => {
  if (!rechargeAmount.value || rechargeAmount.value <= 0) return ElMessage.warning('请输入正确的充值金额')
  
  payLoading.value = true
  try {
    const res = await axios.post(`http://localhost:8080/alipay/recharge`, null, {
      params: { userId: form.value.id, amount: rechargeAmount.value }
    })
    
    if (res.data.code === 200) {
      const formHtml = res.data.data
      const div = document.createElement('div')
      div.innerHTML = formHtml
      document.body.appendChild(div)
      document.forms[0].submit()
    } else {
      ElMessage.error(res.data.msg || '充值请求失败')
    }
  } catch (error) {
    ElMessage.error('系统异常')
  } finally {
    payLoading.value = false
  }
}

// 发起提现
const handleWithdraw = async () => {
  if (!withdrawAmount.value || withdrawAmount.value <= 0) return ElMessage.warning('请输入提现金额')
  if (withdrawAmount.value > form.value.balance) return ElMessage.error('余额不足！')
  if (!alipayAccount.value) return ElMessage.warning('请输入支付宝账号')

  payLoading.value = true
  try {
    const res = await axios.post(`http://localhost:8080/alipay/withdraw`, null, {
  params: { 
    userId: form.value.id, 
    amount: withdrawAmount.value, 
    alipayAccount: alipayAccount.value,
    name: realName.value // 🔥 传给后端
  }
})
    
    if (res.data.code === 200) {
      ElMessage.success('提现成功，资金已转入支付宝！')
      showWithdrawDialog.value = false
      // 提现成功后手动扣减前端余额显示，并更新缓存
      form.value.balance = (form.value.balance - withdrawAmount.value).toFixed(2)
      localStorage.setItem('mall_user', JSON.stringify(form.value))
    } else {
      ElMessage.error('提现失败：' + res.data.msg)
    }
  } catch (error) {
    ElMessage.error('提现异常')
  } finally {
    payLoading.value = false
  }
}

// 修改手机号逻辑
const handleUpdatePhone = async () => {
  if (!/^1[3-9]\d{9}$/.test(newPhone.value)) return ElMessage.error('手机号格式不正确')
  loading.value = true
  try {
    const res = await axios.post('http://localhost:8080/user/update', { id: form.value.id, phone: newPhone.value })
    if (res.data.code === 200) {
      ElMessage.success('手机号修改成功！请重新登录')
      localStorage.removeItem('mall_user')
      location.href = '/login'
    } else ElMessage.error(res.data.msg)
  } finally { loading.value = false }
}

// 修改密码逻辑
const handleUpdatePass = async () => {
  if (!passForm.oldPassword || !passForm.newPassword) return ElMessage.warning('请填写完整')
  try {
    const res = await axios.post('http://localhost:8080/user/updatePassword', { id: form.value.id, oldPassword: passForm.oldPassword, newPassword: passForm.newPassword })
    if (res.data.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      localStorage.removeItem('mall_user')
      location.href = '/login'
    } else ElMessage.error(res.data.msg)
  } catch (e) { ElMessage.error('服务器错误') }
}

const saveProfile = async () => {
  loading.value = true
  try {
    const res = await axios.post('http://localhost:8080/user/update', form.value)
    if (res.data.code === 200) {
      ElMessage.success('资料保存成功')
      localStorage.setItem('mall_user', JSON.stringify(res.data.data))
    }
  } finally { loading.value = false }
}

const handleAvatarSuccess = (res) => { if (res.code === 200) form.value.avatar = res.data }
const beforeAvatarUpload = (f) => ['image/jpeg', 'image/png'].includes(f.type)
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
.shape1 { width: 500px; height: 500px; background: #3b82f6; top: -100px; left: -100px; }
.shape2 { width: 600px; height: 600px; background: #8b5cf6; bottom: -100px; right: -100px; }

.profile-container { width: 1000px; margin: 0 auto; position: relative; z-index: 1; }

/* 玻璃态卡片 */
.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 20px; 
  box-shadow: 0 10px 40px rgba(0,0,0,0.3); 
  overflow: hidden; 
  padding: 0; 
}
:deep(.el-card) { background: transparent; border: none; color: #fff; }
:deep(.el-card__body) { padding: 0; }

/* 顶部Banner */
.profile-banner { height: 160px; background: linear-gradient(120deg, rgba(59,130,246,0.2) 0%, rgba(139,92,246,0.2) 100%); position: relative; display: flex; align-items: flex-end; padding: 0 40px 20px 40px; border-bottom: 1px solid rgba(255,255,255,0.05); }
.banner-overlay { position: absolute; top: 0; left: 0; right: 0; bottom: 0; background: url('https://www.transparenttextures.com/patterns/cubes.png'); opacity: 0.05; }
.banner-title { color: #f8fafc; font-size: 26px; z-index: 1; text-shadow: 0 2px 10px rgba(0,0,0,0.5); display: flex; align-items: center; gap: 10px; margin: 0; }

/* 布局与头像区 */
.profile-layout { display: flex; padding: 40px; background: transparent; }
.avatar-section { width: 260px; display: flex; flex-direction: column; align-items: center; border-right: 1px dashed rgba(255,255,255,0.1); padding-right: 40px; margin-top: -80px; z-index: 2; }

.avatar-wrapper { position: relative; margin-bottom: 20px; padding: 6px; background: rgba(255,255,255,0.05); border-radius: 50%; box-shadow: 0 8px 24px rgba(0,0,0,0.3); border: 1px solid rgba(255,255,255,0.1); }
.user-avatar { border: 2px solid rgba(255,255,255,0.2); background: #1e293b; color: #fff; }
.camera-btn { position: absolute; bottom: 5px; right: 5px; width: 36px; height: 36px; background: linear-gradient(135deg, #3b82f6, #8b5cf6); border-radius: 50%; color: #fff; display: flex; justify-content: center; align-items: center; cursor: pointer; border: 2px solid #0f172a; transition: transform 0.2s; box-shadow: 0 0 10px rgba(59,130,246,0.5); }
.camera-btn:hover { transform: scale(1.1); }

.role-tag { background: rgba(255,255,255,0.05); color: #cbd5e1; padding: 6px 20px; border-radius: 20px; font-size: 13px; font-weight: bold; border: 1px solid rgba(255,255,255,0.1); margin-bottom: 30px; letter-spacing: 1px; }

.uid-display { width: 100%; }
.uid-label { color: #94a3b8; font-size: 12px; margin-bottom: 8px; display: block; }
.uid-box { display: flex; justify-content: space-between; align-items: center; background: rgba(0,0,0,0.2); padding: 12px 16px; border-radius: 12px; border: 1px solid rgba(255,255,255,0.05); }
.uid-text { font-family: monospace; font-size: 16px; font-weight: bold; color: #60a5fa; }
.copy-icon { cursor: pointer; color: #94a3b8; transition: 0.3s; }
.copy-icon:hover { color: #fff; }

/* 右侧表单区 */
.form-section { flex: 1; padding-left: 50px; }
.section-title { font-size: 18px; font-weight: bold; color: #f8fafc; margin-bottom: 20px; display: flex; align-items: center; gap: 8px; }
.section-title::before { content: ''; width: 4px; height: 18px; background: #3b82f6; border-radius: 2px; }

/* 输入框暗黑化 */
:deep(.el-form-item__label) { color: #cbd5e1; font-weight: bold; }
:deep(.glass-input .el-input__wrapper) { background: rgba(255,255,255,0.03); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); border-radius: 10px; }
:deep(.glass-input .el-input__inner) { color: #fff; }
:deep(.glass-input .el-input__wrapper.is-focus) { border-color: #3b82f6; box-shadow: 0 0 10px rgba(59,130,246,0.2); }

/* 安全凭证/资产卡片 */
.security-card { display: flex; justify-content: space-between; align-items: center; background: rgba(0,0,0,0.2); padding: 15px 20px; border-radius: 12px; border: 1px solid rgba(255,255,255,0.05); margin-bottom: 15px; transition: 0.3s; }
.security-card:hover { border-color: rgba(255,255,255,0.15); background: rgba(255,255,255,0.03); }
.sec-left { display: flex; align-items: center; gap: 15px; }
.shield-icon { font-size: 24px; color: #3b82f6; }
.sec-title { font-size: 15px; font-weight: bold; color: #f8fafc; }
.sec-desc { font-size: 12px; color: #94a3b8; margin-top: 4px;}
.hl-text { color: #10b981; font-family: monospace; font-size: 13px; }
.balance-text { color: #10b981; font-size: 16px; font-weight: bold; font-family: monospace; }
.balance-actions { display: flex; gap: 10px; }

/* 按钮重置 */
.action-bar { border-top: 1px solid rgba(255,255,255,0.05); padding-top: 25px; margin-top: 20px; }
.save-btn { width: 100%; height: 45px; border-radius: 12px; font-weight: bold; background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; box-shadow: 0 4px 15px rgba(59,130,246,0.3); transition: 0.3s; color: #fff; }
.save-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(59,130,246,0.5); }

.glass-btn-small { background: rgba(59,130,246,0.1); border: 1px solid rgba(59,130,246,0.3) !important; color: #60a5fa !important; border-radius: 8px; transition: 0.3s; }
.glass-btn-small:hover { background: rgba(59,130,246,0.2); color: #93c5fd !important; }

.glass-btn-warning { background: rgba(245,158,11,0.1); border: 1px solid rgba(245,158,11,0.3) !important; color: #fbbf24 !important; border-radius: 8px; transition: 0.3s; }
.glass-btn-warning:hover { background: rgba(245,158,11,0.2); color: #fcd34d !important; }

.glass-btn-primary { background: rgba(16,185,129,0.1); border: 1px solid rgba(16,185,129,0.3) !important; color: #34d399 !important; border-radius: 8px; transition: 0.3s; }
.glass-btn-primary:hover { background: rgba(16,185,129,0.2); color: #6ee7b7 !important; }

.glass-btn-danger { background: rgba(239,68,68,0.1); border: 1px solid rgba(239,68,68,0.3) !important; color: #f87171 !important; border-radius: 8px; transition: 0.3s; }
.glass-btn-danger:hover { background: rgba(239,68,68,0.2); color: #fca5a5 !important; }

/* 弹窗暗黑样式 */
:deep(.dark-dialog) { background: rgba(15, 23, 42, 0.95); backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.1); border-radius: 20px; }
:deep(.dark-dialog .el-dialog__title) { color: #fff; font-weight: bold; }
.tip-text { font-size: 12px; color: #ef4444; margin-top: 10px; }

.glass-btn { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.2); color: #fff; border-radius: 8px; transition: 0.3s; }
.glass-btn:hover { background: rgba(255,255,255,0.1); color: #60a5fa; border-color: #60a5fa; }
.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; border-radius: 8px; font-weight: bold; color: white; box-shadow: 0 4px 15px rgba(59,130,246,0.4); }
</style>