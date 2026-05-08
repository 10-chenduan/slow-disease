<template>
  <el-form :model="form" :rules="rules" ref="form" label-width="120px">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="患者" prop="patientId">
          <el-select 
            v-model="form.patientId" 
            placeholder="请选择患者" 
            filterable
            remote
            :remote-method="searchPatients"
            :loading="patientLoading"
            style="width: 100%"
            :disabled="readonly || lockPatient || !!form.id">
            <el-option
              v-for="item in patientOptions"
              :key="item.id"
              :label="`${item.name} (${item.patientNo})`"
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="疾病类型" prop="diseaseTypeId">
          <el-select v-model="form.diseaseTypeId" placeholder="请选择疾病类型" style="width: 100%" :disabled="readonly">
            <el-option
              v-for="item in diseaseTypeList"
              :key="item.id"
              :label="item.diseaseName"
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="主治医生" prop="doctorId">
          <el-select v-model="form.doctorId" placeholder="请选择主治医生" style="width: 100%" :disabled="readonly">
            <el-option
              v-for="item in doctorList"
              :key="item.id"
              :label="`${item.name} - ${item.department}`"
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="确诊日期" prop="diagnosisDate">
          <el-date-picker
            v-model="form.diagnosisDate"
            type="date"
            placeholder="选择确诊日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            style="width: 100%"
            :disabled="readonly">
          </el-date-picker>
        </el-form-item>
      </el-col>
    </el-row>
    <el-form-item label="病情描述">
      <el-input type="textarea" v-model="form.conditionDescription" :rows="3" placeholder="请输入病情描述" :disabled="readonly"></el-input>
    </el-form-item>
    <el-form-item label="初始症状">
      <el-input type="textarea" v-model="form.initialSymptoms" :rows="3" placeholder="请输入初始症状" :disabled="readonly"></el-input>
    </el-form-item>
    <el-form-item label="家族病史">
      <el-input type="textarea" v-model="form.familyHistory" :rows="2" placeholder="请输入家族病史" :disabled="readonly"></el-input>
    </el-form-item>
    <el-form-item label="过敏史">
      <el-input type="textarea" v-model="form.allergyHistory" :rows="2" placeholder="请输入过敏史" :disabled="readonly"></el-input>
    </el-form-item>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="随访频率（天）">
          <el-input-number v-model="form.followUpFrequency" :min="1" :max="365" style="width: 100%" :disabled="readonly"></el-input-number>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="下次随访日期">
          <el-date-picker
            v-model="form.nextFollowUpDate"
            type="date"
            placeholder="选择下次随访日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            style="width: 100%"
            :disabled="readonly">
          </el-date-picker>
        </el-form-item>
      </el-col>
    </el-row>
    <el-form-item label="备注">
      <el-input type="textarea" v-model="form.remark" :rows="2" placeholder="请输入备注" :disabled="readonly"></el-input>
    </el-form-item>
    <el-form-item v-if="!readonly">
      <el-button type="primary" @click="handleSubmit">保存</el-button>
      <el-button @click="handleCancel">取消</el-button>
    </el-form-item>
    <el-form-item v-else>
      <el-button @click="handleCancel">关闭</el-button>
    </el-form-item>
  </el-form>
</template>

<script>
/**
 * 医生端页面：PatientRecordForm。
 */

import request from '@/utils/request'

export default {
  name: 'PatientRecordForm',
  props: {
    formData: {
      type: Object,
      default: null
    },
    // 在“患者详情”页新建档案时锁定患者，不允许在下拉框中切换
    lockPatient: {
      type: Boolean,
      default: false
    },
    // 仅查看档案时为只读，不展示保存按钮
    readonly: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      form: {
        id: null,
        patientId: null,
        diseaseTypeId: null,
        doctorId: null,
        diagnosisDate: '',
        conditionDescription: '',
        initialSymptoms: '',
        familyHistory: '',
        allergyHistory: '',
        followUpFrequency: 30,
        nextFollowUpDate: '',
        remark: '',
        recordStatus: 1
      },
      rules: {
        patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
        diseaseTypeId: [{ required: true, message: '请选择疾病类型', trigger: 'change' }],
        doctorId: [{ required: true, message: '请选择主治医生', trigger: 'change' }],
        diagnosisDate: [{ required: true, message: '请选择确诊日期', trigger: 'change' }]
      },
      patientOptions: [],
      patientLoading: false,
      diseaseTypeList: [],
      doctorList: []
    }
  },
  watch: {
    formData: {
      handler(val) {
        if (val) {
          this.form = { ...val }
        } else {
          this.resetForm()
        }
      },
      immediate: true
    }
  },
  mounted() {
    this.loadDiseaseTypes()
    this.loadDoctors()
    // 如果URL中有patientId参数，自动填充
    if (this.$route.query.patientId) {
      this.form.patientId = parseInt(this.$route.query.patientId)
      this.loadPatientInfo()
    }
  },
  methods: {
    // 加载疾病类型列表
    async loadDiseaseTypes() {
      try {
        const res = await request.get('/admin/disease-type/list')
        this.diseaseTypeList = res.data || []
      } catch (error) {
        this.$message.error('加载疾病类型失败')
      }
    },
    // 加载医生列表
    async loadDoctors() {
      try {
        const res = await request.get('/admin/doctor/list')
        this.doctorList = res.data || []
      } catch (error) {
        this.$message.error('加载医生列表失败')
      }
    },
    // 搜索患者
    async searchPatients(query) {
      if (!query) {
        this.patientOptions = []
        return
      }
      this.patientLoading = true
      try {
        const res = await request.get('/admin/patient/page', {
          params: { name: query, page: 1, size: 10 }
        })
        this.patientOptions = res.data.content || []
      } catch (error) {
        this.$message.error('搜索患者失败')
      } finally {
        this.patientLoading = false
      }
    },
    // 加载患者信息
    async loadPatientInfo() {
      if (this.form.patientId) {
        try {
          const res = await request.get(`/admin/patient/${this.form.patientId}`)
          this.patientOptions = [res.data]
        } catch (error) {
          console.error('加载患者信息失败', error)
        }
      }
    },
    // 提交表单
    handleSubmit() {
      this.$refs.form.validate((valid) => {
        if (valid) {
          this.$emit('submit', this.form)
        }
      })
    },
    // 取消
    handleCancel() {
      this.$emit('cancel')
    },
    // 重置表单
    resetForm() {
      this.form = {
        id: null,
        patientId: null,
        diseaseTypeId: null,
        doctorId: null,
        diagnosisDate: '',
        conditionDescription: '',
        initialSymptoms: '',
        familyHistory: '',
        allergyHistory: '',
        followUpFrequency: 30,
        nextFollowUpDate: '',
        remark: '',
        recordStatus: 1
      }
      if (this.$refs.form) {
        this.$refs.form.resetFields()
      }
    }
  }
}
</script>

