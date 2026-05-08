<template>
  <div class="statistics-page" v-loading="loading">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-data-analysis medical-icon"></i>
        数据统计
      </div>
      <p class="page-lead">
        全局康复质量分析（趋势、占比、随访执行与用药确认），与「工作台」待办及「健康数据监控」中单患者曲线不重复。
      </p>

      <div class="filter-bar">
        <span class="filter-label">趋势时间范围</span>
        <el-radio-group v-model="trendMonths" size="small" @change="fetchOverview">
          <el-radio-button :label="3">近3个月</el-radio-button>
          <el-radio-button :label="6">近6个月</el-radio-button>
          <el-radio-button :label="12">近12个月</el-radio-button>
        </el-radio-group>
        <span class="filter-label inline-left">病种</span>
        <el-select
          v-model="diseaseTypeId"
          clearable
          filterable
          placeholder="全部病种"
          size="small"
          style="width: 200px"
          @change="fetchOverview"
        >
          <el-option v-for="d in diseaseTypeList" :key="d.id" :label="d.diseaseName" :value="d.id"/>
        </el-select>
        <span class="filter-hint">「依从性分布」固定为近30天任务数据，不受趋势月数影响。</span>
      </div>

      <el-row :gutter="16" class="kpi-row" v-if="kpiCards.length">
        <el-col v-for="(c, i) in kpiCards" :key="i" :xs="24" :sm="12" :lg="8">
          <div class="kpi-card" @click="c.onClick && c.onClick()">
            <div class="kpi-title">{{ c.title }}</div>
            <div class="kpi-value">{{ c.value }}</div>
            <div class="kpi-sub" v-if="c.sub">{{ c.sub }}</div>
          </div>
        </el-col>
      </el-row>

      <el-row :gutter="16" class="chart-grid">
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <div class="chart-card-title">康复与随访任务完成率趋势</div>
            <div ref="chartTaskDual" class="chart-area"/>
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <div class="chart-card-title">随访计划执行率（随访记录 / 计划类任务）</div>
            <div ref="chartPlanExec" class="chart-area"/>
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <div class="chart-card-title">用药提醒完成率趋势</div>
            <div ref="chartMed" class="chart-area"/>
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <div class="chart-card-title">不良事件月统计（结构化事件表对接前占位为 0）</div>
            <div ref="chartAdverse" class="chart-area"/>
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <div class="chart-card-title">患者依从性分布（近30天·任务口径）</div>
            <div ref="chartAdherence" class="chart-area"/>
          </div>
        </el-col>
        <el-col :xs="24" :lg="12">
          <div class="chart-card">
            <div class="chart-card-title">中高风险患者人数变化（按月去重）</div>
            <div ref="chartRisk" class="chart-area"/>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script>
/**
 * 管理端数据统计：/admin/report/overview，含筛选与多图联动。
 */

import * as echarts from 'echarts'

const COLOR_REHAB = '#1890ff'
const COLOR_FOLLOW_TASK = '#52c41a'
const COLOR_ADHERE_HIGH = '#52c41a'
const COLOR_ADHERE_MID = '#faad14'
const COLOR_ADHERE_LOW = '#f5222d'
const COLOR_PAIN = '#ff7875'
const COLOR_FALL = '#fa8c16'
const COLOR_ADMISSION = '#a8071a'

const emptyOverview = () => ({
  trendMonths: 6,
  rehabTaskCompletionTrend: [],
  routineFollowCompletionTrend: [],
  followUpPlanExecutionTrend: [],
  medicationReminderCompletionTrend: [],
  highRiskPatientTrend: [],
  patientTaskAdherenceDistribution: [],
  adverseEventMonthly: []
})

