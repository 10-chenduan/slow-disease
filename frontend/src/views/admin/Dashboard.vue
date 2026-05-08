<template>
  <div class="dashboard">
    <!-- 用药提醒核心指标（系统关键业务） -->
    <div class="medication-core-banner">
      <div class="medication-core-title">
        <i class="el-icon-bell"></i>
        用药提醒核心数据
      </div>
      <el-row :gutter="16">
        <el-col :xs="24" :sm="12">
          <div
            class="stat-card stat-card-medication stat-card-clickable"
            role="button"
            tabindex="0"
            @click="goMedicationRules"
            @keyup.enter="goMedicationRules"
          >
            <div class="stat-icon">
              <i class="el-icon-s-operation"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.activeMedicationRules }}</div>
              <div class="stat-label">启用中的用药规则</div>
              <div class="stat-hint">点击管理规则与调度</div>
            </div>
            <i class="el-icon-arrow-right stat-card-arrow"></i>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div
            class="stat-card stat-card-medication-pending stat-card-clickable"
            role="button"
            tabindex="0"
            @click="goMedicationMonitor"
            @keyup.enter="goMedicationMonitor"
          >
            <div class="stat-icon">
              <i class="el-icon-message"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pendingMedicationReminders }}</div>
              <div class="stat-label">待患者回传的提醒</div>
              <div class="stat-hint">点击前往患者回传查看待处理情况</div>
            </div>
            <i class="el-icon-arrow-right stat-card-arrow"></i>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div
          class="stat-card stat-card-primary stat-card-clickable"
          role="button"
          tabindex="0"
          @click="goPatients"
          @keyup.enter="goPatients"
        >
          <div class="stat-icon">
            <i class="el-icon-user"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalPatients }}</div>
            <div class="stat-label">患者总数</div>
            <div class="stat-hint">点击查看患者列表</div>
          </div>
          <i class="el-icon-arrow-right stat-card-arrow"></i>
        </div>
      </el-col>
      <el-col :span="6">
        <div
          class="stat-card stat-card-success stat-card-clickable"
          role="button"
          tabindex="0"
          @click="goPatientRecords"
          @keyup.enter="goPatientRecords"
        >
          <div class="stat-icon">
            <i class="el-icon-document"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.activeRecords }}</div>
            <div class="stat-label">活跃档案</div>
              <div class="stat-hint">点击进入患者列表</div>
          </div>
          <i class="el-icon-arrow-right stat-card-arrow"></i>
        </div>
      </el-col>
      <el-col :span="6">
        <div
          class="stat-card stat-card-warning stat-card-clickable"
          role="button"
          tabindex="0"
          @click="scrollToNeedFollow"
          @keyup.enter="scrollToNeedFollow"
        >
          <div class="stat-icon">
            <i class="el-icon-phone"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.needFollowUp }}</div>
            <div class="stat-label">待随访</div>
            <div class="stat-hint">已到期及未来30天内 · 点击查看下方列表</div>
          </div>
          <i class="el-icon-arrow-right stat-card-arrow"></i>
        </div>
      </el-col>
      <el-col :span="6">
        <div
          class="stat-card stat-card-danger stat-card-clickable"
          role="button"
          tabindex="0"
          @click="goRiskOrScroll"
          @keyup.enter="goRiskOrScroll"
        >
          <div class="stat-icon">
            <i class="el-icon-warning"></i>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.highRiskPatients }}</div>
            <div class="stat-label">高风险患者</div>
            <div class="stat-hint">点击进入风险评估列表</div>
          </div>
          <i class="el-icon-arrow-right stat-card-arrow"></i>
        </div>
      </el-col>
    </el-row>

    <!-- 待随访列表 -->
    <div id="dashboard-need-follow" class="medical-card">
      <div class="medical-title">
        <i class="el-icon-warning medical-icon"></i>
        待随访患者
      </div>
      <el-alert
        v-if="needFollowUpBanner"
        :title="needFollowUpBanner"
        type="info"
        :closable="false"
        show-icon
        class="dash-banner"/>
      <el-table :data="needFollowUpList" stripe border>
        <el-table-column prop="patient.name" label="患者姓名" width="120"></el-table-column>
        <el-table-column prop="diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
        <el-table-column prop="doctor.name" label="主治医生" width="120"></el-table-column>
        <el-table-column prop="nextFollowUpDate" label="计划随访日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.nextFollowUpDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="diagnosisDate" label="确诊日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.diagnosisDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click.stop="goToFollowUp(scope.row)">
              {{ scope.row._dashboardFallback ? '安排随访' : '开始随访' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 高风险患者预警 -->
    <div id="dashboard-high-risk" class="medical-card">
      <div class="medical-title">
        <i class="el-icon-warning medical-icon" style="color: #f56c6c;"></i>
        高风险患者预警
      </div>
      <el-alert
        v-if="highRiskBanner"
        :title="highRiskBanner"
        type="warning"
        :closable="false"
        show-icon
        class="dash-banner"/>
      <el-table :data="highRiskList" stripe border>
        <el-table-column prop="patient.name" label="患者姓名" width="120"></el-table-column>
        <el-table-column prop="overallRiskLevel" label="风险等级" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row._dashboardFallback" type="info" size="small">档案摘录</el-tag>
            <template v-else>
              <el-tag v-if="scope.row.overallRiskLevel === 1" type="success">低风险</el-tag>
              <el-tag v-else-if="scope.row.overallRiskLevel === 2" type="primary">中风险</el-tag>
              <el-tag v-else-if="scope.row.overallRiskLevel === 3" type="warning">高风险</el-tag>
              <el-tag v-else type="danger">极高风险</el-tag>
            </template>
          </template>
        </el-table-column>
        <el-table-column prop="riskScore" label="风险评分" width="120">
          <template slot-scope="scope">
            {{ scope.row._dashboardFallback ? '—' : scope.row.riskScore + '分' }}
          </template>
        </el-table-column>
        <el-table-column prop="mainRiskFactors" label="主要风险因素" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="assessmentDate" label="评估日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.assessmentDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button
              v-if="scope.row._dashboardFallback"
              type="primary"
              size="mini"
              @click.stop="goPatientFromFallback(scope.row)">
              打开档案
            </el-button>
            <el-button v-else type="danger" size="mini" @click.stop="viewAssessment(scope.row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 进行中随访计划（用于增强工作台信息完整度） -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-date medical-icon" style="color: var(--primary-color);"></i>
        进行中随访计划
      </div>
      <el-alert
        v-if="followUpPlanBanner"
        :title="followUpPlanBanner"
        type="info"
        :closable="false"
        show-icon
        class="dash-banner"/>
      <el-table :data="followUpPlanList" stripe border>
        <el-table-column prop="planName" label="计划名称" width="180">
          <template slot-scope="scope">
            {{ scope.row._dashboardFallback ? '—' : scope.row.planName }}
          </template>
        </el-table-column>
        <el-table-column prop="patientRecord.patient.name" label="患者姓名" width="120"></el-table-column>
        <el-table-column prop="doctor.name" label="负责医生" width="120"></el-table-column>
        <el-table-column prop="nextFollowUpDate" label="下次随访" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.nextFollowUpDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template slot-scope="scope">
            <el-button
              v-if="scope.row._dashboardFallback"
              type="primary"
              size="mini"
              @click.stop="goPatientDetailFromPlanRow(scope.row)"
            >
              查看患者
            </el-button>
            <el-button v-else type="warning" size="mini" @click.stop="goToFollowUpPlan">查看</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      title="高风险逾期用药预警"
      :visible.sync="overdueDialogVisible"
      width="760px">
      <div v-if="!overdueHighRiskList.length" class="empty-tip">暂无高风险逾期用药患者。</div>
      <el-table v-else :data="overdueHighRiskList" stripe border size="small">
        <el-table-column prop="patientName" label="患者姓名" width="120"></el-table-column>
        <el-table-column prop="riskScore" label="风险评分" width="100">
          <template slot-scope="scope">
            {{ scope.row.riskScore }}分
          </template>
        </el-table-column>
        <el-table-column prop="medicationName" label="最近提醒药品" min-width="150"></el-table-column>
        <el-table-column prop="sentTime" label="提醒发送时间" width="170">
          <template slot-scope="scope">
            {{ formatDateTime(scope.row.sentTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="mainRiskFactors" label="主要风险因素" min-width="180" show-overflow-tooltip></el-table-column>
      </el-table>
      <span slot="footer" class="dialog-footer">
        <el-button @click="overdueDialogVisible = false">稍后处理</el-button>
        <el-button type="primary" @click="goMedicationMonitorFromDialog">前往患者回传</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 医生端页面：Dashboard。
 */

import moment from 'moment'

export default {
  name: 'AdminDashboard',
  data() {
    return {
      stats: {
        totalPatients: 0,
        activeRecords: 0,
        needFollowUp: 0,
        highRiskPatients: 0,
        activeMedicationRules: 0,
        pendingMedicationReminders: 0
      },
      needFollowUpList: [],
      highRiskList: [],
      followUpPlanList: [],
      overdueDialogVisible: false,
      overdueHighRiskList: [],
      needFollowUpBanner: '',
      highRiskBanner: '',
      followUpPlanBanner: ''
    }
  },
  mounted() {
    this.loadDashboardData()
  },
  methods: {
    async loadDashboardData() {
      try {
        const statsRes = await this.$http.get('/admin/dashboard/statistics')
        if (statsRes.data) {
          this.stats.totalPatients = statsRes.data.totalPatients || 0
          this.stats.activeRecords = statsRes.data.activeRecords || 0
          this.stats.needFollowUp = statsRes.data.needFollowUp || 0
          this.stats.highRiskPatients = statsRes.data.highRiskPatients || 0
          this.stats.activeMedicationRules = statsRes.data.activeMedicationRules || 0
          this.stats.pendingMedicationReminders = statsRes.data.pendingMedicationReminders || 0
        }

        const res = await this.$http.get('/admin/patient-record/need-follow-up')
        let needList = Array.isArray(res.data) ? res.data : []
        const strictNeedFollowCount = needList.length
        this.needFollowUpBanner = ''
        if (!needList.length) {
          const pageRes = await this.$http.get('/admin/patient-record/page', {
            params: { page: 1, size: 8 }
          })
          const content = pageRes.data?.content || []
          needList = content.map(rec => ({
            ...rec,
            nextFollowUpDate: rec.nextFollowUpDate || rec.diagnosisDate,
            _dashboardFallback: true
          }))
          this.needFollowUpBanner =
            '当前在您责任范围内暂无系统判定的到期随访；以下为名下近期患者档案摘录，仍可主动联系安排随访。'
        }
        this.needFollowUpList = needList
        this.stats.needFollowUp = strictNeedFollowCount

        const riskRes = await this.$http.get('/admin/health-risk-assessment/high-risk', {
          params: { days: 30 }
        })
        let riskRows = Array.isArray(riskRes.data) ? riskRes.data : []
        this.highRiskBanner = ''
        const docBizId = this.$store.state.user && this.$store.state.user.role === 'doctor'
          ? this.$store.state.user.doctorId
          : null
        if (!riskRows.length) {
          const hisRes = await this.$http.get('/admin/health-risk-assessment/page', {
            params: { page: 1, size: 40 }
          })
          let cand = hisRes.data?.content || []
          if (docBizId != null) {
            cand = cand.filter(a => {
              const did = a.doctorId || (a.doctor && a.doctor.id)
              return did === docBizId
            })
          }
          riskRows = cand.slice(0, 8)
          if (!riskRows.length) {
            const prPage = await this.$http.get('/admin/patient-record/page', {
              params: { page: 1, size: 8 }
            })
            const pcs = prPage.data?.content || []
            riskRows = pcs.map(pr => ({
              patient: pr.patient,
              patientRecord: pr,
              overallRiskLevel: 1,
              riskScore: 0,
              mainRiskFactors: '近期档案摘录，尚未形成高风险条目，建议持续关注或发起评估。',
              assessmentDate: pr.updateTime || pr.createTime || null,
              _dashboardFallback: true
            }))
            this.highRiskBanner =
              '暂无近30天高/中风险评估命中条目；以下为名下档案摘录（非预警结论），可自行安排复评或干预。'
          } else {
            this.highRiskBanner =
              '暂无近30天高/中风险评估命中条目；下列为近期的评估记录供快速查阅（含非高风险条目）。'
          }
        }
        this.highRiskList = riskRows
        await this.loadOverdueHighRiskMedicationAlerts()

        this.followUpPlanBanner = ''
        let planRes = await this.$http.get('/admin/follow-up-plan/page', {
          params: { planStatus: 1, page: 1, size: 5 }
        })
        let planList = planRes.data?.content || []
        if (!planList.length) {
          planRes = await this.$http.get('/admin/follow-up-plan/page', {
            params: { page: 1, size: 5 }
          })
          planList = planRes.data?.content || []
          if (planList.length) {
            this.followUpPlanBanner =
              '暂无状态为「进行中」的随访计划；下列为随访计划条目（可为其他状态）供参阅。'
          } else {
            const prFallback = await this.$http.get('/admin/patient-record/page', {
              params: { page: 1, size: 5 }
            })
            const pcs = prFallback.data?.content || []
            planList = pcs.map(pr => ({
              planName: '（待建计划）从档案快捷进入',
              patientRecord: pr,
              doctor: pr.doctor,
              nextFollowUpDate: pr.nextFollowUpDate,
              _dashboardFallback: true
            }))
            this.followUpPlanBanner =
              '暂无随访计划数据；以下为名下档案摘录，可前往「随访计划」新建或从列表进入建档。'
          }
        }
        this.followUpPlanList = planList
      } catch (error) {
        console.error('加载数据失败', error)
        this.$message.error('加载数据失败')
      }
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    formatDateTime(dateTime) {
      return dateTime ? moment(dateTime).format('YYYY-MM-DD HH:mm:ss') : '-'
    },
    async loadOverdueHighRiskMedicationAlerts() {
      const ids = [...new Set((this.highRiskList || [])
        .filter(x => !x._dashboardFallback)
        .map(x => x.patientId || (x.patient && x.patient.id))
        .filter(id => id != null))]
      if (!ids.length) {
        this.overdueHighRiskList = []
        return
      }
      try {
        const now = Date.now()
        const res = await this.$http.get('/admin/medication-reminder-rule/submission/latest-by-patient-ids', {
          params: { patientIds: ids.join(',') }
        })
        const latestMap = res.data || {}
        const rows = []
        for (const risk of this.highRiskList) {
          const pid = risk.patientId || (risk.patient && risk.patient.id)
          if (pid == null) continue
          const med = latestMap[pid] || latestMap[String(pid)]
          if (!med) continue
          const sent = med.sentTime ? new Date(med.sentTime).getTime() : null
          // 逾期定义：仍为待处理(remindStatus=1)、未服药回传(takenResult!=1)，且发送已超过2小时
          const isOverduePending = med.remindStatus === 1 && med.takenResult !== 1 && sent && (now - sent >= 2 * 60 * 60 * 1000)
          if (!isOverduePending) continue
          rows.push({
            patientId: pid,
            patientName: (risk.patient && risk.patient.name) || '-',
            riskScore: risk.riskScore || 0,
            mainRiskFactors: risk.mainRiskFactors || '-',
            medicationName: med.medicationName || '-',
            sentTime: med.sentTime
          })
        }
        this.overdueHighRiskList = rows
        if (rows.length) {
          const flagKey = `admin-overdue-alert-${moment().format('YYYYMMDDHH')}`
          if (!sessionStorage.getItem(flagKey)) {
            this.overdueDialogVisible = true
            sessionStorage.setItem(flagKey, '1')
          }
        }
      } catch (e) {
        this.overdueHighRiskList = []
      }
    },
    goMedicationMonitorFromDialog() {
      this.overdueDialogVisible = false
      this.$router.push('/admin/medication-reminder-submission')
    },
    goMedicationRules() {
      this.$router.push('/admin/medication-reminder/rule')
    },
    goMedicationMonitor() {
      this.$router.push('/admin/medication-reminder-submission')
    },
    goPatients() {
      this.$router.push('/admin/patient/list')
    },
    goPatientRecords() {
      this.$router.push('/admin/patient/list')
    },
    goPatientFromFallback(row) {
      const pr = row.patientRecord || row
      const patientId =
        (pr && pr.patientId) ||
        (row.patient && row.patient.id) ||
        null
      if (patientId != null) {
        this.$router.push(`/admin/patient/detail/${patientId}`).catch(() => {})
      }
    },
    scrollToNeedFollow() {
      this.ensureDashboardThen(() => {
        const el = document.getElementById('dashboard-need-follow')
        if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' })
      })
    },
    goRiskOrScroll() {
      this.$router.push('/admin/risk-assessment').catch(() => {})
    },
    ensureDashboardThen(fn) {
      if (this.$route.path === '/admin/dashboard') {
        this.$nextTick(fn)
      } else {
        this.$router.push('/admin/dashboard').then(() => this.$nextTick(fn)).catch(() => {})
      }
    },
    goToFollowUp(record) {
      this.$router.push({
        path: '/admin/follow-up',
        query: { patientRecordId: record.id, action: 'create' }
      })
    },
    goToFollowUpPlan() {
      this.$router.push('/admin/follow-up-plan')
    },
    goPatientDetailFromPlanRow(row) {
      const pr = row.patientRecord
      const patientId = (pr && pr.patientId) || (pr && pr.patient && pr.patient.id)
      if (patientId) {
        this.$router.push(`/admin/patient/detail/${patientId}`).catch(() => {})
      } else {
        this.goToFollowUpPlan()
      }
    },
    viewAssessment() {
      this.$router.push('/admin/risk-assessment')
    }
  }
}
</script>

<style scoped>
.dashboard {
  height: 100%;
}

.empty-tip {
  color: #909399;
  text-align: center;
  padding: 16px 0;
}

.dash-banner {
  margin-bottom: 12px;
}

.medication-core-banner {
  margin-bottom: 20px;
}

.medication-core-title {
  font-size: 16px;
  font-weight: 600;
  color: #0d5c8c;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.medication-core-title .el-icon-bell {
  font-size: 20px;
  color: #409eff;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #8eb8e0;
  box-shadow: 0 2px 10px rgba(46, 91, 140, 0.12);
  background: #fff;
  position: relative;
}

.stat-card-clickable {
  cursor: pointer;
  transition: transform 0.15s ease, box-shadow 0.15s ease, border-color 0.15s ease;
}

.stat-card-clickable:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(46, 91, 140, 0.18);
  border-color: #409eff;
}

.stat-card-clickable:focus {
  outline: 2px solid rgba(64, 158, 255, 0.5);
  outline-offset: 2px;
}

.stat-card-arrow {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  color: #c0c4cc;
}

.stat-card-clickable:hover .stat-card-arrow {
  color: #409eff;
}

.stat-card-primary {
  border-left: 4px solid var(--primary-color);
}

.stat-card-success {
  border-left: 4px solid var(--success-color);
}

.stat-card-warning {
  border-left: 4px solid var(--warning-color);
}

.stat-card-danger {
  border-left: 4px solid var(--danger-color);
}

.stat-card-medication {
  border-left: 4px solid #13c2c2;
  background: linear-gradient(135deg, #f0fffe 0%, #ffffff 55%);
}

.stat-card-medication .stat-icon {
  color: #13c2c2;
}

.stat-card-medication-pending {
  border-left: 4px solid #722ed1;
  background: linear-gradient(135deg, #f9f0ff 0%, #ffffff 55%);
}

.stat-card-medication-pending .stat-icon {
  color: #722ed1;
}

.stat-icon {
  font-size: 48px;
  margin-right: 20px;
  opacity: 0.85;
  flex-shrink: 0;
}

.stat-card-primary .stat-icon {
  color: var(--primary-color);
}

.stat-card-success .stat-icon {
  color: var(--success-color);
}

.stat-card-warning .stat-icon {
  color: var(--warning-color);
}

.stat-card-danger .stat-icon {
  color: var(--danger-color);
}

.stat-content {
  flex: 1;
  min-width: 0;
  padding-right: 28px;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.stat-hint {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
  line-height: 1.3;
}

.medical-card {
  background: #fff;
  border-radius: 8px;
  border: 1px solid #6fa8dc;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.12);
  padding: 20px;
  margin-bottom: 20px;
  scroll-margin-top: 72px;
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
</style>
