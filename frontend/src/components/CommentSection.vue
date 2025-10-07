//src/components/CommentSection.vue
<template>
  <div class="comment-section">
    <h3>评论 ({{ totalComments }})</h3>
    
    <!-- 评论输入框 -->
    <div class="comment-input" v-if="!replyTo">
      <el-input
        v-model="commentContent"
        type="textarea"
        :rows="3"
        placeholder="写下你的评论..."
        @focus="handleCommentFocus"
      />
      <div class="comment-actions">
        <el-button 
          type="primary" 
          @click="submitComment"
          :loading="submitting"
        >
          发表评论
        </el-button>
      </div>
    </div>

    <!-- 回复框 -->
    <div v-if="replyTo" class="reply-box">
      <div class="reply-header">
        回复 {{ replyTo.author.username }}：
        <el-button 
          link 
          type="primary" 
          @click="cancelReply"
        >
          取消
        </el-button>
      </div>
      <el-input
        v-model="commentContent"
        type="textarea"
        :rows="3"
        placeholder="写下你的回复..."
      />
      <div class="comment-actions">
        <el-button 
          type="primary" 
          @click="submitReply"
          :loading="submitting"
        >
          发表回复
        </el-button>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comment-list">
      <div v-for="comment in comments" :key="comment.id" class="comment-item">
        <div class="comment-header">
          <el-avatar :size="32" :src="comment.author.avatar" />
          <div class="comment-info">
            <span class="author-name">{{ comment.author.username }}</span>
            <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
          </div>
        </div>
        
        <div class="comment-content">
          {{ comment.content }}
        </div>
        
        <div class="comment-footer">
          <el-button 
            link 
            type="primary" 
            @click="handleReply(comment)"
          >
            回复
          </el-button>
          
          <el-button 
            v-if="canDelete(comment)"
            link 
            type="danger" 
            @click="handleDelete(comment)"
          >
            删除
          </el-button>
        </div>

        <!-- 回复列表 -->
        <div class="replies" v-if="comment.replies && comment.replies.length">
          <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
            <div class="comment-header">
              <el-avatar :size="24" :src="reply.author.avatar" />
              <div class="comment-info">
                <span class="author-name">{{ reply.author.username }}</span>
                <span class="comment-time">{{ formatTime(reply.createTime) }}</span>
              </div>
            </div>
            
            <div class="comment-content">
              {{ reply.content }}
            </div>
            
            <div class="comment-footer">
              <el-button 
                link 
                type="primary" 
                @click="handleReply(comment, reply)"
              >
                回复
              </el-button>
              
              <el-button 
                v-if="canDelete(reply)"
                link 
                type="danger" 
                @click="handleDelete(reply)"
              >
                删除
              </el-button>
            </div>
          </div>

          <el-button 
            v-if="comment.hasMoreReplies"
            link 
            type="primary"
            @click="loadMoreReplies(comment)"
          >
            加载更多回复
          </el-button>
        </div>
      </div>

      <!-- 加载更多评论 -->
      <el-button 
        v-if="hasMore"
        link 
        type="primary"
        @click="loadMoreComments"
      >
        加载更多评论
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDistance } from 'date-fns'
import { zhCN } from 'date-fns/locale'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  postId: {
    type: Number,
    required: true
  }
})

const userStore = useUserStore()
const router = useRouter()

const comments = ref([])
const totalComments = ref(0)
const currentPage = ref(0)
const hasMore = ref(false)
const commentContent = ref('')
const submitting = ref(false)
const replyTo = ref(null)

// 加载评论
const loadComments = async (page = 0) => {
  try {
    const response = await fetch(`/api/comments/post/${props.postId}?page=${page}&size=10`)
    const data = await response.json()
    
    if (page === 0) {
      comments.value = data.content
    } else {
      comments.value.push(...data.content)
    }
    
    totalComments.value = data.totalElements
    hasMore.value = !data.last
    currentPage.value = page
  } catch (error) {
    console.error('Failed to load comments:', error)
    ElMessage.error('加载评论失败')
  }
}

// 加载回复
const loadReplies = async (comment, page = 0) => {
  try {
    const response = await fetch(`/api/comments/replies/${comment.id}?page=${page}&size=5`)
    const data = await response.json()
    
    if (!comment.replies) {
      comment.replies = []
    }
    
    if (page === 0) {
      comment.replies = data.content
    } else {
      comment.replies.push(...data.content)
    }
    
    comment.hasMoreReplies = !data.last
  } catch (error) {
    console.error('Failed to load replies:', error)
    ElMessage.error('加载回复失败')
  }
}

