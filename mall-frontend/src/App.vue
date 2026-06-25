<template>
  <div class="app-wrapper">
    <div class="global-dark-bg"></div>

    <div class="navbar">
      <div class="nav-content">
        <div class="logo" @click="$router.push('/')">
          <span class="logo-icon">🛍️</span>
          <span class="logo-text">在线商城</span>
        </div>

        <div class="search-box">
          <el-input 
            v-model="searchKeyword" 
            placeholder="搜索..." 
            class="dark-search-input"
            @keyup.enter="handleSearch"
            clearable
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>

        <div class="menu-items">
          <div class="menu-item" @click="$router.push('/')" :class="{ active: $route.path === '/' }">
            首页
          </div>

          <div class="menu-item" v-if="checkRole(0)" @click="$router.push('/cart')" :class="{ active: $route.path === '/cart' }">
            购物车
          </div>

          <template v-if="checkRole(2)">
            <div class="menu-item" @click="$router.push('/merchant/dashboard')" :class="{ active: $route.path === '/merchant/dashboard' }">
               商家工作台
            </div>
            <div class="menu-item" @click="$router.push('/shop/my')" :class="{ active: $route.path === '/shop/my' }">
               我的店铺
            </div>
            <div class="menu-item" @click="$router.push('/product/add')" :class="{ active: $route.path === '/product/add' }">
               发布商品
            </div>
            <div class="menu-item" @click="$router.push('/shop/create')" :class="{ active: $route.path === '/shop/create' }">
               注册新店
            </div>
          </template>

          <template v-if="checkRole(1)">
            <div class="menu-item" @click="$router.push('/admin/dashboard')" :class="{ active: $route.path === '/admin/dashboard' }">
               数据大屏
            </div>
            <div class="menu-item" @click="$router.push('/admin/shop-audit')" :class="{ active: $route.path === '/admin/shop-audit' }">
               店铺审核
            </div>
            <div class="menu-item" @click="$router.push('/admin/manage')" :class="{ active: $route.path === '/admin/manage' }">
               全局管理
            </div>
          </template>
        </div>

        <div class="user-actions">
          <el-button v-if="!currentUser" type="primary" round class="glow-btn" @click="$router.push('/login')">
            登录 / 注册
          </el-button>
          
          <el-dropdown v-else popper-class="dark-dropdown">
            <div class="user-info">
              <el-avatar size="small" :src="currentUser.avatar" :style="{ backgroundColor: '#3b82f6' }">
                {{ (!currentUser.avatar && currentUser.nickname) ? currentUser.nickname.charAt(0) : 'U' }}
              </el-avatar>
              <span class="username">{{ currentUser.nickname }}</span>
              <el-icon class="arrow-icon"><CaretBottom /></el-icon>
            </div>
            
            <template #dropdown>
              <el-dropdown-menu>
                <div class="role-badge">{{ getRoleName(currentUser.role) }}</div>
                <el-dropdown-item @click="$router.push('/profile')">个人资料</el-dropdown-item>
                <el-dropdown-item v-if="checkRole(0)" @click="$router.push('/order')">我的订单</el-dropdown-item>
                <el-dropdown-item v-if="checkRole(0)" @click="$router.push('/address')">收货地址</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout" style="color: #ef4444;">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>

    <div class="nav-placeholder"></div>
    
    <div class="main-content">
      <router-view />
    </div>

    <AiChat />
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search, CaretBottom } from '@element-plus/icons-vue' 
import AiChat from './components/AiChat.vue'
import { ElMessage } from 'element-plus' 

const router = useRouter()
const currentUser = ref(null)
const searchKeyword = ref('')

// 登录态滑动续期：未过期则向后延长 7 天
const checkLoginStatus = () => {
  const userStr = localStorage.getItem('mall_user')
  const expireStr = localStorage.getItem('mall_user_expire')

  if (userStr && expireStr) {
    const now = new Date().getTime()
    
    if (now > parseInt(expireStr)) {
      // 已经过期，清空状态并强制回登录页
      localStorage.removeItem('mall_user')
      localStorage.removeItem('mall_user_expire')
      currentUser.value = null
      if (location.pathname !== '/login' && location.pathname !== '/register') {
        ElMessage.warning('身份验证已过期，请重新登录')
        router.push('/login')
      }
    } else {
      // 没过期，自动续命 7 天！
      currentUser.value = JSON.parse(userStr)
      const newExpireTime = now + 7 * 24 * 60 * 60 * 1000 // 往后推7天
      localStorage.setItem('mall_user_expire', newExpireTime)
    }
  } else if (userStr && !expireStr) {
    // 兼容老数据，如果没有过期时间，也要求重新登录
    localStorage.removeItem('mall_user')
    currentUser.value = null
  }
}

// 每次刷新组件时执行检查
checkLoginStatus()

const handleSearch = () => {
  router.push({ path: '/', query: { keyword: searchKeyword.value } })
}

