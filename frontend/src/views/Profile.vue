//src/views/Profile.vue
<template>
  <div class="profile-page">
    <el-card class="profile-card">
      <div class="profile-header">
        <el-avatar 
          :size="100" 
          :src="userStore.user?.avatar || '/default-avatar.png'"
          @click="triggerAvatarUpload"
        ></el-avatar>
        <input 
          type="file" 
          ref="avatarInput" 
          style="display: none" 
          accept="image/*"
          @change="handleAvatarChange"
        >
      </div>

      <el-form 
        ref="formRef"
        :model="profileForm" 
        :rules="rules"
        label-width="100px"
        class="profile-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="profileForm.username" />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input v-model="profileForm.email" />
        </el-form-item>

        <el-form-item label="个人简介" prop="bio">
          <el-input 
            v-model="profileForm.bio" 
            type="textarea" 
            :rows="4"
            placeholder="介绍一下你自己..."
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit">保存更改</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="password-card">
      <template #header>
        <div class="card-header">
          <span>修改密码</span>
        </div>
      </template>

      <el-form 
        ref="passwordFormRef"
        :model="passwordForm"
        :rules="passwordRules"
        label-width="100px"
      >
        <el-form-item label="当前密码" prop="currentPassword">
          <el-input 
            v-model="passwordForm.currentPassword" 
            type="password" 
            show-password
          />
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="passwordForm.newPassword" 
            type="password" 
            show-password
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="passwordForm.confirmPassword" 
            type="password" 
            show-password
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handlePasswordChange">更新密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateUserInfo, changePassword } from '@/api/auth'

const userStore = useUserStore()
const formRef = ref(null)
const passwordFormRef = ref(null)
const avatarInput = ref(null)

const profileForm = reactive({
  username: '',
  email: '',
  bio: ''
})

const passwordForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱地址', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  bio: [
    { max: 200, message: '简介不能超过200个字符', trigger: 'blur' }
  ]
}

const passwordRules = {
  currentPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能小于6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// 加载用户信息
const loadUserProfile = () => {
  const user = userStore.user
  if (user) {
    profileForm.username = user.username
    profileForm.email = user.email || ''
    profileForm.bio = user.bio || ''
  }
}

// 处理表单提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    const response = await updateUserInfo(profileForm)
    if (response.data) {
      userStore.user = { ...userStore.user, ...response.data }
      ElMessage.success('个人资料更新成功')
    }
  } catch (error) {
    console.error('更新个人资料失败:', error)
    ElMessage.error('更新个人资料失败')
  }
}

// 处理密码修改
const handlePasswordChange = async () => {
  if (!passwordFormRef.value) return
  
  try {
    await passwordFormRef.value.validate()
    
    await changePassword({
      currentPassword: passwordForm.currentPassword,
      newPassword: passwordForm.newPassword
    })
    
    ElMessage.success('密码修改成功')
    // 清空表单
    passwordForm.currentPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    
  } catch (error) {
    console.error('密码修改失败:', error)
    ElMessage.error(error.response?.data?.message || '密码修改失败')
  }
}

// 触发头像上传
const triggerAvatarUpload = () => {
  avatarInput.value.click()
}

// 处理头像更改
const handleAvatarChange = async (event) => {
  const file = event.target.files[0]
  if (!file) return
  
  // TODO: 实现头像上传功能
  // const formData = new FormData()
  // formData.append('avatar', file)
  // await updateAvatar(formData)
}

onMounted(() => {
  loadUserProfile()
})
</script>

<style lang="scss" scoped>
.profile-page {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 20px;
}

.profile-card {
  margin-bottom: 20px;
}

.profile-header {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
  
  .el-avatar {
    cursor: pointer;
    transition: transform 0.3s;
    
    &:hover {
      transform: scale(1.05);
    }
  }
}

.profile-form {
  max-width: 500px;
  margin: 0 auto;
}