function extractOverviewPayload(res) {
  if (!res || typeof res !== 'object') return {}
  const code = res.code
  const codeOk =
    code === undefined || code === null || code === 200 || code === '200' || Number(code) === 200

  let payload = null
  if (codeOk && res.data != null && typeof res.data === 'object') {
    payload = res.data
    if (payload.data != null && typeof payload.data === 'object' && !Array.isArray(payload.data)) {
      payload = payload.data
    }
  } else if (
    Array.isArray(res.rehabTaskCompletionTrend) ||
    Array.isArray(res.routineFollowCompletionTrend) ||
    typeof res.trendMonths === 'number'
  ) {
    payload = res
  }

  if (!payload) return {}

  const snakeFix = {
    rehab_task_completion_trend: 'rehabTaskCompletionTrend',
    routine_follow_completion_trend: 'routineFollowCompletionTrend',
    follow_up_plan_execution_trend: 'followUpPlanExecutionTrend',
    medication_reminder_completion_trend: 'medicationReminderCompletionTrend',
    high_risk_patient_trend: 'highRiskPatientTrend',
    patient_task_adherence_distribution: 'patientTaskAdherenceDistribution',
    adverse_event_monthly: 'adverseEventMonthly'
  }
  const merged = { ...payload }
  Object.keys(snakeFix).forEach(sk => {
    const camel = snakeFix[sk]
    if ((!merged[camel] || merged[camel].length === 0) && Array.isArray(merged[sk])) {
      merged[camel] = merged[sk]
    }
  })
  return merged
}

