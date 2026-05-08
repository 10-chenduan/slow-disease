<template>
  <div class="risk-assessment-list">
    <!-- 搜索栏 -->
    <div class="medical-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="患者姓名">
          <el-input v-model="searchForm.patientName" placeholder="请输入患者姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="风险等级">
          <el-select v-model="searchForm.riskLevel" placeholder="请选择风险等级" clearable style="width: 150px">
            <el-option label="低风险" :value="1"></el-option>
            <el-option label="中风险" :value="2"></el-option>
            <el-option label="高风险" :value="3"></el-option>
            <el-option label="极高风险" :value="4"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 风险评估列表 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-warning medical-icon"></i>
        健康风险评估
      </div>
      <el-table :data="riskAssessmentList" stripe v-loading="loading">
        <el-table-column prop="patient.name" label="患者姓名" width="120"></el-table-column>
        <el-table-column prop="patientRecord.diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
        <el-table-column prop="overallRiskLevel" label="风险等级" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.overallRiskLevel === 1" type="success">低风险</el-tag>
            <el-tag v-else-if="scope.row.overallRiskLevel === 2" type="warning">中风险</el-tag>
            <el-tag v-else-if="scope.row.overallRiskLevel === 3" type="danger">高风险</el-tag>
            <el-tag v-else type="danger">极高风险</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskScore" label="风险评分" width="120"></el-table-column>
        <el-table-column prop="assessmentDate" label="评估日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.assessmentDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="mainRiskFactors" label="风险因素" min-width="200">
          <template slot-scope="scope">
            {{ scope.row.mainRiskFactors || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="handleView(scope.row)">查看</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pagination.page"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pagination.size"
          layout="total, sizes, prev, pager, next, jumper"
          :total="pagination.total">
        </el-pagination>
      </div>
    </div>

    <!-- 风险评估详情弹窗 -->
    <el-dialog
      title="健康风险评估详情"
      :visible.sync="viewDialogVisible"
      width="900px"
      @close="handleViewDialogClose">
      <div v-if="viewLoading" style="text-align: center; padding: 40px;">
        <i class="el-icon-loading"></i> 加载中...
      </div>
      <div v-else>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="评估日期">{{ viewModel.assessmentDate ? formatDate(viewModel.assessmentDate) : '-' }}</el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag v-if="viewModel.overallRiskLevel === 1" type="success">低风险</el-tag>
            <el-tag v-else-if="viewModel.overallRiskLevel === 2" type="warning">中风险</el-tag>
            <el-tag v-else-if="viewModel.overallRiskLevel === 3" type="danger">高风险</el-tag>
            <el-tag v-else type="danger">极高风险</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="风险评分">{{ viewModel.riskScore || '-' }}</el-descriptions-item>
          <el-descriptions-item label="主要风险因素">{{ viewModel.mainRiskFactors || '-' }}</el-descriptions-item>
          <el-descriptions-item label="建议措施" :span="2">{{ viewModel.recommendations || '-' }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 医生端页面：RiskAssessmentList。
 */

import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'AdminRiskAssessmentList',
  data() {
    return {
      searchForm: {
        patientName: '',
        riskLevel: null
      },
      riskAssessmentList: [],
      loading: false,
      viewDialogVisible: false,
      viewLoading: false,
      viewModel: {},
      pagination: {
        page: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadRiskAssessmentList()
  },
  methods: {
    // 加载风险评估列表
    async loadRiskAssessmentList() {
      this.loading = true
      try {
        const params = {
          ...this.searchForm,
          page: this.pagination.page,
          size: this.pagination.size
        }
        
        const res = await request.get('/admin/health-risk-assessment/page', { params })
        this.riskAssessmentList = res.data.content || []
        this.pagination.total = res.data.totalElements || 0
      } catch (error) {
        this.$message.error('加载风险评估列表失败')
      } finally {
        this.loading = false
      }
    },
    // 搜索
    handleSearch() {
      this.pagination.page = 1
      this.loadRiskAssessmentList()
    },
    // 重置
    handleReset() {
      this.searchForm = {
        patientName: '',
        riskLevel: null
      }
      this.handleSearch()
    },
    // 查看
    handleView(row) {
      // 通过详情接口拉取评估详情并展示
      this.viewDialogVisible = true
      this.viewLoading = true
      this.viewModel = {}
      this.loadViewDetail(row.id)
    },
    async loadViewDetail(id) {
      try {
        const res = await request.get(`/admin/health-risk-assessment/${id}`)
        this.viewModel = res.data || {}
      } catch (error) {
        this.$message.error('加载详情失败')
      } finally {
        this.viewLoading = false
      }
    },
    handleViewDialogClose() {
      this.viewLoading = false
      this.viewModel = {}
    },
    // 格式化日期
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadRiskAssessmentList()
    },
    // 当前页改变
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadRiskAssessmentList()
    }
  }
}
</script>

<style scoped>
.risk-assessment-list {
  height: 100%;
}

.search-form {
  margin-bottom: 0;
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

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>

