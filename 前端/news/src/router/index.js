import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

// 保存原始的 push 方法
const originalPush = Router.prototype.push
Router.prototype.push = function push(location) {
    return originalPush.call(this, location).catch(err => {
        if (err.name !== 'NavigationDuplicated') {
            // 重新抛出非重复导航错误
            throw err
        }
        // 忽略重复导航错误
    })
}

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

// 路由守卫
router.beforeEach((to, from, next) => {
    const isAuthenticated = localStorage.getItem('token')

    if (to.matched.some(record => record.meta.requiresAuth)) {
        if (!isAuthenticated) {
            // 显示自动消失的提示
            showToast('请先登录')
            next('/')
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

// 自动消失的提示函数
function showToast(message, duration = 2000) {
    const toast = document.createElement('div')
    toast.textContent = message
    toast.style.cssText = `
        position: fixed;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        background: rgba(0, 0, 0, 0.8);
        color: white;
        padding: 12px 20px;
        border-radius: 8px;
        z-index: 9999;
        font-size: 14px;
        max-width: 80%;
        text-align: center;
    `
    document.body.appendChild(toast)

    setTimeout(() => {
        if (document.body.contains(toast)) {
            document.body.removeChild(toast)
        }
    }, duration)
}

// 全局挂载提示函数
Vue.prototype.$toast = showToast

export default router