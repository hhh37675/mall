<template>
  <div class="home-container">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>
    <div class="bg-shape shape3"></div>

    <div class="home-content">
      <div class="banner-section">
        <el-carousel height="500px" arrow="hover" :interval="6000" class="custom-carousel">
          <el-carousel-item v-for="(item, index) in bannerList" :key="index">
            <div class="banner-content" :style="{ backgroundImage: `url(${item.img})` }">
              <div class="banner-glass-box">
                <h1>{{ item.title }}</h1>
                <p>{{ item.subTitle }}</p>
                <el-button class="banner-btn" size="large" round @click="scrollToContent">
                  开启探索
                </el-button>
              </div>
            </div>
          </el-carousel-item>
        </el-carousel>
      </div>

      <div class="main-content" id="product-area">
        <div class="section-header">
          <h2 class="title">🔥 本周热销</h2>
          <span class="subtitle">甄选全球超值好物，提升生活品味</span>
        </div>

        <div class="category-nav">
          <div 
            v-for="item in ['全部', '数码电子', '服装配饰', '食品生鲜', '美妆护肤', '家居百货', '其他']" 
            :key="item"
            class="cat-tab"
            :class="{ active: activeCat === item }"
            @click="handleCategoryChange(item)"
          >
            {{ item }}
          </div>
        </div>

        <div class="product-list" v-if="productList.length > 0">
          <div 
            v-for="(item, index) in productList" 
            :key="item.id" 
            class="product-card glass-effect" 
            @click="goToDetail(item.id)"
          >
            <div class="badge-hot" v-if="index < 100">{{ index + 1 }}</div>

            <div class="img-wrapper">
              <img :src="item.imgUrl" @error="handleImgError" class="product-img" alt="商品图片" />
              <div class="img-overlay"></div>
              <el-tag size="small" effect="dark" class="img-category-tag">
                {{ item.category || '未分类' }}
              </el-tag>
            </div>

            <div class="info-wrapper">
              <h3 class="name" :title="item.name">{{ item.name }}</h3>
              
              <div class="shop-tag">
                <el-icon><Shop /></el-icon> {{ item.shopName || '平台自营' }}
              </div>

              <p class="desc" :title="item.detail">{{ item.detail || '暂无详细描述' }}</p>
              
              <div class="bottom-bar">
                <div class="price-box">
                  <span class="currency">¥</span>
                  <span class="price">{{ item.price }}</span>
                </div>
                
                <button 
                  v-if="!currentUser || currentUser.role !== 2"
                  class="premium-add-btn"
                  @click.stop="addToCart(item.id)"
                  title="加入购物车"
                >
                  <el-icon><ShoppingCart /></el-icon>
                </button>
              </div>
            </div>
          </div>
        </div>

        <el-empty v-else description="暂无该分类商品，探索更多未知" :image-size="200" class="dark-empty" />

        <div class="section-header" style="margin-top: 80px;">
          <h2 class="title">新品速递</h2>
          <span class="subtitle">探索最新上架的商品</span>
        </div>
        <div class="footer-hint">
          <span>-- 32206300030 --</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import axios from 'axios'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Shop, ShoppingCart } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const productList = ref([])
const currentUser = ref(null)
const activeCat = ref('全部')

// Banner 数据
const bannerList = [
  { img: 'https://picsum.photos/1920/600?random=1', title: '科技美学 焕新季', subTitle: '探索未来生活方式' },
  { img: 'https://picsum.photos/1920/600?random=2', title: '先锋数码 发布会', subTitle: '见证定义未来的颠覆性创新产品' },
  { img: 'https://picsum.photos/1920/600?random=3', title: '极简生活 艺术志', subTitle: '严选精致好物，提升日常幸福感' }
]

const handleImgError = (e) => {
  e.target.src = 'https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png'
}

const goToDetail = (id) => { router.push(`/product/${id}`) }

const scrollToContent = () => { document.getElementById('product-area').scrollIntoView({ behavior: 'smooth' }) }

