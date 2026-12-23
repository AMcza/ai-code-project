<template>
  <div class="profile-page">
    <a-row :gutter="24">
      <!-- 左侧：个人信息卡片 -->
      <a-col :span="8">
        <a-card title="个人信息" class="profile-card">
          <template #extra>
            <a-button type="link" @click="showEditModal">编辑</a-button>
          </template>
          <div class="user-info">
            <a-avatar :size="80" :src="loginUserStore.loginUser.userAvatar">
              {{ loginUserStore.loginUser.userName || '用户' }}
            </a-avatar>
            <h2 class="user-name">{{ loginUserStore.loginUser.userName || '未设置昵称' }}</h2>
            <p class="user-account">@{{ loginUserStore.loginUser.userAccount }}</p>
            <a-tag v-if="loginUserStore.loginUser.userRole === 'admin'" color="red">管理员</a-tag>
            <a-tag v-else color="blue">普通用户</a-tag>
          </div>
          <a-descriptions :column="1" class="info-list">
            <a-descriptions-item label="用户ID">
              {{ loginUserStore.loginUser.id }}
            </a-descriptions-item>
            <a-descriptions-item label="个人简介">
              {{ loginUserStore.loginUser.userProfile || '暂无简介' }}
            </a-descriptions-item>
            <a-descriptions-item label="注册时间">
              {{ formatTime(loginUserStore.loginUser.createTime) }}
            </a-descriptions-item>
          </a-descriptions>
        </a-card>

        <!-- 签到记录卡片 -->
        <a-card class="sign-in-card" :loading="signInLoading">
          <template #title>
            <div class="sign-in-header">
              <span>签到记录</span>
              <a-button
                :type="todaySigned ? 'default' : 'primary'"
                size="small"
                :disabled="todaySigned"
                @click="doSignIn"
              >
                {{ todaySigned ? '已签到' : '立即签到' }}
              </a-button>
            </div>
          </template>
          <div class="sign-in-stats">
            <span>今年已签到 <strong>{{ totalSignInDays }}</strong> 天</span>
          </div>
          <div class="calendar-container">
            <div class="calendar-months">
              <span v-for="month in monthLabels" :key="month.label" class="month-label">
                {{ month.label }}
              </span>
            </div>
            <div class="calendar-body">
              <div class="calendar-weekdays">
                <span v-for="(day, index) in weekDays" :key="index" class="weekday-label">
                  {{ index % 2 === 1 ? day : '' }}
                </span>
              </div>
              <div class="calendar-grid">
                <div v-for="(week, weekIndex) in calendarData" :key="weekIndex" class="calendar-week">
                  <div
                    v-for="(cell, dayIndex) in week"
                    :key="dayIndex"
                    class="calendar-cell"
                    :class="{
                      'signed': cell.signed,
                      'empty': !cell.date,
                    }"
                    :title="cell.date ? `${cell.date} ${cell.signed ? '已签到' : '未签到'}` : ''"
                  />
                </div>
              </div>
            </div>
          </div>
          <div class="calendar-legend">
            <span>少</span>
            <div class="legend-cell empty"></div>
            <div class="legend-cell signed"></div>
            <span>多</span>
          </div>
        </a-card>
      </a-col>

      <!-- 右侧：AI 模型额度 -->
      <a-col :span="16">
        <a-card title="AI 模型额度" class="balance-card" :loading="balanceLoading">
          <template v-if="balance">
            <a-alert
              v-if="!balance.isAvailable"
              message="余额不足"
              description="当前账户余额不足，请及时充值以保证 AI 功能正常使用"
              type="warning"
              show-icon
              class="balance-alert"
            />

            <div class="balance-list">
              <div
                v-for="(info, index) in balance.balanceInfos"
                :key="index"
                class="balance-item"
              >
                <div class="balance-header">
                  <span class="currency-tag">
                    <span v-if="info.currency === 'CNY'">🇨🇳 人民币</span>
                    <span v-else-if="info.currency === 'USD'">🇺🇸 美元</span>
                    <span v-else>{{ info.currency }}</span>
                  </span>
                </div>
                <a-row :gutter="16">
                  <a-col :span="8">
                    <a-statistic
                      title="总可用余额"
                      :value="info.totalBalance || '0.00'"
                      :suffix="info.currency === 'CNY' ? '元' : '$'"
                    />
                  </a-col>
                  <a-col :span="8">
                    <a-statistic
                      title="赠金余额"
                      :value="info.grantedBalance || '0.00'"
                      :suffix="info.currency === 'CNY' ? '元' : '$'"
                    />
                  </a-col>
                  <a-col :span="8">
                    <a-statistic
                      title="充值余额"
                      :value="info.toppedUpBalance || '0.00'"
                      :suffix="info.currency === 'CNY' ? '元' : '$'"
                    />
                  </a-col>
                </a-row>
              </div>
            </div>
          </template>
          <a-empty v-else description="暂无余额信息" />
        </a-card>

        <!-- 可用模型列表 -->
        <a-card title="可用模型列表" class="models-card" :loading="modelsLoading">
          <template v-if="models && models.data && models.data.length > 0">
            <a-table
              :columns="modelColumns"
              :data-source="models.data"
              :pagination="false"
              size="small"
              row-key="id"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'id'">
                  <a-tag color="blue">{{ record.id }}</a-tag>
                </template>
                <template v-if="column.key === 'ownedBy'">
                  <span>{{ record.ownedBy }}</span>
                </template>
              </template>
            </a-table>
          </template>
          <a-empty v-else description="暂无模型信息" />
        </a-card>

        <!-- 使用说明 -->
        <a-card title="使用说明" class="usage-card">
          <a-typography>
            <a-typography-paragraph>
              <strong>AI 模型额度</strong>用于调用 DeepSeek 大模型生成代码。
            </a-typography-paragraph>
            <a-typography-paragraph>
              <ul>
                <li><strong>总可用余额</strong>：账户当前可用的总金额</li>
                <li><strong>赠金余额</strong>：平台赠送的金额，有使用期限</li>
                <li><strong>充值余额</strong>：您充值的金额，无使用期限</li>
              </ul>
            </a-typography-paragraph>
            <a-typography-paragraph>
              如需充值，请访问
              <a href="https://platform.deepseek.com/" target="_blank">DeepSeek 开放平台</a>
            </a-typography-paragraph>
          </a-typography>
        </a-card>
      </a-col>
    </a-row>

    <!-- 编辑个人信息弹窗 -->
    <a-modal
      v-model:open="editModalVisible"
      title="编辑个人信息"
      @ok="handleEditSubmit"
      :confirm-loading="editLoading"
    >
      <a-form :model="editForm" layout="vertical">
        <a-form-item label="昵称" name="userName">
          <a-input v-model:value="editForm.userName" placeholder="请输入昵称" />
        </a-form-item>
        <a-form-item label="头像地址" name="userAvatar">
          <a-input v-model:value="editForm.userAvatar" placeholder="请输入头像图片地址" />
        </a-form-item>
        <a-form-item label="个人简介" name="userProfile">
          <a-textarea
            v-model:value="editForm.userProfile"
            placeholder="请输入个人简介"
            :rows="4"
          />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, computed } from 'vue'