const checkRole = (role) => {
  return currentUser.value && currentUser.value.role === role
}

const getRoleName = (role) => {
  if (role === 0) return '尊贵买家'
  if (role === 1) return '系统管理员'
  if (role === 2) return '入驻商家'
  return '游客'
}

const handleLogout = () => {
  localStorage.removeItem('mall_user')
  localStorage.removeItem('mall_user_expire')
  location.href = '/'
}
</script>

<style scoped>
.app-wrapper { display: flex; flex-direction: column; min-height: 100vh; }

/* 导航栏暗黑毛玻璃风格 */
.navbar { position: fixed; top: 0; left: 0; width: 100%; height: 64px; background: rgba(15, 23, 42, 0.7); backdrop-filter: blur(15px); border-bottom: 1px solid rgba(255, 255, 255, 0.05); z-index: 1000; display: flex; justify-content: center; }
.nav-content { width: 1200px; display: flex; align-items: center; justify-content: space-between; padding: 0 20px; gap: 20px; }

/* Logo */
.logo { cursor: pointer; display: flex; align-items: center; gap: 8px; min-width: 130px; }
.logo-icon { font-size: 24px; }
.logo-text { font-size: 20px; font-weight: 900; background: linear-gradient(to right, #ffffff, #60a5fa); -webkit-background-clip: text; color: transparent; letter-spacing: 1px; }

/* 搜索框深色改造 */
.search-box { flex: 1; max-width: 400px; }
:deep(.dark-search-input .el-input__wrapper) { background-color: rgba(255, 255, 255, 0.05); box-shadow: none; border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 20px 0 0 20px; }
:deep(.dark-search-input .el-input__inner) { color: #fff; }
:deep(.dark-search-input .el-input-group__append) { background-color: rgba(59, 130, 246, 0.2); border: 1px solid rgba(59, 130, 246, 0.3); border-radius: 0 20px 20px 0; color: #60a5fa; backdrop-filter: blur(4px); }

/* 菜单文字颜色 */
.menu-items { display: flex; gap: 25px; }
.menu-item { cursor: pointer; font-size: 15px; color: #94a3b8; font-weight: 500; position: relative; display: flex; align-items: center; transition: all 0.3s; }
.menu-item:hover, .menu-item.active { color: #60a5fa; text-shadow: 0 0 10px rgba(96, 165, 250, 0.4); }
.menu-item::after { content: ''; position: absolute; bottom: -5px; left: 0; width: 0%; height: 2px; background-color: #3b82f6; transition: width 0.3s; box-shadow: 0 0 8px #3b82f6; }
.menu-item.active::after { width: 100%; }

/* 用户区 */
.user-actions { display: flex; align-items: center; justify-content: flex-end; min-width: 150px; }
.user-info { display: flex; align-items: center; gap: 8px; cursor: pointer; padding: 4px 12px; border-radius: 20px; background: rgba(255, 255, 255, 0.05); border: 1px solid rgba(255, 255, 255, 0.1); transition: all 0.3s; }
.user-info:hover { background: rgba(255, 255, 255, 0.1); }
.username { font-size: 14px; color: #f8fafc; font-weight: 500; }
.arrow-icon { color: #94a3b8; }
.role-badge { font-size: 12px; color: #3b82f6; text-align: center; padding: 5px 0; border-bottom: 1px solid rgba(0,0,0,0.05); margin-bottom: 5px; font-weight: bold; }

/* 按钮发光 */
.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4); }

.nav-placeholder { height: 64px; }
.main-content { flex: 1; }
</style>

<style>
/* 强制全局背景变成暗黑 */
html, body {
  margin: 0;
  padding: 0;
  background-color: #0f172a !important; 
  color: #f8fafc;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

/* 彻底重构下拉弹窗样式 */
.dark-dropdown.el-popper {
  background: rgba(30, 41, 59, 0.95) !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  backdrop-filter: blur(15px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5) !important;
  border-radius: 12px;
}

/* 去除内部容器白底 */
.dark-dropdown .el-dropdown-menu {
  background: transparent !important;
  border: none !important;
  padding: 5px 0;
}

/* 列表项文字与悬浮色 */
.dark-dropdown .el-dropdown-menu__item {
  color: #e2e8f0 !important;
  transition: all 0.3s ease;
  padding: 10px 20px;
}

.dark-dropdown .el-dropdown-menu__item:hover,
.dark-dropdown .el-dropdown-menu__item:focus {
  background: rgba(59, 130, 246, 0.2) !important;
  color: #60a5fa !important;
}

/* 退出登录的分割线 */
.dark-dropdown .el-dropdown-menu__item--divided {
  border-top: 1px solid rgba(255, 255, 255, 0.08) !important;
  margin-top: 5px !important;
}

/* 修复上方指向的小箭头颜色 */
.dark-dropdown .el-popper__arrow::before {
  background: #1e293b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}
</style>