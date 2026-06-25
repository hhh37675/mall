<template>
  <div class="glass-page cart-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="main-container">
      <div class="page-header">
        <h2 class="glow-text">🛒 购物车</h2>
        <p class="sub-text">清点您的心仪好物，准备好迎接它们吧</p>
      </div>

      <div v-if="cartList.length > 0" class="cart-list-wrapper">
        <div class="glass-card cart-item" v-for="item in cartList" :key="item.id">
          <img :src="item.imgUrl" class="product-img" />
          <div class="item-info">
            <h3 class="product-name">{{ item.productName }}</h3>
            <span class="price">¥ {{ item.price }}</span>
          </div>
          <<div class="num-box">
            <el-input-number 
              v-model="item.quantity" 
              :min="1" 
              size="small" 
              class="dark-input-number"
              @change="(newVal, oldVal) => handleQuantityChange(item, newVal, oldVal)" 
            />
          </div>
          <div class="total">¥ {{ (item.price * item.quantity).toFixed(2) }}</div>
          <el-button link class="danger-btn" icon="Delete" @click="handleDelete(item)">移除</el-button>
        </div>
      </div>
      
      <el-empty v-else description="仓库空空如也，请先去首页探索" class="dark-empty">
        <el-button type="primary" round class="glow-btn" @click="$router.push('/')">开启探索</el-button>
      </el-empty>
    </div>

    <div class="checkout-bar glass-dock" v-if="cartList.length > 0">
      <div class="dock-content">
        <span class="total-label">总计资产额：<span class="final-price">¥ {{ totalPrice }}</span></span>
        <button class="glow-btn checkout-btn" @click="openCheckoutModal">提取订单 (去结算)</button>
      </div>
    </div>

    <el-dialog v-model="dialogVisible" title="请选择配送坐标 (收货地址)" width="500px" class="dark-dialog" align-center>
      <div v-if="addressList.length > 0">
        <el-radio-group v-model="selectedAddressId" class="address-group">
          <el-card 
            v-for="addr in addressList" 
            :key="addr.id" 
            class="address-card glass-card-small" 
            :class="{ active: selectedAddressId === addr.id }"
            shadow="hover"
            @click="selectedAddressId = addr.id"
          >
            <div class="addr-content">
              <el-radio :label="addr.id" size="large" class="dark-radio">{{ addr.name }} ({{ addr.phone }})</el-radio>
              <div class="addr-detail"><el-icon><Location /></el-icon> {{ addr.detail }}</div>
            </div>
          </el-card>
        </el-radio-group>
      </div>
      <el-empty v-else description="您还没有建立配送坐标" class="dark-empty">
        <el-button type="primary" class="glow-btn" @click="$router.push('/address')">去添加地址</el-button>
      </el-empty>

      <template #footer>
        <span class="dialog-footer">
          <el-button class="glass-btn" @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" class="glow-btn" @click="confirmCheckout" :disabled="!selectedAddressId">确认下单</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location } from '@element-plus/icons-vue'

const router = useRouter()
const cartList = ref([])
const addressList = ref([]) // 地址列表
const currentUser = ref(null)
const dialogVisible = ref(false) // 弹窗开关
const selectedAddressId = ref(null) // 选中的地址ID

const totalPrice = computed(() => {
  let sum = 0
  cartList.value.forEach(item => sum += item.price * item.quantity)
  return sum.toFixed(2)
})

const loadCart = () => {
  if (!currentUser.value) return
  axios.get('http://localhost:8080/cart/list', { params: { userId: currentUser.value.id } })
    .then(res => { if (res.data.code === 200) cartList.value = res.data.data })
}

const handleDelete = (item) => {
  if(confirm('确定移除该商品吗？')) {
    axios.get('http://localhost:8080/cart/delete', { 
      params: { 
        userId: currentUser.value.id, 
        productId: item.productId 
      } 
    }).then(res => { 
      if (res.data.code === 200) loadCart() 
    })
  }
}

