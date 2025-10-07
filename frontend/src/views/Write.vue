<template>
  <div class="write-container">
    <el-form :model="postForm" :rules="rules" ref="postFormRef">
      <el-card class="write-card">
        <!-- 标题输入 -->
        <el-form-item prop="title">
          <el-input
            v-model="postForm.title"
            placeholder="请输入文章标题"
            class="title-input"
            :maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <!-- Markdown 编辑器 -->
        <el-form-item prop="content">
          <MdEditor.MdEditor
            v-model="postForm.content"
            @uploadImages="onUploadImages"
            :toolbars="toolbars"
            class="md-editor"
            preview
            showCodeRowNumber
          />
        </el-form-item>

        <!-- 图片上传区域 -->
        <el-form-item label="文章封面">
          <el-upload
            v-model:file-list="fileList"
            class="upload-demo"
            :action="uploadUrl"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :before-upload="beforeUpload"
            list-type="picture-card"
            :multiple="true"
            :limit="9"
          >
            <template #default>
              <el-icon><Plus /></el-icon>
            </template>
            <template #file="{ file }">
              <div class="upload-image-item">
                <img class="upload-image" :src="file.url" alt="文章图片" />
                <div class="upload-actions">
                  <el-button type="danger" link @click.stop="handleRemoveImage(file)">
                    删除
                  </el-button>
                  <el-button type="primary" link @click.stop="handlePreviewImage(file)">
                    预览
                  </el-button>
                </div>
              </div>
            </template>
          </el-upload>
        </el-form-item>

        <!-- 文章设置 -->
        <el-form-item label="文章设置" class="post-settings">
          <el-select v-model="postForm.visibility" placeholder="可见性设置" class="visibility-select">
            <el-option label="公开" value="PUBLIC" />
            <el-option label="仅好友可见" value="FRIENDS" />
            <el-option label="私密" value="PRIVATE" />
          </el-select>
        </el-form-item>

        <!-- 操作按钮 -->
        <el-form-item class="post-actions">
          <el-button type="info" @click="saveDraft" :loading="savingDraft">保存草稿</el-button>
          <el-button type="primary" @click="publishPost" :loading="publishing">发布文章</el-button>
        </el-form-item>
      </el-card>
    </el-form>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewVisible" title="图片预览" width="800px">
      <img :src="previewUrl" alt="预览图片" style="width: 100%;" />
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import * as MdEditor from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { createPost, updatePost, getPost, uploadImage } from '@/api/blog'

const router = useRouter()
const route = useRoute()
const postFormRef = ref(null)
const fileList = ref([])
const previewVisible = ref(false)
const previewUrl = ref('')
const publishing = ref(false)
const savingDraft = ref(false)

// 编辑器工具栏配置
const toolbars = [
  'bold',
  'underline',
  'italic',
  'strikethrough',
  '-',
  'title',
  'quote',
  'ordered-list',
  'unordered-list',
  '-',
  'link',
  'image',
  'table',
  '-',
  'preview',
  'fullscreen'
]

const postForm = reactive({
  title: '',
  content: '',
  visibility: 'PUBLIC',
  images: []
})

const rules = {
  title: [
    { required: true, message: '请输入文章标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度应在 2 到 100 个字符之间', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入文章内容', trigger: 'blur' },
    { min: 10, message: '文章内容至少需要 10 个字符', trigger: 'blur' }
  ]
}

// 计算上传 URL 和请求头
const uploadUrl = computed(() => '/api/images/upload')
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${localStorage.getItem('token')}`
}))

// 图片上传前的验证
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }
  return true
}

// 处理 Markdown 编辑器的图片上传
const onUploadImages = async (files) => {
  try {
    const uploadPromises = Array.from(files).map(async file => {
      const formData = new FormData()
      formData.append('file', file)
      const response = await uploadImage(formData)
      return response.data.url
    })
    const urls = await Promise.all(uploadPromises)
    return urls
  } catch (error) {
    ElMessage.error('图片上传失败')
    return []
  }
}

// 处理封面图片上传成功
const handleUploadSuccess = (result, uploadFile) => {
  uploadFile.url = result.url
  postForm.images.push(result.url)
  ElMessage.success('图片上传成功')
}

// 处理封面图片上传失败
const handleUploadError = () => {
  ElMessage.error('图片上传失败，请重试')
}

// 移除图片
const handleRemoveImage = (file) => {
  const index = postForm.images.indexOf(file.url)
  if (index > -1) {
    postForm.images.splice(index, 1)
  }
  const fileIndex = fileList.value.indexOf(file)
  if (fileIndex > -1) {
    fileList.value.splice(fileIndex, 1)
  }
}

// 预览图片
const handlePreviewImage = (file) => {
  previewUrl.value = file.url
  previewVisible.value = true
}

// 发布文章
const publishPost = async () => {
  if (!postFormRef.value) return

  try {
    await postFormRef.value.validate()
    publishing.value = true

    const postData = {
      title: postForm.title,
      content: postForm.content,
      visibility: postForm.visibility,
      images: postForm.images
    }

    if (route.query.id) {
      const result = await updatePost(route.query.id, postData)
      ElMessage.success(result.message || '文章更新成功')
    } else {
      const result = await createPost(postData)
      ElMessage.success(result.message || '文章发布成功')
    }

    router.push('/')
  } catch (error) {
    ElMessage.error(error.message || '发布失败，请重试')
  } finally {
    publishing.value = false
  }
}

// 保存草稿
const saveDraft = async () => {
  try {
    savingDraft.value = true
    // TODO: 实现草稿功能
    ElMessage.success('草稿保存成功')
  } catch (error) {
    ElMessage.error('保存失败，请重试')
  } finally {
    savingDraft.value = false
  }
}

// 如果是编辑模式，加载文章数据
onMounted(async () => {
  if (route.query.id) {
    try {
      const post = await getPost(route.query.id)
      postForm.title = post.title
      postForm.content = post.content
      postForm.visibility = post.visibility
      if (post.images && post.images.length > 0) {
        postForm.images = post.images
        fileList.value = post.images.map(url => ({
          url,
          name: url.split('/').pop()
        }))
      }
    } catch (error) {
      ElMessage.error('加载文章失败')
      router.push('/')
    }
  }
})
</script>

<style scoped>
.write-container {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.write-card {
  background-color: #fff;
  border-radius: 8px;
  padding: 20px;
}

.title-input {
  font-size: 24px;
  margin-bottom: 20px;
}

.title-input :deep(.el-input__inner) {
  font-size: 24px;
  padding: 12px;
  height: auto;
}

.md-editor {
  min-height: 500px;
  margin-bottom: 20px;
}

.upload-demo {
  margin-bottom: 20px;
}

.upload-image-item {
  position: relative;
  width: 100%;
  height: 100%;
}

.upload-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background-color: rgba(0, 0, 0, 0.6);
  padding: 4px;
  display: flex;
  justify-content: space-around;
  opacity: 0;
  transition: opacity 0.3s;
}

.upload-image-item:hover .upload-actions {
  opacity: 1;
}

.post-settings {
  margin-top: 20px;
}

.visibility-select {
  width: 200px;
}

.post-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.el-upload--picture-card) {
  width: 120px;
  height: 120px;
  line-height: 120px;
}

:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 120px;
  height: 120px;
}
</style>