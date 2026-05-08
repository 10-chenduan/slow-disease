<template>
  <div class="home">
    <!-- 顶部健康概览：修复 patient-card 白底覆盖渐变导致的「空白卡」问题，并补充快捷数据 -->
    <div class="welcome-hero">
      <div class="welcome-hero-bg"></div>
      <div class="welcome-hero-inner">
        <div class="welcome-left">
          <div class="welcome-avatar">
            <i class="el-icon-user-solid"></i>
          </div>
          <div class="welcome-text">
            <h2 class="welcome-title">欢迎，{{ displayName }}！</h2>
            <p class="welcome-desc">
              这里是您的健康管理中心，可在此查看档案、随访与康复安排，建议定期录入数据、按时用药。
            </p>
          </div>
        </div>
        <div class="welcome-stats">
          <div class="stat-item">
            <div class="stat-value">{{ records.length }}</div>
            <div class="stat-label">健康档案</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ pendingFollowCount }}</div>
            <div class="stat-label">待办随访任务</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ openMedCount }}</div>
            <div class="stat-label">待确认用药</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ pendingRehabPhotoCount }}</div>
            <div class="stat-label">待上传训练照</div>
          </div>
        </div>
      </div>
      <div class="welcome-actions">
        <button type="button" class="action-chip" @click="$router.push('/patient/medication-reminder')">
          <i class="el-icon-bell"></i><span>用药提醒</span>
        </button>
        <button type="button" class="action-chip" @click="$router.push('/patient/health-data')">
          <i class="el-icon-edit-outline"></i><span>录入健康数据</span>
        </button>
        <button type="button" class="action-chip" @click="$router.push('/patient/health-data/trend/blood_pressure_systolic')">
          <i class="el-icon-data-line"></i><span>查看健康趋势</span>
        </button>
        <button type="button" class="action-chip" @click="$router.push('/patient/rehab-training-tasks')">
          <i class="el-icon-camera"></i><span>康复训练</span>
        </button>
      </div>
    </div>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 个人信息 -->
      <el-col :span="24">
        <div class="patient-card patient-card-compact">
          <div class="patient-title">
            <i class="el-icon-user"></i>
            个人信息
          </div>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="患者编号">{{ patient.patientNo || '-' }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ patient.name || '-' }}</el-descriptions-item>
            <el-descriptions-item label="性别">{{ patient.gender === 1 ? '男' : '女' }}</el-descriptions-item>
            <el-descriptions-item label="年龄">{{ patient.age != null ? patient.age + '岁' : '-' }}</el-descriptions-item>
            <el-descriptions-item label="联系电话">{{ patient.phone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="紧急联系人">{{ patient.emergencyContact || '-' }}</el-descriptions-item>
            <el-descriptions-item label="紧急联系电话">{{ patient.emergencyPhone || '-' }}</el-descriptions-item>
            <el-descriptions-item label="住址" :span="2">{{ patient.address || '-' }}</el-descriptions-item>
            <el-descriptions-item label="职业">{{ patient.occupation || '-' }}</el-descriptions-item>
            <el-descriptions-item label="医保类型">{{ formatInsurance(patient.insuranceType) }}</el-descriptions-item>
          </el-descriptions>
        </div>
      </el-col>
    </el-row>

    <!-- 我的档案：单独一行全宽，与时间轴上下排列 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <div class="patient-card patient-card-fill">
          <div class="patient-title">
            <i class="el-icon-document"></i>
            我的档案（简览）
          </div>
          <div v-if="records.length === 0" class="empty-state empty-state-tight">
            <i class="el-icon-document-remove" style="font-size: 48px; color: #c0c4cc;"></i>
            <p>暂无档案</p>
          </div>
          <el-table v-else :data="records.slice(0, 5)" stripe size="small" class="home-mini-table">
            <el-table-column prop="diseaseType.diseaseName" label="疾病类型" min-width="140"></el-table-column>
            <el-table-column prop="doctor.name" label="主治医生" min-width="120"></el-table-column>
            <el-table-column prop="diagnosisDate" label="确诊日期" width="120">
              <template slot-scope="scope">
                {{ formatDate(scope.row.diagnosisDate) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" align="center">
              <template slot-scope="scope">
                <el-button type="text" @click="viewRecord(scope.row.id)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>

    <!-- 随访计划时间轴：单独一行全宽；默认仅最近一条，其余点击展开 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <div class="patient-card patient-card-fill">
          <div class="patient-title">
            <i class="el-icon-phone"></i>
            随访计划时间轴
          </div>
          <p class="timeline-hint">默认展示按日期最近的一条随访任务；若有更多记录，可点击下方展开查看。</p>

          <div v-if="!latestFollowTask" class="empty-state empty-state-tight">
            <i class="el-icon-phone-outline" style="font-size: 48px; color: #c0c4cc;"></i>
            <p>暂无随访计划任务</p>
          </div>

          <template v-else>
            <div class="timeline-section-label">最近一次随访</div>
            <el-timeline class="home-timeline">
              <el-timeline-item
                :key="'latest-' + latestFollowTask.id"
                :timestamp="formatDate(latestFollowTask.taskDate)"
                placement="top">
                <el-card shadow="never" class="timeline-card">
                  <h4 class="timeline-card-title">{{ taskCardTitle(latestFollowTask) }}</h4>
                  <p class="timeline-card-desc">{{ latestFollowTask.description || '暂无描述' }}</p>
                  <div class="timeline-card-tags">
                    <el-tag v-if="latestFollowTask.taskStatus === 1" type="warning" size="mini">待执行</el-tag>
                    <el-tag v-else-if="latestFollowTask.taskStatus === 2" type="info" size="mini">执行中</el-tag>
                    <el-tag v-else-if="latestFollowTask.taskStatus === 3" type="success" size="mini">已完成</el-tag>
                    <el-tag v-else-if="latestFollowTask.taskStatus === 5" type="danger" size="mini">已逾期</el-tag>
                    <el-tag v-else type="info" size="mini">已取消</el-tag>
                  </div>
                  <el-button
                    v-if="latestFollowTask.followUpRecordId"
                    type="text"
                    size="mini"
                    @click="viewFollowUp(latestFollowTask.followUpRecordId)">
                    查看详情
                  </el-button>
                </el-card>
              </el-timeline-item>
            </el-timeline>

            <div v-if="otherFollowTasks.length" class="timeline-expand-control">
              <el-button
                type="text"
                class="timeline-expand-btn"
                @click="timelineMoreExpanded = !timelineMoreExpanded">
                <i :class="timelineMoreExpanded ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
                {{ timelineMoreExpanded ? '收起历史随访记录' : `展开其余 ${otherFollowTasks.length} 条随访记录` }}
              </el-button>
            </div>

            <el-collapse-transition>
              <div v-show="timelineMoreExpanded && otherFollowTasks.length">
                <div class="timeline-section-label timeline-section-label-rest">历史随访记录</div>
                <el-timeline class="home-timeline home-timeline-rest">
                  <el-timeline-item
                    v-for="t in otherFollowTasks"
                    :key="t.id"
                    :timestamp="formatDate(t.taskDate)"
                    placement="top">
                    <el-card shadow="never" class="timeline-card">
                      <h4 class="timeline-card-title">{{ taskCardTitle(t) }}</h4>
                      <p class="timeline-card-desc">{{ t.description || '暂无描述' }}</p>
                      <div class="timeline-card-tags">
                        <el-tag v-if="t.taskStatus === 1" type="warning" size="mini">待执行</el-tag>
                        <el-tag v-else-if="t.taskStatus === 2" type="info" size="mini">执行中</el-tag>
                        <el-tag v-else-if="t.taskStatus === 3" type="success" size="mini">已完成</el-tag>
                        <el-tag v-else-if="t.taskStatus === 5" type="danger" size="mini">已逾期</el-tag>
                        <el-tag v-else type="info" size="mini">已取消</el-tag>
                      </div>
                      <el-button
                        v-if="t.followUpRecordId"
                        type="text"
                        size="mini"
                        @click="viewFollowUp(t.followUpRecordId)">
                        查看详情
                      </el-button>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </el-collapse-transition>
          </template>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script>
/**
 * 患者端页面：Home。
 */

import { mapState } from 'vuex'
import request from '@/utils/request'
import moment from 'moment'
import {
  pickMedicationHintItems,
  pickRehabHintTasks,
  alreadyHinted,
  markHinted,
  buildCombinedCenterAlertHtml
} from '@/utils/patientReminderHints'

export default {
  name: 'PatientHome',
  data() {
    return {
      records: [],
      allFollowTasks: [],
      patient: {},
      openMedCount: 0,
      openMedicationList: [],
      /** 康复训练任务仍未上传照片的数量（与弹窗提示无关，用于概览） */
      pendingRehabPhotoCount: 0,
      /** 是否展开历史随访（默认 false，仅展示最近一次） */
      timelineMoreExpanded: false
    }
  },
  computed: {
    ...mapState(['user', 'currentPatient']),
    displayName() {
      if (this.currentPatient && this.currentPatient.name) {
        return this.currentPatient.name
      }
      if (this.user && this.user.name) {
        return this.user.name
      }
      return '患者'
    },
    pendingFollowCount() {
      return this.allFollowTasks.filter(t => t.taskStatus === 1 || t.taskStatus === 5).length
    },
    /** 按任务日期倒序：最近日期的任务排在最前，作为「最近一次」 */
    sortedFollowTasksDesc() {
      if (!this.allFollowTasks || !this.allFollowTasks.length) return []
      return [...this.allFollowTasks].sort(
        (a, b) => new Date(b.taskDate) - new Date(a.taskDate)
      )
    },
    latestFollowTask() {
      return this.sortedFollowTasksDesc[0] || null
    },
    otherFollowTasks() {
      return this.sortedFollowTasksDesc.slice(1)
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      const patientId = this.user && this.user.patientId
        ? this.user.patientId
        : (this.currentPatient && this.currentPatient.id) || (this.user && this.user.id)

      if (!patientId) {
        this.$message.warning('无法获取患者ID，请重新登录')
        return
      }

      try {
        const profileRes = await request.get(`/patient/info/${patientId}`)
        if (profileRes && profileRes.code === 200) {
          this.patient = profileRes.data || {}
        } else {
          this.patient = {}
        }

        const recordsRes = await request.get(`/patient/${patientId}/records`)
        if (recordsRes && recordsRes.code === 200) {
          this.records = recordsRes.data || []
        } else {
          this.records = []
        }

        try {
          const medRes = await request.get('/patient/medication-reminder/instances/open', {
            params: { patientId }
          })
          if (medRes && medRes.code === 200) {
            this.openMedicationList = Array.isArray(medRes.data) ? medRes.data : []
            this.openMedCount = this.openMedicationList.length
          } else {
            this.openMedicationList = []
            this.openMedCount = 0
          }
        } catch (e) {
          this.openMedicationList = []
          this.openMedCount = 0
        }

        let rehabTasksForHints = []
        try {
          const rehabRes = await request.get('/patient/rehab-training-tasks/list', {
            params: { patientId, limit: 80 }
          })
          const raw = rehabRes && rehabRes.code === 200 && rehabRes.data != null ? rehabRes.data : []
          rehabTasksForHints = Array.isArray(raw) ? raw : []
          this.pendingRehabPhotoCount = rehabTasksForHints.filter(
            t => t && !t.trainingPhotoUrl && t.taskStatus !== 4 && !t.uploadLocked
          ).length
        } catch (e) {
          rehabTasksForHints = []
          this.pendingRehabPhotoCount = 0
        }

        const userHintId = this.user?.id || this.user?.patientId || 'default'
        const combinedKey = `patient-home-hints-${userHintId}-${moment().format('YYYYMMDDHH')}`
        const medNear = pickMedicationHintItems(this.openMedicationList)
        const rehabNear = pickRehabHintTasks(rehabTasksForHints)
        if (
          (medNear.length || rehabNear.length) &&
          !alreadyHinted(combinedKey)
        ) {
          const html = buildCombinedCenterAlertHtml({
            medItems: medNear,
            rehabTasks: rehabNear,
            getPlanLabel: t =>
              t.planName || (t.diseaseName ? `${t.diseaseName}康复训练` : '康复训练')
          })
          this.$alert(html, '健康温馨提示', {
            dangerouslyUseHTMLString: true,
            confirmButtonText: '我知道了',
            type: 'warning'
          })
          markHinted(combinedKey)
        }

        if (this.records.length > 0) {
          const tasks = []
          for (const record of this.records) {
            try {
              const tasksRes = await request.get(`/patient/follow-up-task/patient-record/${record.id}`)
              if (tasksRes && tasksRes.code === 200 && tasksRes.data) {
                tasks.push(...tasksRes.data)
              }
            } catch (e) {
              console.error('加载随访任务失败', e)
            }
          }
          this.allFollowTasks = tasks
        } else {
          this.allFollowTasks = []
        }
        this.timelineMoreExpanded = false
      } catch (error) {
        console.error('加载数据失败', error)
        this.$message.error('加载数据失败: ' + (error.message || '未知错误'))
      }
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    formatInsurance(val) {
      if (val == null || val === '') return '-'
      const map = { '1': '城镇职工', '2': '城乡居民', '3': '自费' }
      return map[String(val)] || val
    },
    viewRecord(id) {
      this.$router.push(`/patient/record/${id}`)
    },
    viewFollowUp(id) {
      this.$router.push(`/patient/follow-up/${id}`)
    },
    taskCardTitle(t) {
      if (!t) return '随访计划'
      const plan = t.followUpPlan
      const pr = plan && plan.patientRecord
      const dt = pr && pr.diseaseType
      if (dt && dt.diseaseName) return dt.diseaseName
      if (plan && plan.planName) return plan.planName
      return '随访计划'
    },
  }
}
</script>

<style scoped>
.home {
  min-height: 100%;
  overflow: visible;
}

/* 顶部概览：独立样式，避免与 .patient-card 白底冲突 */
.welcome-hero {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 18px rgba(24, 144, 255, 0.28);
  color: #fff;
}

.welcome-hero-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    125deg,
    var(--patient-hero-from) 0%,
    var(--patient-hero-via) 48%,
    var(--patient-hero-to) 100%
  );
  z-index: 0;
}

.welcome-hero-inner {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 28px 28px 20px;
}

.welcome-left {
  display: flex;
  align-items: center;
  gap: 18px;
  flex: 1;
  min-width: 220px;
}

.welcome-avatar {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.22);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  flex-shrink: 0;
}

.welcome-title {
  margin: 0 0 8px 0;
  font-size: 22px;
  font-weight: 600;
  color: #ffffff;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.12);
}

.welcome-desc {
  margin: 0;
  font-size: 14px;
  line-height: 1.6;
  color: rgba(255, 255, 255, 0.95);
  max-width: 520px;
}

.welcome-stats {
  display: flex;
  gap: 16px;
  flex-shrink: 0;
}

.stat-item {
  min-width: 88px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.18);
  border-radius: 10px;
  text-align: center;
  border: 1px solid rgba(255, 255, 255, 0.25);
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.2;
  color: #fff;
}

.stat-label {
  margin-top: 4px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.9);
}

