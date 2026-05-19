<template>
  <div class="health-data-entry">
      <div class="medical-card">
        <div class="medical-title">
          <i class="el-icon-edit medical-icon"></i>
          健康数据录入
        </div>
        <el-form :model="form" :rules="rules" ref="form" label-width="120px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="指标类型" prop="indicatorType">
                <el-select v-model="form.indicatorType" placeholder="请选择指标类型" style="width: 100%">
                  <el-option label="收缩压" value="blood_pressure_systolic"></el-option>
                  <el-option label="舒张压" value="blood_pressure_diastolic"></el-option>
                  <el-option label="空腹血糖" value="blood_sugar_fasting"></el-option>
                  <el-option label="餐后血糖" value="blood_sugar_postprandial"></el-option>
                  <el-option label="心率" value="heart_rate"></el-option>
                  <el-option label="体重" value="weight"></el-option>
                  <el-option label="其他" value="other"></el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="指标值" prop="indicatorValue">
                <el-input-number v-model="form.indicatorValue" :precision="2" style="width: 100%"></el-input-number>
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="单位" prop="unit">
                <el-input
                  v-model="form.unit"
                  :disabled="!isCustomUnit"
                  :placeholder="isCustomUnit ? '请输入单位' : '单位将根据指标自动填充'">
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="测量时间" prop="measureTime">
                <el-date-picker
                  v-model="form.measureTime"
                  type="datetime"
                  placeholder="选择测量时间"
                  format="yyyy-MM-dd HH:mm:ss"
                  value-format="yyyy-MM-dd HH:mm:ss"
                  style="width: 100%">
                </el-date-picker>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="备注">
            <el-input type="textarea" v-model="form.remark" :rows="3" placeholder="请输入备注"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit">提交</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <el-alert
          v-if="shouldShowMissingReminder"
          :title="`今日仍有 ${missingIndicatorsText} 未录入，请尽量补全当日监测指标。`"
          type="warning"
          :closable="false"
          show-icon
          class="daily-reminder">
        </el-alert>
        <div class="today-records">
          <div class="today-records-title">今日已录入</div>
          <el-table v-loading="todayLoading" :data="todayRecords" size="mini" stripe>
            <el-table-column prop="indicatorName" label="指标" width="140"></el-table-column>
            <el-table-column prop="valueText" label="数值" width="140"></el-table-column>
            <el-table-column prop="measureTimeText" label="测量时间" width="180"></el-table-column>
            <el-table-column prop="remarkText" label="备注" min-width="180" show-overflow-tooltip></el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template slot-scope="scope">
                <el-button type="text" style="color:#f56c6c" @click="handleDelete(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </div>
</template>

<script>
/**
 * 患者端页面：HealthDataEntry。
 */

import request from '@/utils/request'
import { mapState } from 'vuex'
import moment from 'moment'

