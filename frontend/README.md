# MyBlog 前端开发文档

## 项目简介
MyBlog 是一个基于 Vue 3 + Element Plus 的现代化博客系统前端项目。主要功能包括博客的展示、创作、点赞、评论等功能。

## 技术栈
- Vue 3
- Element Plus
- Vue Router
- Pinia
- Axios
- v-md-editor (Markdown 编辑器)
- date-fns (日期处理)
- qrcode (二维码生成)

## 环境要求
- Node.js >= 16.0.0
- npm >= 7.0.0
- 现代浏览器 (Chrome, Firefox, Safari, Edge)

## 项目启动

### 1. 安装依赖
```bash
# 进入项目目录
cd frontend

# 安装项目依赖
npm install
```

### 2. 环境配置
创建 `.env.development` 文件，配置开发环境变量：
```env
# API 基础路径
VITE_API_BASE_URL=http://localhost:8080
```

### 3. 启动开发服务器
```bash
npm run dev
```
启动成功后，访问 http://localhost:5173

### 4. 构建生产版本
```bash
npm run build
```

## 项目结构
```
frontend/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API 接口封装
│   ├── assets/            # 项目资源文件
│   ├── components/        # 公共组件
│   ├── router/            # 路由配置
│   ├── stores/           # Pinia 状态管理
│   ├── utils/            # 工具函数
│   └── views/            # 页面组件
├── .env                   # 环境变量
└── package.json          # 项目配置文件
```

## 主要功能模块

### 1. 用户认证
- 登录/注册
- JWT token 认证
- 用户信息管理

### 2. 博客管理
- 博客列表展示
- 博客创建/编辑
- Markdown 编辑器
- 图片上传
- 博客访问权限控制

### 3. 交互功能
- 点赞系统
- 评论系统
- 文章分享
- 实时数据更新

## API 配置

### 配置 API 请求
所有 API 请求都在 `src/utils/request.js` 中统一配置：

```javascript
import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

export default request
```

## 路由配置

路由配置在 `src/router/index.js` 中：

```javascript
import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/post/:id',
    name: 'PostDetail',
    component: () => import('@/views/PostDetail.vue')
  },
  {
    path: '/write',
    name: 'Write',
    component: () => import('@/views/Write.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})
```

## 状态管理

使用 Pinia 进行状态管理，主要包含：

### 用户状态 (src/stores/user.js)
```javascript
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    token: localStorage.getItem('token')
  }),
  getters: {
    isLoggedIn: (state) => !!state.token
  },
  actions: {
    setUser(user) {
      this.user = user
    },
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },
    logout() {
      this.user = null
      this.token = null
      localStorage.removeItem('token')
    }
  }
})
```

## 开发注意事项

1. **代码规范**
   - 使用 ESLint 进行代码检查
   - 遵循 Vue 3 组合式 API 的编写风格
   - 组件名使用 PascalCase
   - Props 定义需要指定类型和默认值

2. **性能优化**
   - 路由懒加载
   - 组件按需导入
   - 图片懒加载
   - 合理使用缓存

3. **安全考虑**
   - API 调用需要进行错误处理
   - 用户输入需要验证
   - 敏感信息不要直接存储在前端

4. **调试工具**
   - Vue DevTools
   - 浏览器开发者工具
   - Network 面板监控请求

## 常见问题解决

1. **跨域问题**
   开发环境下，在 `vite.config.js` 中配置代理：
   ```javascript
   export default defineConfig({
     server: {
       proxy: {
         '/api': {
           target: 'http://localhost:8080',
           changeOrigin: true
         }
       }
     }
   })
   ```

2. **图片上传**
   使用阿里云 OSS，配置在 `.env` 文件中：
   ```env
   VITE_OSS_BUCKET=your-bucket
   VITE_OSS_REGION=your-region
   ```

3. **Token 过期处理**
   在 axios 响应拦截器中统一处理：
   ```javascript
   request.interceptors.response.use(
     response => response,
     error => {
       if (error.response?.status === 401) {
         // 清除用户信息并跳转到登录页
         const userStore = useUserStore()
         userStore.logout()
         router.push('/login')
       }
       return Promise.reject(error)
     }
   )
   ```

## 部署说明

1. **构建**
   ```bash
   npm run build
   ```
   生成的文件在 `dist` 目录下

2. **nginx 配置示例**
   ```nginx
   server {
     listen 80;
     server_name your-domain.com;

     location / {
       root /path/to/dist;
       try_files $uri $uri/ /index.html;
     }

     location /api {
       proxy_pass http://localhost:8080;
     }
   }
   ```

3. **环境变量配置**
   生产环境创建 `.env.production` 文件：
   ```env
   VITE_API_BASE_URL=https://api.your-domain.com
   ```

## 更新日志

### v1.0.0
- 初始版本发布
- 基础博客功能
- 用户认证系统
- 评论功能
- 点赞系统

如需更多帮助，请参考：
- Vue 3 文档：https://v3.vuejs.org/
- Element Plus 文档：https://element-plus.org/
- Vite 文档：https://vitejs.dev/