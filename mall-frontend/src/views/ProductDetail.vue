<template>
  <div class="glass-page detail-page">
    <div class="bg-shape shape1"></div>
    <div class="bg-shape shape2"></div>

    <div class="content-wrapper" v-if="product">
      <el-breadcrumb separator="/" class="dark-breadcrumb">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>

      <el-card shadow="never" class="glass-card detail-card">
        <div class="detail-container">
          <div class="img-box">
            <img :src="product.imgUrl || placeholder" class="main-img" />
          </div>

          <div class="info-box">
            <h1 class="title">{{ product.name }}</h1>
            
            <div class="shop-bar">
              <el-tag effect="plain" class="dark-tag">
                <el-icon><Shop /></el-icon> {{ product.shopName || '平台自营' }}
              </el-tag>

              <el-tag type="warning" effect="dark" class="category-tag">
                <el-icon><CollectionTag /></el-icon> {{ product.category || '未分类' }}
              </el-tag>
            </div>

            <div class="price-bar">
              <span class="currency">¥</span>
              <span class="price">{{ product.price }}</span>
            </div>

            <div class="meta-row">
              <span>库存：{{ product.stock }} 件</span>
              <span>销量：99+</span>
            </div>

            <div class="desc-preview">
              {{ product.detail || '暂无详细描述' }}
            </div>

            <div class="actions">
              <el-button size="large" icon="ShoppingCart" @click="addToCart" class="glow-btn buy-btn">
                加入购物车
              </el-button>
              <el-button size="large" class="glass-btn" @click="scrollToComments">
                看评价 ({{ commentList.length }})
              </el-button>
            </div>
          </div>
        </div>
      </el-card>

      <div class="glass-card comment-section" id="comment-area">
        <div class="comment-header">
          <h3>💬 消费评价 ({{ commentList.length }})</h3>
        </div>

        <div class="publish-box">
          <el-avatar :size="45" :src="currentUser?.avatar" class="dark-avatar">
            {{ currentUser ? currentUser.nickname?.charAt(0) : '客' }}
          </el-avatar>
          <div class="input-wrapper">
            <el-input 
              v-model="newCommentText" 
              type="textarea" 
              :rows="2" 
              placeholder="分享一下你的购物体验吧..." 
              class="glass-input dark-textarea"
            />
            <div class="publish-action">
              <el-button type="primary" class="glow-btn-small" @click="submitMainComment">发表评价</el-button>
            </div>
          </div>
        </div>

        <div v-if="commentList.length > 0" class="comment-list">
          <div class="comment-item" v-for="item in commentList" :key="item.id">
            <el-avatar :size="45" :src="item.avatar" class="dark-avatar c-avatar">
              {{ item.nickname ? item.nickname.charAt(0) : 'U' }}
            </el-avatar>
            
            <div class="c-main-content">
              <div class="c-user-info">
                <span class="c-name">{{ item.nickname }}</span>
                <span class="c-time">{{ item.time }}</span>
              </div>
              <div class="c-text">{{ item.content }}</div>
              <div class="c-actions">
                <span class="reply-btn" @click="openReplyBox(item.id, null, null)">回复</span>
              </div>

              <div class="replies-box" v-if="item.replies && item.replies.length > 0">
                <div class="reply-item" v-for="reply in item.replies" :key="reply.id">
                  <span class="r-name">{{ reply.nickname }}</span>
                  <template v-if="reply.targetUser">
                    <span class="r-text-light"> 回复 </span>
                    <span class="r-name">@{{ reply.targetUser }}</span>
                  </template>
                  <span class="r-colon"> : </span>
                  <span class="r-text">{{ reply.content }}</span>
                  <div class="r-actions">
                    <span class="r-time">{{ reply.time }}</span>
                    <span class="reply-btn" @click="openReplyBox(item.id, reply.nickname, reply.userId)">回复</span>
                  </div>
                </div>
              </div>

              <transition name="el-fade-in-linear">
                <div class="reply-input-area" v-if="activeReplyId === item.id">
                  <el-input 
                    v-model="replyText" 
                    :placeholder="replyPlaceholder" 
                    size="small"
                    class="glass-input-small"
                    @keyup.enter="submitReply(item.id)"
                  >
                    <template #append>
                      <el-button class="send-reply-btn" @click="submitReply(item.id)">发送</el-button>
                    </template>
                  </el-input>
                </div>
              </transition>
            </div>
          </div>
        </div>

        <el-empty v-else description="暂无评价，快来抢占沙发吧！" class="dark-empty" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Shop, ShoppingCart, CollectionTag } from '@element-plus/icons-vue' // 🔥 引入了 CollectionTag 图标

