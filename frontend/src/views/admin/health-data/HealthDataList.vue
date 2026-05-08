<template>
  <div class="health-monitor-page">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-data-line medical-icon"></i>
        健康数据监控
      </div>
      <p class="page-desc">
        展示您所管理患者的基础健康指标趋势（与患者端「健康趋势」一致）。请先选择患者与指标，支持按姓名搜索患者。
      </p>

      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="患者">
          <el-select
            v-if="isDoctorWithId"
            v-model="searchForm.patientId"
            filterable
            clearable
            placeholder="按姓名筛选您名下的患者"
            style="width: 280px">
            <el-option
              v-for="p in doctorPatientOptions"
              :key="p.id"
              :label="`${p.name}（${p.patientNo || p.id}）`"
              :value="p.id">
            </el-option>
          </el-select>
          <el-select
            v-else
            v-model="searchForm.patientId"
            filterable
            remote
            clearable
            reserve-keyword
            placeholder="输入姓名搜索患者（管理员）"
            :remote-method="remoteSearchPatients"
            :loading="patientRemoteLoading"
            style="width: 280px">
            <el-option
              v-for="p in patientRemoteOptions"
              :key="p.id"
              :label="`${p.name}（${p.patientNo || p.id}）`"
              :value="p.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="健康指标">
          <el-select v-model="searchForm.indicatorType" placeholder="选择指标" style="width: 220px">
            <el-option
              v-for="opt in indicatorOptions"
              :key="opt.value"
              :label="opt.label"
              :value="opt.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始"
            end-placeholder="结束"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            clearable>
          </el-date-picker>
        </el-form-item>
        <el-form-item label="图表">
          <el-radio-group v-model="chartType" @change="renderChart">
            <el-radio-button label="line">折线</el-radio-button>
            <el-radio-button label="bar">柱状</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="chartLoading" @click="loadTrend">查询趋势</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>

      <p v-if="!searchForm.patientId || !searchForm.indicatorType" class="empty-hint">
        <i class="el-icon-info"></i>
        请选择患者与健康指标后点击「查询趋势」。
      </p>

      <div class="metric-cards">
        <el-card shadow="never" class="metric-card">
          <div class="metric-label">最近一次</div>
          <div class="metric-value">{{ metricSummary.latest }}</div>
        </el-card>
        <el-card shadow="never" class="metric-card">
          <div class="metric-label">区间均值</div>
          <div class="metric-value">{{ metricSummary.avg }}</div>
        </el-card>
        <el-card shadow="never" class="metric-card">
          <div class="metric-label">最高值</div>
          <div class="metric-value">{{ metricSummary.max }}</div>
        </el-card>
        <el-card shadow="never" class="metric-card">
          <div class="metric-label">最低值</div>
          <div class="metric-value">{{ metricSummary.min }}</div>
        </el-card>
      </div>

      <div id="adminHealthTrendChart" v-loading="chartLoading" class="chart-box"></div>

    </div>
  </div>
</template>

<script>
/**
 * 医生端：健康数据监控 — 按患者查看与患者端一致的健康趋势图（不含用药提醒）。
 */

import request from '@/utils/request'
import * as echarts from 'echarts'
import moment from 'moment'