// 3. 处理数量增减
const handleQuantityChange = (item, newVal, oldVal) => {
  axios.get(`http://localhost:8080/cart/updateQuantity?cartId=${item.id}&quantity=${newVal}`)
    .then(res => {
      if (res.data.code !== 200) {
        // 如果后端报错（例如库存不足），强制把输入框里的数字还原回去
        item.quantity = oldVal
        ElMessage.warning(res.data.msg)
      }
      // 如果是 200 成功，因为 v-model 已经双向绑定，下方的 totalPrice 自动就会重新计算，不用额外写代码
    })
    .catch(() => {
      item.quantity = oldVal
      ElMessage.error('网络请求失败')
    })
}

// 1. 点击结算，先打开弹窗，加载地址
const openCheckoutModal = () => {
  if (!currentUser.value) return
  // 加载地址列表
  axios.get('http://localhost:8080/address/list', { params: { userId: currentUser.value.id } })
    .then(res => {
      if (res.data.code === 200) {
        addressList.value = res.data.data
        // 如果有地址，默认选中第一个
        if (addressList.value.length > 0) {
          selectedAddressId.value = addressList.value[0].id
        }
        dialogVisible.value = true
      }
    })
}

// 2. 确认下单
const confirmCheckout = () => {
  if (!selectedAddressId.value) {
    return ElMessage.warning('请选择一个收货地址')
  }

  // 调用下单接口，带上 addressId
  axios.post(`http://localhost:8080/order/create?userId=${currentUser.value.id}&addressId=${selectedAddressId.value}`)
    .then(res => {
      if (res.data.code === 200) {
        ElMessage.success('下单成功！')
        dialogVisible.value = false
        router.push('/order') // 跳转去订单页
      } else {
        ElMessage.error(res.data.msg)
      }
    })
}

onMounted(() => {
  const str = localStorage.getItem('mall_user')
  if (str) { currentUser.value = JSON.parse(str); loadCart() }
})
</script>

<style scoped>
/* 全局暗黑背景设定 */
.glass-page { 
  min-height: 100vh; 
  background: transparent; 
  padding: 40px 0 120px; /* 底部留白给结算栏 */
  position: relative; 
  overflow: hidden; 
  color: #fff; 
}

