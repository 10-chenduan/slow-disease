/**
 * 路由定义：管理端 / 患者端 / 公共页，含角色校验与按需加载。
 */

import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'

Vue.use(VueRouter)

// 管理端路由：默认 admin（科室主任）与 doctor 均可访问；数据统计、医生管理页仅 admin
const adminRoutes = [
  {
    path: '/admin',
    redirect: '/admin/dashboard'
  },
  {
    path: '/admin/dashboard',
    name: 'AdminDashboard',
    component: () => import('@/views/admin/Dashboard.vue'),
    meta: { title: '工作台', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/patient',
    redirect: '/admin/patient/list'
  },
  {
    path: '/admin/patient/list',
    name: 'AdminPatientList',
    component: () => import('@/views/admin/patient/PatientList.vue'),
    meta: { title: '患者列表', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/patient/groups',
    name: 'AdminPatientGroups',
    component: () => import('@/views/admin/patient/PatientGroup.vue'),
    meta: { title: '患者分组', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/patient/detail/:id',
    name: 'AdminPatientDetail',
    component: () => import('@/views/admin/patient/PatientDetail.vue'),
    meta: { title: '患者详情', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/patient-record',
    name: 'AdminPatientRecord',
    component: () => import('@/views/admin/patient-record/PatientRecordList.vue'),
    meta: { title: '患者档案', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/follow-up',
    name: 'AdminFollowUp',
    component: () => import('@/views/admin/follow-up/FollowUpList.vue'),
    meta: { title: '随访记录', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/follow-up/detail/:id',
    name: 'AdminFollowUpDetail',
    component: () => import('@/views/admin/follow-up/FollowUpDetail.vue'),
    meta: { title: '随访详情', requiresAuth: true, roles: ['admin', 'doctor'] },
    props: route => ({ recordId: route.params.id })
  },
  {
    path: '/admin/follow-up/create',
    name: 'AdminFollowUpCreate',
    component: () => import('@/views/admin/follow-up/FollowUpCreate.vue'),
    meta: { title: '开始随访', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/follow-up/edit',
    name: 'AdminFollowUpEdit',
    component: () => import('@/views/admin/follow-up/FollowUpEdit.vue'),
    meta: { title: '编辑随访', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/statistics',
    name: 'AdminStatistics',
    component: () => import('@/views/admin/statistics/Statistics.vue'),
    meta: { title: '数据统计', requiresAuth: true, roles: ['admin'] }
  },
  {
    path: '/admin/doctor-manage',
    name: 'AdminDoctorManage',
    component: () => import('@/views/admin/doctor/DoctorManage.vue'),
    meta: { title: '医生管理', requiresAuth: true, roles: ['admin'] }
  },
  {
    path: '/admin/health-data',
    name: 'AdminHealthData',
    component: () => import('@/views/admin/health-data/HealthDataList.vue'),
    meta: { title: '健康数据监控', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/risk-assessment',
    name: 'AdminRiskAssessment',
    component: () => import('@/views/admin/risk-assessment/RiskAssessmentList.vue'),
    meta: { title: '风险评估', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/follow-up-plan',
    name: 'AdminFollowUpPlan',
    component: () => import('@/views/admin/follow-up-plan/FollowUpPlanList.vue'),
    meta: { title: '随访计划', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/medication-reminder',
    redirect: '/admin/medication-reminder/rule'
  },
  {
    path: '/admin/medication-reminder/rule',
    name: 'AdminMedicationReminderRule',
    component: () => import('@/views/admin/medication-reminder/MedicationReminderRulePage.vue'),
    meta: { title: '提醒规则', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/medication-reminder/template',
    name: 'AdminMedicationReminderTemplate',
    component: () => import('@/views/admin/medication-reminder/MedicationReminderTemplatePage.vue'),
    meta: { title: '医嘱模板', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/medication-reminder-rule',
    redirect: to => ({
      path: '/admin/medication-reminder/rule',
      query: to.query
    })
  },
  {
    path: '/admin/medication-reminder-template',
    redirect: to => ({
      path: '/admin/medication-reminder/template',
      query: to.query
    })
  },
  {
    path: '/admin/medication-reminder-submission',
    name: 'AdminMedicationReminderSubmission',
    component: () => import('@/views/admin/medication-reminder-submission/MedicationReminderSubmissionList.vue'),
    meta: { title: '用药提醒回传', requiresAuth: true, roles: ['admin', 'doctor'] }
  },
  {
    path: '/admin/rehab-training-feedback',
    name: 'AdminRehabTrainingFeedback',
    component: () => import('@/views/admin/rehab-training-feedback/RehabTrainingFeedbackList.vue'),
    meta: { title: '康复训练回传', requiresAuth: true, roles: ['admin', 'doctor'] }
  }
]

// 患者端路由（需要患者权限）
const patientRoutes = [
  {
    path: '/patient',
    // 让“用药提醒”成为患者端默认首页入口
    redirect: '/patient/medication-reminder'
  },
  {
    path: '/patient/home',
    name: 'PatientHome',
    component: () => import('@/views/patient/Home.vue'),
    meta: { title: '我的健康', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/rehab-training-tasks',
    name: 'PatientRehabTrainingTasks',
    component: () => import('@/views/patient/rehab/TrainingTasks.vue'),
    meta: { title: '康复训练任务', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/records',
    redirect: '/patient/home',
    meta: { title: '我的档案', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/record/:id',
    name: 'PatientRecordDetail',
    component: () => import('@/views/patient/RecordDetail.vue'),
    meta: { title: '档案详情', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/follow-ups',
    redirect: '/patient/home',
    meta: { title: '随访记录', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/follow-up/:id',
    name: 'PatientFollowUpDetail',
    component: () => import('@/views/patient/FollowUpDetail.vue'),
    meta: { title: '随访详情', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/health-data',
    name: 'PatientHealthData',
    component: () => import('@/views/patient/health-data/HealthDataEntry.vue'),
    meta: { title: '健康数据录入', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/health-data/trend',
    redirect: '/patient/health-data/trend/blood_pressure_systolic'
  },
  {
    path: '/patient/health-data/trend/:indicatorType',
    name: 'PatientHealthDataTrend',
    component: () => import('@/views/patient/health-data/HealthDataTrend.vue'),
    meta: { title: '健康趋势', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/health-data/trend/detail',
    name: 'PatientHealthDataTrendDetail',
    component: () => import('@/views/patient/health-data/HealthDataTrendDetail.vue'),
    meta: { title: '指标详细数据', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/health-data/trend/records',
    name: 'PatientHealthDataTrendRecords',
    component: () => import('@/views/patient/health-data/HealthDataTrendRecords.vue'),
    meta: { title: '指标明细数据', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/medication-reminder',
    name: 'PatientMedicationReminder',
    component: () => import('@/views/patient/medication/MedicationReminder.vue'),
    meta: { title: '用药提醒', requiresAuth: true, role: 'patient' }
  },
  {
    path: '/patient/profile',
    redirect: '/patient/home',
    meta: { title: '个人信息', requiresAuth: true, role: 'patient' }
  }
]

// 登录页面（公共路由）
const publicRoutes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register/patient',
    name: 'PatientRegister',
    component: () => import('@/views/register/PatientRegister.vue'),
    meta: { title: '患者注册' }
  },
  {
    path: '/register/doctor',
    name: 'DoctorRegister',
    component: () => import('@/views/register/DoctorRegister.vue'),
    meta: { title: '医生注册' }
  }
]

const routes = [...publicRoutes, ...adminRoutes, ...patientRoutes]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 路由守卫：权限控制
router.beforeEach((to, from, next) => {
  const user = store.state.user
  
  // 如果路由需要认证
  if (to.matched.some(record => record.meta.requiresAuth)) {
    // 检查是否已登录
    if (!user || !user.id) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
    } else {
      // 检查角色权限
      const requiredRoles = to.meta.roles || (to.meta.role ? [to.meta.role] : null)
      const hasRole =
        !requiredRoles ||
        !Array.isArray(requiredRoles) ||
        requiredRoles.includes(user.role)
      if (!hasRole) {
        // 权限不足，跳转到对应角色的首页
        if (user.role === 'admin' || user.role === 'doctor') {
          next('/admin/dashboard')
        } else {
          next('/patient/home')
        }
      } else {
        next()
      }
    }
  } else {
    // 公共路由，直接放行
    next()
  }
})

export default router

