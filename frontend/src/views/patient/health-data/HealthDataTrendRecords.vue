<template>
  <div class="health-data-trend-records">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-tickets medical-icon"></i>
        指标明细数据
      </div>

      <div class="toolbar">
        <el-tag size="small" type="info">当前指标：{{ indicatorMeta.name }}</el-tag>
        <el-tag size="small" type="success">时间范围：{{ dateRangeText }}</el-tag>
        <el-button v-if="!loading && tableData.length === 0" type="warning" size="mini" @click="seedDemoData">
          补充示例数据
        </el-button>
      </div>

      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="measureTime" label="测量时间" width="180"></el-table-column>
        <el-table-column prop="indicatorName" label="指标类型" width="140"></el-table-column>
        <el-table-column prop="value" label="指标值" width="120"></el-table-column>
        <el-table-column prop="unit" label="单位" width="100"></el-table-column>
        <el-table-column prop="isNormalText" label="是否正常" width="120"></el-table-column>
        <el-table-column prop="riskLevelText" label="风险等级" width="120"></el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column label="详细数据" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" @click="goSingleDetail(scope.row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="actions">
        <el-button @click="$router.back()">返回趋势页</el-button>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'PatientHealthDataTrendRecords',
  data() {
    return {
      loading: false,
      tableData: []
    }
  },
  computed: {
    indicatorType() {
      return this.$route.query.indicatorType || 'blood_pressure_systolic'
    },
    indicatorMeta() {
      const metaMap = {
        blood_pressure_systolic: { name: '收缩压', unit: 'mmHg', dataType: 1 },
        blood_pressure_diastolic: { name: '舒张压', unit: 'mmHg', dataType: 2 },
        blood_sugar_fasting: { name: '空腹血糖', unit: 'mmol/L', dataType: 3 },
        blood_sugar_postprandial: { name: '餐后血糖', unit: 'mmol/L', dataType: 4 },
        heart_rate: { name: '心率', unit: '次/分', dataType: 6 },
        weight: { name: '体重', unit: 'kg', dataType: 5 }
      }
      return metaMap[this.indicatorType] || { name: '指标值', unit: '', dataType: 1 }
    },
    dateRangeText() {
      const { startDate, endDate } = this.$route.query
      if (startDate && endDate) return `${startDate} 至 ${endDate}`
      return '最近180天'
    }
  },
  mounted() {
    this.loadRecords()
  },
  methods: {
    async loadRecords() {
      this.loading = true
      try {
        const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
        if (!patientId) {
          this.$message.error('无法获取患者ID，请重新登录')
          return
        }
        const params = {
          patientId,
          dataType: this.indicatorMeta.dataType,
          days: 180
        }
        const res = await request.get('/patient/health-data/list', { params })
        const records = this.applyDateRangeFilter(res.data || [])
        this.tableData = records.map(item => ({
          id: item.id,
          measureTime: this.formatTime(item.measureTime),
          indicatorName: this.indicatorMeta.name,
          value: item.dataValue,
          unit: item.unit || this.indicatorMeta.unit,
          isNormalText: this.formatNormal(item.isNormal),
          riskLevelText: this.formatRisk(item.riskLevel),
          remark: item.remark || '-'
        }))
      } catch (error) {
        this.$message.error(error.response?.data?.message || '加载指标明细数据失败')
      } finally {
        this.loading = false
      }
    },
    goSingleDetail(row) {
      if (!row?.id) return
      this.$router.push({
        name: 'PatientHealthDataTrendDetail',
        query: {
          id: row.id,
          indicatorType: this.indicatorType
        }
      })
    },
    formatTime(v) {
      if (!v) return '-'
      const m = moment(v)
      if (m.isValid()) return m.format('YYYY-MM-DD HH:mm')
      return String(v).replace('T', ' ')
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
    },
    applyDateRangeFilter(records) {
      const { startDate, endDate } = this.$route.query
      if (!startDate || !endDate) return records
      const start = moment(startDate).startOf('day')
      const end = moment(endDate).endOf('day')
      return records.filter(item => {
        const m = moment(item.measureTime)
        return m.isValid() && m.isBetween(start, end, null, '[]')
      })
    },
    async seedDemoData() {
      try {
        const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
        if (!patientId) return
        const now = moment()
        const values = this.getDemoValues()
        const payload = values.map((v, idx) => ({
          patientId,
          dataType: this.indicatorMeta.dataType,
          dataValue: v,
          unit: this.indicatorMeta.unit,
          measureTime: now.clone().subtract(values.length - idx, 'days').format('YYYY-MM-DD HH:mm:ss'),
          remark: '系统补充示例数据'
        }))
        await request.post('/patient/health-data/entry/batch', payload)
        this.$message.success('示例数据补充成功')
        await this.loadRecords()
      } catch (error) {
        this.$message.error(error.response?.data?.message || '补充示例数据失败')
      }
    },
    getDemoValues() {
      const map = {
        blood_pressure_systolic: [128, 132, 135, 130, 138, 134, 129],
        blood_pressure_diastolic: [78, 80, 82, 79, 84, 81, 80],
        blood_sugar_fasting: [5.1, 5.3, 5.6, 5.2, 5.8, 5.4, 5.3],
        blood_sugar_postprandial: [6.8, 7.1, 7.3, 6.9, 7.5, 7.0, 6.8],
        heart_rate: [72, 74, 76, 73, 78, 75, 74],
        weight: [64.2, 64.1, 64.0, 63.9, 63.8, 63.7, 63.6]
      }
      return map[this.indicatorType] || [100, 102, 101, 103, 99, 100, 101]
    }
  }
}
</script>

<style scoped>
.health-data-trend-records {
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
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}

.medical-icon {
  margin-right: 8px;
}

.toolbar {
  margin-bottom: 14px;
  display: flex;
  gap: 10px;
}

.actions {
  margin-top: 16px;
}
</style>
