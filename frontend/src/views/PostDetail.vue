//src/views/PostDetail.vue
<template>
  <div class="post-detail">
    <el-card class="post-container" v-if="post">
      <div class="post-header">
        <h1 class="post-title">{{ post.title }}</h1>
        <div class="post-meta">
          <div class="author-info">
            <el-avatar :size="32" :src="post.author.avatar"></el-avatar>
            <span class="author-name">{{ post.author.username }}</span>
          </div>
          <div class="post-actions">
            <el-button-group>
              <el-button
                @click="handleShare('wechat')"
                icon="WechatFilled"
                text
                title="分享到微信"
              />
              <el-button
                @click="handleShare('weibo')"
                icon="Position"
                text
                title="分享到微博"
              />
              <el-button
                @click="copyLink"
                icon="Link"
                text
                title="复制链接"
              />
            </el-button-group>
            <el-tag 
              :type="getVisibilityTag(post.visibility).type" 
              size="small"
            >
              {{ getVisibilityTag(post.visibility).label }}
            </el-tag>
          </div>
        </div>
      </div>

      <div class="post-content">
        <md-editor
          v-model="post.content"
          preview-only
        />
      </div>

      <div class="post-footer">
        <div class="like-section">
          <el-button
            :type="post.isLiked ? 'danger' : 'default'"
            size="large"
            @click="handleLike"
          >
            <template #icon>
              <el-icon><Star /></el-icon>
            </template>
            {{ post.likeCount }} 点赞
          </el-button>
        </div>

        <!-- 作者操作按钮 -->
        <div class="author-actions" v-if="isAuthor">
          <el-button 
            type="primary" 
            plain
            @click="handleEdit"
          >
            编辑
          </el-button>
          <el-button 
            type="danger" 
            plain
            @click="handleDelete"
          >
            删除
          </el-button>
        </div>
      </div>
      
      <!-- 评论区 -->
      <CommentSection :post-id="post.id" />
    </el-card>

    <!-- 删除确认对话框 -->
    <el-dialog
      v-model="deleteDialogVisible"
      title="确认删除"
      width="30%"
    >
      <span>确定要删除这篇博客吗？此操作不可撤销。</span>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="deleteDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmDelete" :loading="deleting">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 分享弹窗 -->
    <el-dialog
      v-model="shareDialogVisible"
      :title="shareType === 'wechat' ? '微信分享' : '微博分享'"
      width="360px"
    >
      <div class="share-dialog-content">
        <div v-if="shareType === 'wechat'">
          <div class="qrcode-container" ref="qrcodeContainer"></div>
          <p class="share-tip">使用微信扫描二维码分享</p>
        </div>
        <div v-else>
          <p class="share-tip">即将跳转到微博分享页面</p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, WechatFilled, Position, Link } from '@element-plus/icons-vue'
import { fetchPost, likePost, deletePost } from '@/api/blog'
import { useUserStore } from '@/stores/user'
import { formatDistance } from 'date-fns'
import { zhCN } from 'date-fns/locale'
import QRCode from 'qrcode'
import CommentSection from '@/components/CommentSection.vue'
import MdEditor from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const post = ref(null)
const deleteDialogVisible = ref(false)
const deleting = ref(false)
const shareDialogVisible = ref(false)
const shareType = ref('')
const qrcodeContainer = ref(null)

// 处理分享
const handleShare = async (type) => {
  shareType.value = type
  const shareUrl = window.location.href
  
  if (type === 'wechat') {
    shareDialogVisible.value = true
    await nextTick()
    // 生成二维码
    await QRCode.toCanvas(qrcodeContainer.value, shareUrl, {
      width: 200,
      margin: 1,
      color: {
        dark: '#000000',
        light: '#ffffff'
      }
    })
  } else if (type === 'weibo') {
    const weiboUrl = `http://service.weibo.com/share/share.php?url=${encodeURIComponent(shareUrl)}&title=${encodeURIComponent(post.value.title)}`
    window.open(weiboUrl, '_blank')
  }
}

