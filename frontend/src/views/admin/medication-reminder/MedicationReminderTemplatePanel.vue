<template>
  <div class="template-panel">
    <div class="panel-toolbar">
      <span class="panel-title">医嘱模板库</span>
      <el-button type="success" icon="el-icon-plus" size="small" @click="openCreate">新建模板</el-button>
    </div>
    <p class="panel-hint">
      列表仅保留名称与分类信息，避免与「提醒规则」表格重复展示药品、Cron、重试等列；完整字段请使用「编辑」。
    </p>

    <el-table :data="templateList" stripe border v-loading="loading" class="panel-table">
      <el-table-column prop="templateName" label="模板名称" min-width="200"></el-table-column>
      <el-table-column label="适配病种" width="160">
        <template slot-scope="scope">
          {{ diseaseNameOf(scope.row.diseaseTypeId) }}
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="72"></el-table-column>
      <el-table-column label="状态" width="88">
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
          <el-button size="mini" type="danger" @click="removeTemplate(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="760px" append-to-body @close="resetDialog">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="110px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="模板名称" prop="templateName">
              <el-input v-model="form.templateName" placeholder="例如：高血压晨起用药"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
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

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="Cron表达式" prop="cronExpression">
              <el-input v-model="form.cronExpression" placeholder="如：0 0 8 * * ?"></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="病种">
              <el-select v-model="form.diseaseTypeId" clearable filterable style="width: 100%">
                <el-option v-for="d in diseaseTypeList" :key="d.id" :label="d.diseaseName" :value="d.id"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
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
          <el-col :span="8">
            <el-form-item label="重提醒间隔" prop="repeatIntervalMinutes">
              <div class="el-input">
                <input
                  type="number"
                  class="el-input__inner no-wheel"
                  :value="form.repeatIntervalMinutes"
                  min="1"
                  max="1440"
                  @input="onBoundedInt('repeatIntervalMinutes', $event, 1, 1440)"
                  @wheel.prevent.stop
                />
              </div>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="最多次数" prop="maxRepeatCount">
              <div class="el-input">
                <input
                  type="number"
                  class="el-input__inner no-wheel"
                  :value="form.maxRepeatCount"
                  min="1"
                  max="20"
                  @input="onBoundedInt('maxRepeatCount', $event, 1, 20)"
                  @wheel.prevent.stop
                />
              </div>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="排序值">
              <div class="el-input">
                <input
                  type="number"
                  class="el-input__inner no-wheel"
                  :value="form.sortOrder"
                  min="0"
                  max="9999"
                  @input="onBoundedInt('sortOrder', $event, 0, 9999)"
                  @wheel.prevent.stop
                />
              </div>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTemplate">保存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 用药提醒：医嘱模板面板（列表列已精简；数字项使用原生 input 并禁止滚轮改值）
 */

import request from '@/utils/request'

function createDefaultForm() {
  return {
    id: null,
    templateName: '',
    medicationName: '',
    dosage: '',
    cronExpression: '0 0 9 * * ?',
    diseaseTypeId: null,
    riskLevel: null,
    repeatIntervalMinutes: 30,
    maxRepeatCount: 3,
    sortOrder: 0,
    status: 1
  }
}

export default {
  name: 'MedicationReminderTemplatePanel',
  data() {
    return {
      loading: false,
      templateList: [],
      diseaseTypeList: [],
      dialogVisible: false,
      dialogTitle: '新建模板',
      form: createDefaultForm(),
      rules: {
        templateName: [{ required: true, message: '请输入模板名称', trigger: 'blur' }],
        medicationName: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
        dosage: [{ required: true, message: '请输入用法用量', trigger: 'blur' }],
        cronExpression: [{ required: true, message: '请输入Cron表达式', trigger: 'blur' }],
        repeatIntervalMinutes: [{ required: true, message: '请输入重提醒间隔', trigger: 'change' }],
        maxRepeatCount: [{ required: true, message: '请输入最多次数', trigger: 'change' }]
      }
    }
  },
  mounted() {
    this.loadAll()
  },
  methods: {
    onBoundedInt(field, event, min, max) {
      const raw = event.target.value
      let v = parseInt(raw, 10)
      if (Number.isNaN(v)) {
        this.form[field] = min
        return
      }
      if (v < min) v = min
      if (v > max) v = max
      this.form[field] = v
    },
    refresh() {
      return this.loadAll()
    },
    async loadAll() {
      this.loading = true
      try {
        const [templateRes, diseaseRes] = await Promise.all([
          request.get('/admin/medication-reminder-template/list'),
          request.get('/admin/disease-type/list')
        ])
        this.templateList = templateRes.data || []
        this.diseaseTypeList = diseaseRes.data || []
      } catch (e) {
        this.$message.error('加载模板列表失败')
      } finally {
        this.loading = false
      }
    },
    diseaseNameOf(diseaseTypeId) {
      if (!diseaseTypeId) return '不限'
      const disease = this.diseaseTypeList.find(d => d.id === diseaseTypeId)
      return disease ? disease.diseaseName : diseaseTypeId
    },
    openCreate() {
      this.dialogTitle = '新建模板'
      this.form = createDefaultForm()
      this.dialogVisible = true
    },
    openEdit(row) {
      this.dialogTitle = '编辑模板'
      const merged = { ...createDefaultForm(), ...row }
      if (merged.repeatIntervalMinutes == null || Number.isNaN(merged.repeatIntervalMinutes)) {
        merged.repeatIntervalMinutes = 30
      }
      if (merged.maxRepeatCount == null || Number.isNaN(merged.maxRepeatCount)) {
        merged.maxRepeatCount = 3
      }
      if (merged.sortOrder == null || Number.isNaN(merged.sortOrder)) {
        merged.sortOrder = 0
      }
      this.form = merged
      this.dialogVisible = true
    },
    saveTemplate() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        try {
          if (this.form.id) {
            await request.put('/admin/medication-reminder-template', this.form)
            this.$message.success('模板更新成功')
          } else {
            await request.post('/admin/medication-reminder-template', this.form)
            this.$message.success('模板创建成功')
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
        await request.put('/admin/medication-reminder-template', {
          ...row,
          status: nextStatus
        })
        this.$message.success(nextStatus === 1 ? '已启用' : '已停用')
        this.loadAll()
      } catch (e) {
        this.$message.error('状态更新失败')
      }
    },
    removeTemplate(row) {
      this.$confirm(`确定删除模板「${row.templateName}」吗？`, '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/admin/medication-reminder-template/${row.id}`)
          this.$message.success('删除成功')
          this.loadAll()
        } catch (e) {
          this.$message.error(e.response?.data?.message || '删除失败')
        }
      }).catch(() => {})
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
.template-panel {
  padding-top: 4px;
}

.panel-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.panel-hint {
  font-size: 12px;
  color: #909399;
  margin: 0 0 12px;
  line-height: 1.5;
}

.panel-table {
  width: 100%;
}

/* 与 Element 输入框同高，禁止聚焦时滚轮改变 number（含 Firefox） */
.no-wheel {
  height: 40px;
  line-height: 40px;
}
</style>
