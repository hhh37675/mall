<template>
  <div class="register-container">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>
    <div class="bg-shape shape3"></div>

    <div class="glass-card">
      <div class="card-left">
        <div class="brand-info">
          <div class="logo-box">
            <span class="logo-icon">✨</span>
          </div>
          <h2>Join Us</h2>
          <p>开启您的专属电商之旅</p>
          <div class="divider"></div>
          <span class="version">手机号极速注册</span>
        </div>
      </div>
      
      <div class="card-right">
        <div class="form-header">
          <h3 class="form-title">创建新账号</h3>
          <p class="form-subtitle">填写以下信息，只需一分钟即可加入我们</p>
        </div>
        
        <el-form :model="form" class="register-form">
          <el-row :gutter="15">
            <el-col :span="12">
              <el-form-item>
                <el-input v-model="form.phone" placeholder="请输入手机号码 (登录凭证) *" :prefix-icon="Phone" class="custom-input"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item>
                <el-input v-model="form.password" type="password" placeholder="设置登录密码 *" :prefix-icon="Lock" show-password class="custom-input"/>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="15">
            <el-col :span="12">
              <el-form-item>
                <el-input v-model="form.nickname" placeholder="您的昵称 (选填)" :prefix-icon="Postcard" class="custom-input"/>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item>
                <el-input v-model="form.email" placeholder="电子邮箱 (选填)" :prefix-icon="Message" class="custom-input"/>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item class="role-selection">
            <div class="role-label">请选择您的身份：</div>
            <el-radio-group v-model="form.role" class="custom-radio-group">
              <el-radio :label="0" class="custom-radio">🛍️ 我要购物 (买家)</el-radio>
              <el-radio :label="2" class="custom-radio">🏪 我要开店 (商家)</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" class="register-btn" :loading="loading" @click="handleRegister">
              立即注册
            </el-button>
          </el-form-item>
          
          <div class="login-link">
            <span>已有账号？</span>
            <a href="#" class="link" @click.prevent="$router.push('/login')">直接登录</a>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, Message, Phone, Postcard } from '@element-plus/icons-vue' 

const router = useRouter()
const loading = ref(false)

const form = reactive({ 
  phone: '', 
  password: '', 
  nickname: '',
  email: '',
  role: 0 
})

const handleRegister = async () => {
  if (!form.phone || !form.password) {
    return ElMessage.warning('手机号和密码为必填项！')
  }

  loading.value = true
  try {
    const res = await axios.post('http://localhost:8080/user/register', form)
    if (res.data.code === 200) {
      ElMessage.success('注册成功！欢迎加入我们，请登录。')
      router.push('/login')
    } else {
      ElMessage.error(res.data.msg || '注册失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，无法连接到服务器')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-container { height: 100vh; width: 100vw; display: flex; justify-content: center; align-items: center; background: #0f172a; overflow: hidden; position: fixed; top: 0; left: 0; }
.bg-shape { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.6; animation: float 10s infinite alternate; }
.shape1 { width: 400px; height: 400px; background: #3b82f6; top: -100px; left: -100px; }
.shape2 { width: 500px; height: 500px; background: #8b5cf6; bottom: -150px; right: -100px; animation-delay: -5s; }
.shape3 { width: 300px; height: 300px; background: #ec4899; bottom: 20%; left: 20%; animation-duration: 15s; }
@keyframes float { 0% { transform: translateY(0) scale(1); } 100% { transform: translateY(-50px) scale(1.1); } }
.glass-card { display: flex; width: 960px; height: 550px; background: rgba(255, 255, 255, 0.05); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5); z-index: 10; transition: transform 0.3s ease, box-shadow 0.3s ease; }
.glass-card:hover { transform: translateY(-5px); box-shadow: 0 30px 60px -12px rgba(0, 0, 0, 0.6); }
.card-left { flex: 4; background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0) 100%); display: flex; flex-direction: column; justify-content: center; align-items: center; color: #fff; padding: 50px; text-align: center; border-right: 1px solid rgba(255, 255, 255, 0.1); }
.logo-box { width: 90px; height: 90px; background: rgba(255, 255, 255, 0.1); border-radius: 20px; display: flex; justify-content: center; align-items: center; margin-bottom: 30px; backdrop-filter: blur(10px); box-shadow: 0 8px 32px rgba(0,0,0,0.1); }
.logo-icon { font-size: 45px; filter: drop-shadow(0 4px 6px rgba(0,0,0,0.3)); }
.brand-info h2 { font-size: 32px; font-weight: 700; margin-bottom: 12px; letter-spacing: 2px; }
.brand-info p { font-size: 16px; opacity: 0.8; font-weight: 300; letter-spacing: 1px; margin-bottom: 30px; }
.divider { width: 50px; height: 3px; background: #fff; border-radius: 3px; margin: 0 auto 30px auto; opacity: 0.5; }
.version { font-size: 13px; color: rgba(255,255,255,0.5); letter-spacing: 2px; }
.card-right { flex: 6; padding: 50px 60px; background: #ffffff; display: flex; flex-direction: column; justify-content: center; }
.form-title { font-size: 26px; color: #1e293b; margin-bottom: 6px; font-weight: 700; }
.form-subtitle { font-size: 13px; color: #64748b; margin-bottom: 30px; }
:deep(.custom-input .el-input__wrapper) { border-radius: 10px; background-color: #f8fafc; padding: 6px 15px; box-shadow: none; border: 1px solid #e2e8f0; transition: all 0.3s; }
:deep(.custom-input .el-input__wrapper.is-focus) { border-color: #3b82f6; background-color: #fff; box-shadow: 0 0 0 3px rgba(59,130,246,0.1); }
.role-selection { margin-bottom: 25px; }
.role-label { font-size: 14px; color: #475569; margin-bottom: 10px; font-weight: 600; }
.custom-radio-group { display: flex; gap: 15px; width: 100%; }
:deep(.custom-radio) { flex: 1; margin-right: 0; padding: 0 15px; height: 45px; border-radius: 10px; border: 1px solid #e2e8f0; display: flex; align-items: center; transition: all 0.3s; }
:deep(.custom-radio.is-checked) { background: #eff6ff; border-color: #3b82f6; }
:deep(.custom-radio .el-radio__input.is-checked .el-radio__inner) { background-color: #3b82f6; border-color: #3b82f6; }
:deep(.custom-radio .el-radio__label) { color: #475569; font-weight: 500; }
:deep(.custom-radio.is-checked .el-radio__label) { color: #3b82f6; font-weight: bold; }
.register-btn { width: 100%; border-radius: 10px; font-size: 16px; font-weight: bold; letter-spacing: 2px; background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%); border: none; height: 48px; transition: transform 0.2s, box-shadow 0.2s; }
.register-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(139, 92, 246, 0.4); }
.login-link { text-align: center; margin-top: 15px; font-size: 14px; color: #64748b; }
.login-link .link { color: #3b82f6; text-decoration: none; font-weight: bold; margin-left: 5px; transition: color 0.3s; cursor: pointer; }
.login-link .link:hover { color: #2563eb; text-decoration: underline; }
</style>