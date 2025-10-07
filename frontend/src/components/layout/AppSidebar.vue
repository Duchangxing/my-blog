<template>
  <el-menu
    class="sidebar-menu"
    background-color="#304156"
    text-color="#fff"
    active-text-color="#ffd04b"
    :default-active="route.path"
    router
  >
    <el-menu-item index="/dashboard">
      <el-icon><grid /></el-icon>
      <span>仪表盘</span>
    </el-menu-item>

    <el-menu-item index="/my-posts">
      <el-icon><document /></el-icon>
      <span>我的文章</span>
    </el-menu-item>

    <el-menu-item index="/drafts">
      <el-icon><edit-pen /></el-icon>
      <span>草稿箱</span>
    </el-menu-item>

    <el-menu-item index="/images">
      <el-icon><picture /></el-icon>
      <span>图片管理</span>
    </el-menu-item>

    <el-menu-item index="/friends">
      <el-icon><user-filled /></el-icon>
      <span>好友管理</span>
    </el-menu-item>

    <el-menu-item v-if="isAdmin" index="/admin">
      <el-icon><setting /></el-icon>
      <span>系统管理</span>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Grid,
  Document,
  EditPen,
  Picture,
  UserFilled,
  Setting
} from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.role === 'ADMIN')
</script>

<style lang="scss" scoped>
.sidebar-menu {
  height: 100%;
  border-right: none;
}

.el-menu-item {
  display: flex;
  align-items: center;
  gap: 8px;
}
</style>