import { message } from 'ant-design-vue'
import { useLoginUserStore } from '@/stores/loginUser'
import { getDeepSeekBalance, getDeepSeekModels } from '@/api/aiBalanceController'
import { updateUser, getUserSignInRecord, addUserSignIn } from '@/api/userController'
import { formatTime } from '@/utils/time'

const loginUserStore = useLoginUserStore()
const balance = ref<API.DeepSeekBalanceVO>()
const models = ref<API.DeepSeekModelsVO>()
const balanceLoading = ref(false)
const modelsLoading = ref(false)

// 签到相关
const signInRecord = ref<Map<string, boolean>>(new Map())
const signInLoading = ref(false)
const currentYear = new Date().getFullYear()

// 编辑弹窗
const editModalVisible = ref(false)
const editLoading = ref(false)
const editForm = reactive({
  id: loginUserStore.loginUser.id,
  userName: loginUserStore.loginUser.userName || '',
  userAvatar: loginUserStore.loginUser.userAvatar || '',
  userProfile: loginUserStore.loginUser.userProfile || '',
})

// 模型表格列定义
const modelColumns = [
  {
    title: '模型ID',
    key: 'id',
    dataIndex: 'id',
  },
  {
    title: '类型',
    key: 'object',
    dataIndex: 'object',
  },
  {
    title: '提供方',
    key: 'ownedBy',
    dataIndex: 'owned_by',
  },
]

