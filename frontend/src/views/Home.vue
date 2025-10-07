//src/views/Home.vue
<template>
  <div class="home">
    <el-card class="filter-card">
      <div class="filter-section">
        <el-button type="primary" icon="el-icon-edit" @click="goToWrite" class="write-button">
          写文章
        </el-button>
        <el-radio-group v-model="sortBy" @change="handleSortChange">
          <el-radio-button label="time">最新发布</el-radio-button>
          <el-radio-button label="likes">最多点赞</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <div class="blog-list">
      <el-card v-for="post in posts" :key="post.id" class="blog-card">
        <div class="blog-header">
          <h2 class="blog-title" @click="viewPost(post.id)">{{ post.title }}</h2>
          <div class="blog-meta">
            <el-avatar :size="24" :src="post.author?.avatar || '/default-avatar.png'"></el-avatar>
            <span class="author-name">{{ post.author?.username || '未知用户' }}</span>
            <span class="publish-time">{{ formatTime(post.createTime) }}</span>
          </div>
        </div>

        <div class="blog-content-preview" @click="viewPost(post.id)">
          {{ truncateContent(post.content) }}
        </div>

        <div class="blog-footer">
          <div class="like-section">
            <el-button 
              :type="post.isLiked ? 'danger' : 'default'"
              :icon="post.isLiked ? 'el-icon-star-on' : 'el-icon-star-off'"
              circle
              @click="handleLike(post)"
            ></el-button>
            <span class="like-count">{{ post.likeCount }}</span>
          </div>
        </div>
      </el-card>

      <div class="pagination-container">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getPosts, likePost } from '@/api/blog'
import { formatDistance } from 'date-fns'
import { zhCN } from 'date-fns/locale'

const router = useRouter()
const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const sortBy = ref('time')
const isComponentMounted = ref(true)
const controller = ref(null)

const loadPosts = async () => {
  // 取消之前的请求
  if (controller.value) {
    controller.value.abort()
  }
  
  // 创建新的 AbortController
  controller.value = new AbortController()
  
  try {
    const data = await getPosts({
      page: currentPage.value - 1,
      size: pageSize.value,
      sort: sortBy.value === 'time' ? 'createTime,desc' : 'likeCount,desc'
    }, controller.value.signal)
    
    if (!isComponentMounted.value) return
    
    if (Array.isArray(data)) {
      // 如果返回的是数组
      posts.value = data
      total.value = data.length
    } else if (data && data.content) {
      // 如果返回的是分页对象
      posts.value = data.content
      total.value = data.totalElements
    } else {
      // 如果数据结构不符合预期
      console.error('Unexpected response format:', data)
      posts.value = []
      total.value = 0
    }
  } catch (error) {
    if (!isComponentMounted.value) return
    if (error.name === 'AbortError') return
    
    console.error('Failed to load posts:', error)
    ElMessage.error('加载博客列表失败')
  }
}

const handleSortChange = () => {
  currentPage.value = 1
  loadPosts()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadPosts()
}

const handleLike = async (post) => {
  if (!isComponentMounted.value) return
  
  try {
    const response = await likePost(post.id)
    if (!isComponentMounted.value) return
    
    post.likeCount = response.data.likeCount
    post.isLiked = response.data.isLiked
    ElMessage.success(post.isLiked ? '点赞成功' : '已取消点赞')
  } catch (error) {
    if (!isComponentMounted.value) return
    
    console.error('Like operation failed:', error)
    ElMessage.error('操作失败')
  }
}

const viewPost = (id) => {
  router.push(`/post/${id}`)
}

const goToWrite = () => {
  router.push('/write')
}

const truncateContent = (content) => {
  // 移除 Markdown 标记，只保留纯文本
  const plainText = content.replace(/[#*`~>]/g, '').replace(/\[.*?\]\(.*?\)/g, '')
  return plainText.length > 200 ? plainText.slice(0, 200) + '...' : plainText
}

const formatTime = (time) => {
  return formatDistance(new Date(time), new Date(), { 
    addSuffix: true,
    locale: zhCN
  })
}

onMounted(() => {
  isComponentMounted.value = true
  loadPosts()
})

onUnmounted(() => {
  isComponentMounted.value = false
  if (controller.value) {
    controller.value.abort()
  }
})
</script>

<style lang="scss" scoped>
.home {
  max-width: 960px;
  margin: 0 auto;
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
  
  .filter-section {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .write-button {
      margin-right: 20px;
    }
  }
}

.blog-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }
}

.blog-header {
  margin-bottom: 16px;

  .blog-title {
    margin: 0 0 12px;
    font-size: 1.5em;
    color: #303133;
    
    &:hover {
      color: #409EFF;
    }
  }
}

.blog-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
  font-size: 14px;

  .author-name {
    color: #606266;
    font-weight: 500;
  }
}

.blog-content-preview {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 16px;
  font-size: 14px;
}

.blog-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
}

.like-section {
  display: flex;
  align-items: center;
  gap: 8px;

  .like-count {
    color: #606266;
    font-size: 14px;
  }
}

.pagination-container {
  margin-top: 32px;
  display: flex;
  justify-content: center;
}
</style>