const addToCart = (productId) => {
  if (!currentUser.value) { ElMessage.warning('请先登录！'); router.push('/login'); return }
  if (currentUser.value.role === 2) { ElMessage.error('商家账号无法购物'); return }

  axios.get('http://localhost:8080/cart/add', {
    params: { userId: currentUser.value.id, productId: productId }
  }).then(res => {
    if (res.data.code === 200) ElMessage.success('已加入购物车！')
    else ElMessage.error(res.data.msg)
  })
}

// 处理分类点击
const handleCategoryChange = (cat) => {
  if (activeCat.value === cat) return
  activeCat.value = cat
  loadProducts()
}

const loadProducts = () => {
  const keyword = route.query.keyword || ''
  const categoryParam = activeCat.value === '全部' ? '' : activeCat.value // 选了全部就不传分类过滤
  
  axios.get('http://localhost:8080/product/list', {
    params: { keyword: keyword, category: categoryParam, pageNum: 1, pageSize: 20 }
  }).then(res => {
    if (res.data.code === 200) {
      if (res.data.data.records) {
        productList.value = res.data.data.records
      } else {
        productList.value = res.data.data
      }
    }
  })
}

watch(() => route.query.keyword, () => {
  loadProducts()
  scrollToContent()
})

onMounted(() => {
  const str = localStorage.getItem('mall_user')
  if (str) currentUser.value = JSON.parse(str)
  loadProducts()
})
</script>

