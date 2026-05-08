<template>
  <Layout>
    <div class="patient-list">
      <!-- 搜索栏 -->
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
          </el-form-item>
        </el-form>
      </div>

      <!-- 患者列表 -->
      <div class="medical-card">
        <div class="medical-title">
          <i class="el-icon-user medical-icon"></i>
          患者列表
        </div>
        <el-table :data="patientList" stripe v-loading="loading">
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
          <el-table-column label="操作" width="200" fixed="right">
            <template slot-scope="scope">
              <el-button type="primary" size="mini" @click="handleView(scope.row)">查看</el-button>
              <el-button type="warning" size="mini" @click="handleEdit(scope.row)">编辑</el-button>
              <el-button type="danger" size="mini" @click="handleDelete(scope.row)">删除</el-button>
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
        width="800px"
        @close="handleDialogClose">
        <PatientForm
          v-if="dialogVisible"
          :form-data="currentPatient"
          @submit="handleSubmit"
          @cancel="dialogVisible = false">
        </PatientForm>
      </el-dialog>
    </div>
  </Layout>
</template>

<script>
/**
 * 患者端页面：PatientList。
 */

import Layout from '@/components/Layout.vue'
import PatientForm from './PatientForm.vue'
import request from '@/utils/request'

export default {
  name: 'PatientList',
  components: {
    Layout,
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
      dialogVisible: false,
      dialogTitle: '新增患者',
      currentPatient: null
    }
  },
  mounted() {
    this.loadPatientList()
  },
  methods: {
    // 加载患者列表
    async loadPatientList() {
      this.loading = true
      try {
        const res = await request.get('/admin/patient/page', {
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
    // 搜索
    handleSearch() {
      this.pagination.page = 1
      this.loadPatientList()
    },
    // 重置
    handleReset() {
      this.searchForm = {
        name: '',
        phone: '',
        patientNo: ''
      }
      this.handleSearch()
    },
    // 新增
    handleAdd() {
      this.dialogTitle = '新增患者'
      this.currentPatient = null
      this.dialogVisible = true
    },
    // 查看
    handleView(row) {
      this.$router.push(`/patient/detail/${row.id}`)
    },
    // 编辑
    handleEdit(row) {
      this.dialogTitle = '编辑患者'
      this.currentPatient = { ...row }
      this.dialogVisible = true
    },
    // 删除
    handleDelete(row) {
      this.$confirm('确定要删除该患者吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/admin/patient/${row.id}`)
          this.$message.success('删除成功')
          this.loadPatientList()
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    // 提交表单
    async handleSubmit(formData) {
      try {
        if (formData.id) {
          await request.put('/admin/patient', formData)
          this.$message.success('更新成功')
        } else {
          await request.post('/admin/patient', formData)
          this.$message.success('新增成功')
        }
        this.dialogVisible = false
        this.loadPatientList()
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    // 对话框关闭
    handleDialogClose() {
      this.currentPatient = null
    },
    // 分页大小改变
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadPatientList()
    },
    // 当前页改变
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

.pagination {
  margin-top: 20px;
  text-align: right;
}
</style>

