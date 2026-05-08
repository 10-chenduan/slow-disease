<template>
  <div class="dashboard">
    <Layout>
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <div class="stat-card stat-card-primary">
            <div class="stat-icon">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalPatients }}</div>
              <div class="stat-label">患者总数</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-success">
            <div class="stat-icon">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.activeRecords }}</div>
              <div class="stat-label">活跃档案</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-warning">
            <div class="stat-icon">
              <i class="el-icon-phone"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.needFollowUp }}</div>
              <div class="stat-label">待随访</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-info">
            <div class="stat-icon">
              <i class="el-icon-data-line"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.monthFollowUps }}</div>
              <div class="stat-label">本月随访</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 待随访列表 -->
      <div class="medical-card">
        <div class="medical-title">
          <i class="el-icon-warning medical-icon"></i>
          待随访患者
        </div>
        <el-table :data="needFollowUpList" stripe>
          <el-table-column prop="patient.name" label="患者姓名" width="120"></el-table-column>
          <el-table-column prop="diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
          <el-table-column prop="doctor.name" label="主治医生" width="120"></el-table-column>
          <el-table-column prop="nextFollowUpDate" label="计划随访日期" width="150">
            <template slot-scope="scope">
              {{ formatDate(scope.row.nextFollowUpDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="diagnosisDate" label="确诊日期" width="150">
            <template slot-scope="scope">
              {{ formatDate(scope.row.diagnosisDate) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button type="primary" size="mini" @click="goToFollowUp(scope.row)">
                开始随访
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </Layout>
  </div>
</template>

<script>
/**
 * 页面或模块：Dashboard。
 */

import Layout from '@/components/Layout.vue'
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'Dashboard',
  components: {
    Layout
  },
  data() {
    return {
      stats: {
        totalPatients: 0,
        activeRecords: 0,
        needFollowUp: 0,
        monthFollowUps: 0
      },
      needFollowUpList: []
    }
  },
  mounted() {
    this.loadDashboardData()
  },
  methods: {
    // 加载工作台数据
    async loadDashboardData() {
      try {
        // 加载待随访列表
        const res = await request.get('/admin/patient-record/need-follow-up')
        this.needFollowUpList = res.data || []
        this.stats.needFollowUp = this.needFollowUpList.length
        
        // 这里可以添加其他统计数据加载
        // TODO: 加载患者总数、活跃档案数、本月随访数等
      } catch (error) {
        this.$message.error('加载数据失败')
      }
    },
    // 格式化日期
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    // 跳转到随访页面
    goToFollowUp(record) {
      this.$router.push({
        path: '/follow-up',
        query: { patientRecordId: record.id }
      })
    }
  }
}
</script>

<style scoped>
.dashboard {
  height: 100%;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  background: #fff;
}

.stat-card-primary {
  border-left: 4px solid var(--primary-color);
}

.stat-card-success {
  border-left: 4px solid var(--success-color);
}

.stat-card-warning {
  border-left: 4px solid var(--warning-color);
}

.stat-card-info {
  border-left: 4px solid var(--info-color);
}

.stat-icon {
  font-size: 48px;
  margin-right: 20px;
  opacity: 0.8;
}

.stat-card-primary .stat-icon {
  color: var(--primary-color);
}

.stat-card-success .stat-icon {
  color: var(--success-color);
}

.stat-card-warning .stat-icon {
  color: var(--warning-color);
}

.stat-card-info .stat-icon {
  color: var(--info-color);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
}
</style>

