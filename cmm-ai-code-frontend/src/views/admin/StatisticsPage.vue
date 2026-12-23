<template>
  <div class="statistics-page">
    <a-page-header title="数据统计" sub-title="应用和用户数据可视化分析" />

    <!-- 应用统计卡片 -->
    <a-divider orientation="left">应用统计</a-divider>
    <a-row :gutter="16" class="stat-cards">
      <a-col :span="6">
        <a-card>
          <a-statistic title="总应用数" :value="appStatistics?.totalApps || 0">
            <template #prefix>
              <AppstoreOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="本周新增" :value="appStatistics?.weeklyNewApps || 0">
            <template #prefix>
              <RiseOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="今日新增" :value="appStatistics?.todayNewApps || 0">
            <template #prefix>
              <CalendarOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="应用类型" :value="appStatistics?.codeGenTypeCounts?.length || 0">
            <template #prefix>
              <CodeOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <!-- 用户统计卡片 -->
    <a-divider orientation="left">用户统计</a-divider>
    <a-row :gutter="16" class="stat-cards">
      <a-col :span="6">
        <a-card>
          <a-statistic title="总用户数" :value="userStatistics?.totalUsers || 0">
            <template #prefix>
              <TeamOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="本周新增" :value="userStatistics?.weeklyNewUsers || 0">
            <template #prefix>
              <UserAddOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="今日新增" :value="userStatistics?.todayNewUsers || 0">
            <template #prefix>
              <CalendarOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
      <a-col :span="6">
        <a-card>
          <a-statistic title="管理员数" :value="userStatistics?.adminCount || 0">
            <template #prefix>
              <CrownOutlined />
            </template>
          </a-statistic>
        </a-card>
      </a-col>
    </a-row>

    <!-- 图表区域 -->
    <a-row :gutter="16" class="chart-row">
      <a-col :span="12">
        <a-card title="应用类型分布" class="chart-card">
          <div ref="appPieChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="近7天应用新增趋势" class="chart-card">
          <div ref="appBarChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>

    <a-row :gutter="16" class="chart-row">
      <a-col :span="12">
        <a-card title="用户角色分布" class="chart-card">
          <div ref="userPieChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
      <a-col :span="12">
        <a-card title="近7天用户新增趋势" class="chart-card">
          <div ref="userBarChartRef" class="chart-container"></div>
        </a-card>
      </a-col>
    </a-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { message } from 'ant-design-vue'
import { getAppStatistics } from '@/api/appController'
import { getUserStatistics } from '@/api/userController'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import {
  AppstoreOutlined,
  RiseOutlined,
  CalendarOutlined,
  CodeOutlined,
  TeamOutlined,
  UserAddOutlined,
  CrownOutlined,
} from '@ant-design/icons-vue'

// 统计数据
const appStatistics = ref<API.AppStatisticsVO>()
const userStatistics = ref<API.UserStatisticsVO>()

// 图表引用
const appPieChartRef = ref<HTMLElement>()
const appBarChartRef = ref<HTMLElement>()
const userPieChartRef = ref<HTMLElement>()
const userBarChartRef = ref<HTMLElement>()

// 图表实例
let appPieChart: ECharts | null = null
let appBarChart: ECharts | null = null
let userPieChart: ECharts | null = null
let userBarChart: ECharts | null = null

// 获取应用统计数据
const fetchAppStatistics = async () => {
  try {
    const res = await getAppStatistics()
    if (res.data.code === 0) {
      appStatistics.value = res.data.data
      updateAppCharts()
    } else {
      message.error('获取应用统计数据失败：' + res.data.message)
    }
  } catch (error) {
    console.error('获取应用统计数据失败：', error)
    message.error('获取应用统计数据失败')
  }
}

// 获取用户统计数据
const fetchUserStatistics = async () => {
  try {
    const res = await getUserStatistics()
    if (res.data.code === 0) {
      userStatistics.value = res.data.data
      updateUserCharts()
    } else {
      message.error('获取用户统计数据失败：' + res.data.message)
    }
  } catch (error) {
    console.error('获取用户统计数据失败：', error)
    message.error('获取用户统计数据失败')
  }
}

// 初始化应用饼图
const initAppPieChart = () => {
  if (!appPieChartRef.value) return
  appPieChart = echarts.init(appPieChartRef.value)
  const option = {
    tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        name: '应用类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
        labelLine: { show: false },
        data: [],
      },
    ],
  }
  appPieChart.setOption(option)
}

