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
                  <el-option label="血压" value="blood_pressure"></el-option>
                  <el-option label="血糖" value="blood_sugar"></el-option>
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
                <el-input v-model="form.unit" placeholder="请输入单位"></el-input>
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
      </div>
    </div>
</template>

<script>
/**
 * 患者端页面：HealthDataEntry。
 */

import request from '@/utils/request'
import { mapState } from 'vuex'

export default {
  name: 'PatientHealthDataEntry',
  computed: {
    ...mapState(['user'])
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
      rules: {
        indicatorType: [{ required: true, message: '请选择指标类型', trigger: 'change' }],
        indicatorValue: [{ required: true, message: '请输入指标值', trigger: 'blur' }],
        unit: [{ required: true, message: '请输入单位', trigger: 'blur' }],
        measureTime: [{ required: true, message: '请选择测量时间', trigger: 'change' }]
      }
    }
  },
  methods: {
    // 提交表单
    handleSubmit() {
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
              measureTime: this.form.measureTime || new Date().toISOString(),
              remark: this.form.remark
            }
            
            await request.post('/patient/health-data/entry', formData)
            this.$message.success('提交成功')
            this.handleReset()
          } catch (error) {
            this.$message.error(error.response?.data?.message || '提交失败')
          }
        }
      })
    },
    // 获取数据类型（前端值转后端值）
    getDataType(indicatorType) {
      const typeMap = {
        'blood_pressure': 1, // 收缩压
        'blood_sugar': 3,    // 空腹血糖
        'heart_rate': 6,     // 心率
        'weight': 5,         // 体重
        'other': 7           // 其他
      }
      return typeMap[indicatorType] || 7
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
</style>

