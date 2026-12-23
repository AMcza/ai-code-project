<template>
  <div id="userRegisterPage">
    <h2 class="title">AI 应用生成 - 用户注册</h2>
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
      <a-form-item
        name="checkPassword"
        :rules="[
          { required: true, message: '请确认密码' },
          { min: 8, message: '密码不能小于 8 位' },
          { validator: validateCheckPassword },
        ]"
      >
        <a-input-password v-model:value="formState.checkPassword" placeholder="请确认密码" />
      </a-form-item>
      <div class="tips">
        已有账号？
        <RouterLink to="/user/login">去登录</RouterLink>
      </div>
      <a-form-item>
        <a-button type="primary" html-type="submit" style="width: 100%">注册</a-button>
      </a-form-item>
    </a-form>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { userRegister } from '@/api/userController.ts'
import { message } from 'ant-design-vue'
import { reactive } from 'vue'

const router = useRouter()

const formState = reactive<API.UserRegisterRequest>({
  userAccount: '',
  userPassword: '',
  checkPassword: '',
})

/**
 * 验证确认密码
 * @param rule
 * @param value
 * @param callback
 */
const validateCheckPassword = (rule: unknown, value: string, callback: (error?: Error) => void) => {
  if (value && value !== formState.userPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

/**
 * 提交表单
 * @param values
 */
const handleSubmit = async (values: API.UserRegisterRequest) => {
  const res = await userRegister(values)
  // 注册成功，跳转到登录页面
  if (res.data.code === 0) {
    message.success('注册成功')
    router.push({
      path: '/user/login',
      replace: true,
    })
  } else {
    message.error('注册失败，' + res.data.message)
  }
}
</script>

<style scoped>
#userRegisterPage {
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
