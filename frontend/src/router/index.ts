import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Home',
      component: () => import('@/views/Home.vue')
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue')
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue')
    },
    {
      path: '/article/:id',
      name: 'ArticleDetail',
      component: () => import('@/views/ArticleDetail.vue')
    },
    {
      path: '/category/:id',
      name: 'Category',
      component: () => import('@/views/Category.vue')
    },
    {
      path: '/tag/:id',
      name: 'Tag',
      component: () => import('@/views/Tag.vue')
    },
    {
      path: '/admin',
      name: 'Admin',
      component: () => import('@/views/admin/AdminLayout.vue'),
      meta: { requiresAuth: true, role: 'admin' },
      children: [
        {
          path: '',
          name: 'AdminHome',
          component: () => import('@/views/admin/AdminHome.vue')
        },
        {
          path: 'users',
          name: 'AdminUsers',
          component: () => import('@/views/admin/AdminUsers.vue')
        },
        {
          path: 'articles',
          name: 'AdminArticles',
          component: () => import('@/views/admin/AdminArticles.vue')
        },
        {
          path: 'categories',
          name: 'AdminCategories',
          component: () => import('@/views/admin/AdminCategories.vue')
        },
        {
          path: 'tags',
          name: 'AdminTags',
          component: () => import('@/views/admin/AdminTags.vue')
        },
        {
          path: 'comments',
          name: 'AdminComments',
          component: () => import('@/views/admin/AdminComments.vue')
        },
        {
          path: 'profile',
          name: 'AdminProfile',
          component: () => import('@/views/admin/AdminProfile.vue')
        }
      ]
    },
    {
      path: '/user',
      name: 'User',
      component: () => import('@/views/user/UserLayout.vue'),
      meta: { requiresAuth: true, role: 'user' },
      children: [
        {
          path: '',
          name: 'UserHome',
          component: () => import('@/views/user/UserHome.vue')
        },
        {
          path: 'profile',
          name: 'UserProfile',
          component: () => import('@/views/user/UserProfile.vue')
        },
        {
          path: 'article/new',
          name: 'UserArticleNew',
          component: () => import('@/views/user/UserArticleEdit.vue')
        },
        {
          path: 'article/edit/:id',
          name: 'UserArticleEdit',
          component: () => import('@/views/user/UserArticleEdit.vue')
        }
      ]
    }
  ]
})

router.beforeEach((to, _, next) => {
  const authStore = useAuthStore()
  
  if (to.meta.requiresAuth) {
    if (!authStore.isLoggedIn) {
      next('/login')
      return
    }
    
    const requiredRole = to.meta.role as string
    if (requiredRole && authStore.userRole !== requiredRole) {
      next('/')
      return
    }
  }
  
  next()
})

export default router
