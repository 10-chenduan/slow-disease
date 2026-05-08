<template>
  <div class="patient-list">
    <div class="medical-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="患者姓名">
          <el-input v-model="searchForm.name" placeholder="请输入患者姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="联系电话">
          <el-input v-model="searchForm.phone" placeholder="请输入联系电话" clearable></el-input>
        </el-form-item>
        <el-form-item label="患者编号">
          <el-input v-model="searchForm.patientNo" placeholder="请输入患者编号" clearable></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">新增患者</el-button>
          <el-button
            type="primary"
            plain
            :disabled="!selectedPatients.length"
            @click="openBatchGroupDialog">
            批量加入分组 ({{ selectedPatients.length }})
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-user medical-icon"></i>
        患者列表
      </div>
      <el-table
        :data="patientList"
        stripe
        v-loading="loading"
        @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="48" align="center"></el-table-column>
        <el-table-column prop="patientNo" label="患者编号" width="150"></el-table-column>
        <el-table-column prop="name" label="姓名" width="120"></el-table-column>
        <el-table-column prop="gender" label="性别" width="80">
          <template slot-scope="scope">
            {{ scope.row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="80"></el-table-column>
        <el-table-column prop="phone" label="联系电话" width="150"></el-table-column>
        <el-table-column prop="address" label="住址" min-width="200" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template slot-scope="scope">
            <div class="row-actions">
              <el-button type="primary" size="mini" @click="handleView(scope.row)">查看</el-button>
              <el-button type="warning" size="mini" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" size="mini" @click="handleDelete(scope.row)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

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

    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="800px"
      @close="handleDialogClose">
      <PatientForm
        v-if="dialogVisible"
        :form-data="currentPatient"
        @submit="handleSubmit"
        @cancel="dialogVisible = false">
      </PatientForm>
    </el-dialog>

    <el-dialog title="批量加入分组" :visible.sync="batchGroupVisible" width="440px">
      <p class="batch-tip">已选 {{ selectedPatients.length }} 名患者，请选择目标分组：</p>
      <el-select v-model="batchTargetGroupId" placeholder="选择分组" style="width:100%" filterable>
        <el-option
          v-for="g in groups"
          :key="g.id"
          :label="`${g.groupName} (${g.patientCount || 0}人)`"
          :value="g.id">
        </el-option>
      </el-select>
      <span slot="footer">
        <el-button @click="batchGroupVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!batchTargetGroupId" @click="confirmBatchAdd">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 医生端页面：患者列表。
 */

import PatientForm from './PatientForm.vue'

export default {
  name: 'AdminPatientList',
  components: {
    PatientForm
  },
  data() {
    return {
      searchForm: {
        name: '',
        phone: '',
        patientNo: ''
      },
      patientList: [],
      loading: false,
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      selectedPatients: [],
      dialogVisible: false,
      dialogTitle: '新增患者',
      currentPatient: null,
      groups: [],
      batchGroupVisible: false,
      batchTargetGroupId: null
    }
  },
  mounted() {
    this.loadPatientList()
  },
  methods: {
    handleSelectionChange(rows) {
      this.selectedPatients = rows || []
    },
    async fetchGroupsForBatch() {
      try {
        const user = this.$store.state.user || {}
        let res
        if (user.role === 'doctor' && user.doctorId) {
          res = await this.$http.get(`/admin/patient-group/doctor/${user.doctorId}`)
        } else {
          res = await this.$http.get('/admin/patient-group/list')
        }
        this.groups = res.data || []
      } catch (e) {
        this.$message.error('加载分组列表失败')
        this.groups = []
      }
    },
    async openBatchGroupDialog() {
      if (!this.selectedPatients.length) {
        this.$message.warning('请先勾选患者')
        return
      }
      await this.fetchGroupsForBatch()
      this.batchTargetGroupId = null
      this.batchGroupVisible = true
    },
    async confirmBatchAdd() {
      if (!this.batchTargetGroupId) return
      const ids = this.selectedPatients.map(p => p.id)
      try {
        await this.$http.post(`/admin/patient-group/${this.batchTargetGroupId}/members/batch`, ids)
        this.$message.success('批量加入成功')
        this.batchGroupVisible = false
        this.selectedPatients = []
      } catch (e) {
        this.$message.error((e.response && e.response.data && e.response.data.message) || '批量加入失败')
      }
    },
    async loadPatientList() {
      this.loading = true
      try {
        const res = await this.$http.get('/admin/patient/page', {
          params: {
            ...this.searchForm,
            page: this.pagination.page,
            size: this.pagination.size
          }
        })
        this.patientList = res.data.content || []
        this.pagination.total = res.data.totalElements || 0
      } catch (error) {
        this.$message.error('加载患者列表失败')
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pagination.page = 1
      this.loadPatientList()
    },
    handleReset() {
      this.searchForm = {
        name: '',
        phone: '',
        patientNo: ''
      }
      this.handleSearch()
    },
    handleAdd() {
      this.dialogTitle = '新增患者'
      this.currentPatient = null
      this.dialogVisible = true
    },
    handleView(row) {
      this.$router.push(`/admin/patient/detail/${row.id}`)
    },
    handleEdit(row) {
      this.dialogTitle = '编辑患者'
      this.currentPatient = { ...row }
      this.dialogVisible = true
    },
    handleDelete(row) {
      this.$confirm('确定要删除该患者吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await this.$http.delete(`/admin/patient/${row.id}`)
          this.$message.success('删除成功')
          this.loadPatientList()
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    async handleSubmit(formData) {
      try {
        if (formData.id) {
          await this.$http.put('/admin/patient', formData)
          this.$message.success('更新成功')
        } else {
          await this.$http.post('/admin/patient', formData)
          this.$message.success('新增成功')
        }
        this.dialogVisible = false
        this.loadPatientList()
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    handleDialogClose() {
      this.currentPatient = null
    },
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadPatientList()
    },
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadPatientList()
    }
  }
}
</script>

<style scoped>
.patient-list {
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

.row-actions {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 6px;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.batch-tip {
  margin-bottom: 12px;
  color: #606266;
}
</style>
