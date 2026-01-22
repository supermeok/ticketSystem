import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

// 路由懒加载
const Login = () => import('../views/Login.vue')
const Register = () => import('../views/Register.vue')
const Home = () => import('../views/Home.vue')
const TicketQuery = () => import('../views/TicketQuery.vue')
const PersonalInfo = () => import('../views/PersonalInfo.vue')
const PassengerManage = () => import('../views/PassengerManage.vue')
const OrderList = () => import('../views/OrderList.vue')
const MyTickets = () => import('../views/MyTickets.vue')

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { 
      requiresAuth: false, 
      title: '登录',
      hideForAuth: true  // 已登录用户不应该访问登录页
    }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { 
      requiresAuth: false, 
      title: '注册',
      hideForAuth: true  // 已登录用户不应该访问注册页
    }
  },
  {
    path: '/home',
    name: 'Home',
    component: Home,
    redirect: '/home/ticket-query',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'ticket-query',
        name: 'TicketQuery',
        component: TicketQuery,
        meta: { title: '车票查询' }
      },
      {
        path: 'personal-info',
        name: 'PersonalInfo',
        component: PersonalInfo,
        meta: { title: '个人信息' }
      },
      {
        path: 'passenger-manage',
        name: 'PassengerManage',
        component: PassengerManage,
        meta: { title: '乘车人管理' }
      },
      {
        path: 'order-list',
        name: 'OrderList',
        component: OrderList,
        meta: { title: '车票订单' }
      },
      {
        path: 'my-tickets',
        name: 'MyTickets',
        component: MyTickets,
        meta: { title: '我的车票' }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*', // 404页面处理
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()
  
  // 设置页面标题
  if (to.meta.title) {
    document.title = to.meta.title + ' - 铁路购票系统'
  } else {
    document.title = '铁路购票系统'
  }
  
  // 处理登录页和注册页：已登录用户不应该访问这些页面
  if (to.path === '/login' || to.path === '/register') {
    const token = localStorage.getItem('token')
    if (token) {
      try {
        // 如果已有token，初始化用户信息
        await userStore.initUser()
        // 已登录，跳转到首页
        next('/home')
      } catch (error) {
        // token无效，清除并停留在当前页面
        localStorage.removeItem('token')
        userStore.isAuthenticated = false
        next()
      }
    } else {
      next()
    }
    return
  }
  
  // 检查是否需要认证的页面
  if (to.meta.requiresAuth) {
    const token = localStorage.getItem('token')
    if (token) {
      try {
        // 初始化用户信息
        if (!userStore.isAuthenticated) {
          await userStore.initUser()
        }
        next()
      } catch (error) {
        // token无效或过期
        console.error('Token验证失败:', error)
        localStorage.removeItem('token')
        userStore.isAuthenticated = false
        next('/login')
      }
    } else {
      // 没有token，跳转到登录页
      next('/login')
    }
  } else {
    next()
  }
})

export default router
