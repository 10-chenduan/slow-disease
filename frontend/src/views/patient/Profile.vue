<template>
  <div class="profile">
    <div class="patient-card">
      <div class="patient-title">
        <i class="el-icon-user"></i>
        个人信息
      </div>
      <el-descriptions :column="2" border v-loading="loading">
        <el-descriptions-item label="患者编号">{{ patient.patientNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ patient.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ patient.gender === 1 ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ patient.age }}岁</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ formatDate(patient.birthDate) }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ patient.idCard }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ patient.phone }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人">{{ patient.emergencyContact }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人电话">{{ patient.emergencyPhone }}</el-descriptions-item>
        <el-descriptions-item label="住址" :span="2">{{ patient.address }}</el-descriptions-item>
        <el-descriptions-item label="职业">{{ patient.occupation }}</el-descriptions-item>
        <el-descriptions-item label="医保类型">{{ patient.insuranceType }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 20px;">
        <el-button type="primary" @click="handleEdit">编辑信息</el-button>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 患者端页面：Profile。
 */

import { mapState } from 'vuex'
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'PatientProfile',
  data() {
    return {
      patient: {},
      loading: false
    }
  },
  computed: {
    ...mapState(['user', 'currentPatient'])
  },
  mounted() {
    this.loadProfile()
  },
  methods: {
    async loadProfile() {
      this.loading = true
      const patientId = this.user?.patientId || this.currentPatient?.id || this.user?.id
      if (!patientId) {
        this.$message.warning('无法获取患者ID，请重新登录')
        this.loading = false
        return
      }
      try {
        const res = await request.get(`/patient/info/${patientId}`)
        if (res && res.code === 200) {
          this.patient = res.data || {}
        } else {
          this.patient = {}
        }
      } catch (error) {
        console.error('加载个人信息失败', error)
        this.$message.error('加载个人信息失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    handleEdit() {
      this.$message.info('编辑功能开发中')
    }
  }
}
</script>

<style scoped>
.profile {
  height: 100%;
}

.patient-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.06);
  padding: 24px;
}

.patient-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #e4e7ed;
}
</style>

