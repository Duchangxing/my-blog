<template>
  <div class="app-header">
    <div class="logo">
      <router-link to="/">MyBlog</router-link>
    </div>
    
    <div class="menu">
      <el-menu mode="horizontal" router>
        <el-menu-item index="/">首页</el-menu-item>
        <el-menu-item index="/posts">博客</el-menu-item>
      </el-menu>
    </div>

    <div class="user-actions" v-if="!isLoggedIn">
      <el-button type="primary" @click="$router.push('/login')">登录</el-button>
      <el-button @click="$router.push('/register')">注册</el-button>
    </div>

    <div class="user-info" v-else>
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-dropdown">
          {{ userStore.username }}
          <el-icon><arrow-down /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="write">写文章</el-dropdown-item>
            <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ArrowDown } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const isLoggedIn = computed(() => userStore.isLoggedIn)

const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'write':
      router.push('/write')
      break
    case 'logout':
      await userStore.logout()
      ElMessage.success('退出登录成功')
      router.push('/login')
      break
  }
}
</script>

<style lang="scss" scoped>
.app-header {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  background: #fff;

  .logo {
    width: 120px;
    font-size: 20px;
    font-weight: bold;
    
    a {
      color: #303133;
      text-decoration: none;
    }
  }

  .menu {
    flex: 1;
    margin-left: 20px;
  }

  .user-actions {
    display: flex;
    gap: 10px;
  }

  .user-info {
    .user-dropdown {
      cursor: pointer;
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }
}
</style>