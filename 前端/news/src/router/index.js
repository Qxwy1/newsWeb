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
                // 以下页面需要登录才能访问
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
        },
        {
            path: '*',
            redirect: '/'
        }
    ]
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const isAuthenticated = localStorage.getItem('token')

    // 只对需要认证的路由进行检查
    if (to.matched.some(record => record.meta.requiresAuth)) {
        if (!isAuthenticated) {
            showToast('请先登录')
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

// 自动消失的提示函数
function showToast(message, duration = 2000) {
    const existingToast = document.querySelector('.global-toast')
    if (existingToast) {
        document.body.removeChild(existingToast)
    }

    const toast = document.createElement('div')
    toast.textContent = message
    toast.className = 'global-toast'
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
        animation: fadeInOut 0.3s ease;
    `

    const style = document.createElement('style')
    style.textContent = `
        @keyframes fadeInOut {
            0% { opacity: 0; transform: translate(-50%, -60%); }
            100% { opacity: 1; transform: translate(-50%, -50%); }
        }
    `
    document.head.appendChild(style)

    document.body.appendChild(toast)

    setTimeout(() => {
        if (document.body.contains(toast)) {
            toast.style.animation = 'fadeInOut 0.3s ease reverse'
            setTimeout(() => {
                if (document.body.contains(toast)) {
                    document.body.removeChild(toast)
                }
            }, 300)
        }
    }, duration)
}

// 全局挂载提示函数
Vue.prototype.$toast = showToast

export default router