// 复制链接
const copyLink = async () => {
  try {
    await navigator.clipboard.writeText(window.location.href)
    ElMessage.success('链接已复制到剪贴板')
  } catch (error) {
    console.error('Failed to copy:', error)
    ElMessage.error('复制失败')
  }
}

// 判断当前用户是否是作者
const isAuthor = computed(() => {
  if (!post.value || !userStore.user) return false
  return post.value.author.id === userStore.user.id
})

// 获取文章详情
const loadPost = async () => {
  try {
    const response = await fetchPost(route.params.id)
    post.value = response.data
  } catch (error) {
    console.error('Failed to load post:', error)
    ElMessage.error('加载博客详情失败')
    router.push('/')
  }
}

// 处理点赞
const handleLike = async () => {
  try {
    const response = await likePost(post.value.id)
    post.value.likeCount = response.data.likeCount
    post.value.isLiked = response.data.isLiked
    ElMessage.success(post.value.isLiked ? '点赞成功' : '已取消点赞')
  } catch (error) {
    console.error('Like operation failed:', error)
    ElMessage.error('操作失败')
  }
}

// 处理编辑
const handleEdit = () => {
  router.push(`/edit/${post.value.id}`)
}

// 处理删除
const handleDelete = () => {
  deleteDialogVisible.value = true
}

// 确认删除
const confirmDelete = async () => {
  try {
    deleting.value = true
    await deletePost(post.value.id)
    ElMessage.success('博客已删除')
    router.push('/')
  } catch (error) {
    console.error('Delete failed:', error)
    ElMessage.error('删除失败')
  } finally {
    deleting.value = false
    deleteDialogVisible.value = false
  }
}

// 格式化时间
const formatTime = (time) => {
  return formatDistance(new Date(time), new Date(), {
    addSuffix: true,
    locale: zhCN
  })
}

// 获取可见性标签配置
const getVisibilityTag = (visibility) => {
  const config = {
    'PUBLIC': { type: 'success', label: '公开' },
    'FRIENDS': { type: 'warning', label: '好友可见' },
    'PRIVATE': { type: 'info', label: '仅自己可见' }
  }
  return config[visibility] || { type: 'info', label: '未知' }
}

onMounted(() => {
  loadPost()
})
</script>

<style lang="scss" scoped>
.post-detail {
  max-width: 960px;
  margin: 0 auto;
  padding: 20px;
}

.post-container {
  .post-header {
    margin-bottom: 32px;

    .post-title {
      font-size: 2em;
      color: #303133;
      margin: 0 0 20px;
    }

    .post-meta {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .author-info {
        display: flex;
        align-items: center;
        gap: 12px;

        .author-name {
          font-size: 16px;
          font-weight: 500;
          color: #606266;
        }
      }

      .post-actions {
        display: flex;
        align-items: center;
        gap: 16px;

        .el-button-group {
          margin-right: 16px;
        }
      }
    }

    .share-dialog-content {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 20px 0;

      .qrcode-container {
        margin-bottom: 16px;
        canvas {
          display: block;
          margin: 0 auto;
        }
      }

      .share-tip {
        color: #606266;
        font-size: 14px;
        text-align: center;
        margin: 0;
      }
    }
  }

  .post-content {
    margin: 32px 0;
    font-size: 16px;
    line-height: 1.8;
    color: #303133;

    :deep(img) {
      max-width: 100%;
      height: auto;
    }

    :deep(pre) {
      background-color: #f8f9fa;
      padding: 16px;
      border-radius: 4px;
      overflow-x: auto;
    }
  }

  .post-footer {
    margin-top: 40px;
    padding-top: 24px;
    border-top: 1px solid #EBEEF5;
    display: flex;
    justify-content: space-between;
    align-items: center;

    .like-section {
      .el-button {
        padding: 12px 24px;
      }
    }

    .author-actions {
      display: flex;
      gap: 12px;
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 20px;
}
</style>