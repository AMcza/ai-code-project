<template>
  <a-layout-header class="header">
    <a-row :wrap="false">
      <!-- 左侧：Logo和标题 -->
      <a-col flex="200px">
        <RouterLink to="/">
          <div class="header-left">
            <img class="logo" src="@/assets/logo.svg" alt="Logo" />
            <h1 class="site-title">AI 应用生成平台</h1>
          </div>
        </RouterLink>
      </a-col>
      <!-- 中间：导航菜单 -->
      <a-col flex="auto">
        <a-menu
          v-model:selectedKeys="selectedKeys"
          mode="horizontal"
          :items="menuItems"
          @click="handleMenuClick"
        />
      </a-col>
      <!-- 右侧：用户操作区域 -->
      <a-col>
        <div class="user-login-status">
          <div v-if="loginUserStore.loginUser.id">
            <a-dropdown>
              <a-space :size="8">
                <a-avatar :size="40" :src="loginUserStore.loginUser.userAvatar">
                  {{ loginUserStore.loginUser.userName ?? '游客' }}
                </a-avatar>
                <span class="user-name">{{ loginUserStore.loginUser.userName ?? '用户' }}</span>
              </a-space>
              <template #overlay>
                <a-menu>
                  <a-menu-item @click="doSignIn">
                    <CalendarOutlined />
                    签到
                  </a-menu-item>
                  <a-menu-item @click="router.push('/user/profile')">
                    <UserOutlined />
                    个人信息
                  </a-menu-item>
                  <a-menu-divider />
                  <a-menu-item @click="doLogout">
                    <LogoutOutlined />
                    退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
          <div v-else>
            <a-button type="primary" @click="router.push('/user/login')">登录</a-button>
          </div>
        </div>
      </a-col>
    </a-row>
  </a-layout-header>
</template>

<script setup lang="ts">
import { h, ref, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import { type MenuProps, message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { userLogout, addUserSignIn } from '@/api/userController.ts'
import {
  HomeOutlined,
  AppstoreOutlined,
  MessageOutlined,
  TeamOutlined,
  BarChartOutlined,
  UserOutlined,
  CalendarOutlined,
  LogoutOutlined,
} from '@ant-design/icons-vue'

 
type LoginUserVO = API.LoginUserVO

const loginUserStore = useLoginUserStore()
const router = useRouter()

// 当前选中菜单
const selectedKeys = ref<string[]>(['/'])

// 监听路由变化，更新当前选中菜单
router.afterEach((to) => {
  selectedKeys.value = [to.path]
})

// 菜单配置项 - 根据用户角色动态显示
const menuItems = computed(() => {
  const items = [
    {
      key: '/',
      icon: h(HomeOutlined),
      label: '首页',
      title: '首页',
    },
  ]

  // 管理员显示管理菜单
  if (loginUserStore.loginUser.userRole === 'admin') {
    items.push(
      {
        key: '/admin/appManage',
        icon: h(AppstoreOutlined),
        label: '应用管理',
        title: '应用管理',
      },
      {
        key: '/admin/chatManage',
        icon: h(MessageOutlined),
        label: '对话管理',
        title: '对话管理',
      },
      {
        key: '/admin/userManage',
        icon: h(TeamOutlined),
        label: '用户管理',
        title: '用户管理',
      },
      {
        key: '/admin/statistics',
        icon: h(BarChartOutlined),
        label: '数据统计',
        title: '数据统计',
      },
    )
  }

  // 所有登录用户都显示个人信息菜单
  if (loginUserStore.loginUser.id) {
    items.push({
      key: '/user/profile',
      icon: h(UserOutlined),
      label: '个人信息',
      title: '个人信息',
    })
  }

  return items
})

// 处理菜单点击
const handleMenuClick: MenuProps['onClick'] = (e) => {
  const key = e.key as string
  selectedKeys.value = [key]
  // 跳转到对应页面
  if (key.startsWith('/')) {
    router.push(key)
  }
}

//用户注销
const doLogout = async () => {
  const res = await userLogout()
  if (res.data.code === 0) {
    loginUserStore.setLoginUser({
      userName: '未登录',
    })
    message.success('退出登录成功')
    await router.push('/user/login')
  } else {
    message.error('退出登录失败,' + res.data.message)
  }
}

// 用户签到
const doSignIn = async () => {
  try {
    const res = await addUserSignIn()
    if (res.data.code === 0) {
      if (res.data.data) {
        message.success('签到成功！')
      } else {
        message.info('今日已签到，请明天再来~')
      }
    } else {
      message.error('签到失败：' + res.data.message)
    }
  } catch (error) {
    console.error('签到失败：', error)
    message.error('签到失败，请稍后重试')
  }
}
</script>

<style scoped>
.header {
  background: #ff768d; /* 修改背景色为 #FF768D */
  padding: 0 24px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  height: 48px;
  width: 48px;
}

.site-title {
  margin: 0;
  font-size: 18px;
  color: #ffffff; /* 修改文字颜色为白色，以适应粉色背景 */
}

.ant-menu-horizontal {
  border-bottom: none !important;
  background: transparent; /* 让菜单背景透明，透出 Header 的粉色 */
  color: rgba(255, 255, 255, 0.85); /* 调整菜单文字颜色为浅白色 */
}

/* 可选：调整菜单选中项的颜色，使其更明显 */
.ant-menu-horizontal :deep(.ant-menu-item-selected) {
  color: #fff;
  border-bottom: 2px solid #fff;
}

.user-login-status {
  display: flex;
  align-items: center;
}

.user-name {
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
}

.user-login-status :deep(.ant-dropdown-trigger) {
  cursor: pointer;
}
</style>