// 生成日历数据（52周 x 7天）
const calendarData = computed(() => {
  const weeks = 53 // 一年大约53周
  const days = 7
  const data: { date: string; signed: boolean; week: number; day: number }[][] = []

  // 获取今年1月1日是星期几（0=周日，1=周一...）
  const firstDayOfYear = new Date(currentYear, 0, 1)
  const firstDayOfWeek = firstDayOfYear.getDay()

  for (let week = 0; week < weeks; week++) {
    const weekData: { date: string; signed: boolean; week: number; day: number }[] = []
    for (let day = 0; day < days; day++) {
      // 计算日期
      const dayOfYear = week * 7 + day - firstDayOfWeek
      const date = new Date(currentYear, 0, dayOfYear + 1)
      const dateStr = date.toISOString().slice(0, 10)

      // 只显示今年的日期
      if (date.getFullYear() === currentYear) {
        weekData.push({
          date: dateStr,
          signed: signInRecord.value.get(dateStr) || false,
          week,
          day,
        })
      } else {
        weekData.push({
          date: '',
          signed: false,
          week,
          day,
        })
      }
    }
    data.push(weekData)
  }
  return data
})

// 统计签到天数
const totalSignInDays = computed(() => {
  let count = 0
  signInRecord.value.forEach((value) => {
    if (value) count++
  })
  return count
})

// 今日是否已签到
const todaySigned = computed(() => {
  const today = new Date().toISOString().slice(0, 10)
  return signInRecord.value.get(today) || false
})

// 星期标签
const weekDays = ['日', '一', '二', '三', '四', '五', '六']

// 月份标签
const monthLabels = computed(() => {
  const months = []
  for (let i = 0; i < 12; i++) {
    const month = new Date(currentYear, i, 1)
    const weekOfMonth = Math.floor((month.getDate() + new Date(currentYear, i, 1).getDay()) / 7)
    months.push({
      label: `${i + 1}月`,
      week: Math.floor(i * 4.33), // 大约每4.33周一个月
    })
  }
  return months
})

// 获取余额信息
const fetchBalance = async () => {
  balanceLoading.value = true
  try {
    const res = await getDeepSeekBalance()
    if (res.data.code === 0) {
      balance.value = res.data.data
    }
  } catch (error) {
    console.error('获取余额失败：', error)
  } finally {
    balanceLoading.value = false
  }
}

// 获取模型列表
const fetchModels = async () => {
  modelsLoading.value = true
  try {
    const res = await getDeepSeekModels()
    if (res.data.code === 0) {
      models.value = res.data.data
    }
  } catch (error) {
    console.error('获取模型列表失败：', error)
  } finally {
    modelsLoading.value = false
  }
}

// 获取签到记录
const fetchSignInRecord = async () => {
  signInLoading.value = true
  try {
    const res = await getUserSignInRecord({ year: currentYear })
    if (res.data.code === 0 && res.data.data) {
      // 将 Map 转换为本地存储格式
      const record = res.data.data as Record<string, boolean>
      signInRecord.value = new Map(Object.entries(record))
    }
  } catch (error) {
    console.error('获取签到记录失败：', error)
  } finally {
    signInLoading.value = false
  }
}

