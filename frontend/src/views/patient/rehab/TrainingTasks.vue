<template>
  <div class="training-tasks">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-camera medical-icon"></i>
        康复训练任务
      </div>
      <p class="scope-note">
        训练是否完成以本页<strong>上传训练照片</strong>为准；页面上的进度条仅反映是否已上传，并<strong>不</strong>依据任何弹窗或通知判断完成。训练照片仅可在任务日<strong>08:00-20:00</strong>内上传；该时段内若已存档可<strong>撤销</strong>后重新上传，超时系统将记为<strong>预期未完成</strong>且不可补传或撤销。
      </p>
      <div class="progress-overview">
        <span>任务总体完成度（按已上传照片任务占比）</span>
        <el-progress :percentage="overallProgress" :stroke-width="14" :text-inside="true"></el-progress>
      </div>

      <div v-if="tasks.length === 0" class="empty-state">
        <i class="el-icon-document-remove" style="font-size: 48px; color: #c0c4cc;"></i>
        <p>暂无康复训练任务</p>
      </div>

      <el-table v-else :data="tasks" stripe v-loading="loading">
        <el-table-column prop="taskDate" label="任务日期" width="160">
          <template slot-scope="scope">
            {{ formatDate(scope.row.taskDate) }}
          </template>
        </el-table-column>
        <el-table-column label="所属计划" width="220">
          <template slot-scope="scope">
            {{ getPlanName(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column label="训练内容" min-width="300" show-overflow-tooltip>
          <template slot-scope="scope">
            {{ getTrainingContent(scope.row) }}
          </template>
        </el-table-column>
        <el-table-column label="训练照片" width="218">
          <template slot-scope="scope">
            <div class="photo-cell">
              <span
                v-if="!scope.row.trainingPhotoUrl"
                class="photo-pill photo-pill-pending">待上传</span>
              <span
                v-else
                class="photo-pill photo-pill-done">已存档</span>
              <div v-if="scope.row.trainingPhotoUrl" class="photo-preview">
                <img
                  :src="resolveUploadedAssetUrl(scope.row.trainingPhotoUrl)"
                  alt="训练照片"
                  @error="handleImgError($event, scope.row)" />
                <div v-if="scope.row.__imgFailed" class="photo-fallback">加载失败</div>
              </div>
              <el-upload
                v-if="canUpload(scope.row)"
                class="photo-upload-slot"
                :show-file-list="false"
                :http-request="(opt) => handleUploadRequest(opt, scope.row)"
                :before-upload="() => true">
                <button type="button" class="btn-soft-upload">上传训练照片</button>
              </el-upload>
              <button
                v-if="canRevokePhoto(scope.row)"
                type="button"
                class="btn-soft-revoke"
                :disabled="revokingId === scope.row.id"
                @click="handleRevokePhoto(scope.row)">
                {{ revokingId === scope.row.id ? '撤销中…' : '撤销照片' }}
              </button>
              <button
                v-else-if="shouldShowUploadHint(scope.row) && !canUpload(scope.row)"
                type="button"
                class="btn-soft-upload is-disabled"
                disabled>
                {{ getUploadDisabledText(scope.row) }}
              </button>
              <div v-if="scope.row.trainingPhotoSubmitTime" class="photo-time">
                {{ formatDateTime(scope.row.trainingPhotoSubmitTime) }}
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="完成情况" width="140">
          <template slot-scope="scope">
            <span :class="['status-pill', 'status-pill-' + completionPillKey(scope.row)]">
              {{ getCompletionText(scope.row) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="完成度" width="220">
          <template slot-scope="scope">
            <el-progress
              :percentage="getCompletionPercent(scope.row)"
              :status="getCompletionPercent(scope.row) >= 100 ? 'success' : undefined">
            </el-progress>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template slot-scope="scope">
            <el-button type="text" size="mini" disabled>{{ getActionText(scope.row) }}</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
/**
 * 患者端页面：TrainingTasks。
 */

import request from '@/utils/request'
import moment from 'moment'
import { resolveUploadedAssetUrl } from '@/utils/assetUrl'
import {
  pickRehabHintTasks,
  PATIENT_HINT_FOOTNOTE,
  alreadyHinted,
  markHinted
} from '@/utils/patientReminderHints'

export default {
  name: 'PatientTrainingTasks',
  data() {
    return {
      tasks: [],
      loading: false,
      patientRecordMeta: {},
      revokingId: null
    }
  },
  computed: {
    overallProgress() {
      if (!this.tasks.length) return 0
      const total = this.tasks.reduce((sum, task) => sum + this.getCompletionPercent(task), 0)
      return Math.round(total / this.tasks.length)
    }
  },
  mounted() {
    this.loadTasks()
  },
  methods: {
    async loadTasks() {
      this.loading = true
      try {
        const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
        if (!patientId) {
          this.$message.error('无法获取患者ID，请重新登录')
          return
        }
        const [taskRes, recordRes] = await Promise.all([
          request.get('/patient/rehab-training-tasks/list', { params: { patientId, limit: 100 } }),
          request.get(`/patient/${patientId}/records`)
        ])
        const list = Array.isArray(taskRes.data) ? taskRes.data : []
        const records = Array.isArray(recordRes.data) ? recordRes.data : []
        const recordMap = {}
        records.forEach(r => {
          recordMap[r.id] = {
            diseaseName: r?.diseaseType?.diseaseName || r?.diseaseTypeName || '',
            conditionDescription: r?.conditionDescription || ''
          }
        })
        this.patientRecordMeta = recordMap
        this.tasks = list.map(item => ({
          ...item,
          diseaseName: recordMap[item.patientRecordId]?.diseaseName || '',
          conditionDescription: recordMap[item.patientRecordId]?.conditionDescription || ''
        }))
        this.showUpcomingTaskPopup()
      } catch (error) {
        this.$message.error(error.response?.data?.message || '加载训练任务失败')
      } finally {
        this.loading = false
      }
    },

    canRevokePhoto(task) {
      if (!task || !task.trainingPhotoUrl) return false
      if (task.revokePhotoAllowed === true) return true
      if (task.revokePhotoAllowed === false) return false
      return (
        this.isInUploadWindow(task) &&
        !task.uploadLocked &&
        task.taskStatus !== 4
      )
    },
    async handleRevokePhoto(task) {
      try {
        await this.$confirm(
          '撤销后将删除已存档的训练照片，可在今日 20:00 前重新上传。是否继续？',
          '撤销训练照片',
          { type: 'warning', confirmButtonText: '撤销', cancelButtonText: '取消' }
        )
      } catch (e) {
        return
      }
      const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
      if (!patientId) {
        this.$message.error('无法获取患者ID，请重新登录')
        return
      }
      this.revokingId = task.id
      try {
        await request.post(`/patient/rehab-training-tasks/${task.id}/revoke-photo`, undefined, {
          params: { patientId }
        })
        this.$message.success('已撤销，可重新上传')
        await this.loadTasks()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '撤销失败')
      } finally {
        this.revokingId = null
      }
    },
    async handleUploadRequest(options, task) {
      const { file, onSuccess, onError } = options
      try {
        const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
        const formData = new FormData()
        formData.append('photo', file)

        await request.post(
          `/patient/rehab-training-tasks/${task.id}/upload-photo`,
          formData,
          {
            params: { patientId }
          }
        )

        this.$message.success('上传成功')
        await this.loadTasks()
        onSuccess && onSuccess()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '上传失败')
        onError && onError(e)
      }
    },

    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      // 后端 LocalDateTime 可能以字符串形式返回，这里兼容 moment 解析
      return moment(dateTime).format('YYYY-MM-DD HH:mm')
    },
    getPlanName(task) {
      if (task?.planName) return task.planName
      if (task?.diseaseName) return `${task.diseaseName}康复计划`
      if (task?.followUpPlanId) return `计划#${task.followUpPlanId}`
      return '未分配计划'
    },
    getTrainingContent(task) {
      if (task?.description && task.description.trim() && !task.description.includes('上门随访，检查患者情况')) {
        return task.description
      }
      const disease = task?.diseaseName || ''
      if (disease.includes('高血压')) return '每日血压监测 + 低强度步行训练（20-30分钟）+ 呼吸放松训练'
      if (disease.includes('糖尿病')) return '餐前后血糖记录 + 下肢循环训练 + 饮食执行打卡'
      if (disease.includes('冠心病')) return '心率监测 + 有氧康复操 + 胸闷/气促症状记录'
      if (disease.includes('慢阻肺')) return '缩唇呼吸训练 + 腹式呼吸训练 + 6分钟步行耐力训练'
      return task?.description || '按医嘱进行康复训练并上传训练照片'
    },
    getCompletionPercent(task) {
      return this.isDone(task) ? 100 : 0
    },
    isOverdue(task) {
      if (!task || !task.taskDate || task.trainingPhotoUrl) return false
      return moment(task.taskDate).endOf('day').isBefore(moment())
    },
    isDone(task) {
      return Boolean(task?.trainingPhotoUrl)
    },
    getCompletionText(task) {
      if (this.isDone(task)) return '已完成'
      if (task.uploadLocked) return '预期未完成'
      if (this.isOverdue(task)) return '逾期未完成'
      if (task.taskStatus === 2) return '执行中'
      return '待完成'
    },
    completionPillKey(task) {
      if (this.isDone(task)) return 'done'
      if (task.uploadLocked) return 'overdue'
      if (this.isOverdue(task)) return 'overdue'
      if (task.taskStatus === 2) return 'doing'
      return 'todo'
    },
    canUpload(task) {
      if (!task || this.isDone(task)) return false
      if (task.uploadLocked) return false
      if (task.taskStatus === 4) return false
      if (!this.isInUploadWindow(task)) return false
      return true
    },
    isInUploadWindow(task) {
      if (!task || !task.taskDate) return false
      const now = moment()
      const start = moment(task.taskDate).hour(8).minute(0).second(0)
      const end = moment(task.taskDate).hour(20).minute(0).second(0)
      return now.isSameOrAfter(start) && now.isSameOrBefore(end)
    },
    shouldShowUploadHint(task) {
      return Boolean(task) && !this.isDone(task)
    },
    getUploadDisabledText(task) {
      if (!task) return '暂不可上传'
      if (task.uploadLocked || this.isOverdue(task)) return '已超时不可上传'
      if (task.taskStatus === 4) return '任务已取消'
      if (!this.isInUploadWindow(task)) return '仅08:00-20:00可上传'
      return '暂不可上传'
    },
    getActionText(task) {
      if (this.isDone(task)) return '已完成上传'
      if (task.uploadLocked) return '预期未完成'
      if (this.isOverdue(task)) return '任务已逾期'
      return '等待上传'
    },
    resolveUploadedAssetUrl,
    handleImgError(e, row) {
      if (row) {
        this.$set(row, '__imgFailed', true)
      }
      if (e && e.target) {
        e.target.style.display = 'none'
      }
    },
    showUpcomingTaskPopup() {
      const remindList = pickRehabHintTasks(this.tasks || [])
      if (!remindList.length) return

      const userId = this.$store.state.user?.id || this.$store.state.user?.patientId || 'default'
      const dayKey = moment().format('YYYYMMDD')
      const flagKey = `patient-rehab-page-hint-${userId}-${dayKey}`
      if (alreadyHinted(flagKey)) return

      const html = `
        <p>近日有待完成的康复训练（${remindList.length} 条），请在下方列表点击<strong>上传训练照片</strong>；完成情况以<strong>上传成功</strong>为准。</p>
        <p>${remindList
          .slice(0, 5)
          .map(i => `• ${this.formatDate(i.taskDate)} ${this.getPlanName(i)}`)
          .join('<br/>')}</p>
        <p style="font-size:12px;color:#909399;margin-top:12px;line-height:1.5">${PATIENT_HINT_FOOTNOTE}</p>`
      this.$alert(html, '康复训练提醒', {
        dangerouslyUseHTMLString: true,
        confirmButtonText: '我知道了',
        type: 'warning'
      })
      markHinted(flagKey)
    }
  }
}
</script>

<style scoped>
.training-tasks {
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
  margin: -8px 0 14px;
  font-size: 13px;
  line-height: 1.55;
  color: #606266;
}

.progress-overview {
  margin-bottom: 16px;
}

.progress-overview span {
  display: inline-block;
  margin-bottom: 6px;
  color: #606266;
  font-size: 13px;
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

.photo-cell {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.photo-pill {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.5;
}

.photo-pill-pending {
  background: var(--patient-chip-pending-bg, #e8f3ff);
  color: var(--patient-chip-pending-text, #1d5996);
  border: 1px solid rgba(24, 144, 255, 0.22);
}

.photo-pill-done {
  background: var(--patient-chip-done-bg, #e6f7f0);
  color: var(--patient-chip-done-text, #237a57);
  border: 1px solid rgba(46, 160, 67, 0.25);
}

.btn-soft-upload {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.4;
  color: var(--patient-btn-soft-text, #096dd9);
  background: var(--patient-btn-soft-bg, #fff);
  border: 1px solid var(--patient-btn-soft-border, #91caff);
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.18s, border-color 0.18s, color 0.18s;
}

.btn-soft-upload:hover {
  background: #f0f8ff;
  border-color: #69b1ff;
  color: #0050b3;
}

.btn-soft-upload.is-disabled,
.btn-soft-upload.is-disabled:hover {
  color: #909399;
  border-color: #dcdfe6;
  background: #f5f7fa;
  cursor: not-allowed;
}

.theme-admin .btn-soft-upload {
  color: var(--primary-color);
  border-color: rgba(27, 95, 143, 0.45);
}

.btn-soft-revoke {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 6px 12px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1.4;
  color: #cf1322;
  background: #fff;
  border: 1px solid #ffccc7;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.18s, border-color 0.18s;
}

.btn-soft-revoke:hover:not(:disabled) {
  background: #fff1f0;
  border-color: #ffa39e;
}

.btn-soft-revoke:disabled {
  opacity: 0.65;
  cursor: not-allowed;
}

.photo-upload-slot >>> .el-upload {
  display: block;
}

.photo-preview img {
  width: 90px;
  height: 56px;
  object-fit: cover;
  border-radius: 4px;
}

.photo-fallback {
  width: 90px;
  height: 56px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
  margin-top: -56px;
}

.photo-time {
  font-size: 12px;
  color: #909399;
}

.status-pill {
  display: inline-block;
  padding: 2px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 500;
}

.status-pill-done {
  background: var(--patient-chip-done-bg, #e6f7f0);
  color: var(--patient-chip-done-text, #237a57);
  border: 1px solid rgba(46, 160, 67, 0.22);
}

.status-pill-todo {
  background: #f0f5ff;
  color: #3d5b8c;
  border: 1px solid rgba(64, 130, 255, 0.2);
}

.status-pill-doing {
  background: #fff7e6;
  color: #ad6800;
  border: 1px solid rgba(250, 173, 20, 0.35);
}

.status-pill-overdue {
  background: #fff1f0;
  color: #a61d24;
  border: 1px solid rgba(255, 77, 79, 0.28);
}
</style>

