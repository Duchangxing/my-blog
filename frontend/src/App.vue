<template>
  <el-container class="layout-container">
    <el-header class="header">
      <nav class="navbar">
        <router-link to="/" class="logo">
          <el-icon class="logo-icon"><Document /></el-icon>
          <span class="logo-text">MyBlog</span>
        </router-link>
        <div class="nav-links">
          <template v-if="!isLoggedIn">
            <router-link to="/login" class="nav-link">
              <el-icon><UserFilled /></el-icon>
              <span>登录</span>
            </router-link>
            <router-link to="/register" class="nav-link">
              <el-icon><User /></el-icon>
              <span>注册</span>
            </router-link>
          </template>
          <template v-else>
            <router-link to="/write" class="nav-link">
              <el-icon><EditPen /></el-icon>
              <span>写文章</span>
            </router-link>
            <router-link to="/profile" class="nav-link">
              <el-icon><Avatar /></el-icon>
              <span>个人中心</span>
            </router-link>
            <a @click="logout" href="#" class="nav-link">
              <el-icon><SwitchButton /></el-icon>
              <span>登出</span>
            </a>
          </template>
        </div>
      </nav>
    </el-header>

    <el-main class="main">
      <router-view></router-view>
    </el-main>
    
    <el-footer>
      <p>&copy; 2025 MyBlog. All rights reserved.</p>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from './stores/user'
import { Document, UserFilled, User, EditPen, Avatar, SwitchButton } from '@element-plus/icons-vue'
import './assets/styles/global.scss'

const router = useRouter()
const userStore = useUserStore()

const isLoggedIn = computed(() => userStore.isLoggedIn)

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  background-color: var(--background-color);
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  position: fixed;
  width: 100%;
  z-index: 1000;
}

.navbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
  transition: all 0.3s ease;

  &:hover {
    transform: scale(1.05);
  }
}

.logo-icon {
  font-size: 24px;
  color: var(--primary-color);
  margin-right: 8px;
}

.logo-text {
  font-size: 24px;
  font-weight: bold;
  color: var(--primary-color);
  letter-spacing: 0.5px;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 20px;
}

.nav-link {
  display: flex;
  align-items: center;
  text-decoration: none;
  color: var(--text-color-secondary);
  padding: 8px 12px;
  border-radius: 6px;
  transition: all 0.3s ease;

  .el-icon {
    margin-right: 4px;
    font-size: 16px;
  }

  span {
    font-size: 14px;
  }

  &:hover {
    color: var(--primary-color);
    background-color: rgba(64, 158, 255, 0.1);
    transform: translateY(-2px);
  }

  &.router-link-active {
    color: var(--primary-color);
    background-color: rgba(64, 158, 255, 0.1);
    font-weight: 500;
  }
}

.main {
  padding-top: 80px;
  min-height: calc(100vh - 60px - 60px);
}

.el-footer {
  height: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #fff;
  color: var(--text-color-secondary);
  font-size: 14px;
  box-shadow: 0 -2px 8px rgba(0, 0, 0, 0.1);
}
</style>