const route = useRoute()
const router = useRouter()
const product = ref(null)
const currentUser = ref(null)
const placeholder = 'https://shadow.elemecdn.com/app/element/hamburger.9cf7b091-55e9-11e9-a976-7f4d0b07eef6.png'

// 嵌套评论状态
const commentList = ref([]) 
const newCommentText = ref('') 
const activeReplyId = ref(null) 
const replyText = ref('') 
const replyPlaceholder = ref('回复评论...') 
const targetReplyUser = ref(null) 
const targetReplyUserId = ref(null)

const scrollToComments = () => {
  document.getElementById('comment-area').scrollIntoView({ behavior: 'smooth' })
}

const checkLogin = () => {
  if (!currentUser.value) {
    ElMessage.warning('请先建立系统连接 (登录) 后再操作')
    router.push('/login')
    return false
  }
  return true
}

const loadComments = () => {
  if (!product.value) return
  axios.get(`http://localhost:8080/product/comment/list?productId=${product.value.id}`)
    .then(res => {
      if (res.data.code === 200) {
        commentList.value = res.data.data
      }
    })
}

const submitMainComment = () => {
  if (!checkLogin()) return
  if (!newCommentText.value.trim()) return ElMessage.warning('评论内容不能为空')

  const payload = {
    productId: product.value.id,
    userId: currentUser.value.id,
    content: newCommentText.value
  }

  axios.post('http://localhost:8080/product/comment/add', payload).then(res => {
    if (res.data.code === 200) {
      ElMessage.success('评价发布成功！')
      newCommentText.value = ''
      loadComments() 
    } else {
      ElMessage.error(res.data.msg)
    }
  })
}

const openReplyBox = (mainCommentId, targetUserName, targetUserId) => {
  if (!checkLogin()) return
  
  if (activeReplyId.value === mainCommentId && targetReplyUser.value === targetUserName) {
    activeReplyId.value = null
    targetReplyUser.value = null
    targetReplyUserId.value = null
    return
  }
  
  activeReplyId.value = mainCommentId
  targetReplyUser.value = targetUserName
  targetReplyUserId.value = targetUserId || null
  replyText.value = ''
  replyPlaceholder.value = targetUserName ? `回复 @${targetUserName} :` : '写下你的回复...'
}

const submitReply = (mainCommentId) => {
  if (!replyText.value.trim()) return ElMessage.warning('回复内容不能为空')

  const payload = {
    productId: product.value.id,
    userId: currentUser.value.id,
    content: replyText.value,
    parentId: mainCommentId,
    targetUserId: targetReplyUserId.value 
  }

  axios.post('http://localhost:8080/product/comment/add', payload).then(res => {
    if (res.data.code === 200) {
      ElMessage.success('回复成功！')
      replyText.value = ''
      activeReplyId.value = null
      targetReplyUser.value = null
      targetReplyUserId.value = null
      loadComments()
    } else {
      ElMessage.error(res.data.msg)
    }
  })
}

const loadDetail = () => {
  const id = route.params.id 
  axios.get(`http://localhost:8080/product/detail?id=${id}`).then(res => {
    if (res.data.code === 200) {
      product.value = res.data.data
      loadComments() 
    } else {
      ElMessage.error(res.data.msg)
    }
  })
}