// 用户签到
const doSignIn = async () => {
  try {
    const res = await addUserSignIn()
    if (res.data.code === 0) {
      if (res.data.data) {
        message.success('签到成功！')
        // 更新签到记录
        const today = new Date().toISOString().slice(0, 10)
        signInRecord.value.set(today, true)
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

// 显示编辑弹窗
const showEditModal = () => {
  editForm.id = loginUserStore.loginUser.id
  editForm.userName = loginUserStore.loginUser.userName || ''
  editForm.userAvatar = loginUserStore.loginUser.userAvatar || ''
  editForm.userProfile = loginUserStore.loginUser.userProfile || ''
  editModalVisible.value = true
}

// 提交编辑
const handleEditSubmit = async () => {
  editLoading.value = true
  try {
    const res = await updateUser({
      id: editForm.id,
      userName: editForm.userName,
      userAvatar: editForm.userAvatar,
      userProfile: editForm.userProfile,
    })
    if (res.data.code === 0) {
      message.success('更新成功')
      // 更新本地存储的用户信息
      loginUserStore.setLoginUser({
        ...loginUserStore.loginUser,
        userName: editForm.userName,
        userAvatar: editForm.userAvatar,
        userProfile: editForm.userProfile,
      })
      editModalVisible.value = false
    } else {
      message.error('更新失败：' + res.data.message)
    }
  } catch (error) {
    console.error('更新用户信息失败：', error)
    message.error('更新失败')
  } finally {
    editLoading.value = false
  }
}

onMounted(() => {
  fetchBalance()
  fetchModels()
  fetchSignInRecord()
})
</script>

<style scoped>
.profile-page {
  padding: 24px;
  max-width: 1200px;
  margin: 0 auto;
}

.profile-card {
  text-align: center;
}

.user-info {
  padding: 24px 0;
  border-bottom: 1px solid #f0f0f0;
  margin-bottom: 16px;
}

.user-name {
  margin: 16px 0 8px;
  font-size: 20px;
}

.user-account {
  color: #666;
  margin-bottom: 12px;
}

.info-list {
  text-align: left;
}

.balance-card {
  margin-bottom: 24px;
}

.balance-alert {
  margin-bottom: 24px;
}

.balance-list {
  margin-top: 16px;
}

.balance-item {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  margin-bottom: 16px;
}

.balance-item:last-child {
  margin-bottom: 0;
}

.balance-header {
  margin-bottom: 16px;
}

.currency-tag {
  font-size: 16px;
  font-weight: 500;
}

.models-card {
  margin-bottom: 24px;
}

.usage-card {
  margin-top: 24px;
}

.usage-card ul {
  padding-left: 20px;
  margin: 8px 0;
}

.usage-card li {
  margin-bottom: 4px;
}

/* 签到卡片样式 */
.sign-in-card {
  margin-top: 24px;
}

.sign-in-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sign-in-stats {
  margin-bottom: 16px;
  color: #666;
}

.sign-in-stats strong {
  color: #1890ff;
  font-size: 18px;
}

.calendar-container {
  overflow-x: auto;
}

.calendar-months {
  display: flex;
  margin-left: 30px;
  margin-bottom: 4px;
}

.month-label {
  font-size: 10px;
  color: #666;
  width: 13px;
  margin-right: 32px;
}

.calendar-body {
  display: flex;
}

.calendar-weekdays {
  display: flex;
  flex-direction: column;
  margin-right: 4px;
}

.weekday-label {
  font-size: 10px;
  color: #666;
  height: 11px;
  line-height: 11px;
  margin-bottom: 2px;
}

.calendar-grid {
  display: flex;
  gap: 2px;
}

.calendar-week {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.calendar-cell {
  width: 11px;
  height: 11px;
  border-radius: 2px;
  background-color: #ebedf0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.calendar-cell:hover {
  outline: 1px solid #1890ff;
}

.calendar-cell.signed {
  background-color: #39d353;
}

.calendar-cell.empty {
  background-color: transparent;
}

.calendar-legend {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 4px;
  margin-top: 8px;
  font-size: 12px;
  color: #666;
}

.legend-cell {
  width: 11px;
  height: 11px;
  border-radius: 2px;
}

.legend-cell.empty {
  background-color: #ebedf0;
}

.legend-cell.signed {
  background-color: #39d353;
}
</style>
