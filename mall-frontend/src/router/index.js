import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', component: () => import('../views/Home.vue') },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/register', component: () => import('../views/Register.vue') },
  { path: '/product/:id', component: () => import('../views/ProductDetail.vue') },
  { path: '/cart', component: () => import('../views/Cart.vue') },
  { path: '/address', component: () => import('../views/Address.vue') },
  { path: '/order', component: () => import('../views/Order.vue') },
  { path: '/shop/my', component: () => import('../views/MyShop.vue') },
  { path: '/shop/create', component: () => import('../views/ShopCreate.vue') },
  { path: '/product/add', component: () => import('../views/ProductAdd.vue') },
  { path: '/admin/dashboard', component: () => import('../views/admin/Dashboard.vue') },
  { path: '/profile', component: () => import('../views/Profile.vue') },
  { path: '/admin/manage', component: () => import('../views/admin/AdminManage.vue') },
  { path: '/admin/shop-audit', component: () => import('../views/admin/ShopAudit.vue') },
  { path: '/merchant/dashboard', component: () => import('../views/MerchantDashboard.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router