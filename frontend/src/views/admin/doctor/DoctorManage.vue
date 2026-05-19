<template>
  <div class="doctor-manage">
    <div class="medical-card">
      <div class="medical-title">
        <i class="el-icon-user-solid medical-icon"></i>
        医生管理
      </div>
      <p class="hint">维护本院医生档案；停用后不会在「启用医生」下拉中出现。新建医生档案后，请通过「医生注册」或后台为其绑定登录账号（sys_user）。</p>
      <div class="toolbar">
        <el-button type="primary" size="small" icon="el-icon-plus" @click="openCreate">新增医生档案</el-button>
        <el-button size="small" icon="el-icon-refresh" @click="loadList">刷新</el-button>
      </div>
      <el-table :data="list" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="doctorNo" label="工号" width="120" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="department" label="科室" width="120" />
        <el-table-column prop="title" label="职称" width="100" show-overflow-tooltip />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="status" label="状态" width="90">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
              {{ scope.row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="260" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button
              type="text"
              size="small"
              @click="toggleStatus(scope.row)">
              {{ scope.row.status === 1 ? '停用' : '启用' }}
            </el-button>
            <el-button type="text" size="small" class="danger-link" @click="handleDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="520px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="88px" size="small">
        <el-form-item label="工号" prop="doctorNo">
          <el-input v-model="form.doctorNo" :disabled="isEdit" placeholder="唯一工号，如 D099" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="科室" prop="department">
          <el-input v-model="form.department" />
        </el-form-item>
        <el-form-item label="职称" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="擅长" prop="specialty">
          <el-input v-model="form.specialty" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保 存</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
/**
 * 科室主任：医生档案维护（启用/停用/软删）。
 */

export default {
  name: 'AdminDoctorManage',
  data() {
    return {
      list: [],
      loading: false,
      saving: false,
      dialogVisible: false,
      dialogTitle: '新增医生',
      isEdit: false,
      form: {
        id: null,
        doctorNo: '',
        name: '',
        gender: 1,
        department: '',
        title: '',
        phone: '',
        email: '',
        specialty: '',
        status: 1
      },
      rules: {
        doctorNo: [{ required: true, message: '请输入工号', trigger: 'blur' }],
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        department: [{ required: true, message: '请输入科室', trigger: 'blur' }]
      }
    }
  },
  mounted() {
    this.loadList()
  },
  methods: {
    async loadList() {
      this.loading = true
      try {
        const res = await this.$http.get('/admin/doctor/manage-list')
        this.list = Array.isArray(res.data) ? res.data : []
      } catch (e) {
        this.$message.error(e.response?.data?.message || '加载失败')
      } finally {
        this.loading = false
      }
    },
    openCreate() {
      this.isEdit = false
      this.dialogTitle = '新增医生档案'
      this.resetForm()
      this.dialogVisible = true
    },
    openEdit(row) {
      this.isEdit = true
      this.dialogTitle = '编辑医生'
      this.form = {
        id: row.id,
        doctorNo: row.doctorNo || '',
        name: row.name || '',
        gender: row.gender || 1,
        department: row.department || '',
        title: row.title || '',
        phone: row.phone || '',
        email: row.email || '',
        specialty: row.specialty || '',
        status: row.status
      }
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },
    resetForm() {
      this.form = {
        id: null,
        doctorNo: '',
        name: '',
        gender: 1,
        department: '',
        title: '',
        phone: '',
        email: '',
        specialty: '',
        status: 1
      }
      if (this.$refs.formRef) {
        this.$refs.formRef.resetFields()
      }
    },
    submitForm() {
      this.$refs.formRef.validate(async valid => {
        if (!valid) return
        this.saving = true
        try {
          const body = { ...this.form }
          if (this.isEdit) {
            await this.$http.put('/admin/doctor', body)
            this.$message.success('保存成功')
          } else {
            await this.$http.post('/admin/doctor', body)
            this.$message.success('创建成功')
          }
          this.dialogVisible = false
          this.$store.commit('SET_DOCTOR_LIST', [])
          await this.loadList()
        } catch (e) {
          this.$message.error(e.response?.data?.message || '保存失败')
        } finally {
          this.saving = false
        }
      })
    },
    async toggleStatus(row) {
      const next = row.status === 1 ? 0 : 1
      const tip = next === 0 ? '确定停用该医生？' : '确定启用该医生？'
      try {
        await this.$confirm(tip, '提示', { type: 'warning' })
      } catch {
        return
      }
      try {
        await this.$http.put(`/admin/doctor/${row.id}/status`, null, {
          params: { status: next }
        })
        this.$message.success('已更新')
        this.$store.commit('SET_DOCTOR_LIST', [])
        await this.loadList()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '操作失败')
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('将软删除该医生档案（状态停用），是否继续？', '删除', { type: 'warning' })
      } catch {
        return
      }
      try {
        await this.$http.delete(`/admin/doctor/${row.id}`)
        this.$message.success('已删除')
        this.$store.commit('SET_DOCTOR_LIST', [])
        await this.loadList()
      } catch (e) {
        this.$message.error(e.response?.data?.message || '删除失败')
      }
    }
  }
}
</script>

<style scoped>
.doctor-manage {
  height: 100%;
}
.medical-card {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.08);
  padding: 20px;
}
.medical-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 12px;
  padding-bottom: 10px;
  border-bottom: 2px solid var(--primary-color);
}
.medical-icon {
  margin-right: 8px;
}
.hint {
  margin: 0 0 14px;
  font-size: 13px;
  line-height: 1.55;
  color: #606266;
}
.toolbar {
  margin-bottom: 12px;
}
.danger-link {
  color: #f56c6c;
}
</style>