const addToCart = () => {
  if (!checkLogin()) return
  if (currentUser.value.role === 2) return ElMessage.error('商家无法购物')

  axios.get('http://localhost:8080/cart/add', {
    params: { userId: currentUser.value.id, productId: product.value.id }
  }).then(res => {
    if (res.data.code === 200) ElMessage.success('已加入购物车')
    else ElMessage.error(res.data.msg)
  })
}

onMounted(() => {
  const userStr = localStorage.getItem('mall_user')
  if (userStr) currentUser.value = JSON.parse(userStr)
  loadDetail()
})
</script>

<style scoped>
/* 全局暗黑设定 */
.glass-page { min-height: calc(100vh - 64px); background: transparent; padding: 40px 0; position: relative; overflow: hidden; color: #fff; }
.bg-shape { position: absolute; border-radius: 50%; filter: blur(120px); opacity: 0.15; z-index: 0; pointer-events: none; }
.shape1 { width: 500px; height: 500px; background: #3b82f6; top: 10%; left: -100px; }
.shape2 { width: 600px; height: 600px; background: #8b5cf6; bottom: -100px; right: -100px; }

.content-wrapper { width: 1100px; margin: 0 auto; position: relative; z-index: 1; }
.dark-breadcrumb { margin-bottom: 25px; font-size: 15px; }
:deep(.dark-breadcrumb .el-breadcrumb__inner), :deep(.dark-breadcrumb .el-breadcrumb__separator) { color: #94a3b8 !important; }
:deep(.dark-breadcrumb .el-breadcrumb__inner:hover) { color: #60a5fa !important; cursor: pointer; }

/* 卡片基础样式 */
.glass-card { background: rgba(255, 255, 255, 0.03); backdrop-filter: blur(25px); border: 1px solid rgba(255, 255, 255, 0.08); border-radius: 20px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); margin-bottom: 30px; }
:deep(.el-card) { background: transparent; border: none; color: #fff; }
:deep(.el-card__body) { padding: 0; }

/* 详情区上方 */
.detail-container { display: flex; gap: 40px; padding: 30px; }
.img-box { width: 400px; height: 400px; border: 1px solid rgba(255,255,255,0.1); border-radius: 12px; overflow: hidden; background: rgba(0,0,0,0.2); }
.main-img { width: 100%; height: 100%; object-fit: cover; transition: transform 0.4s ease; }
.img-box:hover .main-img { transform: scale(1.05); }

.info-box { flex: 1; display: flex; flex-direction: column; }
.title { font-size: 28px; font-weight: 800; color: #f8fafc; margin: 0 0 15px 0; }
.shop-bar { margin-bottom: 25px; display: flex; align-items: center; }
:deep(.dark-tag) { background: rgba(255,255,255,0.05); border-color: rgba(255,255,255,0.1); color: #cbd5e1; }

/* 分类标签高亮样式 */
.category-tag { margin-left: 12px; border: none; font-weight: bold; background: linear-gradient(135deg, #f59e0b, #d97706); color: #fff; }

.price-bar { background: linear-gradient(to right, rgba(59, 130, 246, 0.15), transparent); padding: 15px 20px; border-radius: 12px; color: #60a5fa; margin-bottom: 25px; border-left: 4px solid #3b82f6; }
.currency { font-size: 20px; margin-right: 5px; font-weight: bold; }
.price { font-size: 36px; font-weight: 900; font-family: monospace; }
.meta-row { color: #94a3b8; margin-bottom: 25px; display: flex; gap: 30px; font-size: 14px; }
.desc-preview { color: #cbd5e1; line-height: 1.6; margin-bottom: 30px; border-top: 1px solid rgba(255,255,255,0.08); padding-top: 20px; flex: 1; }

.actions { display: flex; gap: 15px; margin-top: auto; }
.glow-btn { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; font-weight: bold; color: white; box-shadow: 0 4px 15px rgba(59,130,246,0.4); transition: all 0.3s; padding: 0 40px; }
.glow-btn:hover { transform: translateY(-2px); box-shadow: 0 8px 25px rgba(59,130,246,0.6); color: white; }
.glass-btn { background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.2); color: #fff; transition: all 0.3s; padding: 0 30px;}
.glass-btn:hover { background: rgba(255,255,255,0.1); color: #60a5fa; border-color: #60a5fa; }

.detail-footer { padding: 30px; }
.detail-footer h3 { margin-top: 0; color: #f8fafc; border-bottom: 1px solid rgba(255,255,255,0.08); padding-bottom: 15px; margin-bottom: 20px; font-size: 20px; }
.rich-text { color: #cbd5e1; line-height: 1.8; font-size: 15px; min-height: 100px; }

.comment-section { padding: 30px; text-align: left !important; }
.comment-header h3 { margin-top: 0; color: #f8fafc; border-bottom: 1px solid rgba(255,255,255,0.08); padding-bottom: 15px; margin-bottom: 20px; font-size: 20px; text-align: left; }

.dark-avatar { border: 1px solid rgba(255,255,255,0.1); background: #1e293b; color: #cbd5e1; font-weight: bold; }

.publish-box { display: flex; gap: 20px; margin-bottom: 40px; align-items: flex-start; }
.input-wrapper { flex: 1; display: flex; flex-direction: column; align-items: stretch; gap: 10px; }
.publish-action { display: flex; justify-content: flex-start; width: 100%; }

:deep(.dark-textarea .el-textarea__inner) { background: rgba(0,0,0,0.2); box-shadow: none; border: 1px solid rgba(255,255,255,0.1); color: #fff; border-radius: 12px; padding: 12px 15px; font-size: 15px; text-align: left; }
:deep(.dark-textarea .el-textarea__inner:focus) { border-color: #3b82f6; }
.glow-btn-small { background: linear-gradient(135deg, #3b82f6, #8b5cf6); border: none; border-radius: 8px; font-weight: bold; color: white; padding: 8px 25px;}

.comment-list { display: flex; flex-direction: column; gap: 30px; text-align: left; }
.comment-item { display: flex; gap: 15px; border-bottom: 1px solid rgba(255,255,255,0.05); padding-bottom: 20px; }
.c-main-content { flex: 1; }

.c-user-info { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.c-name { color: #94a3b8; font-size: 15px; font-weight: bold; }
.c-time { color: #475569; font-size: 12px; }
.c-text { color: #e2e8f0; font-size: 15px; line-height: 1.6; margin-bottom: 10px; text-align: left; }

.c-actions, .r-actions { display: flex; gap: 15px; font-size: 13px; color: #64748b; }
.reply-btn { cursor: pointer; transition: 0.3s; }
.reply-btn:hover { color: #60a5fa; }

.replies-box { background: rgba(0,0,0,0.2); border-radius: 8px; padding: 15px; margin-top: 15px; display: flex; flex-direction: column; gap: 12px; border: 1px solid rgba(255,255,255,0.03); text-align: left; }
.reply-item { font-size: 14px; line-height: 1.5; }
.r-name { color: #60a5fa; font-weight: bold; cursor: pointer; }
.r-text-light { color: #64748b; font-size: 13px; }
.r-colon { color: #94a3b8; }
.r-text { color: #cbd5e1; }
.r-actions { display: flex; justify-content: space-between; align-items: center; margin-top: 5px; }
.r-time { font-size: 12px; color: #475569; }

.reply-input-area { margin-top: 15px; display: flex; justify-content: flex-start; }
:deep(.glass-input-small .el-input__wrapper) { background: rgba(0,0,0,0.3); border: 1px solid rgba(255,255,255,0.1); border-radius: 8px 0 0 8px; box-shadow: none; text-align: left;}
:deep(.glass-input-small .el-input__inner) { color: #fff; }
:deep(.glass-input-small .el-input-group__append) { background: #3b82f6; border: none; border-radius: 0 8px 8px 0; padding: 0;}
.send-reply-btn { color: white !important; font-weight: bold; padding: 0 20px;}
.send-reply-btn:hover { color: white !important; background: #2563eb !important;}

:deep(.dark-empty .el-empty__description p) { color: #64748b; }
</style>