.password-card {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
        &lt;el-form-item label="用户名" prop="username"&gt;
          &lt;el-input v-model="profileForm.username" disabled&gt;&lt;/el-input&gt;
        &lt;/el-form-item&gt;

        &lt;el-form-item label="头像" prop="avatar"&gt;
          &lt;div class="avatar-uploader"&gt;
            &lt;el-upload
              class="avatar-upload"
              :show-file-list="false"
              :before-upload="beforeAvatarUpload"
              :http-request="handleAvatarUpload"&gt;
              &lt;img v-if="profileForm.avatar" :src="profileForm.avatar" class="avatar" alt="avatar"&gt;
              &lt;el-icon v-else class="avatar-uploader-icon"&gt;&lt;Plus /&gt;&lt;/el-icon&gt;
            &lt;/el-upload&gt;
          &lt;/div&gt;
        &lt;/el-form-item&gt;

        &lt;el-form-item label="个人简介" prop="bio"&gt;
          &lt;el-input
            v-model="profileForm.bio"
            type="textarea"
            :rows="4"
            placeholder="请输入个人简介"&gt;
          &lt;/el-input&gt;
        &lt;/el-form-item&gt;

        &lt;el-form-item&gt;
          &lt;el-button type="primary" @click="handleSubmit" :loading="loading"&gt;保存修改&lt;/el-button&gt;
        &lt;/el-form-item&gt;
      &lt;/el-form&gt;
    &lt;/el-card&gt;

    &lt;el-card class="posts-card"&gt;
      &lt;template #header&gt;
        &lt;div class="posts-header"&gt;
          &lt;h3&gt;我的文章&lt;/h3&gt;
        &lt;/div&gt;
      &lt;/template&gt;

      &lt;div v-if="posts.length === 0" class="no-posts"&gt;
        还没有发布过文章
      &lt;/div&gt;
      
      &lt;div v-else class="posts-list"&gt;
        &lt;el-card v-for="post in posts" :key="post.id" class="post-item"&gt;
          &lt;div class="post-title" @click="viewPost(post.id)"&gt;{{ post.title }}&lt;/div&gt;
          &lt;div class="post-meta"&gt;
            &lt;span&gt;{{ formatTime(post.createTime) }}&lt;/span&gt;
            &lt;span&gt;{{ post.likes }} 点赞&lt;/span&gt;
          &lt;/div&gt;
          &lt;div class="post-actions"&gt;
            &lt;el-button type="primary" link @click="editPost(post.id)"&gt;编辑&lt;/el-button&gt;
            &lt;el-button type="danger" link @click="confirmDelete(post.id)"&gt;删除&lt;/el-button&gt;
          &lt;/div&gt;
        &lt;/el-card&gt;
      &lt;/div&gt;
    &lt;/el-card&gt;
  &lt;/div&gt;
&lt;/template&gt;

&lt;script setup&gt;
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { uploadImage } from '@/api/blog'
import { formatTime } from '@/utils/time'

const router = useRouter()
const userStore = useUserStore()
const profileFormRef = ref(null)
const loading = ref(false)
const posts = ref([])

const profileForm = reactive({
  username: userStore.user?.username || '',
  avatar: userStore.user?.avatar || '',
  bio: userStore.user?.bio || ''
})

const rules = {
  bio: [
    { max: 200, message: '个人简介不能超过200个字符', trigger: 'blur' }
  ]
}

// 头像上传前的验证
const beforeAvatarUpload = (file) => {
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJpgOrPng) {
    ElMessage.error('头像只能是 JPG 或 PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB!')
    return false
  }
  return true
}

// 处理头像上传
const handleAvatarUpload = async (options) => {
  try {
    const response = await uploadImage(options.file)
    profileForm.avatar = response.data.url
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

// 获取用户文章列表
const fetchUserPosts = async () => {
  try {
    const response = await userStore.getUserPosts()
    posts.value = response.data
  } catch (error) {
    ElMessage.error('获取文章列表失败')
  }
}

// 提交个人资料修改
const handleSubmit = async () => {
  if (!profileFormRef.value) return

  try {
    await profileFormRef.value.validate()
    loading.value = true

    await userStore.updateProfile({
      avatar: profileForm.avatar,
      bio: profileForm.bio
    })

    ElMessage.success('个人资料更新成功')
  } catch (error) {
    if (error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    } else {
      ElMessage.error('更新失败，请重试')
    }
  } finally {
    loading.value = false
  }
}

// 查看文章详情
const viewPost = (postId) => {
  router.push(`/post/${postId}`)
}

// 编辑文章
const editPost = (postId) => {
  router.push(`/write?id=${postId}`)
}

// 确认删除文章
const confirmDelete = (postId) => {
  ElMessageBox.confirm(
    '确定要删除这篇文章吗？此操作不可恢复',
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await userStore.deletePost(postId)
      ElMessage.success('文章删除成功')
      // 重新获取文章列表
      fetchUserPosts()
    } catch (error) {
      ElMessage.error('删除失败，请重试')
    }
  }).catch(() => {})
}

onMounted(() => {
  fetchUserPosts()
})
&lt;/script&gt;

&lt;style scoped&gt;
.profile-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 20px;
}

.profile-card {
  margin-bottom: 20px;
}

.profile-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-uploader {
  display: flex;
  justify-content: center;
}

.avatar-upload {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.avatar-upload:hover {
  border-color: #409eff;
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 100px;
  height: 100px;
  line-height: 100px;
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  display: block;
  object-fit: cover;
}

.posts-card {
  margin-top: 20px;
}

.no-posts {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}

.post-item {
  margin-bottom: 15px;
}

.post-item:last-child {
  margin-bottom: 0;
}

.post-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
  cursor: pointer;
}

.post-title:hover {
  color: #409eff;
}

.post-meta {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.post-meta span {
  margin-right: 15px;
}

.post-actions {
  display: flex;
  gap: 10px;
}
&lt;/style&gt;