// 初始化应用柱状图
const initAppBarChart = () => {
  if (!appBarChartRef.value) return
  appBarChart = echarts.init(appBarChartRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: [], axisLabel: { rotate: 45 } },
    yAxis: { type: 'value' },
    series: [
      {
        name: '新增应用数',
        type: 'bar',
        barWidth: '60%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#83bff6' },
            { offset: 0.5, color: '#188df0' },
            { offset: 1, color: '#188df0' },
          ]),
        },
        data: [],
      },
    ],
  }
  appBarChart.setOption(option)
}

// 初始化用户饼图
const initUserPieChart = () => {
  if (!userPieChartRef.value) return
  userPieChart = echarts.init(userPieChartRef.value)
  const option = {
    tooltip: { trigger: 'item', formatter: '{a} <br/>{b}: {c} ({d}%)' },
    legend: { orient: 'vertical', left: 'left' },
    series: [
      {
        name: '用户角色',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false, position: 'center' },
        emphasis: { label: { show: true, fontSize: 20, fontWeight: 'bold' } },
        labelLine: { show: false },
        data: [],
      },
    ],
  }
  userPieChart.setOption(option)
}

// 初始化用户柱状图
const initUserBarChart = () => {
  if (!userBarChartRef.value) return
  userBarChart = echarts.init(userBarChartRef.value)
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: [], axisLabel: { rotate: 45 } },
    yAxis: { type: 'value' },
    series: [
      {
        name: '新增用户数',
        type: 'bar',
        barWidth: '60%',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#95de64' },
            { offset: 0.5, color: '#52c41a' },
            { offset: 1, color: '#52c41a' },
          ]),
        },
        data: [],
      },
    ],
  }
  userBarChart.setOption(option)
}

// 更新应用图表数据
const updateAppCharts = () => {
  // 更新饼图
  if (appPieChart && appStatistics.value?.codeGenTypeCounts) {
    const pieData = appStatistics.value.codeGenTypeCounts.map((item) => ({
      name: item.typeName || item.type,
      value: item.count,
    }))
    appPieChart.setOption({ series: [{ data: pieData }] })
  }

  // 更新柱状图
  if (appBarChart && appStatistics.value?.dailyAppTrend) {
    const dates = appStatistics.value.dailyAppTrend.map((item) => {
      const dateStr = item.date || ''
      if (dateStr) {
        const parts = dateStr.split('-')
        return parts.length >= 3 ? `${parts[1]}-${parts[2]}` : dateStr
      }
      return dateStr
    })
    const counts = appStatistics.value.dailyAppTrend.map((item) => item.count)
    appBarChart.setOption({ xAxis: { data: dates }, series: [{ data: counts }] })
  }
}

// 更新用户图表数据
const updateUserCharts = () => {
  // 更新饼图
  if (userPieChart && userStatistics.value) {
    const pieData = [
      { name: '普通用户', value: (userStatistics.value.totalUsers || 0) - (userStatistics.value.adminCount || 0) },
      { name: '管理员', value: userStatistics.value.adminCount || 0 },
    ]
    userPieChart.setOption({ series: [{ data: pieData }] })
  }

  // 更新柱状图
  if (userBarChart && userStatistics.value?.dailyUserTrend) {
    const dates = userStatistics.value.dailyUserTrend.map((item) => {
      const dateStr = item.date || ''
      if (dateStr) {
        const parts = dateStr.split('-')
        return parts.length >= 3 ? `${parts[1]}-${parts[2]}` : dateStr
      }
      return dateStr
    })
    const counts = userStatistics.value.dailyUserTrend.map((item) => item.count)
    userBarChart.setOption({ xAxis: { data: dates }, series: [{ data: counts }] })
  }
}

// 处理窗口大小变化
const handleResize = () => {
  appPieChart?.resize()
  appBarChart?.resize()
  userPieChart?.resize()
  userBarChart?.resize()
}

onMounted(() => {
  fetchAppStatistics()
  fetchUserStatistics()
  initAppPieChart()
  initAppBarChart()
  initUserPieChart()
  initUserBarChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  appPieChart?.dispose()
  appBarChart?.dispose()
  userPieChart?.dispose()
  userBarChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.statistics-page {
  padding: 24px;
}

.stat-cards {
  margin-bottom: 24px;
}

.chart-row {
  margin-top: 24px;
}

.chart-card {
  height: 400px;
}

.chart-container {
  width: 100%;
  height: 320px;
}
</style>
