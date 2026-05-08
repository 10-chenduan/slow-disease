<template>
  <div class="records">
    <div class="patient-card">
      <div class="patient-title">
        <i class="el-icon-document"></i>
        我的档案
      </div>
      <el-table :data="records" stripe v-loading="loading">
        <el-table-column prop="diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
        <el-table-column prop="doctor.name" label="主治医生" width="120"></el-table-column>
        <el-table-column prop="doctor.department" label="科室" width="120"></el-table-column>
        <el-table-column prop="diagnosisDate" label="确诊日期" width="120">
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
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="viewDetail(scope.row.id)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
/**
 * 患者端页面：Records。
 */

import { mapState } from 'vuex'
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'PatientRecords',
  data() {
    return {
      records: [],
      loading: false
    }
  },
  computed: {
    ...mapState(['user', 'currentPatient'])
  },
  mounted() {
    this.loadRecords()
  },
  methods: {
    async loadRecords() {
      this.loading = true
      const patientId = this.user?.patientId || this.currentPatient?.id || this.user?.id
      if (!patientId) {
        this.$message.warning('无法获取患者ID，请重新登录')
        this.loading = false
        return
      }
      try {
        const res = await request.get(`/patient/${patientId}/records`)
        if (res && res.code === 200) {
          this.records = res.data || []
        } else {
          this.records = []
        }
      } catch (error) {
        console.error('加载档案列表失败', error)
        this.$message.error('加载档案列表失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    viewDetail(id) {
      this.$router.push(`/patient/record/${id}`)
    }
  }
}
</script>

<style scoped>
.records {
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

