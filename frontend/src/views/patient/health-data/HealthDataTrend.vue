<template>
  <div class="health-data-trend">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-data-line medical-icon"></i>
        健康趋势分析
      </div>
      <section class="trend-main">
        <div class="detail-entry-card">
          <div class="entry-text">
            <div class="entry-title">指标明细数据</div>
            <div class="entry-desc">点击后查看当前指标的明细数据表格</div>
          </div>
          <el-button type="warning" size="medium" @click="goDetailList">查看指标明细数据</el-button>
        </div>

        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="当前指标">
            <el-tag type="primary" effect="plain">{{ currentIndicatorMeta.name }}</el-tag>
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              format="yyyy-MM-dd"
              value-format="yyyy-MM-dd">
            </el-date-picker>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
          </el-form-item>
          <el-form-item label="图表类型">
            <el-radio-group v-model="chartType" @change="renderChart">
              <el-radio-button label="line">折线图</el-radio-button>
              <el-radio-button label="bar">柱状图</el-radio-button>
            </el-radio-group>
          </el-form-item>
        </el-form>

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

          <div id="trendChart" v-loading="chartLoading" style="width: 100%; height: 480px;"></div>
      </section>
    </div>
  </div>
</template>

<script>
/**
 * 患者端页面：HealthDataTrend。
 */

import request from '@/utils/request'
import * as echarts from 'echarts'
import moment from 'moment'