.welcome-actions {
  position: relative;
  z-index: 1;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  padding: 14px 28px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.22);
}

/* 原生按钮，避免全局 .el-button--primary !important 覆盖成深色空块 */
.action-chip {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 9px 16px;
  margin: 0;
  font-size: 14px;
  line-height: 1.4;
  color: #0958a8;
  background: #ffffff;
  border: 1px solid rgba(255, 255, 255, 0.95);
  border-radius: 22px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: background 0.2s, transform 0.15s;
}

.action-chip:hover {
  background: rgba(255, 255, 255, 0.95);
  color: var(--primary-color);
  transform: translateY(-1px);
}

.action-chip:active {
  transform: translateY(0);
}

.action-chip i {
  font-size: 15px;
}

.patient-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.06);
  padding: 24px;
  margin-bottom: 0;
}

/* 个人信息：略紧凑，减少「大块留白」观感 */
.patient-card-compact {
  padding: 18px 20px 20px;
}

.patient-card-compact .patient-title {
  margin-bottom: 14px;
  padding-bottom: 10px;
}

/* 底部两列：卡片高度随内容，不因另一列被拉高 */
.patient-card-fill {
  height: auto;
  align-self: flex-start;
}

.home-mini-table {
  width: 100%;
}

.home-mini-table >>> .el-table__body-wrapper {
  min-height: 0 !important;
}

