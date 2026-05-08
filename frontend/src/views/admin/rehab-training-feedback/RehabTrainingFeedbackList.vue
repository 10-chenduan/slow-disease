<template>
  <div class="rehab-feedback-page">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-camera medical-icon"></i>
        康复训练回传
      </div>
      <el-form :inline="true" class="search-form">
        <el-form-item label="患者档案ID">
          <el-input
            v-model="filterPatientRecordId"
            clearable
            placeholder="可选，精确筛选"
            style="width: 200px"
            @mousewheel.native.prevent>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="medical-card">
      <el-table :data="displayRows" stripe border v-loading="loading" max-height="560">
        <el-table-column prop="patientRecordId" label="档案ID" width="88"></el-table-column>
        <el-table-column label="患者" min-width="120">
          <template slot-scope="scope">{{ recordPatientLabel(scope.row.patientRecordId) }}</template>
        </el-table-column>
        <el-table-column prop="taskDate" label="任务日期" width="110">
          <template slot-scope="scope">{{ formatDate(scope.row.taskDate) }}</template>
        </el-table-column>
        <el-table-column prop="description" label="任务描述" min-width="160" show-overflow-tooltip></el-table-column>
        <el-table-column label="训练照片" width="220">
          <template slot-scope="scope">
            <el-image
              v-if="scope.row.photoUrl"
              style="width: 200px; height: 120px"
              :src="resolveUploadedAssetUrl(scope.row.photoUrl)"
              :preview-src-list="[resolveUploadedAssetUrl(scope.row.photoUrl)]"
              fit="cover">
              <div slot="error" class="image-slot">加载失败</div>
            </el-image>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="uploadTime" label="上传时间" width="170">
          <template slot-scope="scope">{{ formatDateTime(scope.row.uploadTime) }}</template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.page"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.size"
          layout="total, sizes, prev, pager, next"
          :total="pagination.total">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 医生端：康复训练回传（与随访记录分栏管理）
 */

import request from '@/utils/request'
import moment from 'moment'
import { resolveUploadedAssetUrl } from '@/utils/assetUrl'

export default {
  name: 'RehabTrainingFeedbackList',
  data() {
    return {
      loading: false,
      rawPage: { content: [], totalElements: 0 },
      displayRows: [],
      filterPatientRecordId: '',
      pagination: { page: 1, size: 20 },
      recordPatientCache: {}
    }
  },
  mounted() {
    this.loadPage()
  },
  methods: {
    resolveUploadedAssetUrl,
    parsePatientEvaluation(raw) {
      if (!raw) return {}
      if (typeof raw !== 'string') return raw
      const s = raw.trim()
      if (!s.startsWith('{')) {
        if (/^https?:\/\//i.test(s) || s.startsWith('/images/')) return { photoUrl: s }
        return { feedback: raw }
      }
      try {
        return JSON.parse(raw)
      } catch (e) {
        if (/^https?:\/\//i.test(s) || s.startsWith('/images/')) return { photoUrl: s }
        return { feedback: raw }
      }
    },
    resetFilter() {
      this.filterPatientRecordId = ''
      this.pagination.page = 1
      this.loadPage()
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadPage()
    },
    async loadPage() {
      this.loading = true
      try {
        const params = {
          taskType: 3,
          page: this.pagination.page,
          size: this.pagination.size
        }
        const idNum = this.filterPatientRecordId ? parseInt(this.filterPatientRecordId, 10) : NaN
        if (!Number.isNaN(idNum)) {
          params.patientRecordId = idNum
        }
        const res = await request.get('/admin/follow-up-task/page', { params })
        this.rawPage = res.data || { content: [], totalElements: 0 }
        const content = this.rawPage.content || []
        this.displayRows = content.map(t => {
          const parsed = this.parsePatientEvaluation(t.patientEvaluation)
          let photo = (parsed && parsed.photoUrl) || ''
          if (!photo && parsed && typeof parsed.feedback === 'string') {
            const f = parsed.feedback.trim()
            if (/^(\/images\/|https?:\/\/)/i.test(f)) photo = f
          }
          return {
            patientRecordId: t.patientRecordId,
            taskDate: t.taskDate,
            description: t.description,
            photoUrl: photo,
            uploadTime: parsed.uploadTime || ''
          }
        })
        this.pagination.total = this.rawPage.totalElements || 0
        const prIds = [...new Set(content.map(t => t.patientRecordId).filter(Boolean))]
        await this.ensureRecordPatients(prIds)
      } catch (e) {
        this.$message.error('加载康复训练回传失败')
      } finally {
        this.loading = false
      }
    },
    async ensureRecordPatients(ids) {
      for (const id of ids) {
        if (this.recordPatientCache[id]) continue
        try {
          const r = await request.get(`/admin/patient-record/${id}`)
          const name = r.data?.patient?.name
          this.$set(this.recordPatientCache, id, name || `档案#${id}`)
        } catch (e) {
          this.$set(this.recordPatientCache, id, `档案#${id}`)
        }
      }
    },
    recordPatientLabel(patientRecordId) {
      if (!patientRecordId) return '-'
      return this.recordPatientCache[patientRecordId] || `档案#${patientRecordId}`
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    formatDateTime(date) {
      return date ? moment(date).format('YYYY-MM-DD HH:mm:ss') : '-'
    },
    handleSizeChange(size) {
      this.pagination.size = size
      this.pagination.page = 1
      this.loadPage()
    },
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadPage()
    }
  }
}
</script>

<style scoped>
.rehab-feedback-page {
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

.pagination {
  margin-top: 16px;
  text-align: right;
}

.image-slot {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 200px;
  height: 120px;
  font-size: 12px;
  color: #909399;
  background: #f5f7fa;
}
</style>
