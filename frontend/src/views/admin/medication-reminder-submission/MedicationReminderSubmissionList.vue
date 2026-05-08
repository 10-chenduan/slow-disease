<template>
  <div class="submission-page">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-message medical-icon"></i>
        用药提醒回传
      </div>
      <el-form :inline="true" class="search-form">
        <el-form-item label="患者">
          <el-select
            v-model="filterPatientId"
            filterable
            remote
            clearable
            placeholder="姓名或编号搜索"
            :remote-method="searchPatients"
            :loading="patientSearchLoading"
            style="width: 260px"
            @clear="filterPatientId = null">
            <el-option
              v-for="p in patientOptions"
              :key="p.id"
              :label="`${p.name}（${p.patientNo}）`"
              :value="p.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadList">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="medical-card">
      <el-table :data="list" stripe border v-loading="loading" max-height="560">
        <el-table-column label="患者" min-width="140">
          <template slot-scope="scope">
            {{ patientLabel(scope.row.patientId) }}
          </template>
        </el-table-column>
        <el-table-column prop="medicationName" label="药品名称" width="140"></el-table-column>
        <el-table-column prop="dosage" label="用法用量" min-width="130"></el-table-column>
        <el-table-column prop="dueTime" label="应提醒时间" width="170">
          <template slot-scope="scope">{{ formatDateTime(scope.row.dueTime) }}</template>
        </el-table-column>
        <el-table-column prop="sentTime" label="发送时间" width="170">
          <template slot-scope="scope">{{ formatDateTime(scope.row.sentTime) }}</template>
        </el-table-column>
        <el-table-column label="患者反馈" min-width="160">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.remindStatus === 3" type="danger" size="small">预期未完成</el-tag>
            <el-tag v-else-if="scope.row.takenResult === 1" type="success" size="small">已服药</el-tag>
            <el-tag v-else type="info" size="small">待回复</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="patientSubmitTime" label="回复时间" width="170">
          <template slot-scope="scope">{{ formatDateTime(scope.row.patientSubmitTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
/**
 * 医生端：用药提醒回传（与随访记录分栏管理）
 */

import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'MedicationReminderSubmissionList',
  data() {
    return {
      loading: false,
      list: [],
      filterPatientId: null,
      patientOptions: [],
      patientSearchLoading: false,
      patientNameCache: {}
    }
  },
  mounted() {
    this.loadList()
  },
  methods: {
    async searchPatients(query) {
      if (!query) {
        this.patientOptions = []
        return
      }
      this.patientSearchLoading = true
      try {
        const res = await request.get('/admin/patient/page', {
          params: { name: query, page: 1, size: 20 }
        })
        this.patientOptions = res.data.content || []
      } catch (e) {
        this.$message.error('搜索患者失败')
      } finally {
        this.patientSearchLoading = false
      }
    },
    resetFilter() {
      this.filterPatientId = null
      this.patientOptions = []
      this.loadList()
    },
    async loadList() {
      this.loading = true
      try {
        const params = { limit: 500 }
        if (this.filterPatientId) {
          params.patientId = this.filterPatientId
        }
        const res = await request.get('/admin/medication-reminder-rule/submission/list', { params })
        this.list = res.data || []
        const ids = [...new Set(this.list.map(r => r.patientId).filter(Boolean))]
        await this.ensurePatientNames(ids)
      } catch (e) {
        this.$message.error('加载回传记录失败')
      } finally {
        this.loading = false
      }
    },
    async ensurePatientNames(ids) {
      for (const id of ids) {
        if (this.patientNameCache[id]) continue
        try {
          const r = await request.get(`/admin/patient/${id}`)
          const name = r.data?.name
          const no = r.data?.patientNo
          this.$set(this.patientNameCache, id, name ? `${name}（${no || id}）` : `患者#${id}`)
        } catch (e) {
          this.$set(this.patientNameCache, id, `患者#${id}`)
        }
      }
    },
    patientLabel(patientId) {
      if (!patientId) return '-'
      return this.patientNameCache[patientId] || `患者#${patientId}`
    },
    formatDateTime(date) {
      return date ? moment(date).format('YYYY-MM-DD HH:mm:ss') : '-'
    }
  }
}
</script>

<style scoped>
.submission-page {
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
  margin-bottom: 16px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}

.medical-icon {
  margin-right: 8px;
}

.search-form {
  margin-bottom: 0;
}
</style>
