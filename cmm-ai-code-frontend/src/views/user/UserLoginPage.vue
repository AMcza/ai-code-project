<script setup lang="ts">
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useLoginUserStore } from '@/stores/loginUser.ts'
import { userLogin } from '@/api/userController.ts'
import { message } from 'ant-design-vue'
//表单元素
const formState = reactive<API.UserLoginRequest>({
  userAccount: '',
  userPassword: '',
})

//跳转
const router = useRouter()
const loginUserStore = useLoginUserStore()
const handleSubmit = async (values: API.UserLoginRequest) => {
  const res = await userLogin(values)
  if (res.data.code === 0 && res.data.data) {
    await loginUserStore.fetchLoginUser()
    message.success('登录成功')
    router.push({
      path: '/',
      replace: true,
    })
  } else {
    message.error('登录失败' + res.data.message)
  }
}
</script>
<template>
  <div id="userLoginPage">
    <h2 class="title">AI 应用生成 - 用户登录</h2>
    <div class="desc">不写一行代码，生成完整应用</div>
    <a-form :model="formState" name="basic" autocomplete="off" @finish="handleSubmit">
      <a-form-item name="userAccount" :rules="[{ required: true, message: '请输入账号' }]">
        <a-input v-model:value="formState.userAccount" placeholder="请输入账号" />
      </a-form-item>
      <a-form-item
        name="userPassword"
        :rules="[
          { required: true, message: '请输入密码' },
          { min: 8, message: '密码不能小于 8 位' },
        ]"
      >
        <a-input-password v-model:value="formState.userPassword" placeholder="请输入密码" />
      </a-form-item>
      <div class="tips">
        没有账号？
        <RouterLink to="/user/register">去注册</RouterLink>
      </div>
      <a-form-item>
        <a-button type="primary" html-type="submit" style="width: 100%">登录</a-button>
      </a-form-item>
    </a-form>
  </div>
</template>
<style scoped>
#userLoginPage {
  max-width: 800px;
  width: 500px;
  margin: 60px auto;
  padding: 48px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.08);
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(12px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.title {
  text-align: center;
  font-size: 28px;
  font-weight: 600;
  color: #1d39c4;
  margin-bottom: 16px;
}

.desc {
  text-align: center;
  color: #8c8c8c;
  font-size: 15px;
  margin-bottom: 32px;
}

/* 表单项间距 */
:deep(.ant-form-item) {
  margin-bottom: 24px;
}

/* 扩大输入框 */
:deep(.ant-input),
:deep(.ant-input-password input) {
  height: 52px !important;
  font-size: 16px;
  padding: 12px 16px !important;
  border-radius: 8px;
}

/* 确保密码框容器也占满 */
:deep(.ant-input-password) {
  width: 100%;
}

/* 按钮样式 */
:deep(.ant-btn-primary) {
  height: 52px;
  font-size: 18px;
  font-weight: 500;
  border-radius: 8px;
  width: 100%;
}

/* 提示文字 */
.tips {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 24px;
  color: #8c8c8c;
  font-size: 14px;
}

.tips a {
  color: #1890ff;
  text-decoration: none;
  margin-left: 6px;
}

.tips a:hover {
  text-decoration: underline;
}

/* 响应式：小屏设备 */
@media (max-width: 576px) {
  #userLoginPage {
    margin: 20px 16px;
    padding: 32px 24px;
  }

  .title {
    font-size: 24px;
  }

  .desc {
    font-size: 14px;
    margin-bottom: 28px;
  }

  :deep(.ant-input),
  :deep(.ant-input-password input),
  :deep(.ant-btn-primary) {
    height: 48px !important;
    font-size: 16px;
  }
}
</style>
