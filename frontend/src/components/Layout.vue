<template>
  <el-container class="layout-container" :class="layoutTheme">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="sidebar" v-if="user">
      <div class="logo" :class="isDoctorSide ? 'admin-logo' : 'patient-logo'">
        <i class="el-icon-first-aid-kit medical-icon"></i>
        <span>{{ adminSideTitle }}</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu">
        <!-- 医护管理端菜单 -->
        <template v-if="isDoctorSide">
          <el-menu-item index="/admin/dashboard">
            <i class="el-icon-s-home"></i>
            <span>工作台</span>
          </el-menu-item>
          <el-submenu index="submenu-patient">
            <template slot="title">
              <i class="el-icon-user"></i>
              <span>患者管理</span>
            </template>
            <el-menu-item index="/admin/patient/list">
              <span>患者列表</span>
            </el-menu-item>
            <el-menu-item index="/admin/patient/groups">
              <span>患者分组</span>
            </el-menu-item>
          </el-submenu>
          <el-submenu index="submenu-follow-up">
            <template slot="title">
              <i class="el-icon-phone-outline"></i>
              <span>随访管理</span>
            </template>
            <el-menu-item index="/admin/follow-up-plan">
              <span>随访计划</span>
            </el-menu-item>
            <el-menu-item index="/admin/follow-up">
              <span>随访记录</span>
            </el-menu-item>
          </el-submenu>
          <el-submenu index="patient-feedback">
            <template slot="title">
              <i class="el-icon-chat-dot-round"></i>
              <span>患者回传</span>
            </template>
            <el-menu-item index="/admin/medication-reminder-submission">
              <i class="el-icon-message"></i>
              <span>用药提醒回传</span>
            </el-menu-item>
            <el-menu-item index="/admin/rehab-training-feedback">
              <i class="el-icon-camera"></i>
              <span>康复训练回传</span>
            </el-menu-item>
          </el-submenu>
          <el-submenu index="submenu-medication-reminder">
            <template slot="title">
              <i class="el-icon-bell"></i>
              <span>用药提醒管理</span>
            </template>
            <el-menu-item index="/admin/medication-reminder/rule">
              <i class="el-icon-s-operation"></i>
              <span>提醒规则</span>
            </el-menu-item>
            <el-menu-item index="/admin/medication-reminder/template">
              <i class="el-icon-document-copy"></i>
              <span>医嘱模板</span>
            </el-menu-item>
          </el-submenu>
          <el-menu-item index="/admin/health-data">
            <i class="el-icon-monitor"></i>
            <span>健康数据监控</span>
          </el-menu-item>
          <el-menu-item index="/admin/risk-assessment">
            <i class="el-icon-warning"></i>
            <span>风险评估</span>
          </el-menu-item>
          <el-menu-item v-if="isDeptHead" index="/admin/doctor-manage">
            <i class="el-icon-user-solid"></i>
            <span>医生管理</span>
          </el-menu-item>
          <el-menu-item v-if="isDeptHead" index="/admin/statistics">
            <i class="el-icon-data-analysis"></i>
            <span>数据统计</span>
          </el-menu-item>
        </template>
        
        <!-- 患者端菜单 -->
        <template v-else-if="user.role === 'patient'">
          <!-- 1. 用药提醒 -->
          <el-menu-item index="/patient/medication-reminder">
            <i class="el-icon-alarm-clock"></i>
            <span>用药提醒</span>
          </el-menu-item>
          <!-- 2. 健康信息录入 -->
          <el-menu-item index="/patient/health-data">
            <i class="el-icon-data-board"></i>
            <span>健康数据录入</span>
          </el-menu-item>
          <!-- 3. 健康趋势 -->
          <el-submenu index="patient-health-trend">
            <template slot="title">
              <i class="el-icon-data-line"></i>
              <span>健康趋势</span>
            </template>
            <el-menu-item index="/patient/health-data/trend/blood_pressure_systolic">收缩压趋势</el-menu-item>
            <el-menu-item index="/patient/health-data/trend/blood_pressure_diastolic">舒张压趋势</el-menu-item>
            <el-menu-item index="/patient/health-data/trend/blood_sugar_fasting">空腹血糖趋势</el-menu-item>
            <el-menu-item index="/patient/health-data/trend/blood_sugar_postprandial">餐后血糖趋势</el-menu-item>
            <el-menu-item index="/patient/health-data/trend/heart_rate">心率趋势</el-menu-item>
            <el-menu-item index="/patient/health-data/trend/weight">体重趋势</el-menu-item>
          </el-submenu>
          <!-- 4. 康复训练 -->
          <el-menu-item index="/patient/rehab-training-tasks">
            <i class="el-icon-camera"></i>
            <span>康复训练任务</span>
          </el-menu-item>
          <!-- 5. 我的健康（融合入口） -->
          <el-menu-item index="/patient/home">
            <i class="el-icon-house"></i>
            <span>我的健康</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区：与侧栏同高，仅主区域滚动，避免出现页面+内容区双纵向滚动条 -->
    <el-container class="layout-main-column">
      <!-- 顶部导航 -->
      <el-header class="header" v-if="user">
        <div class="header-left">
          <span class="page-title">{{ pageTitle }}</span>
        </div>
        <div class="header-right">
          <el-dropdown>
              <span class="user-info" :class="isDoctorSide ? 'admin-user' : 'patient-user'">
              <i :class="isDoctorSide ? 'el-icon-user-solid' : 'el-icon-user'"></i>
              {{ isDoctorSide ? staffHeaderName : user.name }}
              <span
                v-if="user.role === 'doctor' || user.role === 'patient'"
                style="margin-left: 8px; font-size: 12px; color: #909399;">
                ({{ adminSideRoleLabel }})
              </span>
              <i class="el-icon-arrow-down"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item @click.native="handleLogout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区域 -->
      <el-main class="main-content" :class="{ 'no-header': !user }">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
