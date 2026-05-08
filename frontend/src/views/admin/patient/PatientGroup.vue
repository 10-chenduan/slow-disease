<template>
  <div class="patient-group-page">
    <div class="medical-card group-toolbar">
      <el-button type="success" icon="el-icon-plus" @click="openCreateGroup">新建分组</el-button>
      <el-button icon="el-icon-refresh" @click="loadGroups">刷新</el-button>
      <span class="hint-text">分组可用于用药提醒规则等场景的批量匹配；医生默认仅可见本人创建的分组。</span>
    </div>

    <el-row :gutter="16" class="group-layout">
      <el-col :xs="24" :sm="24" :md="9">
        <div class="medical-card group-list-card">
          <div class="sub-title">分组列表</div>
          <el-table
            ref="groupTable"
            :data="groups"
            v-loading="groupsLoading"
            highlight-current-row
            size="small"
            height="420"
            @current-change="onGroupRowChange"
            empty-text="暂无分组，请先新建">
            <el-table-column prop="groupName" label="名称" min-width="110" show-overflow-tooltip></el-table-column>
            <el-table-column label="类型" width="88">
              <template slot-scope="scope">
                {{ groupTypeLabel(scope.row.groupType) }}
              </template>
            </el-table-column>
            <el-table-column prop="patientCount" label="人数" width="56" align="center"></el-table-column>
            <el-table-column label="操作" width="130" align="center">
              <template slot-scope="scope">
                <el-button type="text" size="mini" @click.stop="openEditGroup(scope.row)">编辑</el-button>
                <el-button type="text" size="mini" class="danger-link" @click.stop="deleteGroup(scope.row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
      <el-col :xs="24" :sm="24" :md="15">
        <div class="medical-card group-members-card">
          <template v-if="currentGroup">
            <div class="members-header">
              <div class="sub-title">
                「{{ currentGroup.groupName }}」成员
                <el-tag size="mini" type="info">{{ members.length }} 人</el-tag>
              </div>
              <div>
                <el-button type="primary" size="small" icon="el-icon-user-solid" @click="openAddMembersDialog">
                  添加成员
                </el-button>
              </div>
            </div>
            <el-table :data="members" size="small" v-loading="membersLoading" empty-text="暂无成员">
              <el-table-column prop="patientNo" label="患者编号" width="130"></el-table-column>
              <el-table-column prop="patientName" label="姓名" width="120"></el-table-column>
              <el-table-column prop="joinTime" label="加入时间" min-width="160">
                <template slot-scope="scope">
                  {{ formatDateTime(scope.row.joinTime) }}
                </template>
              </el-table-column>
              <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip></el-table-column>
              <el-table-column label="操作" width="90" align="center">
                <template slot-scope="scope">
                  <el-button type="text" size="mini" class="danger-link" @click="removeMember(scope.row)">移除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </template>
          <div v-else class="empty-members">
            <i class="el-icon-folder-opened"></i>
            <p>请在左侧选择一个分组查看成员</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-dialog
      :title="groupDialogTitle"
      :visible.sync="groupDialogVisible"
      width="520px"
      @close="resetGroupForm">
      <el-form ref="groupFormRef" :model="groupForm" label-width="96px" size="small">
        <el-form-item label="分组名称" required>
          <el-input v-model="groupForm.groupName" maxlength="50" show-word-limit placeholder="请输入分组名称"></el-input>
        </el-form-item>
        <el-form-item label="分组类型">
          <el-select v-model="groupForm.groupType" placeholder="请选择" style="width:100%">
            <el-option v-for="o in groupTypeOptions" :key="o.value" :label="o.label" :value="o.value"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="标识颜色">
          <el-color-picker v-model="groupForm.color"></el-color-picker>
          <span class="color-hint">{{ groupForm.color }}</span>
        </el-form-item>
        <el-form-item v-if="isAdmin" label="所属医生" required>
          <el-select
            v-model="groupForm.doctorId"
            filterable
            placeholder="请选择医生（分组归属）"
            style="width:100%">
            <el-option
              v-for="d in doctorOptions"
              :key="d.id"
              :label="`${d.name || ''} (${d.doctorNo || d.id})`"
              :value="d.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="groupForm.description" type="textarea" :rows="3" maxlength="200" show-word-limit></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="groupDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitGroup">保存</el-button>
      </span>
    </el-dialog>

    <el-dialog title="添加分组成员" :visible.sync="addMembersVisible" width="720px" @open="onAddMembersOpen">
      <el-form :inline="true" size="small" class="picker-search">
        <el-form-item label="姓名">
          <el-input v-model="pickerSearch.name" clearable placeholder="姓名" style="width:120px"></el-input>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="pickerSearch.phone" clearable placeholder="电话" style="width:140px"></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadPickerPatients(1)">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table
        ref="pickerTable"
        :data="pickerPatients"
        size="small"
        v-loading="pickerLoading"
        height="320"
        @selection-change="onPickerSelectionChange">
        <el-table-column type="selection" width="45"></el-table-column>
        <el-table-column prop="patientNo" label="编号" width="120"></el-table-column>
        <el-table-column prop="name" label="姓名" width="100"></el-table-column>
        <el-table-column prop="phone" label="电话" width="130"></el-table-column>
      </el-table>
      <div class="pagination picker-page">
        <el-pagination
          small
          layout="prev, pager, next"
          :current-page="pickerPagination.page"
          :page-size="pickerPagination.size"
          :total="pickerPagination.total"
          @current-change="loadPickerPatients">
        </el-pagination>
      </div>
      <span slot="footer">
        <el-button @click="addMembersVisible = false">取消</el-button>
        <el-button type="primary" :disabled="!pickerSelection.length" @click="confirmAddMembers">
          添加选中 ({{ pickerSelection.length }})
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import moment from 'moment'

