<template>
  <div class="record-detail">
    <el-button type="text" @click="$router.back()" style="margin-bottom: 20px;">
      <i class="el-icon-arrow-left"></i> 返回
    </el-button>

    <div class="patient-card" v-loading="loading">
      <div class="patient-title">档案详情</div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="疾病类型">{{ record.diseaseType?.diseaseName }}</el-descriptions-item>
        <el-descriptions-item label="主治医生">{{ record.doctor?.name }}</el-descriptions-item>
        <el-descriptions-item label="确诊日期">{{ formatDate(record.diagnosisDate) }}</el-descriptions-item>
        <el-descriptions-item label="下次随访日期">{{ formatDate(record.nextFollowUpDate) }}</el-descriptions-item>
        <el-descriptions-item label="病情描述" :span="2">
          <div style="white-space: pre-wrap;">{{ record.conditionDescription || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="初始症状" :span="2">
          <div style="white-space: pre-wrap;">{{ record.initialSymptoms || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="家族病史" :span="2">
          <div style="white-space: pre-wrap;">{{ record.familyHistory || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="过敏史" :span="2">
          <div style="white-space: pre-wrap;">{{ record.allergyHistory || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>

      <el-divider>随访记录</el-divider>
      <el-table :data="followUps" stripe>
        <el-table-column prop="followUpDate" label="随访日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.followUpDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="followUpMethod" label="随访方式" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.followUpMethod === 1" type="primary">门诊</el-tag>
            <el-tag v-else-if="scope.row.followUpMethod === 2" type="success">电话</el-tag>
            <el-tag v-else-if="scope.row.followUpMethod === 3" type="warning">上门</el-tag>
            <el-tag v-else type="info">网络</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="doctor.name" label="随访医生" width="120"></el-table-column>
        <el-table-column prop="followUpResult" label="随访结果" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.followUpResult === 1" type="success">良好</el-tag>
            <el-tag v-else-if="scope.row.followUpResult === 2" type="primary">稳定</el-tag>
            <el-tag v-else-if="scope.row.followUpResult === 3" type="danger">恶化</el-tag>
            <el-tag v-else type="warning">需转诊</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="viewFollowUp(scope.row.id)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
/**
 * 患者端页面：RecordDetail。
 */

import moment from 'moment'

export default {
  name: 'PatientRecordDetail',
  data() {
    return {
      record: {},
      followUps: [],
      loading: false
    }
  },
  mounted() {
    this.loadDetail()
  },
  methods: {
    async loadDetail() {
      this.loading = true
      const recordId = this.$route.params.id
      try {
        const res = await this.$http.get(`/patient/record/${recordId}`)
        this.record = res.data || {}
        
        const followUpsRes = await this.$http.get(`/patient/record/${recordId}/follow-ups`)
        this.followUps = followUpsRes.data || []
      } catch (error) {
        this.$message.error('加载详情失败')
      } finally {
        this.loading = false
      }
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    viewFollowUp(id) {
      this.$router.push(`/patient/follow-up/${id}`)
    }
  }
}
</script>

<style scoped>
.record-detail {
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

