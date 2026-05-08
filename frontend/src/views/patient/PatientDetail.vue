<template>
  <Layout>
    <div class="patient-detail">
      <el-button type="text" @click="$router.back()" style="margin-bottom: 20px;">
        <i class="el-icon-arrow-left"></i> 返回
      </el-button>

      <!-- 患者基本信息 -->
      <div class="medical-card">
        <div class="medical-title">
          <i class="el-icon-user medical-icon"></i>
          患者基本信息
        </div>
        <el-descriptions :column="2" border>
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
          <el-descriptions-item label="医保号">{{ patient.insuranceNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="patient.status === 1 ? 'success' : 'info'">
              {{ patient.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ patient.remark }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 20px;">
          <el-button type="primary" @click="handleCreateRecord">创建档案</el-button>
          <el-button @click="handleEdit">编辑信息</el-button>
        </div>
      </div>

      <!-- 患者档案列表 -->
      <div class="medical-card">
        <div class="medical-title">
          <i class="el-icon-document medical-icon"></i>
          患者档案
        </div>
        <el-table :data="recordList" stripe>
          <el-table-column prop="diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
          <el-table-column prop="doctor.name" label="主治医生" width="120"></el-table-column>
          <el-table-column prop="diagnosisDate" label="确诊日期" width="150">
            <template slot-scope="scope">
              {{ formatDate(scope.row.diagnosisDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="nextFollowUpDate" label="下次随访日期" width="150">
            <template slot-scope="scope">
              {{ formatDate(scope.row.nextFollowUpDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="recordStatus" label="状态" width="100">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.recordStatus === 1" type="success">随访中</el-tag>
              <el-tag v-else-if="scope.row.recordStatus === 2" type="warning">已结束</el-tag>
              <el-tag v-else type="info">已归档</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template slot-scope="scope">
              <el-button type="primary" size="mini" @click="handleViewRecord(scope.row)">查看</el-button>
              <el-button type="success" size="mini" @click="handleFollowUp(scope.row)">随访</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </Layout>
</template>

<script>
/**
 * 患者端页面：PatientDetail。
 */

import Layout from '@/components/Layout.vue'
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'PatientDetail',
  components: {
    Layout
  },
  data() {
    return {
      patient: {},
      recordList: []
    }
  },
  mounted() {
    this.loadPatientDetail()
    this.loadRecordList()
  },
  methods: {
    // 加载患者详情
    async loadPatientDetail() {
      const id = this.$route.params.id
      try {
        const res = await request.get(`/admin/patient/${id}`)
        this.patient = res.data
      } catch (error) {
        this.$message.error('加载患者信息失败')
      }
    },
    // 加载档案列表
    async loadRecordList() {
      const id = this.$route.params.id
      try {
        const res = await request.get(`/admin/patient-record/patient/${id}`)
        this.recordList = res.data || []
      } catch (error) {
        this.$message.error('加载档案列表失败')
      }
    },
    // 格式化日期
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    // 创建档案
    handleCreateRecord() {
      this.$router.push({
        path: '/patient-record',
        query: { patientId: this.patient.id, action: 'create' }
      })
    },
    // 编辑信息
    handleEdit() {
      // TODO: 打开编辑对话框
    },
    // 查看档案
    handleViewRecord(record) {
      this.$router.push({
        path: '/patient-record',
        query: { id: record.id }
      })
    },
    // 开始随访
    handleFollowUp(record) {
      this.$router.push({
        path: '/follow-up',
        query: { patientRecordId: record.id, action: 'create' }
      })
    }
  }
}
</script>

<style scoped>
.patient-detail {
  height: 100%;
}
</style>