.empty-state-tight {
  padding: 28px 16px;
}

.home-timeline {
  padding-left: 4px;
}

.home-timeline >>> .el-timeline-item__wrapper {
  padding-left: 24px;
}

.home-timeline >>> .el-card {
  border-radius: 8px;
}

.home-timeline >>> .el-card__body {
  padding: 12px 14px;
}

.timeline-hint {
  margin: -8px 0 16px 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.timeline-section-label {
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 12px;
  padding-left: 2px;
}

.timeline-section-label-rest {
  margin-top: 8px;
}

.timeline-expand-control {
  text-align: center;
  margin: 8px 0 4px;
  padding: 8px 0;
  border-top: 1px dashed #ebeef5;
}

.timeline-expand-btn {
  font-size: 14px;
  color: var(--primary-color) !important;
}

.timeline-expand-btn i {
  margin-right: 4px;
}

.timeline-card {
  border: 1px solid #ebeef5;
}

.timeline-card-title {
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.timeline-card-desc {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
}

.timeline-card-tags {
  margin-bottom: 6px;
}

.patient-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid rgba(24, 144, 255, 0.2);
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #909399;
}

.empty-state p {
  margin-top: 10px;
  font-size: 14px;
}

@media (max-width: 768px) {
  .welcome-stats {
    width: 100%;
    justify-content: space-between;
  }
  .stat-item {
    flex: 1;
    min-width: 0;
  }
}
</style>