export default {
  name: 'PatientHealthDataTrend',
  data() {
    return {
      searchForm: {
        dateRange: []
      },
      chartType: 'line',
      chartPayload: {
        dates: [],
        values: []
      },
      metricSummary: {
        latest: '-',
        avg: '-',
        max: '-',
        min: '-'
      },
      chartLoading: false
    }
  },
  computed: {
    currentIndicatorType() {
      const val = this.$route.params.indicatorType
      const allowed = ['blood_pressure_systolic', 'blood_pressure_diastolic', 'blood_sugar_fasting', 'blood_sugar_postprandial', 'heart_rate', 'weight']
      return allowed.includes(val) ? val : 'blood_pressure_systolic'
    },
    currentIndicatorMeta() {
      return this.getIndicatorMeta(this.currentIndicatorType)
    }
  },
  watch: {
    '$route.params.indicatorType': {
      handler() {
        if (this.chart) {
          this.loadData()
        }
      }
    }
  },
  mounted() {
    this.initChart()
    this.loadData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
  },
  methods: {
    // 初始化图表
    initChart() {
      this.chart = echarts.init(document.getElementById('trendChart'))
    },
    // 加载数据
    async loadData() {
      try {
        this.chartLoading = true
        const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
        if (!patientId) {
          this.$message.error('无法获取患者ID，请重新登录')
          return
        }
        
        const dataType = this.getDataType(this.currentIndicatorType)
        const meta = this.currentIndicatorMeta
        const params = {
          patientId: patientId,
          dataType: dataType,
          // 后端接口使用 days 作为起始范围；为了保证测试数据也能出图，这里扩大默认范围
          days: 180
        }
        
        if (this.searchForm.dateRange && this.searchForm.dateRange.length === 2) {
          params.startDate = this.searchForm.dateRange[0]
          params.endDate = this.searchForm.dateRange[1]
        }
        
        const res = await request.get('/patient/health-data/trend', { params })
        const trendData = res.data || {}
        
        // 提取图表数据
        const dates = (trendData.dates || []).map(d => this.formatXAxisTime(d))
        const values = trendData.values || []
        const unit = meta?.unit || ''
        this.chartPayload = { dates, values }
        this.metricSummary = this.buildMetricSummary(values, unit)

        if (dates.length === 0) {
          this.chart.setOption({
            title: { text: `健康数据趋势（${meta?.name || ''}暂无数据）`, left: 'center' },
            xAxis: { type: 'category', data: [] },
            yAxis: { type: 'value' },
            series: [{ name: meta?.name || '指标值', type: 'line', data: [] }]
          })
          return
        }

        this.renderChart()
      } catch (error) {
        this.$message.error('加载数据失败')
      } finally {
        this.chartLoading = false
      }
    },
    // 前端 indicatorType -> 后端 dataType
    getDataType(indicatorType) {
      const typeMap = {
        'blood_pressure_systolic': 1,
        'blood_pressure_diastolic': 2,
        'blood_sugar_fasting': 3,
        'blood_sugar_postprandial': 4,
        'heart_rate': 6,
        'weight': 5
      }
      return typeMap[indicatorType] || 1
    },
    // 指标元信息（用于标题/单位）
    getIndicatorMeta(indicatorType) {
      const metaMap = {
        'blood_pressure_systolic': { name: '收缩压', unit: 'mmHg' },
        'blood_pressure_diastolic': { name: '舒张压', unit: 'mmHg' },
        'blood_sugar_fasting': { name: '空腹血糖', unit: 'mmol/L' },
        'blood_sugar_postprandial': { name: '餐后血糖', unit: 'mmol/L' },
        'heart_rate': { name: '心率', unit: '次/分' },
        'weight': { name: '体重', unit: 'kg' }
      }
      return metaMap[indicatorType] || { name: '指标值', unit: '' }
    },
    renderChart() {
      const meta = this.currentIndicatorMeta
      const unit = meta?.unit || ''
      const { dates = [], values = [] } = this.chartPayload || {}
      const mainColor = this.getSeriesColor(this.currentIndicatorType)
      this.chart.setOption({
        color: [mainColor],
        title: {
          text: `健康数据趋势（${meta?.name || ''}）`,
          left: 16,
          top: 10,
          textStyle: {
            fontSize: 16,
            fontWeight: 600
          }
        },
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(35, 39, 47, 0.85)',
          borderWidth: 0
        },
        grid: {
          left: 36,
          right: 24,
          top: 70,
          bottom: 36
        },
        xAxis: {
          type: 'category',
          data: dates,
          axisTick: { show: false },
          axisLine: { lineStyle: { color: '#dcdfe6' } }
        },
        yAxis: {
          type: 'value',
          name: unit,
          splitLine: {
            lineStyle: { type: 'dashed', color: '#ebeef5' }
          }
        },
        series: [
          {
            name: meta?.name || '指标值',
            type: this.chartType,
            data: values,
            smooth: this.chartType === 'line',
            areaStyle: this.chartType === 'line'
              ? {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: `${mainColor}88` },
                  { offset: 1, color: `${mainColor}08` }
                ])
              }
              : undefined,
            itemStyle: { color: mainColor },
            lineStyle: { width: 3 },
            barWidth: 18,
            markPoint: {
              data: [
                { type: 'max', name: '最大值' },
                { type: 'min', name: '最小值' }
              ]
            }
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
      const avg = validValues.reduce((sum, n) => sum + n, 0) / validValues.length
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
    goDetailList() {
      this.$router.push({
        name: 'PatientHealthDataTrendRecords',
        query: {
          indicatorType: this.currentIndicatorType,
          startDate: this.searchForm.dateRange?.[0] || '',
          endDate: this.searchForm.dateRange?.[1] || ''
        }
      })
    },
    formatNormal(val) {
      if (val === 1) return '正常'
      if (val === 2) return '偏高'
      if (val === 3) return '偏低'
      if (val === 4) return '异常'
      return '-'
    },
    formatXAxisTime(v) {
      if (!v) return '-'
      const m = moment(v)
      if (m.isValid()) return m.format('YYYY-MM-DD HH:mm')
      const normalized = String(v).replace('T', ' ')
      return normalized.length > 16 ? normalized.slice(0, 16) : normalized
    },
    handleSearch() {
      this.loadData()
    },
    handleResize() {
      if (this.chart) {
        this.chart.resize()
      }
    }
  }
}
</script>

<style scoped>
.health-data-trend {
  height: 100%;
}

.search-form {
  margin-bottom: 14px;
  margin-top: 14px;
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

.detail-entry-card {
  margin-top: 2px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 14px 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff8e8;
}

.entry-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.entry-desc {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
}

.trend-main {
  flex: 1;
  min-width: 0;
}

.metric-cards {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 10px;
  margin-bottom: 12px;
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
</style>

