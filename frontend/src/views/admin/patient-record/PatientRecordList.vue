<template>
  <div class="patient-record-list">
    <!-- 搜索栏 -->
    <div class="medical-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="患者姓名">
          <el-input v-model="searchForm.patientName" placeholder="请输入患者姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="疾病类型">
          <el-select v-model="searchForm.diseaseTypeId" placeholder="请选择疾病类型" clearable style="width: 200px">
            <el-option
              v-for="item in diseaseTypeList"
              :key="item.id"
              :label="item.diseaseName"
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="档案状态">
          <el-select v-model="searchForm.recordStatus" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="随访中" :value="1"></el-option>
            <el-option label="已结束" :value="2"></el-option>
            <el-option label="已归档" :value="0"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新建档案</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 档案列表 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-document medical-icon"></i>
        患者档案列表
      </div>
      <el-table :data="recordList" stripe v-loading="loading">
        <el-table-column prop="patient.name" label="患者姓名" width="120"></el-table-column>
        <el-table-column prop="patient.patientNo" label="患者编号" width="150"></el-table-column>
        <el-table-column prop="diseaseType.diseaseName" label="疾病类型" width="150"></el-table-column>
        <el-table-column prop="doctor.name" label="主治医生" width="120"></el-table-column>
        <el-table-column prop="diagnosisDate" label="确诊日期" width="150">
          <template slot-scope="scope">
            {{ formatDate(scope.row.diagnosisDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="nextFollowUpDate" label="下次随访日期" width="150">
          <template slot-scope="scope">
            <span :style="{ color: isOverdue(scope.row.nextFollowUpDate) ? 'red' : '' }">
              {{ formatDate(scope.row.nextFollowUpDate) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="recordStatus" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.recordStatus === 1" type="success">随访中</el-tag>
            <el-tag v-else-if="scope.row.recordStatus === 2" type="warning">已结束</el-tag>
            <el-tag v-else type="info">已归档</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="320" fixed="right">
          <template slot-scope="scope">
            <div style="display:flex; justify-content:flex-end; align-items:center; gap:6px; flex-wrap:nowrap; white-space:nowrap;">
              <el-button type="primary" size="mini" @click="handleView(scope.row)">查看</el-button>
              <el-button type="success" size="mini" @click="handleFollowUp(scope.row)">随访</el-button>
              <el-button type="warning" size="mini" @click="handleEdit(scope.row)">编辑</el-button>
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="900px"
      @close="handleDialogClose">
      <PatientRecordForm
        v-if="dialogVisible"
        :form-data="currentRecord"
        @submit="handleSubmit"
        @cancel="dialogVisible = false">
      </PatientRecordForm>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 医生端页面：PatientRecordList。
 */

import PatientRecordForm from './PatientRecordForm.vue'
import moment from 'moment'

export default {
  name: 'AdminPatientRecordList',
  components: {
    PatientRecordForm
  },
  data() {
    return {
      searchForm: {
        patientName: '',
        diseaseTypeId: null,
        recordStatus: null
      },
      recordList: [],
      diseaseTypeList: [],
      loading: false,
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '新建档案',
      currentRecord: null
    }
  },
  mounted() {
    this.loadDiseaseTypeList()
    this.loadRecordList()
  },
  methods: {
    // 加载疾病类型列表
    async loadDiseaseTypeList() {
      try {
        const res = await this.$http.get('/admin/disease-type/list')
        this.diseaseTypeList = res.data || []
      } catch (error) {
        console.error('加载疾病类型失败', error)
      }
    },
    // 加载档案列表
    async loadRecordList() {
      this.loading = true
      try {
        const params = {
          ...this.searchForm,
          page: this.pagination.page,
          size: this.pagination.size
        }
        
        // 如果URL中有patientId参数，添加到搜索条件
        if (this.$route.query.patientId) {
          params.patientId = this.$route.query.patientId
        }
        
        const res = await this.$http.get('/admin/patient-record/page', { params })
        this.recordList = res.data.content || []
        this.pagination.total = res.data.totalElements || 0
      } catch (error) {
        this.$message.error('加载档案列表失败')
      } finally {
        this.loading = false
      }
    },
    // 搜索
    handleSearch() {
      this.pagination.page = 1
      this.loadRecordList()
    },
    // 重置
    handleReset() {
      this.searchForm = {
        patientName: '',
        diseaseTypeId: null,
        recordStatus: null
      }
      this.handleSearch()
    },
    // 新增
    handleAdd() {
      this.dialogTitle = '新建档案'
      this.currentRecord = null
      this.dialogVisible = true
    },
    // 查看
    handleView(row) {
      this.dialogTitle = '档案详情'
      this.currentRecord = { ...row }
      this.dialogVisible = true
    },
    // 随访
    handleFollowUp(row) {
      this.$router.push({
        path: '/admin/follow-up',
        query: { patientRecordId: row.id, action: 'create' }
      })
    },
    // 编辑
    handleEdit(row) {
      this.dialogTitle = '编辑档案'
      this.currentRecord = { ...row }
      this.dialogVisible = true
    },
    // 格式化日期
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    // 判断是否逾期
    isOverdue(date) {
      if (!date) return false
      return moment(date).isBefore(moment(), 'day')
    },
    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadRecordList()
    },
    // 当前页改变
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadRecordList()
    },
    // 提交表单
    async handleSubmit(formData) {
      try {
        if (formData.id) {
          await this.$http.put('/admin/patient-record', formData)
          this.$message.success('更新成功')
        } else {
          await this.$http.post('/admin/patient-record', formData)
          this.$message.success('新增成功')
        }
        this.dialogVisible = false
        this.loadRecordList()
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    // 对话框关闭
    handleDialogClose() {
      this.currentRecord = null
    }
  }
}
</script>

<style scoped>
.patient-record-list {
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

