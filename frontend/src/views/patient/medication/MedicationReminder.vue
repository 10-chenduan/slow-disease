<template>
  <div class="medication-reminder">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-bell medical-icon"></i>
        用药提醒
      </div>
      <p class="scope-note">
        「已服用 / 未服药」的回传是本页<strong>唯一的正式闭环</strong>；首页或本页弹出的<strong>居中提示</strong>仅为备忘，<strong>不会</strong>当作已服药或未服药的记录。每条提醒自<strong>发送时间</strong>起 2 小时内须完成回传；超时未反馈将记为<strong>预期未完成</strong>且不可再更改。
      </p>
      <el-alert
        v-if="multiDrugSlotTexts.length"
        class="multi-med-alert"
        type="warning"
        show-icon
        :closable="false"
        title="多种药品可能与同一时段相关">
        <div class="multi-med-body">
          <p class="multi-med-intro">
            同一患者可同时存在多条用药提醒。以下时段内有待处理条目≥2条，请关注医嘱中的服药顺序、间隔与配伍说明；如出现不适请遵医嘱并及时联系主治医生。
          </p>
          <ul class="multi-med-list">
            <li v-for="(txt, idx) in multiDrugSlotTexts" :key="'slot-' + idx">{{ txt }}</li>
          </ul>
        </div>
      </el-alert>

      <div class="summary-row">
        <el-card shadow="never" class="summary-item summary-item-main">
          <div class="summary-label">待处理提醒</div>
          <div class="summary-value">{{ reminderList.length }}</div>
          <div v-if="reminderList.length" class="summary-sub">
            其中 <strong>{{ medicExpectedCount }}</strong> 条预期（未到点）、
            <strong>{{ medicAwaitingConfirmCount }}</strong> 条已到点待您确认
          </div>
        </el-card>
        <el-card shadow="never" class="summary-item">
          <div class="summary-label">今日已确认服用</div>
          <div class="summary-value success">{{ todayTakenCount }}</div>
        </el-card>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="待处理提醒" name="open">
          <p v-if="!loading && reminderList.length === 0" class="empty-open-hint">
            当前没有待闭环的用药提醒。说明：提醒由后台按规则与时间自动生成；若您刚建档或评估等级与规则不一致，可能暂时没有条目——可联系医护人员核对规则，或由管理员执行数据库演示脚本（含陈志远等示例数据）。
          </p>
          <el-table :data="reminderList" stripe v-loading="loading">
            <el-table-column prop="medicationName" label="药品名称" width="160"></el-table-column>
            <el-table-column prop="dosage" label="用法用量" width="180"></el-table-column>
            <el-table-column prop="dueTime" label="应提醒时间" width="200">
              <template slot-scope="scope">
                {{ formatDateTime(scope.row.dueTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="attemptIndex" label="提醒次数" width="120">
              <template slot-scope="scope">
                第 {{ scope.row.attemptIndex }} 次
              </template>
            </el-table-column>
            <el-table-column prop="sentTime" label="发送时间" width="200">
              <template slot-scope="scope">
                {{ formatDateTime(scope.row.sentTime) }}
              </template>
            </el-table-column>
            <el-table-column label="阶段" width="150">
              <template slot-scope="scope">
                <span :class="['phase-chip', medicationPhaseClass(scope.row)]">{{ medicationPhaseLabel(scope.row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template slot-scope="scope">
                <el-button
                  type="primary"
                  size="mini"
                  :disabled="medicationPhaseKey(scope.row) === 'expected'"
                  @click="handleSubmit(scope.row, 1)">
                  确认已服用
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="提醒历史" name="history">
          <el-table :data="historyList" stripe v-loading="historyLoading">
            <el-table-column prop="medicationName" label="药品名称" width="160"></el-table-column>
            <el-table-column prop="dosage" label="用法用量" width="180"></el-table-column>
            <el-table-column prop="dueTime" label="提醒时间" width="180">
              <template slot-scope="scope">
                {{ formatDateTime(scope.row.dueTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="patientSubmitTime" label="反馈时间" width="180">
              <template slot-scope="scope">
                {{ formatDateTime(scope.row.patientSubmitTime) }}
              </template>
            </el-table-column>
            <el-table-column label="服药结果" width="160">
              <template slot-scope="scope">
                <span :class="['result-chip', 'result-chip-' + (scope.row.takenResult === 1 ? 'yes' : scope.row.takenResult === 0 ? 'no' : (scope.row.remindStatus === 3 ? 'timeout' : 'pending'))]">
                  {{ getTakenResultText(scope.row) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="提醒状态" width="120">
              <template slot-scope="scope">
                {{ formatRemindStatus(scope.row.remindStatus) }}
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
/**
 * 患者端页面：MedicationReminder。
 */

import request from '@/utils/request'
import moment from 'moment'
import {
  pickMedicationHintItems,
  PATIENT_HINT_FOOTNOTE,
  alreadyHinted,
  markHinted
} from '@/utils/patientReminderHints'

export default {
  name: 'PatientMedicationReminder',
  data() {
    return {
      reminderList: [],
      historyList: [],
      loading: false,
      historyLoading: false,
      activeTab: 'open'
    }
  },
  computed: {
    todayTakenCount() {
      const today = moment().format('YYYY-MM-DD')
      return this.historyList.filter(
        item => item.takenResult === 1 && item.patientSubmitTime && moment(item.patientSubmitTime).format('YYYY-MM-DD') === today
      ).length
    },
    /** 同一自然小时桶内≥2条待处理提醒，提示多药同服风险 awareness */
    /** 未到应提醒时点，属「预期」清单 */
    medicExpectedCount() {
      return this.reminderList.filter(i => this.medicationPhaseKey(i) === 'expected').length
    },
    /** 已到点，等待患者在下方点击反馈 */
    medicAwaitingConfirmCount() {
      return this.reminderList.filter(i =>
        ['due', 'overdue'].includes(this.medicationPhaseKey(i))
      ).length
    },
    multiDrugSlotTexts() {
      const list = this.reminderList || []
      const bucket = {}
      list.forEach(i => {
        if (!i || !i.dueTime) return
        const k = moment(i.dueTime).format('YYYY-MM-DD HH')
        if (!bucket[k]) bucket[k] = []
        bucket[k].push(i)
      })
      const lines = []
      Object.keys(bucket)
        .sort()
        .forEach(k => {
          const arr = bucket[k]
          if (arr.length < 2) return
          const names = [...new Set(arr.map(x => x.medicationName || '药品'))]
          lines.push(`${k} 时点段：${names.join('、')} 等 ${arr.length} 条提醒，请逐项确认并遵医嘱。`)
        })
      return lines
    }
  },
  mounted() {
    this.loadReminderList()
    this.loadHistoryList()
  },
  methods: {
    async loadReminderList() {
      this.loading = true
      try {
        const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
        if (!patientId) {
          this.$message.error('无法获取患者ID，请重新登录')
          return
        }

        const res = await request.get('/patient/medication-reminder/instances/open', {
          params: { patientId }
        })
        const list = Array.isArray(res.data) ? res.data : []
        // 待处理：离当前时间更近的排在上方
        const now = Date.now()
        this.reminderList = list.sort((a, b) => {
          const ta = a && a.dueTime ? Math.abs(new Date(a.dueTime).getTime() - now) : Number.MAX_SAFE_INTEGER
          const tb = b && b.dueTime ? Math.abs(new Date(b.dueTime).getTime() - now) : Number.MAX_SAFE_INTEGER
          return ta - tb
        })
        this.showUpcomingReminderPopup()
      } catch (error) {
        this.$message.error('加载提醒失败')
      } finally {
        this.loading = false
      }
    },
    async loadHistoryList() {
      this.historyLoading = true
      try {
        const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
        if (!patientId) return
        const res = await request.get('/patient/medication-reminder/instances/history', {
          params: {
            patientId,
            limit: 100
          }
        })
        const list = Array.isArray(res.data) ? res.data : []
        this.historyList = list.filter(item => item.remindStatus !== 1 || item.patientSubmitTime)
      } catch (error) {
        this.$message.error('加载提醒历史失败')
      } finally {
        this.historyLoading = false
      }
    },
    showUpcomingReminderPopup() {
      const list = this.reminderList || []
      if (!list.length) return

      const userId = this.$store.state.user?.id || this.$store.state.user?.patientId || 'default'
      const hourKey = moment().format('YYYYMMDDHH')
      const flagKey = `patient-med-page-hint-${userId}-${hourKey}`
      if (alreadyHinted(flagKey)) return

      // 优先强调临近时段；若没有临近的仍展示全部待处理，避免「看不见提醒」
      let showList = pickMedicationHintItems(list)
      if (!showList.length) {
        showList = [...list].sort((a, b) => new Date(a.dueTime || 0) - new Date(b.dueTime || 0))
      }

      const top = showList
        .slice(0, 8)
        .map(i => `• ${i.medicationName || '用药提醒'}（${this.formatDateTime(i.dueTime)}）`)
        .join('<br/>')
        const html = `<p>您共有 <strong>${list.length}</strong> 条待处理用药提醒（含<strong>预期</strong>与<strong>已到点</strong>），请在表格中点击<strong>「确认已服用」或「如实反馈：未服药」</strong>完成闭环。</p><p>${top}</p><p style="font-size:12px;color:#909399;margin-top:12px;line-height:1.5">${PATIENT_HINT_FOOTNOTE}</p>`
      this.$alert(html, '用药提醒', {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '去处理',
        type: 'warning',
        callback: () => {
          this.activeTab = 'open'
        }
      })
      markHinted(flagKey)
    },
    medicationPhaseKey(row) {
      if (!row || !row.dueTime) return 'unknown'
      const due = new Date(row.dueTime).getTime()
      const now = Date.now()
      if (due > now) return 'expected'
      if (due > now - 72 * 60 * 60 * 1000) return 'due'
      return 'overdue'
    },
    medicationPhaseLabel(row) {
      const k = this.medicationPhaseKey(row)
      if (k === 'expected') return '预期'
      if (k === 'due') return '待确认'
      if (k === 'overdue') return '逾期未确认'
      return '—'
    },
    medicationPhaseClass(row) {
      const k = this.medicationPhaseKey(row)
      return 'phase-' + k
    },
    async handleSubmit(row, takenResult) {
      try {
        await request.post(`/patient/medication-reminder/instances/${row.instanceId}/submit`, {
          takenResult
        })
        this.$message.success('提交成功')
        await Promise.all([this.loadReminderList(), this.loadHistoryList()])
      } catch (error) {
        this.$message.error(error.response?.data?.message || '操作失败')
      }
    },
    getTakenResultText(row) {
      if (row && row.remindStatus === 3) return '预期未完成'
      const val = row && row.takenResult !== undefined && row.takenResult !== null ? row.takenResult : row
      if (val === 1) return '确认已服用'
      if (val === 0) return '反馈未服药'
      return '未到反馈'
    },
    formatRemindStatus(val) {
      if (val === 1) return '待闭环'
      if (val === 2) return '已完成'
      if (val === 3) return '预期未完成'
      return '-'
    },
    formatDateTime(time) {
      return time ? moment(time).format('YYYY-MM-DD HH:mm') : '-'
    }
  }
}
</script>

<style scoped>
.medication-reminder {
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

.scope-note {
  margin: -6px 0 14px;
  font-size: 13px;
  line-height: 1.55;
  color: #606266;
}

.multi-med-alert {
  margin-bottom: 14px;
}

.multi-med-body {
  font-size: 13px;
  line-height: 1.55;
  color: #606266;
}

.multi-med-intro {
  margin: 0 0 8px;
}

.multi-med-list {
  margin: 0;
  padding-left: 18px;
}

.summary-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 16px;
}

.summary-item {
  border: 1px solid #eef0f4;
}

.summary-label {
  font-size: 12px;
  color: #909399;
}

.summary-value {
  margin-top: 6px;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.summary-value.success {
  color: #67c23a;
}

.summary-value.warning {
  color: #e6a23c;
}

.summary-value.untaken-accent {
  color: #ab6b1a;
}

.summary-sub {
  margin-top: 8px;
  font-size: 12px;
  line-height: 1.55;
  color: #909399;
}

.phase-chip {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.phase-expected {
  background: #e8f4ff;
  color: #0958d9;
}

.phase-due {
  background: #fff7e6;
  color: #ad6800;
}

.phase-overdue {
  background: #fff1f0;
  color: #a61d24;
}

.result-chip {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.result-chip-yes {
  background: #e6f7ea;
  color: #237a57;
}

.result-chip-no {
  background: #fff2e8;
  color: #ad4e00;
}

.result-chip-pending {
  background: #f4f4f5;
  color: #606266;
}

.result-chip-timeout {
  background: #fde2e2;
  color: #a61d24;
}

.btn-skip-med {
  margin-left: 4px;
}

.empty-open-hint {
  margin: 0 0 12px;
  padding: 12px 14px;
  font-size: 13px;
  line-height: 1.55;
  color: #606266;
  background: #f5faff;
  border: 1px solid #d6e8ff;
  border-radius: 8px;
}
</style>

