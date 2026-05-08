<template>
  <div class="follow-ups">
    <div class="patient-card">
      <div class="patient-title">
        <i class="el-icon-phone"></i>
        随访记录
      </div>
      <el-table :data="followUps" stripe v-loading="loading">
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
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="viewDetail(scope.row.id)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    </div>
  </Layout>
</template>

<script>
/**
 * 患者端页面：FollowUps。
 */

import { mapState } from 'vuex'
import request from '@/utils/request'
import moment from 'moment'

export default {
  name: 'PatientFollowUps',
  data() {
    return {
      followUps: [],
      loading: false
    }
  },
  computed: {
    ...mapState(['user', 'currentPatient'])
  },
  mounted() {
    this.loadFollowUps()
  },
  methods: {
    async loadFollowUps() {
      this.loading = true
      const patientId = this.user?.patientId || this.currentPatient?.id || this.user?.id
      if (!patientId) {
        this.$message.warning('无法获取患者ID，请重新登录')
        this.loading = false
        return
      }
      try {
        // 先获取所有档案
        const recordsRes = await request.get(`/patient/${patientId}/records`)
        const records = (recordsRes && recordsRes.code === 200) ? (recordsRes.data || []) : []
        
        // 获取所有档案的随访记录
        const allFollowUps = []
        for (const record of records) {
          try {
            const followUpsRes = await request.get(`/patient/record/${record.id}/follow-ups`)
            if (followUpsRes && followUpsRes.code === 200 && followUpsRes.data) {
              allFollowUps.push(...followUpsRes.data)
            }
          } catch (e) {
            console.error('加载随访记录失败', e)
          }
        }
        
        // 按日期排序
        this.followUps = allFollowUps.sort((a, b) => {
          return new Date(b.followUpDate) - new Date(a.followUpDate)
        })
      } catch (error) {
        console.error('加载随访记录失败', error)
        this.$message.error('加载随访记录失败: ' + (error.message || '未知错误'))
      } finally {
        this.loading = false
      }
    },
    formatDate(date) {
      return date ? moment(date).format('YYYY-MM-DD') : '-'
    },
    viewDetail(id) {
      this.$router.push(`/patient/follow-up/${id}`)
    }
  }
}
</script>

<style scoped>
.follow-ups {
  height: 100%;
}

.patient-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.06);
  padding: 24px;
}

.patient-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #e4e7ed;
}
</style>