/* 动态背景光晕 */
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 600px; height: 600px; background: #3b82f6; top: -100px; right: -100px; }
.shape2 { width: 500px; height: 500px; background: #ec4899; bottom: 10%; left: -100px; }

.main-container { width: 1000px; margin: 0 auto; position: relative; z-index: 1; }

.page-header { margin-bottom: 30px; }
.glow-text { font-size: 32px; background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; font-weight: 900; margin-bottom: 8px; }
.sub-text { color: #64748b; font-size: 15px; margin: 0; }

.cart-list-wrapper { display: flex; flex-direction: column; gap: 15px; }

/* 购物车商品卡片 */
.glass-card { 
  background: rgba(255, 255, 255, 0.03); 
  backdrop-filter: blur(25px); 
  border: 1px solid rgba(255, 255, 255, 0.08); 
  border-radius: 16px; 
  padding: 20px; 
  display: flex; 
  align-items: center; 
  transition: all 0.3s ease;
}
.glass-card:hover { border-color: rgba(59, 130, 246, 0.4); box-shadow: 0 10px 30px rgba(0,0,0,0.2); transform: translateY(-2px); }

.product-img { width: 80px; height: 80px; border-radius: 12px; margin-right: 20px; border: 1px solid rgba(255,255,255,0.1); object-fit: cover; }
.item-info { flex: 1; }
.product-name { color: #f8fafc; font-size: 18px; margin: 0 0 10px 0; font-weight: bold; }
.price { color: #94a3b8; font-family: monospace; font-size: 16px; }

.num-box { width: 100px; text-align: center; }
.count-badge { background: rgba(255,255,255,0.05); padding: 5px 15px; border-radius: 12px; font-weight: bold; color: #cbd5e1; border: 1px solid rgba(255,255,255,0.1); }

.total { width: 120px; text-align: center; color: #10b981; font-weight: 900; font-size: 18px; font-family: monospace; }
.danger-btn { color: #ef4444 !important; font-weight: bold; }
.danger-btn:hover { color: #f87171 !important; text-shadow: 0 0 8px rgba(239, 68, 68, 0.5); }

/* 底部结算栏  */
.checkout-bar { position: fixed; bottom: 0; left: 0; width: 100%; height: 80px; z-index: 100; display: flex; justify-content: center; }
.glass-dock { background: rgba(15, 23, 42, 0.85); backdrop-filter: blur(20px); border-top: 1px solid rgba(255, 255, 255, 0.1); box-shadow: 0 -10px 30px rgba(0,0,0,0.3); }
.dock-content { width: 1000px; display: flex; justify-content: flex-end; align-items: center; gap: 40px; }

.total-label { font-size: 16px; color: #cbd5e1; }
.final-price { color: #60a5fa; font-size: 32px; font-weight: 900; margin-left: 10px; font-family: monospace; }

.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; padding: 0 40px; border-radius: 16px; font-weight: bold; box-shadow: 0 4px 15px rgba(59,130,246,0.4); color: white; transition: 0.3s; cursor: pointer; }
.glow-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(59,130,246,0.6); }
.glow-btn:disabled { opacity: 0.5; cursor: not-allowed; transform: none; box-shadow: none; }
.checkout-btn { height: 50px; font-size: 18px; }

/* --- 弹窗与地址卡片样式深度覆盖 --- */
:deep(.dark-dialog) { background: rgba(15, 23, 42, 0.95); backdrop-filter: blur(20px); border: 1px solid rgba(255,255,255,0.1); border-radius: 20px; }
:deep(.dark-dialog .el-dialog__title) { color: #fff; font-weight: bold; }

.address-group { width: 100%; display: flex; flex-direction: column; gap: 15px; }
.glass-card-small { background: rgba(255,255,255,0.02); border: 1px solid rgba(255,255,255,0.08); border-radius: 12px; transition: all 0.3s; color: #fff; }
:deep(.glass-card-small.el-card) { border-color: rgba(255,255,255,0.08); background: rgba(255,255,255,0.02); }
:deep(.glass-card-small.el-card__body) { padding: 15px; }

/* 选中状态的发光边框 */
.address-card.active { border-color: #3b82f6 !important; background: rgba(59, 130, 246, 0.1) !important; box-shadow: 0 0 15px rgba(59, 130, 246, 0.3); }

.addr-content { display: flex; flex-direction: column; }
:deep(.dark-radio .el-radio__label) { color: #f8fafc; font-weight: bold; font-size: 16px; }
.addr-detail { font-size: 13px; color: #94a3b8; margin-top: 8px; margin-left: 28px; display: flex; align-items: center; gap: 5px; }

.glass-btn { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.2); color: #fff; border-radius: 12px; }
.glass-btn:hover { background: rgba(255,255,255,0.1); color: #60a5fa; border-color: #60a5fa; }
:deep(.dark-empty .el-empty__description p) { color: #94a3b8; }

/* 步进器暗黑化特调 */
:deep(.dark-input-number) { width: 100px; }
:deep(.dark-input-number .el-input__wrapper) { background: rgba(255,255,255,0.05); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); border-radius: 8px; }
:deep(.dark-input-number .el-input__inner) { color: #fff; font-weight: bold; font-family: monospace; }
:deep(.dark-input-number .el-input-number__decrease), 
:deep(.dark-input-number .el-input-number__increase) { background: rgba(255,255,255,0.08); color: #cbd5e1; border: none; transition: 0.3s; }
:deep(.dark-input-number .el-input-number__decrease:hover), 
:deep(.dark-input-number .el-input-number__increase:hover) { background: rgba(59, 130, 246, 0.2); color: #60a5fa; }
</style>