// 发表评论
const submitComment = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  try {
    submitting.value = true
    const response = await fetch('/api/comments', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        postId: props.postId,
        content: commentContent.value
      })
    })

    const newComment = await response.json()
    comments.value.unshift(newComment)
    totalComments.value++
    commentContent.value = ''
    ElMessage.success('评论发表成功')
  } catch (error) {
    console.error('Failed to submit comment:', error)
    ElMessage.error('评论发表失败')
  } finally {
    submitting.value = false
  }
}

// 发表回复
const submitReply = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  try {
    submitting.value = true
    const response = await fetch('/api/comments', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        postId: props.postId,
        parentId: replyTo.value.id,
        content: commentContent.value
      })
    })

    const newReply = await response.json()
    
    // 添加到回复列表
    const parentComment = comments.value.find(c => c.id === replyTo.value.id)
    if (parentComment) {
      if (!parentComment.replies) {
        parentComment.replies = []
      }
      parentComment.replies.push(newReply)
    }
    
    commentContent.value = ''
    replyTo.value = null
    ElMessage.success('回复发表成功')
  } catch (error) {
    console.error('Failed to submit reply:', error)
    ElMessage.error('回复发表失败')
  } finally {
    submitting.value = false
  }
}

// 处理回复
const handleReply = (comment, reply = null) => {
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  replyTo.value = reply || comment
}

// 取消回复
const cancelReply = () => {
  replyTo.value = null
  commentContent.value = ''
}

// 处理删除
const handleDelete = async (comment) => {
  try {
    await ElMessageBox.confirm('确定要删除这条评论吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await fetch(`/api/comments/${comment.id}`, {
      method: 'DELETE'
    })

    if (comment.parentId) {
      // 删除回复
      const parentComment = comments.value.find(c => c.id === comment.parentId)
      if (parentComment && parentComment.replies) {
        const index = parentComment.replies.findIndex(r => r.id === comment.id)
        if (index > -1) {
          parentComment.replies.splice(index, 1)
        }
      }
    } else {
      // 删除主评论
      const index = comments.value.findIndex(c => c.id === comment.id)
      if (index > -1) {
        comments.value.splice(index, 1)
      }
    }
    
    totalComments.value--
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete comment:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 检查是否可以删除评论
const canDelete = (comment) => {
  return userStore.isLoggedIn && comment.author.id === userStore.user.id
}

// 加载更多评论
const loadMoreComments = () => {
  loadComments(currentPage.value + 1)
}

// 加载更多回复
const loadMoreReplies = (comment) => {
  const currentPage = Math.ceil(comment.replies.length / 5)
  loadReplies(comment, currentPage)
}

// 格式化时间
const formatTime = (time) => {
  return formatDistance(new Date(time), new Date(), {
    addSuffix: true,
    locale: zhCN
  })
}

onMounted(() => {
  loadComments()
})
</script>

<style lang="scss" scoped>
.comment-section {
  margin-top: 40px;
  padding-top: 24px;
  border-top: 1px solid #EBEEF5;

  h3 {
    margin-bottom: 24px;
    font-weight: 500;
    color: #303133;
  }
}

.comment-input, .reply-box {
  margin-bottom: 32px;

  .comment-actions {
    margin-top: 12px;
    display: flex;
    justify-content: flex-end;
  }
}

.reply-box {
  .reply-header {
    margin-bottom: 8px;
    color: #606266;
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.comment-list {
  .comment-item {
    margin-bottom: 24px;
    padding-bottom: 24px;
    border-bottom: 1px solid #EBEEF5;

    &:last-child {
      border-bottom: none;
    }
  }
}

.comment-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;

  .comment-info {
    margin-left: 12px;
    
    .author-name {
      font-weight: 500;
      color: #303133;
      margin-right: 8px;
    }
    
    .comment-time {
      font-size: 12px;
      color: #909399;
    }
  }
}

.comment-content {
  margin: 8px 0;
  color: #303133;
  line-height: 1.6;
}

.comment-footer {
  margin-top: 8px;
  display: flex;
  gap: 16px;
}

.replies {
  margin-top: 16px;
  margin-left: 32px;
  padding-left: 16px;
  border-left: 2px solid #EBEEF5;

  .reply-item {
    margin-bottom: 16px;

    &:last-child {
      margin-bottom: 8px;
    }
  }
}
</style>