export default {
  name: 'AdminStatistics',
  data() {
    return {
      loading: false,
      trendMonths: 6,
      diseaseTypeId: null,
      diseaseTypeList: [],
      overview: emptyOverview(),
      chartTaskDual: null,
      chartPlanExec: null,
      chartMed: null,
      chartAdverse: null,
      chartAdherence: null,
      chartRisk: null
    }
  },
  computed: {
    reportDoctorId() {
      const u = this.$store.state.user
      if (u && u.role === 'doctor' && u.doctorId) {
        return u.doctorId
      }
      return undefined
    },
    kpiCards() {
      const r = this.overview.rehabTaskCompletionTrend || []
      const f = this.overview.routineFollowCompletionTrend || []
      const last = Math.max(r.length, f.length) - 1
      if (last < 0) return []
      const rr = r[last] && r[last].ratePercent != null ? r[last].ratePercent : 0
      const ff = f[last] && f[last].ratePercent != null ? f[last].ratePercent : 0
      const avg = Math.round(((rr + ff) / 2) * 10) / 10
      const risk = this.overview.highRiskPatientTrend || []
      const riskLast = risk.length ? risk[risk.length - 1].count : 0
      const riskPrev = risk.length > 1 ? risk[risk.length - 2].count : null
      let sub = ''
      if (riskPrev != null && riskPrev !== riskLast) {
        sub = riskLast >= riskPrev ? `环比 ↑（上月 ${riskPrev} 人）` : `环比 ↓（上月 ${riskPrev} 人）`
      }
      return [
        {
          title: '近期任务平均完成率（末月·康复+随访简单均化）',
          value: `${avg}%`,
          sub: '详见首图双折线',
          onClick: null
        },
        {
          title: '当前窗口末月中高风险人数（去重）',
          value: `${riskLast} 人`,
          sub: sub || '口径：风险评估等级 ≥ 中风险',
          onClick: () => this.$router.push('/admin/risk-assessment').catch(() => {})
        }
      ]
    }
  },
  mounted() {
    this.loadDiseaseTypes()
    this.fetchOverview()
    this._onResize = () => this.resizeAll()
    window.addEventListener('resize', this._onResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this._onResize)
    this.disposeAll()
  },
  methods: {
    async loadDiseaseTypes() {
      try {
        const res = await this.$http.get('/admin/disease-type/list')
        this.diseaseTypeList = res.data || []
      } catch (e) {
        this.diseaseTypeList = []
      }
    },
    async fetchOverview() {
      this.loading = true
      try {
        const params = { trendMonths: this.trendMonths }
        if (this.reportDoctorId != null) {
          params.doctorId = this.reportDoctorId
        }
        if (this.diseaseTypeId != null) {
          params.diseaseTypeId = this.diseaseTypeId
        }
        const res = await this.$http.get('/admin/report/overview', { params })
        this.overview = Object.assign(emptyOverview(), extractOverviewPayload(res))
      } catch (e) {
        console.error('Statistics overview:', e && e.response ? e.response.data : e)
        this.overview = emptyOverview()
        this.$message.error('加载统计数据失败')
      } finally {
        this.loading = false
      }
      await this.$nextTick()
      await this.$nextTick()
      this.renderAll()
      requestAnimationFrame(() => this.resizeAll())
    },
    disposeAll() {
      ;[
        this.chartTaskDual,
        this.chartPlanExec,
        this.chartMed,
        this.chartAdverse,
        this.chartAdherence,
        this.chartRisk
      ].forEach(c => {
        if (c) c.dispose()
      })
      this.chartTaskDual = null
      this.chartPlanExec = null
      this.chartMed = null
      this.chartAdverse = null
      this.chartAdherence = null
      this.chartRisk = null
    },
    resizeAll() {
      ;[
        this.chartTaskDual,
        this.chartPlanExec,
        this.chartMed,
        this.chartAdverse,
        this.chartAdherence,
        this.chartRisk
      ].forEach(c => {
        if (c) c.resize()
      })
    },
    emptyChartText() {
      return {
        type: 'text',
        left: 'center',
        top: 'middle',
        style: {
          text: '暂无数据，请调整筛选条件或等待患者上传',
          fill: '#909399',
          fontSize: 14
        }
      }
    },
    trendHasNumericRows(arr) {
      return (arr || []).some(
        x =>
          (x.ratePercent != null && x.ratePercent > 0) ||
          (x.completed != null && x.completed > 0) ||
          (x.total != null && x.total > 0) ||
          (x.count != null && x.count > 0)
      )
    },
    renderAll() {
      this.disposeAll()
      const commonCategory = (labels, rotate) => ({
        type: 'category',
        data: labels || [],
        axisLabel: { fontSize: 11, rotate: rotate ? 32 : 0 }
      })

      /* 双折线：康复 + 随访任务 */
      const rehab = this.overview.rehabTaskCompletionTrend || []
      const routine = this.overview.routineFollowCompletionTrend || []
      const maxDual = Math.max(rehab.length, routine.length)
      const labelsDual = []
      const rehabPts = []
      const routinePts = []
      for (let i = 0; i < maxDual; i++) {
        const row = rehab[i] || routine[i] || {}
        labelsDual.push(row.label || '')
        rehabPts.push(rehab[i] != null ? rehab[i].ratePercent : null)
        routinePts.push(routine[i] != null ? routine[i].ratePercent : null)
      }
      const elDual = this.$refs.chartTaskDual
      if (elDual) {
        this.chartTaskDual = echarts.init(elDual)
        const has = this.trendHasNumericRows(rehab) || this.trendHasNumericRows(routine)
        if (has && labelsDual.length && labelsDual.some(Boolean)) {
          this.chartTaskDual.setOption({
            color: [COLOR_REHAB, COLOR_FOLLOW_TASK],
            graphic: [],
            legend: { top: 0, data: ['康复任务完成率', '随访任务完成率'], textStyle: { fontSize: 11 } },
            grid: { left: 48, right: 24, top: 40, bottom: labelsDual.length > 10 ? 56 : 40 },
            tooltip: { trigger: 'axis' },
            xAxis: commonCategory(labelsDual, labelsDual.length > 10),
            yAxis: {
              type: 'value',
              min: 0,
              max: 100,
              axisLabel: { formatter: '{value}%' },
              splitLine: { lineStyle: { type: 'dashed', opacity: 0.45 } }
            },
            series: [
              {
                name: '康复任务完成率',
                type: 'line',
                smooth: true,
                symbolSize: 6,
                connectNulls: true,
                data: rehabPts
              },
              {
                name: '随访任务完成率',
                type: 'line',
                smooth: true,
                symbolSize: 6,
                connectNulls: true,
                data: routinePts
              }
            ]
          })
        } else {
          this.chartTaskDual.setOption({ graphic: [this.emptyChartText()] })
        }
      }

      /* 随访计划执行率 + 85% 目标线 */
      const plan = this.overview.followUpPlanExecutionTrend || []
      const elPlan = this.$refs.chartPlanExec
      if (elPlan) {
        this.chartPlanExec = echarts.init(elPlan)
        if (this.trendHasNumericRows(plan)) {
          this.chartPlanExec.setOption({
            graphic: [],
            grid: { left: 48, right: 24, top: 28, bottom: plan.length > 10 ? 56 : 40 },
            tooltip: {
              trigger: 'axis',
              formatter: params => {
                const p = params[0]
                const i = p.dataIndex
                const row = plan[i]
                return `${row.label}<br/>执行率 <b>${row.ratePercent}%</b>（实际随访 ${row.completed} / 计划类任务 ${row.total}）`
              }
            },
            xAxis: commonCategory(plan.map(d => d.label), plan.length > 10),
            yAxis: {
              type: 'value',
              min: 0,
              max: 100,
              axisLabel: { formatter: '{value}%' },
              splitLine: { lineStyle: { type: 'dashed', opacity: 0.45 } }
            },
            series: [
              {
                name: '执行率',
                type: 'line',
                smooth: true,
                symbolSize: 6,
                itemStyle: { color: COLOR_REHAB },
                markLine: {
                  symbol: 'none',
                  lineStyle: { type: 'dashed', color: '#999' },
                  data: [{ yAxis: 85, label: { formatter: '目标 85%', position: 'end' } }]
                },
                data: plan.map(d => d.ratePercent)
              }
            ]
          })
        } else {
          this.chartPlanExec.setOption({ graphic: [this.emptyChartText()] })
        }
      }

      /* 用药完成率 + 90% 目标 */
      const med = this.overview.medicationReminderCompletionTrend || []
      const elMed = this.$refs.chartMed
      if (elMed) {
        this.chartMed = echarts.init(elMed)
        if (this.trendHasNumericRows(med)) {
          this.chartMed.setOption({
            graphic: [],
            grid: { left: 48, right: 24, top: 28, bottom: med.length > 10 ? 56 : 40 },
            tooltip: {
              trigger: 'axis',
              formatter: params => {
                const p = params[0]
                const i = p.dataIndex
                const row = med[i]
                return `${row.label}<br/>完成率 <b>${row.ratePercent}%</b>（确认 ${row.completed}/${row.total}）`
              }
            },
            xAxis: commonCategory(med.map(d => d.label), med.length > 10),
            yAxis: {
              type: 'value',
              min: 0,
              max: 100,
              axisLabel: { formatter: '{value}%' },
              splitLine: { lineStyle: { type: 'dashed', opacity: 0.45 } }
            },
            series: [
              {
                type: 'line',
                smooth: true,
                symbolSize: 6,
                itemStyle: { color: COLOR_FOLLOW_TASK },
                markLine: {
                  symbol: 'none',
                  lineStyle: { type: 'dashed', color: '#999' },
                  data: [{ yAxis: 90, label: { formatter: '目标 90%', position: 'end' } }]
                },
                data: med.map(d => d.ratePercent)
              }
            ]
          })
        } else {
          this.chartMed.setOption({ graphic: [this.emptyChartText()] })
        }
      }

      /* 不良事件堆叠 */
      const adv = this.overview.adverseEventMonthly || []
      const elAdv = this.$refs.chartAdverse
      if (elAdv) {
        this.chartAdverse = echarts.init(elAdv)
        const labelsA = adv.map(d => d.label)
        const hasAdv = adv.some(
          x => (x.painIncreased || 0) > 0 || (x.fall || 0) > 0 || (x.unplannedVisit || 0) > 0
        )
        if (adv.length && hasAdv) {
          this.chartAdverse.setOption({
            color: [COLOR_PAIN, COLOR_FALL, COLOR_ADMISSION],
            graphic: [],
            legend: { bottom: 0, textStyle: { fontSize: 11 }, data: ['疼痛加重', '跌倒', '非计划复诊/住院'] },
            grid: { left: 44, right: 20, top: 16, bottom: 52 },
            tooltip: { trigger: 'axis' },
            xAxis: commonCategory(labelsA, labelsA.length > 10),
            yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed', opacity: 0.45 } } },
            series: [
              { name: '疼痛加重', type: 'bar', stack: 'a', data: adv.map(x => x.painIncreased) },
              { name: '跌倒', type: 'bar', stack: 'a', data: adv.map(x => x.fall) },
              { name: '非计划复诊/住院', type: 'bar', stack: 'a', data: adv.map(x => x.unplannedVisit) }
            ]
          })
        } else if (adv.length) {
          this.chartAdverse.setOption({
            tooltip: { show: false },
            xAxis: commonCategory(labelsA, false),
            yAxis: { type: 'value', minInterval: 1 },
            series: [{ type: 'bar', data: adv.map(() => 0), itemStyle: { color: '#f0f0f0' } }],
            graphic: [
              {
                type: 'text',
                left: 'center',
                top: 'middle',
                style: {
                  text: '暂无结构化不良事件数据（待业务填报或对接数据源）',
                  fill: '#909399',
                  fontSize: 13
                }
              }
            ]
          })
        } else {
          this.chartAdverse.setOption({ graphic: [this.emptyChartText()] })
        }
      }

      /* 依从性环形 */
      const adh = this.overview.patientTaskAdherenceDistribution || []
      const elAd = this.$refs.chartAdherence
      if (elAd) {
        this.chartAdherence = echarts.init(elAd)
        const pieData = (adh || []).map((s, idx) => {
          const colors = [COLOR_ADHERE_HIGH, COLOR_ADHERE_MID, COLOR_ADHERE_LOW]
          return { name: s.name, value: s.value, itemStyle: { color: colors[idx % 3] } }
        })
        const sum = pieData.reduce((a, b) => a + (b.value || 0), 0)
        if (sum > 0) {
          this.chartAdherence.setOption({
            tooltip: { trigger: 'item', formatter: '{b}<br/>{c} 人（{d}%）' },
            legend: { bottom: 4, textStyle: { fontSize: 11 } },
            graphic: [],
            series: [
              {
                type: 'pie',
                radius: ['42%', '68%'],
                center: ['50%', '46%'],
                avoidLabelOverlap: true,
                itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 1 },
                label: { formatter: '{b}\n{c}人 ({d}%)', fontSize: 11 },
                data: pieData
              }
            ]
          })
        } else {
          this.chartAdherence.setOption({
            tooltip: { show: false },
            legend: { show: false },
            series: [{ type: 'pie', radius: ['42%', '68%'], center: ['50%', '46%'], data: [] }],
            graphic: [this.emptyChartText()]
          })
        }
      }

      /* 中高风险人数 折线 */
      const risk = this.overview.highRiskPatientTrend || []
      const elRisk = this.$refs.chartRisk
      if (elRisk) {
        this.chartRisk = echarts.init(elRisk)
        if (this.trendHasNumericRows(risk)) {
          this.chartRisk.setOption({
            graphic: [],
            grid: { left: 44, right: 24, top: 16, bottom: risk.length > 10 ? 56 : 40 },
            tooltip: { trigger: 'axis' },
            xAxis: commonCategory(risk.map(d => d.label), risk.length > 10),
            yAxis: { type: 'value', minInterval: 1, splitLine: { lineStyle: { type: 'dashed', opacity: 0.45 } } },
            series: [
              {
                type: 'line',
                smooth: true,
                symbolSize: 7,
                itemStyle: { color: COLOR_ADHERE_MID },
                areaStyle: { color: 'rgba(250,173,20,0.12)' },
                data: risk.map(d => d.count)
              }
            ]
          })
        } else {
          this.chartRisk.setOption({ graphic: [this.emptyChartText()] })
        }
      }
    }
  }
}
</script>

<style scoped>
.statistics-page {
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
  margin-bottom: 8px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}

.medical-icon {
  margin-right: 8px;
}

.page-lead {
  margin: 0 0 12px;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: #fafbfc;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.filter-label {
  font-size: 13px;
  color: #606266;
}

.filter-label.inline-left {
  margin-left: 8px;
}

.filter-hint {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
  flex-basis: 100%;
}

.kpi-row {
  margin-bottom: 8px;
}

.kpi-card {
  padding: 16px;
  margin-bottom: 16px;
  border-radius: 8px;
  border: 1px solid #ebeef5;
  background: linear-gradient(135deg, #fafcff 0%, #ffffff 100%);
  cursor: default;
  min-height: 96px;
}

.kpi-card:hover {
  border-color: #cfe8ff;
}

.kpi-title {
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.kpi-value {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

.kpi-sub {
  margin-top: 6px;
  font-size: 12px;
  color: #67c23a;
}

.chart-grid {
  margin-top: 8px;
}

.chart-card {
  background: #fafbfc;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 16px;
  min-height: 376px;
}

.chart-card-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  padding-left: 4px;
}

.chart-area {
  width: 100%;
  height: 300px;
}
</style>
