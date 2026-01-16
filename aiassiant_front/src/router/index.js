import { createRouter, createWebHistory } from 'vue-router'
import UploadView from '../views/UploadView.vue'
import ChatView from '../views/ChatView.vue'
import LoginView from '../views/LoginView.vue'
import RegisterView from '../views/RegisterView.vue'
import TaskView from '../views/TaskView.vue'
import ProfileView from '../views/ProfileView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'upload',
      component: UploadView,
      meta: { requiresAuth: true }
    },
    {
      path: '/chat',
      name: 'chat',
      component: ChatView,
      meta: { requiresAuth: true }
    },
    {
      path: '/tasks',
      name: 'tasks',
      component: TaskView,
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'profile',
      component: ProfileView,
      meta: { requiresAuth: true }
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
      meta: { requiresAuth: false }
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView,
      meta: { requiresAuth: false }
    }
  ]
})

// 路由守卫，保护需要登录的页面
router.beforeEach((to, from, next) => {
  // 检查页面是否需要登录
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  // 检查用户是否已登录
  const isLoggedIn = localStorage.getItem('token') !== null
  
  if (requiresAuth && !isLoggedIn) {
    // 需要登录但未登录，跳转到登录页面
    next({ name: 'login', query: { redirect: to.fullPath } })
  } else {
    // 已登录或不需要登录，继续访问
    next()
  }
})

export default router
