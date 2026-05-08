<template>
  <div class="follow-up-plan-list">
    <!-- 搜索栏 -->
    <div class="medical-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="患者姓名">
          <el-input v-model="searchForm.patientName" placeholder="请输入患者姓名" clearable style="width: 150px"></el-input>
        </el-form-item>
        <el-form-item label="计划状态">
          <el-select v-model="searchForm.planStatus" placeholder="请选择状态" clearable style="width: 150px">
            <el-option label="进行中" :value="1"></el-option>
            <el-option label="已完成" :value="2"></el-option>
            <el-option label="已暂停" :value="3"></el-option>
            <el-option label="已取消" :value="4"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="计划类型">
          <el-select v-model="searchForm.planType" placeholder="请选择类型" clearable style="width: 150px">
            <el-option label="定期随访" :value="1"></el-option>
            <el-option label="紧急随访" :value="2"></el-option>
            <el-option label="专项检查" :value="3"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="el-icon-search" @click="handleSearch">查询</el-button>
          <el-button icon="el-icon-refresh" @click="handleReset">重置</el-button>
          <el-button type="success" icon="el-icon-plus" @click="handleAdd">新建计划</el-button>
          <el-button type="warning" icon="el-icon-document-copy" 
                     :disabled="selectedRows.length === 0" 
                     @click="handleBatchCopy">批量复制</el-button>
          <el-button type="danger" icon="el-icon-delete" 
                     :disabled="selectedRows.length === 0" 
                     @click="handleBatchDelete">批量删除</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 随访计划列表 -->
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-date medical-icon" style="color: var(--primary-color);"></i>
        随访计划列表
      </div>
      <el-table :data="followUpPlanList" stripe v-loading="loading"
                @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="planName" label="计划名称" min-width="130" show-overflow-tooltip></el-table-column>
        <el-table-column prop="patientRecord.patient.name" label="患者姓名" min-width="90"></el-table-column>
        <el-table-column prop="patientRecord.diseaseType.diseaseName" label="疾病类型" min-width="90"></el-table-column>
        <el-table-column prop="doctor.name" label="负责医生" min-width="90"></el-table-column>
        <el-table-column prop="planType" label="计划类型" min-width="90">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.planType === 1" type="primary" size="small">定期随访</el-tag>
            <el-tag v-else-if="scope.row.planType === 2" type="danger" size="small">紧急随访</el-tag>
            <el-tag v-else-if="scope.row.planType === 3" type="warning" size="small">专项检查</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startDate" label="开始日期" min-width="100">
          <template slot-scope="scope">
            {{ formatDate(scope.row.startDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="endDate" label="结束日期" min-width="100">
          <template slot-scope="scope">
            {{ formatDate(scope.row.endDate) }}
          </template>
        </el-table-column>
        <el-table-column prop="frequency" label="频率（天）" min-width="80"></el-table-column>
        <el-table-column prop="nextFollowUpDate" label="下次随访" min-width="100">
          <template slot-scope="scope">
            <span :style="{color: isOverdue(scope.row.nextFollowUpDate) ? '#f56c6c' : ''}">
              {{ formatDate(scope.row.nextFollowUpDate) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="planStatus" label="状态" min-width="80">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.planStatus === 1" type="success" size="small">进行中</el-tag>
            <el-tag v-else-if="scope.row.planStatus === 2" type="info" size="small">已完成</el-tag>
            <el-tag v-else-if="scope.row.planStatus === 3" type="warning" size="small">已暂停</el-tag>
            <el-tag v-else type="danger" size="small">已取消</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="140">
          <template slot-scope="scope">
            <el-dropdown @command="handleCommand" trigger="click">
              <el-button type="primary" size="mini">
                操作 <i class="el-icon-arrow-down el-icon--right"></i>
              </el-button>
              <el-dropdown-menu slot="dropdown">
                <el-dropdown-item :command="{action: 'view', row: scope.row}">
                  <i class="el-icon-view"></i> 查看详情
                </el-dropdown-item>
                <el-dropdown-item :command="{action: 'edit', row: scope.row}">
                  <i class="el-icon-edit"></i> 编辑计划
                </el-dropdown-item>
                <el-dropdown-item :command="{action: 'generate', row: scope.row}" 
                                  v-if="scope.row.planStatus === 1">
                  <i class="el-icon-plus"></i> 生成任务
                </el-dropdown-item>
                <el-dropdown-item :command="{action: 'copy', row: scope.row}">
                  <i class="el-icon-document-copy"></i> 复制计划
                </el-dropdown-item>
                <el-dropdown-item :command="{action: 'status', row: scope.row}" divided>
                  <i class="el-icon-setting"></i> 更新状态
                </el-dropdown-item>
                <el-dropdown-item :command="{action: 'delete', row: scope.row}" 
                                  style="color: #f56c6c;" divided>
                  <i class="el-icon-delete"></i> 删除计划
                </el-dropdown-item>
              </el-dropdown-menu>
            </el-dropdown>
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

      <!-- 随访计划详情/编辑弹窗 -->
      <el-dialog
        :title="planDialogTitle"
        :visible.sync="planDialogVisible"
        width="920px"
        @close="handlePlanDialogClose">
        <div v-if="planDialogLoading" style="text-align:center; padding: 40px;">
          <i class="el-icon-loading"></i> 加载中...
        </div>
        <div v-else>
          <el-form :model="planForm" label-width="120">
            <el-form-item label="计划名称">
              <el-input v-model="planForm.planName" :disabled="planDialogReadOnly" />
            </el-form-item>

            <el-form-item label="计划类型">
              <el-select v-model="planForm.planType" :disabled="planDialogReadOnly" style="width: 100%;">
                <el-option :value="1" label="定期随访"></el-option>
                <el-option :value="2" label="紧急随访"></el-option>
                <el-option :value="3" label="专项检查"></el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="频率（天）">
              <el-input-number v-model="planForm.frequency" :disabled="planDialogReadOnly" :min="1" style="width: 100%;" />
            </el-form-item>

            <el-form-item label="下次随访日期">
              <el-date-picker
                v-model="planForm.nextFollowUpDate"
                type="date"
                value-format="yyyy-MM-dd"
                :disabled="planDialogReadOnly"
                style="width: 100%;" />
            </el-form-item>

            <el-form-item label="状态">
              <el-select v-model="planForm.planStatus" :disabled="planDialogReadOnly" style="width: 100%;">
                <el-option :value="1" label="进行中"></el-option>
                <el-option :value="2" label="已完成"></el-option>
                <el-option :value="3" label="已暂停"></el-option>
                <el-option :value="4" label="已取消"></el-option>
              </el-select>
            </el-form-item>

            <el-form-item label="描述">
              <el-input
                v-model="planForm.description"
                type="textarea"
                :rows="4"
                :disabled="planDialogReadOnly"
                placeholder="计划描述（可选）" />
            </el-form-item>

            <el-form-item label="开始日期">
              <el-date-picker
                v-model="planForm.startDate"
                type="date"
                value-format="yyyy-MM-dd"
                disabled
                style="width: 100%;" />
            </el-form-item>

            <el-form-item label="结束日期">
              <el-date-picker
                v-model="planForm.endDate"
                type="date"
                value-format="yyyy-MM-dd"
                disabled
                style="width: 100%;" />
            </el-form-item>

            <el-form-item label="患者档案ID">
              <el-input v-model="planForm.patientRecordId" :disabled="planDialogReadOnly || !isCreatingPlan" />
            </el-form-item>
            <el-form-item label="负责医生ID">
              <el-input v-model="planForm.doctorId" :disabled="planDialogReadOnly || !isCreatingPlan" />
            </el-form-item>
          </el-form>

          <div style="display:flex; justify-content:flex-end; gap: 10px; margin-top: 20px;">
            <el-button @click="planDialogVisible = false">关闭</el-button>
            <el-button
              v-if="!planDialogReadOnly"
              type="primary"
              :loading="planSaving"
              @click="handlePlanSave">保存</el-button>
          </div>
        </div>
      </el-dialog>
    </div>
  </div>
</template>

<script>
/**
 * 医生端页面：FollowUpPlanList。
 */

import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'AdminFollowUpPlanList',
  data() {
    return {
      searchForm: {
        patientName: '',
        planStatus: null,
        planType: null,
        doctorId: null
      },
      followUpPlanList: [],
      selectedRows: [],
      loading: false,
      // 随访计划详情/编辑弹窗状态
      planDialogVisible: false,
      planDialogLoading: false,
      planDialogReadOnly: true,
      isCreatingPlan: false,
      planDialogTitle: '',
      planSaving: false,
      planForm: {
        id: null,
        patientRecordId: null,
        doctorId: null,
        planName: '',
        planType: 1,
        startDate: null,
        endDate: null,
        frequency: 7,
        nextFollowUpDate: null,
        planStatus: 1,
        description: ''
      },
      pagination: {
        page: 1,
        size: 10,
        total: 0
      }
    }
  },
  mounted() {
    this.loadFollowUpPlanList()
  },
  methods: {
    // 加载随访计划列表
    async loadFollowUpPlanList() {
      this.loading = true
      try {
        const params = {
          patientRecordId: null,
          doctorId: this.searchForm.doctorId || null,
          planStatus: this.searchForm.planStatus || null,
          planType: this.searchForm.planType || null,
          page: this.pagination.page,
          size: this.pagination.size
        }
        
        const res = await request.get('/admin/follow-up-plan/page', { params })
        let list = res.data.content || []
        
        // 如果搜索了患者姓名，在前端过滤
        if (this.searchForm.patientName) {
          list = list.filter(plan => {
            const patientName = plan.patientRecord?.patient?.name || ''
            return patientName.includes(this.searchForm.patientName)
          })
        }
        
        this.followUpPlanList = list
        this.pagination.total = res.data.totalElements || 0
      } catch (error) {
        console.error('加载随访计划列表失败', error)
        this.$message.error('加载随访计划列表失败')
      } finally {
        this.loading = false
      }
    },
    // 搜索
    handleSearch() {
      this.pagination.page = 1
      this.loadFollowUpPlanList()
    },
    // 重置
    handleReset() {
      this.searchForm = {
        patientName: '',
        planStatus: null,
        planType: null,
        doctorId: null
      }
      this.handleSearch()
    },
    // 新增
    handleAdd() {
      this.planDialogReadOnly = false
      this.isCreatingPlan = true
      this.planDialogTitle = '新建随访计划'
      this.planDialogVisible = true
      this.planDialogLoading = false
      this.planSaving = false
      const today = moment().format('YYYY-MM-DD')
      this.planForm = {
        id: null,
        patientRecordId: null,
        doctorId: null,
        planName: '',
        planType: 1,
        startDate: today,
        endDate: null,
        frequency: 7,
        nextFollowUpDate: today,
        planStatus: 1,
        description: ''
      }
    },
    // 查看
    handleView(row) {
      this.planDialogReadOnly = true
      this.isCreatingPlan = false
      this.planDialogTitle = '随访计划详情'
      this.planDialogVisible = true
      this.planDialogLoading = true
      this.planSaving = false
      this.loadPlanDialogDetail(row.id)
    },
    // 编辑
    handleEdit(row) {
      this.planDialogReadOnly = false
      this.isCreatingPlan = false
      this.planDialogTitle = '编辑随访计划'
      this.planDialogVisible = true
      this.planDialogLoading = true
      this.planSaving = false
      this.loadPlanDialogDetail(row.id)
    },
    // 加载详情/编辑数据
    async loadPlanDialogDetail(planId) {
      try {
        const res = await request.get(`/admin/follow-up-plan/${planId}`)
        const plan = res.data || {}
        // 兼容日期字符串/空值
        this.planForm = {
          id: plan.id,
          patientRecordId: plan.patientRecordId || (plan.patientRecord ? plan.patientRecord.id : null),
          doctorId: plan.doctorId || (plan.doctor ? plan.doctor.id : null),
          planName: plan.planName || '',
          planType: plan.planType || 1,
          startDate: plan.startDate || null,
          endDate: plan.endDate || null,
          frequency: plan.frequency || 7,
          nextFollowUpDate: plan.nextFollowUpDate || null,
          planStatus: plan.planStatus || 1,
          description: plan.description || ''
        }
      } catch (error) {
        this.$message.error(error.response?.data?.message || '加载计划失败')
        this.planDialogVisible = false
      } finally {
        this.planDialogLoading = false
      }
    },
    handlePlanDialogClose() {
      this.planDialogVisible = false
      this.planDialogLoading = false
      this.isCreatingPlan = false
      this.planSaving = false
      this.planForm = {
        id: null,
        patientRecordId: null,
        doctorId: null,
        planName: '',
        planType: 1,
        startDate: null,
        endDate: null,
        frequency: 7,
        nextFollowUpDate: null,
        planStatus: 1,
        description: ''
      }
    },
    async handlePlanSave() {
      if (this.planDialogReadOnly) return
      if (!this.planForm.planName) {
        this.$message.error('计划名称不能为空')
        return
      }
      if (!this.planForm.patientRecordId) {
        this.$message.error('患者档案ID不能为空')
        return
      }
      if (!this.planForm.doctorId) {
        this.$message.error('负责医生ID不能为空')
        return
      }
      if (!this.isCreatingPlan && !this.planForm.id) {
        this.$message.error('计划ID缺失，无法保存')
        return
      }
      this.planSaving = true
      try {
        const payload = {
          ...this.planForm,
          patientRecordId: Number(this.planForm.patientRecordId),
          doctorId: Number(this.planForm.doctorId),
          startDate: this.planForm.startDate || null,
          endDate: this.planForm.endDate || null,
          nextFollowUpDate: this.planForm.nextFollowUpDate || null
        }
        if (this.isCreatingPlan) {
          await request.post('/admin/follow-up-plan', payload)
          this.$message.success('计划创建成功')
        } else {
          await request.put('/admin/follow-up-plan', payload)
          this.$message.success('计划保存成功')
        }
        this.planDialogVisible = false
        this.pagination.page = 1
        this.loadFollowUpPlanList()
      } catch (error) {
        this.$message.error(error.response?.data?.message || '保存失败')
      } finally {
        this.planSaving = false
      }
    },
    // 统一操作处理
    handleCommand(command) {
      const { action, row } = command
      switch (action) {
        case 'view':
          this.handleView(row)
          break
        case 'edit':
          this.handleEdit(row)
          break
        case 'generate':
          this.handleGenerateTask(row)
          break
        case 'copy':
          this.handleCopy(row)
          break
        case 'status':
          this.handleUpdateStatus(row)
          break
        case 'delete':
          this.handleDelete(row)
          break
      }
    },
    // 删除
    handleDelete(row) {
      this.$confirm('确定要删除该随访计划吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await request.delete(`/admin/follow-up-plan/${row.id}`)
          this.$message.success('删除成功')
          this.loadFollowUpPlanList()
        } catch (error) {
          this.$message.error(error.response?.data?.message || '删除失败')
        }
      })
    },
    // 生成任务
    async handleGenerateTask(row) {
      try {
        await request.post(`/admin/follow-up-plan/${row.id}/generate-task`)
        this.$message.success('任务生成成功')
        this.loadFollowUpPlanList()
      } catch (error) {
        this.$message.error(error.response?.data?.message || '生成任务失败')
      }
    },
    // 复制计划
    handleCopy(row) {
      this.$prompt('请输入新计划名称', '复制随访计划', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputValue: `${row.planName}_副本`
      }).then(async ({ value }) => {
        try {
          const newPlan = {
            ...row,
            id: undefined,
            planName: value,
            planStatus: 1,
            startDate: new Date().toISOString().split('T')[0],
            nextFollowUpDate: new Date().toISOString().split('T')[0]
          }
          await request.post('/admin/follow-up-plan', newPlan)
          this.$message.success('复制成功')
          this.loadFollowUpPlanList()
        } catch (error) {
          this.$message.error('复制失败')
        }
      })
    },
    // 更新状态
    handleUpdateStatus(row) {
      const statusOptions = [
        { label: '进行中', value: 1 },
        { label: '已完成', value: 2 },
        { label: '已暂停', value: 3 },
        { label: '已取消', value: 4 }
      ]
      this.$prompt('请选择新状态', '更新计划状态', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'select',
        inputOptions: statusOptions,
        inputValue: row.planStatus
      }).then(async ({ value }) => {
        try {
          await request.put(`/admin/follow-up-plan/${row.id}/status`, null, {
            params: { status: value }
          })
          this.$message.success('状态更新成功')
          this.loadFollowUpPlanList()
        } catch (error) {
          this.$message.error('状态更新失败')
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
      this.loadFollowUpPlanList()
    },
    // 当前页改变
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadFollowUpPlanList()
    },
    // 判断是否逾期
    isOverdue(date) {
      if (!date) return false
      return new Date(date) < new Date()
    },
    // 表格选择变化
    handleSelectionChange(selection) {
      this.selectedRows = selection
    },
    // 批量复制
    async handleBatchCopy() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请选择要复制的计划')
        return
      }
      this.$confirm(`确定要复制选中的 ${this.selectedRows.length} 个计划吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(async () => {
        try {
          let successCount = 0
          for (const row of this.selectedRows) {
            try {
              const newPlan = {
                ...row,
                id: undefined,
                planName: `${row.planName}_副本`,
                planStatus: 1,
                startDate: new Date().toISOString().split('T')[0],
                nextFollowUpDate: new Date().toISOString().split('T')[0]
              }
              await request.post('/admin/follow-up-plan', newPlan)
              successCount++
            } catch (error) {
              console.error('复制失败', row.id, error)
            }
          }
          this.$message.success(`成功复制 ${successCount} 个计划`)
          this.loadFollowUpPlanList()
          this.selectedRows = []
        } catch (error) {
          this.$message.error('批量复制失败')
        }
      })
    },
    // 批量删除
    handleBatchDelete() {
      if (this.selectedRows.length === 0) {
        this.$message.warning('请选择要删除的计划')
        return
      }
      this.$confirm(`确定要删除选中的 ${this.selectedRows.length} 个计划吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          let successCount = 0
          let failCount = 0
          for (const row of this.selectedRows) {
            try {
              await request.delete(`/admin/follow-up-plan/${row.id}`)
              successCount++
            } catch (error) {
              failCount++
              console.error('删除失败', row.id, error)
            }
          }
          if (failCount > 0) {
            this.$message.warning(`成功删除 ${successCount} 个，失败 ${failCount} 个`)
          } else {
            this.$message.success(`成功删除 ${successCount} 个计划`)
          }
          this.loadFollowUpPlanList()
          this.selectedRows = []
        } catch (error) {
          this.$message.error('批量删除失败')
        }
      })
    }
  }
}
</script>

<style scoped>
.follow-up-plan-list {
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

