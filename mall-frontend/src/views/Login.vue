  <template>
    <div class="login-container">
      <div class="bg-shape shape1"></div>
      <div class="bg-shape shape2"></div>
      <div class="bg-shape shape3"></div>

      <div class="glass-card">
        <div class="card-left">
          <div class="brand-info">
            <div class="logo-box">
              <span class="logo-icon">🛍️</span>
            </div>
            <h2>Welcome Back</h2>
            <p>毕业设计在线商城系统</p>
            <div class="divider"></div>
            <span class="version">  登录</span>
          </div>
        </div>
        
        <div class="card-right">
          <div class="form-header">
            <h3 class="form-title">手机号登录</h3>
            <p class="form-subtitle">请输入您的用户名、手机号或邮箱</p>
          </div>
          
          <el-form :model="loginForm" class="login-form">
            <el-form-item>
              <el-input 
                v-model="loginForm.username" 
                placeholder="用户名 / 手机号 / 邮箱" 
                :prefix-icon="Phone"
                size="large"
                class="custom-input"
              />
            </el-form-item>
            
            <el-form-item>
              <el-input 
                v-model="loginForm.password" 
                type="password" 
                placeholder="请输入密码" 
                :prefix-icon="Lock"
                show-password
                size="large"
                class="custom-input"
                @keyup.enter="handleLogin"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin" size="large">
                立 即 登 录
              </el-button>
            </el-form-item>
            
            <div class="register-link">
              <span>还没有账号？</span>
              <a href="#" class="link" @click.prevent="$router.push('/register')">去注册</a>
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
  import { Lock, User } from '@element-plus/icons-vue' 

  const router = useRouter()
  const loading = ref(false)
  const loginForm = reactive({ username: '', password: '' })

  const handleLogin = () => {
    if (!loginForm.username || !loginForm.password) {
      return ElMessage.warning('请输入完整的账号和密码')
    }

    loading.value = true
    axios.post('http://localhost:8080/user/login', loginForm)
      .then(res => {
        if (res.data.code === 200) {
          localStorage.setItem('mall_user', JSON.stringify(res.data.data))

          const expireTime = new Date().getTime() + 7 * 24 * 60 * 60 * 1000
          localStorage.setItem('mall_user_expire', expireTime)
          
          ElMessage.success(`登录成功！欢迎回来，${res.data.data.nickname}`)
          
          setTimeout(() => {
            window.location.href = '/'
          }, 500)
        } else {
          ElMessage.error(res.data.msg)
        }
      })
      .catch(() => {
        ElMessage.error('连接服务器失败，请检查后端')
      })
      .finally(() => {
        loading.value = false
      })
  }
  </script>

  <style scoped>
  .login-container { height: 100vh; width: 100vw; display: flex; justify-content: center; align-items: center; background: #0f172a; overflow: hidden; position: fixed; top: 0; left: 0; }
  .bg-shape { position: absolute; border-radius: 50%; filter: blur(80px); opacity: 0.6; animation: float 10s infinite alternate; }
  .shape1 { width: 400px; height: 400px; background: #3b82f6; top: -100px; left: -100px; }
  .shape2 { width: 500px; height: 500px; background: #8b5cf6; bottom: -150px; right: -100px; animation-delay: -5s; }
  .shape3 { width: 300px; height: 300px; background: #ec4899; bottom: 20%; left: 20%; animation-duration: 15s; }
  @keyframes float { 0% { transform: translateY(0) scale(1); } 100% { transform: translateY(-50px) scale(1.1); } }
  .glass-card { display: flex; width: 900px; height: 500px; background: rgba(255, 255, 255, 0.05); backdrop-filter: blur(20px); -webkit-backdrop-filter: blur(20px); border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5); overflow: hidden; z-index: 10; transform: translateY(0); transition: transform 0.3s ease, box-shadow 0.3s ease; }
  .glass-card:hover { transform: translateY(-5px); box-shadow: 0 30px 60px -12px rgba(0, 0, 0, 0.6); }
  .card-left { flex: 1; background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0) 100%); display: flex; flex-direction: column; justify-content: center; align-items: center; color: #fff; padding: 50px; text-align: center; border-right: 1px solid rgba(255, 255, 255, 0.1); }
  .logo-box { width: 90px; height: 90px; background: rgba(255, 255, 255, 0.1); border-radius: 20px; display: flex; justify-content: center; align-items: center; margin-bottom: 30px; backdrop-filter: blur(10px); box-shadow: 0 8px 32px rgba(0,0,0,0.1); }
  .logo-icon { font-size: 45px; filter: drop-shadow(0 4px 6px rgba(0,0,0,0.3)); }
  .brand-info h2 { font-size: 32px; font-weight: 700; margin-bottom: 12px; letter-spacing: 2px; }
  .brand-info p { font-size: 16px; opacity: 0.8; font-weight: 300; letter-spacing: 1px; margin-bottom: 30px; }
  .divider { width: 50px; height: 3px; background: #fff; border-radius: 3px; margin: 0 auto 30px auto; opacity: 0.5; }
  .version { font-size: 13px; color: rgba(255,255,255,0.5); letter-spacing: 2px; }
  .card-right { flex: 1; padding: 60px; background: #ffffff; display: flex; flex-direction: column; justify-content: center; }
  .form-title { font-size: 28px; color: #1e293b; margin-bottom: 8px; font-weight: 700; }
  .form-subtitle { font-size: 14px; color: #64748b; margin-bottom: 40px; }
  .login-form { width: 100%; }
  :deep(.custom-input .el-input__wrapper) { border-radius: 12px; box-shadow: 0 2px 10px rgba(0,0,0,0.02); background-color: #f8fafc; padding: 4px 15px; transition: all 0.3s ease; }
  :deep(.custom-input .el-input__wrapper.is-focus) { box-shadow: 0 0 0 2px #3b82f640; background-color: #fff; }
  .login-btn { width: 100%; border-radius: 12px; font-size: 16px; font-weight: bold; letter-spacing: 2px; background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%); border: none; height: 50px; margin-top: 10px; transition: transform 0.2s, box-shadow 0.2s; }
  .login-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 20px rgba(139, 92, 246, 0.4); }
  .register-link { text-align: center; margin-top: 25px; font-size: 14px; color: #64748b; }
  .register-link .link { color: #3b82f6; text-decoration: none; font-weight: bold; margin-left: 5px; transition: color 0.3s; cursor: pointer; }
  .register-link .link:hover { color: #2563eb; text-decoration: underline; }
  </style>