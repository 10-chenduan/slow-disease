<template>
  <div class="patient-detail">
    <el-button type="text" @click="$router.back()" style="margin-bottom: 20px;">
      <i class="el-icon-arrow-left"></i> 返回
    </el-button>

    <!-- 患者基本信息 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-user medical-icon"></i>
        患者基本信息
      </div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="患者编号">{{ patient.patientNo }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ patient.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ patient.gender === 1 ? '男' : '女' }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ patient.age }}岁</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ formatDate(patient.birthDate) }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ patient.idCard }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ patient.phone }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人">{{ patient.emergencyContact }}</el-descriptions-item>
        <el-descriptions-item label="紧急联系人电话">{{ patient.emergencyPhone }}</el-descriptions-item>
        <el-descriptions-item label="住址" :span="2">{{ patient.address }}</el-descriptions-item>
        <el-descriptions-item label="职业">{{ patient.occupation }}</el-descriptions-item>
        <el-descriptions-item label="医保类型">{{ patient.insuranceType }}</el-descriptions-item>
        <el-descriptions-item label="医保号">{{ patient.insuranceNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="patient.status === 1 ? 'success' : 'info'">
            {{ patient.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ patient.remark }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 20px;">
        <el-button type="primary" @click="handleEdit">编辑基本信息</el-button>
      </div>
    </div>

    <!-- 患者当前分组 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-collection-tag medical-icon"></i>
        患者当前分组
      </div>
      <div v-if="(patient.currentGroups || []).length">
        <el-tag
          v-for="g in patient.currentGroups"
          :key="g.id"
          style="margin: 0 8px 8px 0;"
          type="primary">
          {{ g.groupName || ('分组#' + g.groupId) }}
        </el-tag>
      </div>
      <div v-else class="empty-tip">暂无启用分组</div>
    </div>

    <!-- 患者启用中的用药提醒 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-bell medical-icon"></i>
        患者启用中的用药提醒
      </div>
      <el-table
        :data="patient.enabledMedicationReminders || []"
        stripe
        border
        v-if="(patient.enabledMedicationReminders || []).length">
        <el-table-column prop="ruleName" label="规则名称" width="180"></el-table-column>
        <el-table-column prop="medicationName" label="药品名称" width="160"></el-table-column>
        <el-table-column prop="dosage" label="用法用量" min-width="180" show-overflow-tooltip></el-table-column>
        <el-table-column prop="cronExpression" label="触发Cron" width="170"></el-table-column>
        <el-table-column prop="repeatIntervalMinutes" label="重复间隔(分钟)" width="130"></el-table-column>
        <el-table-column prop="maxRepeatCount" label="最大重复次数" width="120"></el-table-column>
        <el-table-column label="生效期" min-width="220">
          <template slot-scope="scope">
            {{ formatDate(scope.row.startDate) }} - {{ formatDate(scope.row.endDate) }}
          </template>
        </el-table-column>
      </el-table>
      <div v-else class="empty-tip">暂无匹配到的启用用药提醒规则</div>
    </div>

    <!-- 患者历史档案列表 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-document medical-icon"></i>
        患者历史档案
      </div>
      <el-table :data="recordList" stripe>
        <el-table-column prop="diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
        <el-table-column prop="doctor.name" label="主治医生" width="120"></el-table-column>
        <el-table-column prop="diagnosisDate" label="确诊日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.diagnosisDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="nextFollowUpDate" label="下次随访日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.nextFollowUpDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="recordStatus" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.recordStatus === 1" type="success">随访中</el-tag>
            <el-tag v-else-if="scope.row.recordStatus === 2" type="warning">已结束</el-tag>
            <el-tag v-else type="info">已归档</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template slot-scope="scope">
            <div style="display:flex; justify-content:flex-end; align-items:center; gap:6px; flex-wrap:nowrap; white-space:nowrap;">
              <el-button type="primary" size="mini" @click="handleViewRecord(scope.row)">查看</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 编辑患者基本信息 -->
    <el-dialog
      title="编辑患者基本信息"
      :visible.sync="editDialogVisible"
      width="760px"
      @close="handleEditDialogClose">
      <PatientForm
        v-if="editDialogVisible"
        :form-data="patientFormData"
        @submit="handlePatientSubmit"
        @cancel="editDialogVisible = false">
      </PatientForm>
    </el-dialog>

    <!-- 仅展示历史随访与检查 -->
    <el-dialog
      title="历史随访与检查"
      :visible.sync="recordDialogVisible"
      width="960px"
      top="6vh"
      @close="handleRecordDialogClose">
      <p class="archive-hint">
        以下为该档案下的随访病历摘要（含辅助检查）。单条详情中的健康指标、用药记录等请在「随访记录」模块查看。
      </p>
      <el-table :data="archiveFollowUpList" v-loading="archiveFollowUpLoading" stripe border max-height="420">
        <el-table-column prop="followUpDate" label="随访日期" width="110">
          <template slot-scope="scope">{{ formatDate(scope.row.followUpDate) }}</template>
        </el-table-column>
        <el-table-column label="方式" width="88">
          <template slot-scope="scope">{{ formatFollowUpMethod(scope.row.followUpMethod) }}</template>
        </el-table-column>
        <el-table-column label="结果" width="88">
          <template slot-scope="scope">{{ formatFollowUpResult(scope.row.followUpResult) }}</template>
        </el-table-column>
        <el-table-column prop="diagnosis" label="诊断摘要" min-width="140" show-overflow-tooltip></el-table-column>
        <el-table-column prop="auxiliaryExamination" label="辅助检查" min-width="160" show-overflow-tooltip></el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="openFollowUpFullDetail(scope.row.id)">完整详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 医生端页面：PatientDetail。
 */

import moment from 'moment'
import PatientForm from './PatientForm.vue'

export default {
  name: 'AdminPatientDetail',
  components: {
    PatientForm
  },
  data() {
    return {
      patient: {},
      recordList: [],
      // 编辑患者
      editDialogVisible: false,
      patientFormData: null,
      // 历史档案对话框
      recordDialogVisible: false,
      archiveFollowUpList: [],
      archiveFollowUpLoading: false
    }
  },
  mounted() {
    this.loadPatientDetail()
    this.loadRecordList()
  },
  methods: {
    // 加载患者详情
    async loadPatientDetail() {
      const id = this.$route.params.id
      try {
        const res = await this.$http.get(`/admin/patient/${id}`)
        this.patient = res.data || {}
        // 兼容新增字段：避免页面渲染时报错
        this.patient.currentGroups = this.patient.currentGroups || []
        this.patient.enabledMedicationReminders = this.patient.enabledMedicationReminders || []
      } catch (error) {
        this.$message.error('加载患者信息失败')
      }
    },
    // 加载档案列表
    async loadRecordList() {
      const id = this.$route.params.id
      try {
        const res = await this.$http.get(`/admin/patient-record/patient/${id}`)
        this.recordList = res.data || []
      } catch (error) {
        this.$message.error('加载档案列表失败')
      }
    },
    // 格式化日期
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    // 编辑信息
    handleEdit() {
      this.patientFormData = { ...this.patient }
      this.editDialogVisible = true
    },
    async handlePatientSubmit(formData) {
      try {
        await this.$http.put('/admin/patient', formData)
        this.$message.success('患者基本信息已更新')
        this.editDialogVisible = false
        this.loadPatientDetail()
      } catch (e) {
        this.$message.error('更新患者信息失败')
      }
    },
    handleEditDialogClose() {
      this.patientFormData = null
    },
    // 查看档案
    handleViewRecord(record) {
      this.recordDialogVisible = true
      this.loadArchiveFollowUps(record.id)
    },
    handleRecordDialogClose() {
      this.archiveFollowUpList = []
    },
    async loadArchiveFollowUps(patientRecordId) {
      this.archiveFollowUpLoading = true
      this.archiveFollowUpList = []
      try {
        const res = await this.$http.get(`/admin/follow-up-record/patient-record/${patientRecordId}`)
        const list = res.data || []
        this.archiveFollowUpList = list.slice().sort((a, b) => {
          const da = a.followUpDate ? new Date(a.followUpDate).getTime() : 0
          const db = b.followUpDate ? new Date(b.followUpDate).getTime() : 0
          return db - da
        })
      } catch (e) {
        this.$message.error('加载历次随访失败')
      } finally {
        this.archiveFollowUpLoading = false
      }
    },
    formatFollowUpMethod(v) {
      if (v === 1) return '门诊'
      if (v === 2) return '电话'
      if (v === 3) return '上门'
      if (v === 4) return '网络'
      return '-'
    },
    formatFollowUpResult(v) {
      if (v === 1) return '良好'
      if (v === 2) return '稳定'
      if (v === 3) return '恶化'
      if (v === 4) return '需转诊'
      return '-'
    },
    openFollowUpFullDetail(followUpId) {
      this.recordDialogVisible = false
      this.$router.push({ path: `/admin/follow-up/detail/${followUpId}` })
    }
  }
}
</script>

<style scoped>
.patient-detail {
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

.archive-hint {
  font-size: 13px;
  color: #606266;
  margin: 0 0 12px;
  line-height: 1.5;
}

.empty-tip {
  color: #909399;
  text-align: center;
  padding: 14px 0;
}
</style>

