<template>
  <div class="rule-panel">
    <div class="panel-toolbar">
      <span class="panel-title">提醒规则列表</span>
      <el-button type="success" icon="el-icon-plus" size="small" @click="openCreate">新建规则</el-button>
    </div>

    <el-table :data="ruleList" stripe border v-loading="loading" class="panel-table">
      <el-table-column prop="ruleName" label="规则名称" min-width="180"></el-table-column>
      <el-table-column prop="medicationName" label="药品名称" width="160"></el-table-column>
      <el-table-column prop="dosage" label="用法用量" width="180"></el-table-column>
      <el-table-column prop="cronExpression" label="调度Cron" min-width="180"></el-table-column>
      <el-table-column label="适用范围" min-width="240">
        <template slot-scope="scope">
          {{ buildScopeText(scope.row) }}
        </template>
      </el-table-column>
      <el-table-column label="逾期策略" width="180">
        <template slot-scope="scope">
          {{ scope.row.repeatIntervalMinutes }}分钟 / 最多{{ scope.row.maxRepeatCount }}次
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
            {{ scope.row.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template slot-scope="scope">
          <el-button size="mini" @click="openEdit(scope.row)">编辑</el-button>
          <el-button
            size="mini"
            :type="scope.row.status === 1 ? 'warning' : 'success'"
            @click="toggleStatus(scope.row)"
          >
            {{ scope.row.status === 1 ? '停用' : '启用' }}
          </el-button>
          <el-button size="mini" type="danger" @click="removeRule(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="840px" append-to-body @close="resetDialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="规则名称" prop="ruleName">
              <el-input v-model="form.ruleName" placeholder="例如：高血压晨起服药提醒"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="创建医生ID" prop="doctorId">
              <el-input-number v-model="form.doctorId" :min="1" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="药品名称" prop="medicationName">
              <el-input v-model="form.medicationName"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用法用量" prop="dosage">
              <el-input v-model="form.dosage"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">模块化患者范围</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="病种">
              <el-select v-model="form.diseaseTypeId" clearable filterable style="width: 100%">
                <el-option v-for="d in diseaseTypeList" :key="d.id" :label="d.diseaseName" :value="d.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="患者分组">
              <el-select v-model="form.patientGroupId" clearable filterable style="width: 100%">
                <el-option v-for="g in patientGroupList" :key="g.id" :label="g.groupName" :value="g.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="最小年龄">
              <el-input-number v-model="form.minAge" :min="0" :max="120" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最大年龄">
              <el-input-number v-model="form.maxAge" :min="0" :max="120" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="风险等级">
              <el-select v-model="form.riskLevel" clearable style="width: 100%">
                <el-option label="低风险" :value="1"></el-option>
                <el-option label="中风险" :value="2"></el-option>
                <el-option label="高风险" :value="3"></el-option>
                <el-option label="极高风险" :value="4"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">调度与逾期策略</el-divider>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="提醒频率模板">
              <el-radio-group v-model="schedulePreset" @change="applySchedulePreset">
                <el-radio-button label="daily9">每日9点</el-radio-button>
                <el-radio-button label="daily8_20">每日8点/20点</el-radio-button>
                <el-radio-button label="weekly1_9">每周一9点</el-radio-button>
                <el-radio-button label="custom">自定义</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Cron表达式" prop="cronExpression">
              <el-input v-model="form.cronExpression" placeholder="如：0 0 9 * * ?"></el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="重提醒间隔(分)" prop="repeatIntervalMinutes">
              <el-input-number v-model="form.repeatIntervalMinutes" :min="1" :max="1440" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最多提醒次数" prop="maxRepeatCount">
              <el-input-number v-model="form.maxRepeatCount" :min="1" :max="20" style="width: 100%"></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="启用" :value="1"></el-option>
                <el-option label="停用" :value="0"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="开始日期" prop="startDate">
              <el-date-picker v-model="form.startDate" type="date" value-format="yyyy-MM-dd" style="width: 100%"></el-date-picker>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束日期">
              <el-date-picker v-model="form.endDate" type="date" value-format="yyyy-MM-dd" style="width: 100%"></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>

        <el-alert title="规则预览" type="info" :closable="false" show-icon>
          <div class="preview">{{ previewText }}</div>
        </el-alert>
      </el-form>

      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveRule">保存规则</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 用药提醒：规则列表面板（嵌入管理页，顶部说明见 MedicationReminderGuide）
 */

import request from '@/utils/request'

function createDefaultForm() {
  return {
    id: null,
    doctorId: 1,
    ruleName: '',
    cronExpression: '0 0 9 * * ?',
    medicationName: '',
    dosage: '',
    diseaseTypeId: null,
    minAge: null,
    maxAge: null,
    riskLevel: null,
    patientGroupId: null,
    repeatIntervalMinutes: 30,
    maxRepeatCount: 3,
    status: 1,
    startDate: new Date().toISOString().slice(0, 10),
    endDate: null
  }
}

export default {
  name: 'MedicationReminderRulePanel',
  data() {
    return {
      loading: false,
      ruleList: [],
      diseaseTypeList: [],
      patientGroupList: [],
      dialogVisible: false,
      dialogTitle: '新建规则',
      schedulePreset: 'daily9',
      form: createDefaultForm(),
      rules: {
        doctorId: [{ required: true, message: '请输入创建医生ID', trigger: 'blur' }],
        ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
        medicationName: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
        dosage: [{ required: true, message: '请输入用法用量', trigger: 'blur' }],
        cronExpression: [{ required: true, message: '请输入Cron表达式', trigger: 'blur' }],
        startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }]
      }
    }
  },
  computed: {
    previewText() {
      const scope = this.buildScopeText(this.form)
      return `【${this.form.ruleName || '未命名规则'}】${scope}，按 Cron(${this.form.cronExpression || '-'}) 提醒“${this.form.medicationName || '-'} / ${this.form.dosage || '-'}”；逾期每 ${this.form.repeatIntervalMinutes || '-'} 分钟重提醒，最多 ${this.form.maxRepeatCount || '-'} 次。`
    }
  },
  mounted() {
    this.loadAll()
  },
  methods: {
    refresh() {
      return this.loadAll()
    },
    async loadAll() {
      this.loading = true
      try {
        const [ruleRes, diseaseRes, groupRes] = await Promise.all([
          request.get('/admin/medication-reminder-rule/list'),
          request.get('/admin/disease-type/list'),
          request.get('/admin/patient-group/list')
        ])
        this.ruleList = ruleRes.data || []
        this.diseaseTypeList = diseaseRes.data || []
        this.patientGroupList = groupRes.data || []
      } catch (e) {
        this.$message.error('加载规则失败')
      } finally {
        this.loading = false
      }
    },
    openCreate() {
      this.dialogTitle = '新建规则'
      this.form = createDefaultForm()
      this.schedulePreset = 'daily9'
      this.dialogVisible = true
    },
    openEdit(row) {
      this.dialogTitle = '编辑规则'
      this.form = {
        ...createDefaultForm(),
        ...row
      }
      this.schedulePreset = 'custom'
      this.dialogVisible = true
    },
    async saveRule() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        try {
          if (this.form.id) {
            await request.put('/admin/medication-reminder-rule', this.form)
            this.$message.success('规则更新成功')
          } else {
            await request.post('/admin/medication-reminder-rule', this.form)
            this.$message.success('规则创建成功')
          }
          this.dialogVisible = false
          this.loadAll()
        } catch (e) {
          this.$message.error(e.response?.data?.message || '保存失败')
        }
      })
    },
    async toggleStatus(row) {
      const nextStatus = row.status === 1 ? 0 : 1
      try {
        await request.put('/admin/medication-reminder-rule', {
          ...row,
          status: nextStatus
        })
        this.$message.success(nextStatus === 1 ? '已启用' : '已停用')
        this.loadAll()
      } catch (e) {
        this.$message.error('状态更新失败')
      }
    },
    async removeRule(row) {
      this.$confirm(`确定删除规则「${row.ruleName}」吗？`, '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/admin/medication-reminder-rule/${row.id}`)
          this.$message.success('删除成功')
          this.loadAll()
        } catch (e) {
          this.$message.error(e.response?.data?.message || '删除失败')
        }
      }).catch(() => {})
    },
    applySchedulePreset() {
      if (this.schedulePreset === 'daily9') {
        this.form.cronExpression = '0 0 9 * * ?'
      } else if (this.schedulePreset === 'daily8_20') {
        this.form.cronExpression = '0 0 8,20 * * ?'
      } else if (this.schedulePreset === 'weekly1_9') {
        this.form.cronExpression = '0 0 9 ? * MON'
      }
    },
    buildScopeText(row) {
      const parts = []
      if (row.diseaseTypeId) {
        const disease = this.diseaseTypeList.find(d => d.id === row.diseaseTypeId)
        parts.push(`病种:${disease ? disease.diseaseName : row.diseaseTypeId}`)
      }
      if (row.patientGroupId) {
        const group = this.patientGroupList.find(g => g.id === row.patientGroupId)
        parts.push(`分组:${group ? group.groupName : row.patientGroupId}`)
      }
      if (row.minAge != null || row.maxAge != null) {
        parts.push(`年龄:${row.minAge || 0}-${row.maxAge || 120}`)
      }
      if (row.riskLevel) {
        parts.push(`风险等级:${row.riskLevel}`)
      }
      return parts.length ? parts.join('，') : '全体匹配患者'
    },
    resetDialog() {
      if (this.$refs.formRef) {
        this.$refs.formRef.clearValidate()
      }
    }
  }
}
</script>

<style scoped>
.rule-panel {
  padding-top: 4px;
}

.panel-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.panel-table {
  width: 100%;
}

.preview {
  margin-top: 8px;
  line-height: 1.7;
  color: #303133;
}
</style>
