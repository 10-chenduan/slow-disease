<template>
  <div class="follow-up-form">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-edit-outline medical-icon"></i>
        开始随访
      </div>

      <el-form :model="form" label-width="120">
        <el-form-item label="患者档案ID">
          <el-select
            v-model="form.patientRecordId"
            filterable
            placeholder="请选择患者档案"
            style="width: 100%;"
            @change="handlePatientRecordChange">
            <el-option
              v-for="item in patientRecordOptions"
              :key="item.id"
              :label="item.label"
              :value="item.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="随访日期">
          <el-date-picker
            v-model="form.followUpDate"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择随访日期"
            style="width: 100%;" />
        </el-form-item>

        <el-form-item label="随访方式">
          <el-select v-model="form.followUpMethod" placeholder="请选择随访方式" style="width: 100%;">
            <el-option :value="1" label="门诊"></el-option>
            <el-option :value="2" label="电话"></el-option>
            <el-option :value="3" label="上门"></el-option>
            <el-option :value="4" label="网络"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="随访医生ID">
          <el-input v-model="form.doctorId" disabled />
        </el-form-item>

        <el-form-item label="主诉">
          <el-input v-model="form.chiefComplaint" type="textarea" :rows="3" placeholder="填写主诉" />
        </el-form-item>
        <el-form-item label="现病史">
          <el-input v-model="form.presentIllness" type="textarea" :rows="3" placeholder="填写现病史" />
        </el-form-item>
        <el-form-item label="体格检查">
          <el-input v-model="form.physicalExamination" type="textarea" :rows="3" placeholder="填写体格检查" />
        </el-form-item>
        <el-form-item label="辅助检查结果">
          <el-input v-model="form.auxiliaryExamination" type="textarea" :rows="3" placeholder="填写辅助检查结果" />
        </el-form-item>
        <el-form-item label="诊断">
          <el-input v-model="form.diagnosis" type="textarea" :rows="2" placeholder="填写诊断" />
        </el-form-item>
        <el-form-item label="治疗方案">
          <el-input v-model="form.treatmentPlan" type="textarea" :rows="3" placeholder="填写治疗方案" />
        </el-form-item>
        <el-form-item label="医嘱">
          <el-input v-model="form.medicalAdvice" type="textarea" :rows="2" placeholder="填写医嘱" />
        </el-form-item>
        <el-form-item label="生活方式指导">
          <el-input v-model="form.lifestyleGuidance" type="textarea" :rows="2" placeholder="填写生活方式指导" />
        </el-form-item>

        <el-form-item label="下次随访日期">
          <el-date-picker
            v-model="form.nextFollowUpDate"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择下次随访日期"
            style="width: 100%;" />
        </el-form-item>

        <el-form-item label="随访结果">
          <el-select v-model="form.followUpResult" placeholder="请选择随访结果" style="width: 100%;">
            <el-option :value="1" label="良好"></el-option>
            <el-option :value="2" label="稳定"></el-option>
            <el-option :value="3" label="恶化"></el-option>
            <el-option :value="4" label="需转诊"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="可选备注" />
        </el-form-item>

        <div style="display:flex; justify-content:flex-end; gap: 10px; margin-top: 20px;">
          <el-button @click="handleCancel">取消</el-button>
          <el-button type="primary" :loading="saving" @click="handleSave">保存随访</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script>
/**
 * 医生端页面：FollowUpCreate。
 */

import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'AdminFollowUpCreate',
  data() {
    return {
      saving: false,
      patientRecordOptions: [],
      patientRecordMap: {},
      form: {
        patientRecordId: null,
        followUpDate: moment().format('YYYY-MM-DD'),
        followUpMethod: 1,
        doctorId: null,
        chiefComplaint: '',
        presentIllness: '',
        physicalExamination: '',
        auxiliaryExamination: '',
        diagnosis: '',
        treatmentPlan: '',
        medicalAdvice: '',
        lifestyleGuidance: '',
        nextFollowUpDate: '',
        followUpResult: 1,
        remark: ''
      }
    }
  },
  mounted() {
    this.initFromQuery()
  },
  methods: {
    async initFromQuery() {
      await this.loadPatientRecordOptions()
      const recordId = await this.resolvePatientRecordIdFromQuery()
      if (recordId) {
        this.form.patientRecordId = Number(recordId)
        this.handlePatientRecordChange(this.form.patientRecordId)
        return
      }
      if (!this.patientRecordOptions.length) {
        this.$message.error('暂无可用患者档案，无法创建随访')
      } else {
        this.$message.warning('未指定患者档案，请先选择后再创建随访')
      }
    },
    async loadPatientRecordOptions() {
      try {
        const res = await request.get('/admin/patient-record/page', {
          params: {
            page: 1,
            size: 500,
            recordStatus: 1
          }
        })
        const list = Array.isArray(res.data?.content) ? res.data.content : []
        this.patientRecordOptions = list.map(item => {
          const patientName = item?.patient?.name || `患者#${item.patientId || '-'}`
          const diseaseName = item?.diseaseType?.diseaseName || '未标注病种'
          return {
            id: item.id,
            doctorId: item?.doctorId || item?.doctor?.id || null,
            label: `${patientName} / 档案#${item.id} / ${diseaseName}`
          }
        })
        this.patientRecordMap = this.patientRecordOptions.reduce((acc, cur) => {
          acc[cur.id] = cur
          return acc
        }, {})
      } catch (error) {
        this.$message.error('加载患者档案列表失败')
      }
    },
    async resolvePatientRecordIdFromQuery() {
      const q = this.$route.query || {}
      if (q.patientRecordId) return q.patientRecordId
      if (!q.patientId) return null
      try {
        const res = await request.get(`/admin/patient-record/patient/${q.patientId}`)
        const list = Array.isArray(res.data) ? res.data : []
        if (!list.length) return null
        const preferred = list.find(i => i?.recordStatus === 1) || list[0]
        return preferred?.id || null
      } catch (error) {
        return null
      }
    },
    async handlePatientRecordChange(recordId) {
      if (!recordId) {
        this.form.doctorId = null
        return
      }
      const item = this.patientRecordMap[Number(recordId)]
      if (item?.doctorId) {
        this.form.doctorId = item.doctorId
        return
      }
      try {
        const res = await request.get(`/admin/patient-record/${recordId}`)
        const pr = res.data || {}
        this.form.doctorId = pr.doctorId || (pr.doctor ? pr.doctor.id : null)
      } catch (error) {
        this.form.doctorId = null
      }
    },
    handleCancel() {
      this.$router.push({
        path: '/admin/follow-up',
        query: { patientRecordId: this.form.patientRecordId }
      })
    },
    async handleSave() {
      if (!this.form.patientRecordId) {
        this.$message.error('请先选择患者档案')
        return
      }
      if (!this.form.doctorId) {
        this.$message.error('随访医生ID不能为空')
        return
      }
      this.saving = true
      try {
        const payload = {
          ...this.form,
          patientRecordId: Number(this.form.patientRecordId),
          doctorId: Number(this.form.doctorId)
        }
        await request.post('/admin/follow-up-record', payload)
        this.$message.success('随访已创建')
        this.$router.push({
          path: '/admin/follow-up',
          query: { patientRecordId: this.form.patientRecordId }
        })
      } catch (error) {
        this.$message.error(error.response?.data?.message || '保存失败')
      } finally {
        this.saving = false
      }
    }
  }
}
</script>

<style scoped>
.follow-up-form {
  padding: 20px;
  height: 100%;
  overflow: auto;
}

.medical-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  padding: 20px;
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