<style scoped>
/* --- 全局与背景层 --- */
.home-container {
  position: relative;
  background-color: transparent; 
  min-height: 100vh;
  overflow-x: hidden;
  color: #fff;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.15; 
  z-index: 0;
  animation: float 15s infinite alternate ease-in-out;
  pointer-events: none;
}
.shape1 { width: 600px; height: 600px; background: #3b82f6; top: -100px; left: -200px; }
.shape2 { width: 500px; height: 500px; background: #8b5cf6; bottom: 10%; right: -100px; animation-delay: -5s; }
.shape3 { width: 400px; height: 400px; background: #ec4899; top: 40%; left: 30%; animation-duration: 20s; }

.home-content {
  position: relative;
  z-index: 1; 
}

/* --- Banner 区域 --- */
.banner-section {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.custom-carousel {
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.5);
  transform: translateZ(0); 
}

.banner-content {
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.banner-glass-box {
  background: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  padding: 50px 80px;
  border-radius: 24px;
  text-align: center;
  color: #fff;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.5);
  transition: transform 0.3s ease;
}
.banner-glass-box:hover { transform: scale(1.02); border-color: rgba(59, 130, 246, 0.4); }

.banner-glass-box h1 { font-size: 48px; font-weight: 800; margin-bottom: 16px; letter-spacing: 2px; text-shadow: 0 2px 15px rgba(0,0,0,0.5); background: linear-gradient(to right, #fff, #93c5fd); -webkit-background-clip: text; color: transparent; }
.banner-glass-box p { font-size: 18px; margin-bottom: 30px; font-weight: 300; letter-spacing: 1px; color: #cbd5e1; }

.banner-btn {
  background: linear-gradient(135deg, #3b82f6 0%, #8b5cf6 100%);
  color: #fff;
  border: none;
  font-weight: bold;
  letter-spacing: 2px;
  padding: 12px 36px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4);
}
.banner-btn:hover { box-shadow: 0 8px 25px rgba(59, 130, 246, 0.6); transform: translateY(-2px); color: #fff; }

/* --- 主要内容区 --- */
.main-content {
  width: 1200px;
  margin: 0 auto;
  padding: 60px 0;
}

.section-header { text-align: center; margin-bottom: 30px; }
.title { font-size: 34px; color: #f8fafc; margin-bottom: 12px; font-weight: 800; letter-spacing: 1px; }
.subtitle { font-size: 15px; color: #64748b; letter-spacing: 2px; text-transform: uppercase; }

/* 分类导航条样式 */
.category-nav { display: flex; justify-content: center; gap: 15px; margin-bottom: 40px; padding: 12px; background: rgba(255, 255, 255, 0.03); border-radius: 50px; border: 1px solid rgba(255,255,255,0.05); backdrop-filter: blur(10px); }
.cat-tab { padding: 8px 25px; border-radius: 30px; color: #94a3b8; font-size: 15px; font-weight: bold; cursor: pointer; transition: 0.3s; }
.cat-tab:hover { color: #fff; background: rgba(255,255,255,0.08); }
.cat-tab.active { background: linear-gradient(135deg, #3b82f6, #8b5cf6); color: #fff; box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4); }

/* --- 商品列表网格 --- */
.product-list { display: grid; grid-template-columns: repeat(4, 1fr); gap: 28px; }

/* --- 商品卡片毛玻璃效果 --- */
.glass-effect {
  background: rgba(255, 255, 255, 0.03);
  backdrop-filter: blur(25px);
  -webkit-backdrop-filter: blur(25px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  overflow: hidden;
  cursor: pointer;
  position: relative;
  transition: all 0.4s cubic-bezier(0.25, 0.8, 0.25, 1);
  box-shadow: 0 4px 15px rgba(0,0,0,0.2);
}

.glass-effect:hover {
  transform: translateY(-10px);
  box-shadow: 0 20px 40px rgba(0,0,0,0.5);
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(59, 130, 246, 0.4);
}

.badge-hot {
  position: absolute; top: 12px; right: 12px;
  background: linear-gradient(135deg, #f43f5e 0%, #fb923c 100%);
  color: #fff; font-size: 12px; font-weight: 800;
  padding: 6px 12px; border-radius: 12px;
  z-index: 2;
  box-shadow: 0 4px 10px rgba(244, 63, 94, 0.4);
  letter-spacing: 1px;
}

/* 图片左上角的分类标签 */
.img-category-tag { position: absolute; top: 12px; left: 12px; z-index: 2; border: none; background: rgba(139, 92, 246, 0.85); backdrop-filter: blur(4px); font-weight: bold; border-radius: 8px; color: white;}

.img-wrapper { height: 240px; overflow: hidden; position: relative; background: transparent; }
.product-img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.6s ease; }
.img-overlay {
  position: absolute; top: 0; left: 0; right: 0; bottom: 0;
  background: linear-gradient(to bottom, rgba(15,23,42,0) 60%, rgba(15,23,42,0.8) 100%);
  pointer-events: none;
}
.glass-effect:hover .product-img { transform: scale(1.08); }

.info-wrapper { padding: 20px; }
.name { font-size: 17px; color: #f8fafc; margin: 0 0 8px; font-weight: 600; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.shop-tag { font-size: 12px; color: #94a3b8; margin-bottom: 12px; display: flex; align-items: center; gap: 4px; }
.desc { font-size: 13px; color: #64748b; margin-bottom: 16px; height: 18px; overflow: hidden; }

.bottom-bar { display: flex; justify-content: space-between; align-items: center; }
.price-box { color: #38bdf8; }
.currency { font-size: 14px; font-weight: bold; margin-right: 2px; }
.price { font-size: 26px; font-weight: 800; letter-spacing: -0.5px; font-family: monospace; }

.premium-add-btn {
  width: 40px; height: 40px;
  border-radius: 50%;
  border: 1px solid rgba(255,255,255,0.1);
  background: rgba(255,255,255,0.05);
  color: #cbd5e1;
  font-size: 18px;
  display: flex; justify-content: center; align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
}
.glass-effect:hover .premium-add-btn { background: #3b82f6; color: #fff; box-shadow: 0 0 15px rgba(59, 130, 246, 0.6); border-color: transparent; }
.premium-add-btn:active { transform: scale(0.9); }

.footer-hint { text-align: center; padding: 20px 0; }
.footer-hint span { font-size: 14px; color: #64748b; letter-spacing: 2px; }

:deep(.dark-empty .el-empty__description p) { color: #64748b; }
</style>