export default {
  name: 'AdminHealthDataList',
  data() {
    return {
      searchForm: {
        patientId: null,
        indicatorType: 'blood_pressure_systolic',
        dateRange: []
      },
      chartType: 'line',
      chart: null,
      chartLoading: false,
      chartPayload: { dates: [], values: [] },
      metricSummary: {
        latest: '-',
        avg: '-',
        max: '-',
        min: '-'
      },
      doctorPatientOptions: [],
      patientRemoteOptions: [],
      patientRemoteLoading: false,
      indicatorOptions: [
        { value: 'blood_pressure_systolic', label: '收缩压' },
        { value: 'blood_pressure_diastolic', label: '舒张压' },
        { value: 'blood_sugar_fasting', label: '空腹血糖' },
        { value: 'blood_sugar_postprandial', label: '餐后血糖' },
        { value: 'heart_rate', label: '心率' },
        { value: 'weight', label: '体重' }
      ]
    }
  },
  computed: {
    isDoctorWithId() {
      const u = this.$store.state.user
      return u && u.role === 'doctor' && u.doctorId != null
    },
    currentIndicatorMeta() {
      return this.getIndicatorMeta(this.searchForm.indicatorType)
    }
  },
  watch: {
    'searchForm.indicatorType'() {
      if (this.chart && this.searchForm.patientId) {
        this.loadTrend()
      }
    }
  },
  mounted() {
    this.initChart()
    window.addEventListener('resize', this.handleResize)
    if (this.isDoctorWithId) {
      this.loadDoctorPatients()
    } else {
      this.prefillAdminTestPatient()
    }
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
  },
  methods: {
    initChart() {
      const el = document.getElementById('adminHealthTrendChart')
      if (el) {
        this.chart = echarts.init(el)
      }
    },
    async loadDoctorPatients() {
      const doctorId = this.$store.state.user.doctorId
      try {
        const res = await request.get('/admin/patient-record/page', {
          params: { doctorId, page: 1, size: 500 }
        })
        const map = new Map()
        for (const r of res.data.content || []) {
          const p = r.patient
          if (p && p.id != null && !map.has(p.id)) {
            map.set(p.id, p)
          }
        }
        this.doctorPatientOptions = [...map.values()]
        if (!this.searchForm.patientId && this.doctorPatientOptions.length) {
          this.searchForm.patientId = this.doctorPatientOptions[0].id
          this.loadTrend()
        }
      } catch (e) {
        this.$message.error('加载名下患者失败')
      }
    },
    async prefillAdminTestPatient() {
      try {
        const res = await request.get('/admin/patient/page', {
          params: { page: 1, size: 1 }
        })
        const first = (res.data.content || [])[0]
        if (first) {
          this.patientRemoteOptions = [first]
          this.searchForm.patientId = first.id
          this.loadTrend()
        }
      } catch (e) {
        // ignore prefill failure
      }
    },
    async remoteSearchPatients(query) {
      if (!query) {
        this.patientRemoteOptions = []
        return
      }
      this.patientRemoteLoading = true
      try {
        const res = await request.get('/admin/patient/page', {
          params: { name: query, page: 1, size: 30 }
        })
        this.patientRemoteOptions = res.data.content || []
      } catch (e) {
        this.patientRemoteOptions = []
      } finally {
        this.patientRemoteLoading = false
      }
    },
    getDataType(indicatorType) {
      const typeMap = {
        blood_pressure_systolic: 1,
        blood_pressure_diastolic: 2,
        blood_sugar_fasting: 3,
        blood_sugar_postprandial: 4,
        heart_rate: 6,
        weight: 5
      }
      return typeMap[indicatorType] || 1
    },
    getIndicatorMeta(indicatorType) {
      const metaMap = {
        blood_pressure_systolic: { name: '收缩压', unit: 'mmHg' },
        blood_pressure_diastolic: { name: '舒张压', unit: 'mmHg' },
        blood_sugar_fasting: { name: '空腹血糖', unit: 'mmol/L' },
        blood_sugar_postprandial: { name: '餐后血糖', unit: 'mmol/L' },
        heart_rate: { name: '心率', unit: '次/分' },
        weight: { name: '体重', unit: 'kg' }
      }
      return metaMap[indicatorType] || { name: '指标值', unit: '' }
    },
    async loadTrend() {
      if (!this.searchForm.patientId || !this.searchForm.indicatorType) {
        this.$message.warning('请选择患者与健康指标')
        return
      }
      if (!this.chart) {
        this.initChart()
      }
      if (!this.chart) return

      this.chartLoading = true
      try {
        const dataType = this.getDataType(this.searchForm.indicatorType)
        const params = {
          dataType,
          days: 365
        }
        const u = this.$store.state.user
        if (u && u.role === 'doctor' && u.doctorId != null) {
          params.forDoctorId = u.doctorId
        }

        const res = await request.get(
          `/admin/health-data/patient/${this.searchForm.patientId}/trend-analysis`,
          { params }
        )

        const trendData = res.data || {}
        let dates = (trendData.dates || []).map(d => this.formatXAxisTime(d))
        let values = trendData.values || []

        if (this.searchForm.dateRange && this.searchForm.dateRange.length === 2) {
          const startD = moment(this.searchForm.dateRange[0]).format('YYYY-MM-DD')
          const endD = moment(this.searchForm.dateRange[1]).format('YYYY-MM-DD')
          const merged = (trendData.dates || []).map((raw, i) => ({
            raw,
            disp: this.formatXAxisTime(raw),
            val: values[i]
          })).filter(x => {
            const m = moment(x.raw)
            if (!m.isValid()) return false
            const d = m.format('YYYY-MM-DD')
            return d >= startD && d <= endD
          })
          dates = merged.map(x => x.disp)
          values = merged.map(x => x.val)
        }

        const meta = this.currentIndicatorMeta
        const unit = meta.unit || ''
        this.chartPayload = { dates, values }
        this.metricSummary = this.buildMetricSummary(values, unit)

        if (dates.length === 0) {
          this.chart.setOption({
            title: { text: `${meta.name}（暂无数据）`, left: 'center' },
            xAxis: { type: 'category', data: [] },
            yAxis: { type: 'value' },
            series: [{ name: meta.name, type: 'line', data: [] }]
          })
          return
        }

        this.renderChart()
      } catch (e) {
        const msg = e.response?.data?.message || '加载趋势失败'
        this.$message.error(msg)
        this.resetChartEmpty()
      } finally {
        this.chartLoading = false
      }
    },
    resetChartEmpty() {
      this.chartPayload = { dates: [], values: [] }
      this.metricSummary = { latest: '-', avg: '-', max: '-', min: '-' }
    },
    renderChart() {
      const meta = this.currentIndicatorMeta
      const unit = meta.unit || ''
      const { dates = [], values = [] } = this.chartPayload || {}
      const mainColor = this.getSeriesColor(this.searchForm.indicatorType)
      this.chart.setOption({
        color: [mainColor],
        title: {
          text: `健康趋势 — ${meta.name}`,
          left: 16,
          top: 10,
          textStyle: { fontSize: 16, fontWeight: 600 }
        },
        tooltip: { trigger: 'axis' },
        grid: { left: 48, right: 24, top: 56, bottom: 40 },
        xAxis: {
          type: 'category',
          data: dates,
          axisTick: { show: false }
        },
        yAxis: {
          type: 'value',
          name: unit,
          splitLine: { lineStyle: { type: 'dashed', color: '#ebeef5' } }
        },
        series: [
          {
            name: meta.name,
            type: this.chartType,
            data: values,
            smooth: this.chartType === 'line',
            areaStyle:
              this.chartType === 'line'
                ? {
                    color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                      { offset: 0, color: `${mainColor}88` },
                      { offset: 1, color: `${mainColor}08` }
                    ])
                  }
                : undefined,
            itemStyle: { color: mainColor },
            lineStyle: { width: 3 },
            barWidth: 18
          }
        ]
      }, true)
    },
    buildMetricSummary(values, unit) {
      const validValues = (values || []).filter(v => Number.isFinite(Number(v))).map(v => Number(v))
      if (!validValues.length) {
        return { latest: '-', avg: '-', max: '-', min: '-' }
      }
      const latest = validValues[validValues.length - 1]
      const avg = validValues.reduce((a, b) => a + b, 0) / validValues.length
      const max = Math.max(...validValues)
      const min = Math.min(...validValues)
      return {
        latest: `${latest.toFixed(1)} ${unit}`.trim(),
        avg: `${avg.toFixed(1)} ${unit}`.trim(),
        max: `${max.toFixed(1)} ${unit}`.trim(),
        min: `${min.toFixed(1)} ${unit}`.trim()
      }
    },
    getSeriesColor(indicatorType) {
      const colorMap = {
        blood_pressure_systolic: '#f56c6c',
        blood_pressure_diastolic: '#e6a23c',
        blood_sugar_fasting: '#409eff',
        blood_sugar_postprandial: '#67c23a',
        heart_rate: '#9b59b6',
        weight: '#1abc9c'
      }
      return colorMap[indicatorType] || '#409eff'
    },
    formatXAxisTime(v) {
      if (!v) return '-'
      const m = moment(v)
      if (m.isValid()) return m.format('YYYY-MM-DD HH:mm')
      const normalized = String(v).replace('T', ' ')
      return normalized.length > 16 ? normalized.slice(0, 16) : normalized
    },
    handleReset() {
      this.searchForm = {
        patientId: null,
        indicatorType: 'blood_pressure_systolic',
        dateRange: []
      }
      this.chartPayload = { dates: [], values: [] }
      this.metricSummary = { latest: '-', avg: '-', max: '-', min: '-' }
      this.patientRemoteOptions = []
      if (this.chart) {
        this.chart.clear()
      }
    },
    handleResize() {
      if (this.chart) this.chart.resize()
    }
  }
}
</script>

<style scoped>
.health-monitor-page {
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
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}

.medical-icon {
  margin-right: 8px;
}

.page-desc {
  font-size: 13px;
  color: #606266;
  margin: 0 0 16px;
  line-height: 1.6;
}

.search-form {
  margin-bottom: 8px;
}

.empty-hint {
  color: #909399;
  font-size: 14px;
  padding: 24px 0;
  text-align: center;
}

.metric-cards {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  margin: 16px 0 12px;
}

.metric-card {
  border: 1px solid #eef0f4;
}

.metric-label {
  font-size: 12px;
  color: #909399;
}

.metric-value {
  margin-top: 6px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.chart-box {
  width: 100%;
  height: 460px;
  margin-top: 8px;
}

</style>
