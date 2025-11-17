import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

const router = new Router({
    mode: 'hash',
    routes: [
        {
            path: '/login',
            name: 'Login',
            component: () => import('@/views/Login.vue'),
            meta: { requiresGuest: true }
        },
        {
            path: '/register',
            name: 'Register',
            component: () => import('@/views/Register.vue'),
            meta: { requiresGuest: true }
        },
        {
            path: '/',
            component: () => import('@/views/Layout.vue'),
            children: [
                {
                    path: '',
                    name: 'Home',
                    component: () => import('@/views/Home.vue')
                },
                {
                    path: '/article/:id',
                    name: 'ArticleDetail',
                    component: () => import('@/views/ArticleDetail.vue')
                },
                {
                    path: '/profile',
                    name: 'Profile',
                    component: () => import('@/views/Profile.vue'),
                    meta: { requiresAuth: true }
                },
                {
                    path: '/write',
                    name: 'WriteArticle',
                    component: () => import('@/views/WriteArticle.vue'),
                    meta: { requiresAuth: true }
                },
                {
                    path: '/edit/:id',
                    name: 'EditArticle',
                    component: () => import('@/views/EditArticle.vue'),
                    meta: { requiresAuth: true }
                },
                {
                    path: '/my-articles',
                    name: 'UserArticles',
                    component: () => import('@/views/UserArticles.vue'),
                    meta: { requiresAuth: true }
                }
            ]
        }
    ]
})

// 路由守卫保持不变
router.beforeEach((to, from, next) => {
    const isAuthenticated = localStorage.getItem('token')

    if (to.matched.some(record => record.meta.requiresAuth)) {
        if (!isAuthenticated) {
            next('/login')
        } else {
            next()
        }
    } else if (to.matched.some(record => record.meta.requiresGuest)) {
        if (isAuthenticated) {
            next('/')
        } else {
            next()
        }
    } else {
        next()
    }
})

export default router