export default {
  name: 'PatientHealthDataEntry',
  computed: {
    ...mapState(['user']),
    isCustomUnit() {
      return this.form.indicatorType === 'other'
    },
    requiredDailyIndicators() {
      return [
        'blood_pressure_systolic',
        'blood_pressure_diastolic',
        'blood_sugar_fasting',
        'blood_sugar_postprandial',
        'heart_rate',
        'weight'
      ]
    },
    missingDailyIndicators() {
      const uploaded = new Set(this.todayRecords.map(i => i.indicatorType))
      return this.requiredDailyIndicators.filter(i => !uploaded.has(i))
    },
    shouldShowMissingReminder() {
      return this.todayRecords.length > 0 && this.missingDailyIndicators.length > 0
    },
    missingIndicatorsText() {
      return this.missingDailyIndicators.map(i => this.getIndicatorMeta(i).name).join('、')
    }
  },
  data() {
    return {
      form: {
        indicatorType: '',
        indicatorValue: null,
        unit: '',
        measureTime: '',
        remark: ''
      },
      todayRecords: [],
      todayLoading: false,
      rules: {
        indicatorType: [{ required: true, message: '请选择指标类型', trigger: 'change' }],
        indicatorValue: [{ required: true, message: '请输入指标值', trigger: 'blur' }],
        unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
        measureTime: [{ required: true, message: '请选择测量时间', trigger: 'change' }]
      }
    }
  },
  watch: {
    'form.indicatorType'(val) {
      const meta = this.getIndicatorMeta(val)
      this.form.unit = meta.unit || ''
      if (this.shouldShowMissingReminder) {
        this.$message.warning(`今日仍有未录入指标：${this.missingIndicatorsText}`)
      }
    }
  },
  mounted() {
    this.loadTodayRecords()
  },
  methods: {
    // 提交表单
    handleSubmit() {
      if (!this.isCustomUnit) {
        const meta = this.getIndicatorMeta(this.form.indicatorType)
        this.form.unit = meta.unit || ''
      }
      this.$refs.form.validate(async (valid) => {
        if (valid) {
          try {
            const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
            if (!patientId) {
              this.$message.error('无法获取患者ID，请重新登录')
              return
            }
            
            // 转换前端表单数据为后端API格式
            const formData = {
              patientId: patientId,
              dataType: this.getDataType(this.form.indicatorType),
              dataValue: this.form.indicatorValue,
              unit: this.form.unit,
              measureTime: this.normalizeMeasureTime(this.form.measureTime),
              remark: this.form.remark
            }
            
            await request.post('/patient/health-data/entry', formData)
            this.$message.success('提交成功')
            await this.loadTodayRecords()
            this.notifyMissingIndicators()
            this.handleReset()
          } catch (error) {
            const msg = error?.response?.data?.message
            if (msg) {
              this.$message.error(msg)
            }
          }
        }
      })
    },
    async loadTodayRecords() {
      const patientId = this.$store.state.user?.patientId || this.$store.state.user?.id
      if (!patientId) return
      this.todayLoading = true
      try {
        const res = await request.get('/patient/health-data/list', {
          params: { patientId, days: 2 }
        })
        const list = Array.isArray(res.data) ? res.data : []
        this.todayRecords = list
          .filter(item => this.isToday(item.measureTime))
          .sort((a, b) => moment(b.measureTime).valueOf() - moment(a.measureTime).valueOf())
          .map(item => this.toTodayRecordRow(item))
      } catch (error) {
        this.todayRecords = []
      } finally {
        this.todayLoading = false
      }
    },
    isToday(measureTime) {
      if (!measureTime) return false
      const m = moment(measureTime)
      return m.isValid() && m.isSame(moment(), 'day')
    },
    toTodayRecordRow(item) {
      const indicatorType = this.getIndicatorTypeByDataType(item.dataType)
      const meta = this.getIndicatorMeta(indicatorType)
      return {
        id: item.id,
        indicatorType,
        indicatorName: meta.name || '其他',
        valueText: `${item.dataValue ?? '-'} ${item.unit || meta.unit || ''}`.trim(),
        measureTimeText: moment(item.measureTime).isValid()
          ? moment(item.measureTime).format('YYYY-MM-DD HH:mm')
          : (item.measureTime || '-'),
        remarkText: item.remark || '-'
      }
    },
    async handleDelete(row) {
      if (!row?.id) return
      try {
        await this.$confirm('确认删除该条健康数据吗？', '提示', {
          type: 'warning',
          confirmButtonText: '删除',
          cancelButtonText: '取消'
        })
      } catch (e) {
        return
      }
      try {
        await request.delete(`/patient/health-data/delete/${row.id}`)
        this.$message.success('删除成功')
        await this.loadTodayRecords()
      } catch (error) {
        this.$message.error(error.response?.data?.message || '删除失败')
      }
    },
    notifyMissingIndicators() {
      if (!this.shouldShowMissingReminder) return
      this.$notify({
        title: '今日指标未录全',
        message: `请继续录入：${this.missingIndicatorsText}`,
        type: 'warning',
        duration: 3500
      })
    },
    normalizeMeasureTime(raw) {
      if (!raw) return moment().format('YYYY-MM-DDTHH:mm:ss')
      if (raw.includes('T')) return raw
      return moment(raw, 'YYYY-MM-DD HH:mm:ss').format('YYYY-MM-DDTHH:mm:ss')
    },
    // 获取数据类型（前端值转后端值）
    getDataType(indicatorType) {
      const typeMap = {
        'blood_pressure_systolic': 1,
        'blood_pressure_diastolic': 2,
        'blood_sugar_fasting': 3,
        'blood_sugar_postprandial': 4,
        'heart_rate': 6,     // 心率
        'weight': 5,         // 体重
        'other': 7           // 其他
      }
      return typeMap[indicatorType] || 7
    },
    getIndicatorMeta(indicatorType) {
      const metaMap = {
        blood_pressure_systolic: { name: '收缩压', unit: 'mmHg' },
        blood_pressure_diastolic: { name: '舒张压', unit: 'mmHg' },
        blood_sugar_fasting: { name: '空腹血糖', unit: 'mmol/L' },
        blood_sugar_postprandial: { name: '餐后血糖', unit: 'mmol/L' },
        heart_rate: { name: '心率', unit: '次/分' },
        weight: { name: '体重', unit: 'kg' },
        other: { name: '其他', unit: '' }
      }
      return metaMap[indicatorType] || { name: '其他', unit: '' }
    },
    getIndicatorTypeByDataType(dataType) {
      const typeMap = {
        1: 'blood_pressure_systolic',
        2: 'blood_pressure_diastolic',
        3: 'blood_sugar_fasting',
        4: 'blood_sugar_postprandial',
        5: 'weight',
        6: 'heart_rate',
        7: 'other'
      }
      return typeMap[dataType] || 'other'
    },
    // 重置表单
    handleReset() {
      this.form = {
        indicatorType: '',
        indicatorValue: null,
        unit: '',
        measureTime: '',
        remark: ''
      }
      if (this.$refs.form) {
        this.$refs.form.resetFields()
      }
    }
  }
}
</script>

<style scoped>
.health-data-entry {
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

.daily-reminder {
  margin: 6px 0 14px;
}

.today-records {
  margin-top: 8px;
}

.today-records-title {
  font-size: 14px;
  color: #606266;
  margin-bottom: 10px;
}
</style>

