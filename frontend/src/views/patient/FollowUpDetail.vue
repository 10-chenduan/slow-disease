<template>
  <div class="follow-up-detail">
    <el-button type="text" @click="$router.back()" style="margin-bottom: 20px;">
      <i class="el-icon-arrow-left"></i> 返回
    </el-button>

    <div class="patient-card" v-loading="loading">
      <div class="patient-title">随访详情</div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="疾病类型">{{ followUp.patientRecord?.diseaseType?.diseaseName }}</el-descriptions-item>
        <el-descriptions-item label="随访日期">{{ formatDate(followUp.followUpDate) }}</el-descriptions-item>
        <el-descriptions-item label="随访方式">
          <el-tag v-if="followUp.followUpMethod === 1" type="primary">门诊</el-tag>
          <el-tag v-else-if="followUp.followUpMethod === 2" type="success">电话</el-tag>
          <el-tag v-else-if="followUp.followUpMethod === 3" type="warning">上门</el-tag>
          <el-tag v-else type="info">网络</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="随访医生">{{ followUp.doctor?.name }}</el-descriptions-item>
        <el-descriptions-item label="随访结果">
          <el-tag v-if="followUp.followUpResult === 1" type="success">良好</el-tag>
          <el-tag v-else-if="followUp.followUpResult === 2" type="primary">稳定</el-tag>
          <el-tag v-else-if="followUp.followUpResult === 3" type="danger">恶化</el-tag>
          <el-tag v-else type="warning">需转诊</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下次随访日期">{{ formatDate(followUp.nextFollowUpDate) }}</el-descriptions-item>
      </el-descriptions>

      <el-divider>随访内容</el-divider>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="主诉">
          <div style="white-space: pre-wrap;">{{ followUp.chiefComplaint || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="现病史">
          <div style="white-space: pre-wrap;">{{ followUp.presentIllness || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="体格检查">
          <div style="white-space: pre-wrap;">{{ followUp.physicalExamination || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="辅助检查结果">
          <div style="white-space: pre-wrap;">{{ followUp.auxiliaryExamination || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="诊断">
          <div style="white-space: pre-wrap;">{{ followUp.diagnosis || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="治疗方案">
          <div style="white-space: pre-wrap;">{{ followUp.treatmentPlan || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="医嘱">
          <div style="white-space: pre-wrap;">{{ followUp.medicalAdvice || '-' }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="生活方式指导">
          <div style="white-space: pre-wrap;">{{ followUp.lifestyleGuidance || '-' }}</div>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 健康指标 -->
      <el-divider>健康指标</el-divider>
      <el-table :data="indicators" border>
        <el-table-column prop="indicatorName" label="指标名称" width="150"></el-table-column>
        <el-table-column prop="indicatorValue" label="指标值" width="120"></el-table-column>
        <el-table-column prop="unit" label="单位" width="80"></el-table-column>
        <el-table-column prop="referenceRange" label="参考范围" width="150"></el-table-column>
        <el-table-column prop="isNormal" label="是否正常" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.isNormal === 1" type="success">正常</el-tag>
            <el-tag v-else-if="scope.row.isNormal === 2" type="warning">偏高</el-tag>
            <el-tag v-else-if="scope.row.isNormal === 3" type="warning">偏低</el-tag>
            <el-tag v-else type="danger">异常</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
/**
 * 患者端页面：FollowUpDetail。
 */

import moment from 'moment'

export default {
  name: 'PatientFollowUpDetail',
  data() {
    return {
      followUp: {},
      indicators: [],
      loading: false
    }
  },
  mounted() {
    this.loadDetail()
  },
  methods: {
    async loadDetail() {
      this.loading = true
      const followUpId = this.$route.params.id
      try {
        const res = await this.$http.get(`/patient/follow-up/${followUpId}`)
        this.followUp = res.data || {}
        
        const indicatorsRes = await this.$http.get(`/patient/follow-up/${followUpId}/indicators`)
        this.indicators = indicatorsRes.data || []
      } catch (error) {
        this.$message.error('加载详情失败')
      } finally {
        this.loading = false
      }
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    }
  }
}
</script>

<style scoped>
.follow-up-detail {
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