/**
 * 布局壳：侧栏菜单（主任医生/医生与患者）、顶栏标题与退出登录。
 */

import { mapState } from 'vuex'

export default {
  name: 'Layout',
  computed: {
    ...mapState(['user']),
    isDoctorSide() {
      return this.user && (this.user.role === 'admin' || this.user.role === 'doctor')
    },
    isDeptHead() {
      return this.user && this.user.role === 'admin'
    },
    adminSideTitle() {
      if (!this.user) return ''
      if (this.user.role === 'admin') return '主任医生端'
      if (this.user.role === 'doctor') return '医生'
      return '患者端'
    },
    adminSideRoleLabel() {
      if (!this.user) return ''
      if (this.user.role === 'admin') return '科室主任'
      if (this.user.role === 'doctor') return '医生'
      return '患者'
    },
    /** 顶栏展示名：主任医生账号在库中可能为「系统管理员」，界面统一为「科室主任」。 */
    staffHeaderName() {
      if (!this.user) return ''
      if (this.user.role === 'admin') return '科室主任'
      return this.user.name || ''
    },
    layoutTheme() {
      if (!this.user) return ''
      return this.isDoctorSide ? 'theme-admin' : 'theme-patient'
    },
    activeMenu() {
      const path = this.$route.path
      if (path.startsWith('/admin/patient/detail')) {
        return '/admin/patient/list'
      }
      if (path.startsWith('/admin/patient-record')) {
        return '/admin/patient/list'
      }
      if (path.startsWith('/admin/doctor-manage')) {
        return '/admin/doctor-manage'
      }
      return path
    },
    pageTitle() {
      return this.$route.meta.title || '居家康复与远程随访管理平台'
    }
  },
  methods: {
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          this.$store.dispatch('logout')
          this.$router.push('/login')
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped>
.layout-container {
  flex: 1;
  min-height: 0;
  overflow: hidden;
}

.layout-main-column {
  flex: 1;
  min-width: 0;
  min-height: 0;
  overflow: hidden;
}

.sidebar {
  background-color: var(--sidebar-bg);
  display: flex;
  flex-direction: column;
  height: 100%;
  align-self: stretch;
  overflow: hidden;
  box-sizing: border-box;
}

.logo {
  flex-shrink: 0;
  height: 60px;
  line-height: 60px;
  text-align: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  transition: all 0.3s;
}

.logo.admin-logo {
  background: transparent;
  border-bottom: 3px solid var(--primary-color);
}

.logo.patient-logo {
  background: transparent;
  border-bottom: 3px solid var(--primary-color);
}

.logo .medical-icon {
  font-size: 24px;
  margin-right: 8px;
  color: rgba(255, 255, 255, 0.95);
}

.sidebar-menu {
  flex: 1;
  min-height: 0;
  width: 100%;
  border: none;
  overflow-x: hidden;
  overflow-y: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.sidebar-menu::-webkit-scrollbar {
  width: 0;
  height: 0;
  display: none;
}

/* 抑制子项撑出侧栏宽度导致横向滚动条 */
.sidebar-menu >>> .el-menu {
  width: 100% !important;
  border-right: none;
}

.sidebar-menu >>> .el-submenu .el-menu-item {
  min-width: 0;
}

/* 医生端侧栏：统一图标占位宽度，避免无图标/不同图标导致文字不齐 */
.sidebar-menu >>> .el-menu-item > i:first-of-type,
.sidebar-menu >>> .el-submenu__title > i:first-of-type {
  display: inline-block;
  width: 20px;
  margin-right: 10px;
  text-align: center;
  font-size: 16px;
  vertical-align: middle;
}

.sidebar-menu >>> .el-menu-item > span,
.sidebar-menu >>> .el-submenu__title > span {
  vertical-align: middle;
}

.header {
  background-color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: var(--page-title-color);
}

.user-info {
  cursor: pointer;
  color: var(--text-primary);
  padding: 8px 15px;
  border-radius: 4px;
  transition: all 0.3s;
}

.user-info.admin-user:hover {
  background-color: #ecf5ff;
  color: var(--primary-color);
}

.user-info.patient-user:hover {
  background-color: #e6f4ff;
  color: var(--primary-color);
}

.main-content {
  background-color: var(--bg-color);
  padding: 0 !important;
  flex: 1;
  min-height: 0;
  overflow-x: hidden;
  overflow-y: auto;
}

.main-content.no-header {
  flex: 1;
  min-height: 0;
}
</style>
