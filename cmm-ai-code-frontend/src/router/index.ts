import { createRouter, createWebHistory } from 'vue-router'
import UserLoginPage from '@/views/user/UserLoginPage.vue'
import UserRegisterPage from '@/views/user/UserRegisterPage.vue'
import ProfilePage from '@/views/user/ProfilePage.vue'
import UserManagePage from '@/views/admin/UserManagePage.vue'
import AppManagePage from '@/views/admin/AppManagePage.vue'
import ChatManagePage from '@/views/admin/ChatManagePage.vue'
import StatisticsPage from '@/views/admin/StatisticsPage.vue'
import HomePage from '@/views/HomePage.vue'
import AppChatPage from '@/views/app/AppChatPage.vue'
import AppEditPage from '@/views/app/AppEditPage.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: '主页',
      component: HomePage,
    },
    {
      path: '/user/login',
      name: '用户登录',
      component: UserLoginPage,
    },
    {
      path: '/user/register',
      name: '用户注册',
      component: UserRegisterPage,
    },
    {
      path: '/user/profile',
      name: '个人信息',
      component: ProfilePage,
    },
    {
      path: '/admin/userManage',
      name: '用户管理',
      component: UserManagePage,
    },
    {
      path: '/admin/appManage',
      name: '应用管理',
      component: AppManagePage,
    },
    {
      path: '/admin/chatManage',
      name: '对话管理',
      component: ChatManagePage,
    },
    {
      path: '/admin/statistics',
      name: '数据统计',
      component: StatisticsPage,
    },
    {
      path: '/app/chat/:id',
      name: '应用对话',
      component: AppChatPage,
    },
    {
      path: '/app/edit/:id',
      name: '编辑应用',
      component: AppEditPage,
    },
  ],
})

export default router
