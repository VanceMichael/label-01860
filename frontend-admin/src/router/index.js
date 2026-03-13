import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'users', name: 'Users', component: () => import('../views/Users.vue') },
      { path: 'announcements', name: 'Announcements', component: () => import('../views/Announcements.vue') },
      { path: 'faqs', name: 'Faqs', component: () => import('../views/Faqs.vue') },
      { path: 'feedbacks', name: 'Feedbacks', component: () => import('../views/Feedbacks.vue') },
      { path: 'server', name: 'Server', component: () => import('../views/Server.vue') },
      { path: 'logs', name: 'Logs', component: () => import('../views/Logs.vue') }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('admin_token')
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
