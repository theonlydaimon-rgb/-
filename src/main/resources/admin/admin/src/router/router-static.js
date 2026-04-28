import Vue from 'vue'
import VueRouter from 'vue-router'
import storage from '@/utils/storage'

import Index from '@/views/index'
import Home from '@/views/home'
import Login from '@/views/login'
import NotFound from '@/views/404'
import UpdatePassword from '@/views/update-password'
import Pay from '@/views/pay'
import Register from '@/views/register'
import Center from '@/views/center'

import Forum from '@/views/modules/forum/list'
import News from '@/views/modules/news/list'
import Youxileixing from '@/views/modules/youxileixing/list'
import Yonghu from '@/views/modules/yonghu/list'
import Discussyouxiwenzhang from '@/views/modules/discussyouxiwenzhang/list'
import Youxiwenzhang from '@/views/modules/youxiwenzhang/list'
import Storeup from '@/views/modules/storeup/list'
import Config from '@/views/modules/config/list'
import Remenbangdan from '@/views/modules/remenbangdan/list'

Vue.use(VueRouter)

const routes = [
  {
    path: '/index',
    name: '首页',
    component: Index,
    children: [
      {
        path: '/',
        name: '后台首页',
        component: Home,
        meta: { icon: '', title: 'center' }
      },
      {
        path: '/updatePassword',
        name: '修改密码',
        component: UpdatePassword,
        meta: { icon: '', title: 'updatePassword' }
      },
      {
        path: '/pay',
        name: '支付',
        component: Pay,
        meta: { icon: '', title: 'pay' }
      },
      {
        path: '/center',
        name: '个人信息',
        component: Center,
        meta: { icon: '', title: 'center' }
      },
      {
        path: '/forum',
        name: '交流论坛',
        component: Forum
      },
      {
        path: '/news',
        name: '游戏资讯',
        component: News
      },
      {
        path: '/youxileixing',
        name: '游戏类型',
        component: Youxileixing
      },
      {
        path: '/yonghu',
        name: '用户',
        component: Yonghu
      },
      {
        path: '/discussyouxiwenzhang',
        name: '游戏文章评论',
        component: Discussyouxiwenzhang
      },
      {
        path: '/youxiwenzhang',
        name: '游戏文章',
        component: Youxiwenzhang
      },
      {
        path: '/storeup',
        name: '我的收藏管理',
        component: Storeup
      },
      {
        path: '/config',
        name: '轮播图管理',
        component: Config
      },
      {
        path: '/remenbangdan',
        name: '热门榜单',
        component: Remenbangdan
      }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: { icon: '', title: 'login' }
  },
  {
    path: '/register',
    name: 'register',
    component: Register,
    meta: { icon: '', title: 'register' }
  },
  {
    path: '/',
    name: 'root',
    redirect: '/index'
  },
  {
    path: '*',
    component: NotFound
  }
]

const router = new VueRouter({
  mode: 'hash',
  routes
})

router.beforeEach((to, from, next) => {
  const whiteList = ['/login', '/register']
  if (whiteList.includes(to.path)) {
    next()
    return
  }
  const token = storage.get('Token')
  if (!token) {
    next({ path: '/login' })
    return
  }
  next()
})

export default router