export default {
  name: 'AdminPatientGroup',
  data() {
    return {
      groups: [],
      groupsLoading: false,
      currentGroup: null,
      members: [],
      membersLoading: false,
      groupDialogVisible: false,
      groupDialogTitle: '新建分组',
      groupForm: {
        id: null,
        groupName: '',
        description: '',
        groupType: 4,
        color: '#409EFF',
        doctorId: null
      },
      groupTypeOptions: [
        { label: '按病种', value: 1 },
        { label: '按风险', value: 2 },
        { label: '按医生', value: 3 },
        { label: '自定义', value: 4 }
      ],
      doctorOptions: [],
      addMembersVisible: false,
      pickerSearch: { name: '', phone: '' },
      pickerPatients: [],
      pickerLoading: false,
      pickerPagination: { page: 1, size: 10, total: 0 },
      pickerSelection: []
    }
  },
  computed: {
    isAdmin() {
      const r = this.$store.state.user && this.$store.state.user.role
      return r === 'admin'
    }
  },
  mounted() {
    this.ensureDoctors()
    this.loadGroups()
  },
  methods: {
    groupTypeLabel(t) {
      const m = { 1: '病种', 2: '风险', 3: '医生', 4: '自定义' }
      return m[t] || '自定义'
    },
    formatDateTime(v) {
      if (!v) return '-'
      return moment(v).format('YYYY-MM-DD HH:mm')
    },
    async ensureDoctors() {
      if (!this.isAdmin) return
      await this.$store.dispatch('loadDoctorList', this.$http)
      this.doctorOptions = this.$store.state.doctorList || []
    },
    async loadGroups() {
      this.groupsLoading = true
      try {
        const user = this.$store.state.user || {}
        let res
        if (user.role === 'doctor' && user.doctorId) {
          res = await this.$http.get(`/admin/patient-group/doctor/${user.doctorId}`)
        } else {
          res = await this.$http.get('/admin/patient-group/list')
        }
        this.groups = res.data || []
        if (this.currentGroup) {
          const found = this.groups.find(g => g.id === this.currentGroup.id)
          this.currentGroup = found || null
          if (this.currentGroup) {
            this.loadMembers(this.currentGroup.id)
          } else {
            this.members = []
          }
        }
      } catch (e) {
        this.$message.error('加载分组失败')
      } finally {
        this.groupsLoading = false
      }
    },
    onGroupRowChange(row) {
      this.currentGroup = row
      if (row && row.id) {
        this.loadMembers(row.id)
      } else {
        this.members = []
      }
    },
    async loadMembers(groupId) {
      this.membersLoading = true
      try {
        const res = await this.$http.get(`/admin/patient-group/${groupId}/members`)
        this.members = res.data || []
      } catch (e) {
        this.$message.error('加载成员失败')
      } finally {
        this.membersLoading = false
      }
    },
    openCreateGroup() {
      this.ensureDoctors()
      this.groupDialogTitle = '新建分组'
      this.resetGroupForm()
      const user = this.$store.state.user || {}
      if (user.role === 'doctor' && user.doctorId) {
        this.groupForm.doctorId = user.doctorId
      }
      this.groupDialogVisible = true
    },
    openEditGroup(row) {
      this.ensureDoctors()
      this.groupDialogTitle = '编辑分组'
      this.groupForm = {
        id: row.id,
        groupName: row.groupName,
        description: row.description || '',
        groupType: row.groupType != null ? row.groupType : 4,
        color: row.color || '#409EFF',
        doctorId: row.doctorId
      }
      this.groupDialogVisible = true
    },
    resetGroupForm() {
      const user = this.$store.state.user || {}
      this.groupForm = {
        id: null,
        groupName: '',
        description: '',
        groupType: 4,
        color: '#409EFF',
        doctorId: user.role === 'doctor' ? user.doctorId : null
      }
    },
    async submitGroup() {
      if (!this.groupForm.groupName || !this.groupForm.groupName.trim()) {
        this.$message.warning('请填写分组名称')
        return
      }
      const user = this.$store.state.user || {}
      const doctorId = user.role === 'doctor' ? user.doctorId : this.groupForm.doctorId
      if (!doctorId) {
        this.$message.warning('请选择所属医生')
        return
      }
      const payload = {
        id: this.groupForm.id,
        groupName: this.groupForm.groupName.trim(),
        description: this.groupForm.description,
        groupType: this.groupForm.groupType,
        color: this.groupForm.color,
        doctorId,
        status: 1
      }
      try {
        if (payload.id) {
          await this.$http.put('/admin/patient-group', payload)
          this.$message.success('更新成功')
        } else {
          await this.$http.post('/admin/patient-group', payload)
          this.$message.success('创建成功')
        }
        this.groupDialogVisible = false
        await this.loadGroups()
      } catch (e) {
        this.$message.error((e.response && e.response.data && e.response.data.message) || '保存失败')
      }
    },
    deleteGroup(row) {
      this.$confirm(`确定删除分组「${row.groupName}」？成员关系将一并清空。`, '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          await this.$http.delete(`/admin/patient-group/${row.id}`)
          this.$message.success('已删除')
          if (this.currentGroup && this.currentGroup.id === row.id) {
            this.currentGroup = null
            this.members = []
          }
          this.loadGroups()
        } catch (e) {
          this.$message.error('删除失败')
        }
      })
    },
    openAddMembersDialog() {
      if (!this.currentGroup) return
      this.pickerSelection = []
      this.addMembersVisible = true
    },
    onAddMembersOpen() {
      this.pickerSearch = { name: '', phone: '' }
      this.loadPickerPatients(1)
    },
    async loadPickerPatients(page) {
      this.pickerLoading = true
      this.pickerPagination.page = page || this.pickerPagination.page
      try {
        const res = await this.$http.get('/admin/patient/page', {
          params: {
            name: this.pickerSearch.name || undefined,
            phone: this.pickerSearch.phone || undefined,
            page: this.pickerPagination.page,
            size: this.pickerPagination.size
          }
        })
        this.pickerPatients = res.data.content || []
        this.pickerPagination.total = res.data.totalElements || 0
        this.$nextTick(() => {
          if (this.$refs.pickerTable) {
            this.$refs.pickerTable.clearSelection()
          }
        })
      } catch (e) {
        this.$message.error('加载患者失败')
      } finally {
        this.pickerLoading = false
      }
    },
    onPickerSelectionChange(rows) {
      this.pickerSelection = rows || []
    },
    async confirmAddMembers() {
      if (!this.currentGroup || !this.pickerSelection.length) return
      const ids = this.pickerSelection.map(p => p.id)
      try {
        await this.$http.post(`/admin/patient-group/${this.currentGroup.id}/members/batch`, ids)
        this.$message.success('添加成功')
        this.addMembersVisible = false
        this.loadMembers(this.currentGroup.id)
        this.loadGroups()
      } catch (e) {
        this.$message.error((e.response && e.response.data && e.response.data.message) || '添加失败')
      }
    },
    removeMember(row) {
      this.$confirm(`将「${row.patientName || row.patientId}」移出该分组？`, '提示', {
        type: 'warning'
      }).then(async () => {
        try {
          await this.$http.delete(`/admin/patient-group/${this.currentGroup.id}/member/${row.patientId}`)
          this.$message.success('已移除')
          this.loadMembers(this.currentGroup.id)
          this.loadGroups()
        } catch (e) {
          this.$message.error('移除失败')
        }
      })
    }
  }
}
</script>

<style scoped>
.patient-group-page {
  height: 100%;
}

.medical-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  padding: 20px;
  margin-bottom: 20px;
}

.group-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.hint-text {
  font-size: 13px;
  color: #909399;
}

.group-layout {
  margin-bottom: 0;
}

.sub-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.group-list-card,
.group-members-card {
  min-height: 480px;
}

.members-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.empty-members {
  color: #909399;
  text-align: center;
  padding: 80px 16px;
}

.empty-members i {
  font-size: 48px;
  display: block;
  margin-bottom: 12px;
}

.danger-link {
  color: #f56c6c !important;
}

.color-hint {
  margin-left: 12px;
  font-size: 12px;
  color: #909399;
}

.picker-search {
  margin-bottom: 8px;
}

.picker-page {
  margin-top: 8px;
  text-align: center;
}
</style>
