<template>
  <div class="follow-up-detail" v-loading="loading">
    <el-descriptions :column="2" border>
      <el-descriptions-item label="患者姓名">{{ record.patientRecord?.patient?.name }}</el-descriptions-item>
      <el-descriptions-item label="疾病类型">{{ record.patientRecord?.diseaseType?.diseaseName }}</el-descriptions-item>
      <el-descriptions-item label="随访日期">{{ formatDate(record.followUpDate) }}</el-descriptions-item>
      <el-descriptions-item label="随访方式">
        <el-tag v-if="record.followUpMethod === 1" type="primary">门诊</el-tag>
        <el-tag v-else-if="record.followUpMethod === 2" type="success">电话</el-tag>
        <el-tag v-else-if="record.followUpMethod === 3" type="warning">上门</el-tag>
        <el-tag v-else type="info">网络</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="随访医生">{{ record.doctor?.name }}</el-descriptions-item>
      <el-descriptions-item label="随访结果">
        <el-tag v-if="record.followUpResult === 1" type="success">良好</el-tag>
        <el-tag v-else-if="record.followUpResult === 2" type="primary">稳定</el-tag>
        <el-tag v-else-if="record.followUpResult === 3" type="danger">恶化</el-tag>
        <el-tag v-else type="warning">需转诊</el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="下次随访日期">{{ formatDate(record.nextFollowUpDate) }}</el-descriptions-item>
    </el-descriptions>

    <el-divider></el-divider>

    <el-descriptions :column="1" border>
      <el-descriptions-item label="主诉">
        <div style="white-space: pre-wrap;">{{ record.chiefComplaint || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="现病史">
        <div style="white-space: pre-wrap;">{{ record.presentIllness || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="体格检查">
        <div style="white-space: pre-wrap;">{{ record.physicalExamination || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="辅助检查结果">
        <div style="white-space: pre-wrap;">{{ record.auxiliaryExamination || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="诊断">
        <div style="white-space: pre-wrap;">{{ record.diagnosis || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="治疗方案">
        <div style="white-space: pre-wrap;">{{ record.treatmentPlan || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="医嘱">
        <div style="white-space: pre-wrap;">{{ record.medicalAdvice || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="生活方式指导">
        <div style="white-space: pre-wrap;">{{ record.lifestyleGuidance || '-' }}</div>
      </el-descriptions-item>
      <el-descriptions-item label="备注">
        <div style="white-space: pre-wrap;">{{ record.remark || '-' }}</div>
      </el-descriptions-item>
    </el-descriptions>

    <!-- 健康指标 -->
    <el-divider>健康指标</el-divider>
    <el-table :data="healthIndicators" border>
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
      <el-table-column prop="measureTime" label="测量时间" width="120"></el-table-column>
    </el-table>

  </div>
</template>

<script>
/**
 * 医生端页面：FollowUpDetail。
 */

import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'AdminFollowUpDetail',
  props: {
    recordId: {
      type: [Number, String],
      default: null
    }
  },
  data() {
    return {
      record: {},
      healthIndicators: [],
      loading: false
    }
  },
  computed: {
    effectiveRecordId() {
      const fromProp = this.recordId
      if (fromProp != null && fromProp !== '') return fromProp
      return this.$route.params.id
    }
  },
  mounted() {
    this.loadDetail()
  },
  watch: {
    effectiveRecordId() {
      this.loadDetail()
    }
  },
  methods: {
    // 加载详情
    async loadDetail() {
      const id = this.effectiveRecordId
      if (id == null || id === '') {
        return
      }
      this.loading = true
      try {
        const res = await request.get(`/admin/follow-up-record/${id}`)
        this.record = res.data || {}

        const indicatorRes = await request.get(`/admin/health-indicator/follow-up-record/${id}`)
        this.healthIndicators = indicatorRes.data || []
      } catch (error) {
        this.$message.error('加载详情失败')
      } finally {
        this.loading = false
      }
    },
    // 格式化日期
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    formatDateTime(date) {
      return date ? moment(date).format('YYYY-MM-DD HH:mm:ss') : '-'
    }
  }
}
</script>

<style scoped>
.follow-up-detail {
  padding: 20px;
}
</style>

