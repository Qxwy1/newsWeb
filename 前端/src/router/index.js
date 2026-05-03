import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

import Layout from '@/views/Layout.vue'
import Home from '@/views/Home.vue'
import Login from '@/views/Login.vue'
import Register from '@/views/Register.vue'
import ArticleDetail from '@/views/ArticleDetail.vue'
import WriteArticle from '@/views/WriteArticle.vue'
import EditArticle from '@/views/EditArticle.vue'
import Profile from '@/views/Profile.vue'
import UserArticles from '@/views/UserArticles.vue'
import Chat from '@/views/Chat.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: Login
  },
  {
    path: '/register',
    name: 'Register',
    component: Register
  },
  {
    path: '/',
    component: Layout,
    children: [
      { path: '', name: 'Home', component: Home },
      { path: 'article/:id', name: 'ArticleDetail', component: ArticleDetail, props: true },
      { path: 'write', name: 'WriteArticle', component: WriteArticle },
      { path: 'edit/:id', name: 'EditArticle', component: EditArticle, props: true },
      { path: 'profile', name: 'Profile', component: Profile },
      { path: 'my-articles', name: 'UserArticles', component: UserArticles },
      { path: 'chat', name: 'Chat', component: Chat },
    ]
  }
]

const router = new VueRouter({
  mode: 'hash',
  routes
})

// 路由守卫：未登录跳登录页
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path === '/login' || to.path === '/register') {
    next()
  } else if (!token) {
    next('/login')
  } else {
    next()
  }
})

export default router
