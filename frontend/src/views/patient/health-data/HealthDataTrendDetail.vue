<template>
  <div class="health-data-trend-detail">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-document medical-icon"></i>
        指标详细数据
      </div>

      <el-descriptions :column="2" border v-loading="loading">
        <el-descriptions-item label="数据ID">{{ detail.id || '-' }}</el-descriptions-item>
        <el-descriptions-item label="指标类型">{{ indicatorName }}</el-descriptions-item>
        <el-descriptions-item label="测量时间">{{ formatDateTime(detail.measureTime) }}</el-descriptions-item>
        <el-descriptions-item label="指标值">{{ formatValue(detail.dataValue) }}</el-descriptions-item>
        <el-descriptions-item label="是否正常">{{ formatNormal(detail.isNormal) }}</el-descriptions-item>
        <el-descriptions-item label="风险等级">{{ formatRisk(detail.riskLevel) }}</el-descriptions-item>
        <el-descriptions-item label="单位">{{ detail.unit || defaultUnit }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div class="detail-actions">
        <el-button @click="$router.back()">返回趋势页</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'PatientHealthDataTrendDetail',
  data() {
    return {
      loading: false,
      detail: {}
    }
  },
  computed: {
    indicatorType() {
      return this.$route.query.indicatorType || 'blood_pressure_systolic'
    },
    indicatorMeta() {
      const metaMap = {
        blood_pressure_systolic: { name: '收缩压', unit: 'mmHg' },
        blood_pressure_diastolic: { name: '舒张压', unit: 'mmHg' },
        blood_sugar_fasting: { name: '空腹血糖', unit: 'mmol/L' },
        blood_sugar_postprandial: { name: '餐后血糖', unit: 'mmol/L' },
        heart_rate: { name: '心率', unit: '次/分' },
        weight: { name: '体重', unit: 'kg' }
      }
      return metaMap[this.indicatorType] || { name: '指标值', unit: '' }
    },
    indicatorName() {
      return this.indicatorMeta.name
    },
    defaultUnit() {
      return this.indicatorMeta.unit || '-'
    }
  },
  mounted() {
    this.loadDetail()
  },
  methods: {
    async loadDetail() {
      const id = this.$route.query.id
      if (!id) {
        this.$message.error('缺少数据ID')
        return
      }
      this.loading = true
      try {
        const res = await request.get(`/patient/health-data/detail/${id}`)
        this.detail = res.data?.data || res.data || {}
      } catch (error) {
        this.$message.error(error.response?.data?.message || '加载详细数据失败')
      } finally {
        this.loading = false
      }
    },
    formatDateTime(time) {
      if (!time) return '-'
      const m = moment(time)
      if (m.isValid()) return m.format('YYYY-MM-DD HH:mm:ss')
      return String(time).replace('T', ' ')
    },
    formatValue(val) {
      if (val === undefined || val === null) return '-'
      return `${val} ${this.detail.unit || this.defaultUnit}`.trim()
    },
    formatNormal(val) {
      if (val === 1) return '正常'
      if (val === 2) return '偏高'
      if (val === 3) return '偏低'
      if (val === 4) return '异常'
      return '-'
    },
    formatRisk(val) {
      if (val === 1) return '低风险'
      if (val === 2) return '中风险'
      if (val === 3) return '高风险'
      if (val === 4) return '极高风险'
      return '-'
    }
  }
}
</script>

<style scoped>
.health-data-trend-detail {
  height: 100%;
}

.medical-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  padding: 20px;
  margin-bottom: 20px;
}

.medical-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}

.medical-icon {
  margin-right: 8px;
}

.detail-actions {
  margin-top: 20px;
}
</style>
