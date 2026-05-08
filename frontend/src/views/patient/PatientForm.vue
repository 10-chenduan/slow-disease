<template>
  <el-form :model="form" :rules="rules" ref="form" label-width="120px">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="患者编号" prop="patientNo">
          <el-input v-model="form.patientNo" placeholder="系统自动生成" :disabled="!!form.id"></el-input>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入患者姓名"></el-input>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="出生日期" prop="birthDate">
          <el-date-picker
            v-model="form.birthDate"
            type="date"
            placeholder="选择出生日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
            style="width: 100%">
          </el-date-picker>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号"></el-input>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话"></el-input>
        </el-form-item>
      </el-col>
    </el-row>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="紧急联系人">
          <el-input v-model="form.emergencyContact" placeholder="请输入紧急联系人"></el-input>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="紧急联系人电话">
          <el-input v-model="form.emergencyPhone" placeholder="请输入紧急联系人电话"></el-input>
        </el-form-item>
      </el-col>
    </el-row>
    <el-form-item label="住址">
      <el-input v-model="form.address" placeholder="请输入住址"></el-input>
    </el-form-item>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-form-item label="职业">
          <el-input v-model="form.occupation" placeholder="请输入职业"></el-input>
        </el-form-item>
      </el-col>
      <el-col :span="12">
        <el-form-item label="医保类型">
          <el-select v-model="form.insuranceType" placeholder="请选择医保类型" style="width: 100%">
            <el-option label="城镇职工医保" value="城镇职工医保"></el-option>
            <el-option label="城乡居民医保" value="城乡居民医保"></el-option>
            <el-option label="新农合" value="新农合"></el-option>
            <el-option label="自费" value="自费"></el-option>
          </el-select>
        </el-form-item>
      </el-col>
    </el-row>
    <el-form-item label="医保号">
      <el-input v-model="form.insuranceNo" placeholder="请输入医保号"></el-input>
    </el-form-item>
    <el-form-item label="备注">
      <el-input type="textarea" v-model="form.remark" :rows="3" placeholder="请输入备注"></el-input>
    </el-form-item>
    <el-form-item>
      <el-button type="primary" @click="handleSubmit">保存</el-button>
      <el-button @click="handleCancel">取消</el-button>
    </el-form-item>
  </el-form>
</template>

<script>
/**
 * 患者端页面：PatientForm。
 */

export default {
  name: 'PatientForm',
  props: {
    formData: {
      type: Object,
      default: null
    }
  },
  data() {
    return {
      form: {
        id: null,
        patientNo: '',
        name: '',
        gender: 1,
        birthDate: '',
        idCard: '',
        phone: '',
        emergencyContact: '',
        emergencyPhone: '',
        address: '',
        occupation: '',
        insuranceType: '',
        insuranceNo: '',
        remark: '',
        status: 1
      },
      rules: {
        name: [{ required: true, message: '请输入患者姓名', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        birthDate: [{ required: true, message: '请选择出生日期', trigger: 'change' }],
        phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
      }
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
  methods: {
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
        patientNo: '',
        name: '',
        gender: 1,
        birthDate: '',
        idCard: '',
        phone: '',
        emergencyContact: '',
        emergencyPhone: '',
        address: '',
        occupation: '',
        insuranceType: '',
        insuranceNo: '',
        remark: '',
        status: 1
      }
      if (this.$refs.form) {
        this.$refs.form.resetFields()
      }
    }
  }
}
</script>

