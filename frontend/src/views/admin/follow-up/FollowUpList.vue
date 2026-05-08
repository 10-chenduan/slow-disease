<template>
  <div class="follow-up-list">
    <!-- 搜索栏 -->
    <div class="medical-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="随访日期">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd">
          </el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新增随访</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 随访记录列表 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-phone medical-icon" style="color: var(--primary-color);"></i>
        随访记录列表
      </div>
      <el-table :data="followUpList" stripe v-loading="loading">
        <el-table-column prop="patientRecord.patient.name" label="患者姓名" width="120"></el-table-column>
        <el-table-column prop="patientRecord.diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
        <el-table-column prop="followUpDate" label="随访日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.followUpDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="followUpMethod" label="随访方式" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.followUpMethod === 1" type="primary">门诊</el-tag>
            <el-tag v-else-if="scope.row.followUpMethod === 2" type="success">电话</el-tag>
            <el-tag v-else-if="scope.row.followUpMethod === 3" type="warning">上门</el-tag>
            <el-tag v-else type="info">网络</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="doctor.name" label="随访医生" width="120"></el-table-column>
        <el-table-column prop="followUpResult" label="随访结果" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.followUpResult === 1" type="success">良好</el-tag>
            <el-tag v-else-if="scope.row.followUpResult === 2" type="primary">稳定</el-tag>
            <el-tag v-else-if="scope.row.followUpResult === 3" type="danger">恶化</el-tag>
            <el-tag v-else type="warning">需转诊</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="nextFollowUpDate" label="下次随访日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.nextFollowUpDate) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template slot-scope="scope">
            <div style="display:flex; justify-content:flex-end; align-items:center; gap:6px; flex-wrap:nowrap; white-space:nowrap;">
              <el-button type="primary" size="mini" @click="handleView(scope.row)">查看</el-button>
              <el-button type="warning" size="mini" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" size="mini" @click="handleDelete(scope.row)">删除</el-button>
            </div>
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

    <!-- 随访记录详情对话框 -->
    <el-dialog
      title="随访记录详情"
      :visible.sync="detailDialogVisible"
      width="900px">
      <FollowUpDetail v-if="detailDialogVisible" :record-id="currentRecordId"></FollowUpDetail>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 医生端页面：FollowUpList。
 */

import FollowUpDetail from './FollowUpDetail.vue'
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'AdminFollowUpList',
  components: {
    FollowUpDetail
  },
  data() {
    return {
      searchForm: {
        dateRange: []
      },
      followUpList: [],
      loading: false,
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      detailDialogVisible: false,
      currentRecordId: null
    }
  },
  mounted() {
    this.loadFollowUpList()
    // 如果URL中有patientRecordId参数，打开新增对话框
    if (this.$route.query.patientRecordId && this.$route.query.action === 'create') {
      this.handleAdd()
    }
  },
  methods: {
    // 加载随访记录列表
    async loadFollowUpList() {
      this.loading = true
      try {
        const params = {
          page: this.pagination.page,
          size: this.pagination.size
        }
        
        if (this.$route.query.patientRecordId) {
          params.patientRecordId = this.$route.query.patientRecordId
        }
        
        if (this.searchForm.dateRange && this.searchForm.dateRange.length === 2) {
          params.startDate = this.searchForm.dateRange[0]
          params.endDate = this.searchForm.dateRange[1]
        }
        
        const res = await request.get('/admin/follow-up-record/page', { params })
        this.followUpList = res.data.content || []
        this.pagination.total = res.data.totalElements || 0
      } catch (error) {
        this.$message.error('加载随访记录失败')
      } finally {
        this.loading = false
      }
    },
    // 搜索
    handleSearch() {
      this.pagination.page = 1
      this.loadFollowUpList()
    },
    // 重置
    handleReset() {
      this.searchForm.dateRange = []
      this.handleSearch()
    },
    // 新增
    handleAdd() {
      this.$router.push({
        path: '/admin/follow-up/create',
        query: this.$route.query
      })
    },
    // 查看
    handleView(row) {
      this.currentRecordId = row.id
      this.detailDialogVisible = true
    },
    // 编辑
    handleEdit(row) {
      this.$router.push({
        path: '/admin/follow-up/edit',
        query: { id: row.id }
      })
    },
    // 删除
    handleDelete(row) {
      this.$confirm('确定要删除该随访记录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/admin/follow-up-record/${row.id}`)
          this.$message.success('删除成功')
          this.loadFollowUpList()
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    // 格式化日期
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadFollowUpList()
    },
    // 当前页改变
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadFollowUpList()
    }
  }
}
</script>

<style scoped>
.follow-up-list {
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

