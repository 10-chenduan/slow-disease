<template>
  <div class="guide-wrap medical-card">
    <div class="guide-title">
      <i class="el-icon-info medical-icon"></i>
      用药提醒：规则与模板说明
    </div>
    <div class="guide-body">
      <p>
        <strong>提醒规则</strong>是实际生效的配置：系统按<strong>适用范围</strong>（病种、分组、年龄、风险等级等）匹配患者，
        在<strong>生效日期</strong>内由 <strong>Cron</strong> 调度自动生成<strong>用药提醒实例</strong>；
        Cron 未及时命中时，也可由管理员/主治医生在本页<strong>手动下发</strong>，写入<strong>完全相同</strong>的患者端「待处理」数据。
      </p>
      <p>
        <strong>医嘱模板</strong>是可选的<strong>快捷草稿</strong>：只保存常见的药品名称、用法用量、Cron、病种适配与重试参数等组合，
        <strong>模板本身不触发推送</strong>。新建规则时可对照模板在规则表单中填写，避免在两套表格中重复堆叠相同字段。
      </p>
      <p class="guide-note">
        下方第一个页签维护「规则」列表与启用状态；第二个页签仅维护模板库。
        模板列表已精简列，药品、用法、Cron 等完整内容请在「编辑」中查看或修改。
      </p>

      <div class="guide-tool">
        <div class="guide-tool-title">
          <i class="el-icon-s-promotion"></i> 手动下发（真实业务链路）
        </div>
        <p class="guide-tool-desc">
          除 Cron 自动生成外，管理员/主治医生可向指定患者<strong>立即写入「待处理」实例</strong>（与调度生成结构一致，患者端可回传闭环）。
          不写明细时系统会按<strong>患者首条档案的病种</strong> + <strong>当前登录医生的启用规则</strong>自动挑选至多 5 条；管理员可选全库匹配的启用规则。
        </p>
        <div class="guide-tool-row">
          <span class="guide-tool-label">患者编号</span>
          <el-input
            v-model="demoPatientNo"
            clearable
            size="small"
            placeholder="如 P2024001"
            class="guide-tool-input">
          </el-input>
          <el-button type="primary" size="small" :loading="dispatching" @click="manualDispatchDemo">
            下发待处理用药提醒
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request'

export default {
  name: 'MedicationReminderGuide',
  data() {
    return {
      demoPatientNo: 'P2024001',
      dispatching: false
    }
  },
  methods: {
    async manualDispatchDemo() {
      const no = (this.demoPatientNo || '').trim()
      if (!no) {
        this.$message.warning('请输入患者编号')
        return
      }
      this.dispatching = true
      try {
        const res = await request.post('/admin/medication-reminder-rule/manual-dispatch', {
          patientNo: no,
          items: []
        })
        if (res.code === 200 && Array.isArray(res.data)) {
          const n = res.data.length
          this.$message.success(`已下发 ${n} 条「待处理」用药提醒，患者「${no}」登录患者端即可在「用药提醒」中查看并回传。`)
        }
      } catch (e) {
        /* axios 已在拦截器中提示 */
      } finally {
        this.dispatching = false
      }
    }
  }
}
</script>

<style scoped>
.guide-wrap {
  border: 1px solid #b8d4f0;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.12);
  margin-bottom: 20px;
}

.guide-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--primary-color);
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 2px solid var(--primary-color);
}

.medical-icon {
  margin-right: 8px;
}

.guide-body {
  font-size: 13px;
  color: #303133;
  line-height: 1.75;
}

.guide-body p {
  margin: 0 0 10px;
}

.guide-body p:last-child {
  margin-bottom: 0;
}

.guide-note {
  color: #606266;
  font-size: 12px;
}

.guide-tool {
  margin-top: 16px;
  padding-top: 14px;
  border-top: 1px dashed #d9e8f7;
}

.guide-tool-title {
  font-weight: 600;
  font-size: 13px;
  color: var(--primary-color);
  margin-bottom: 8px;
}

.guide-tool-desc {
  margin: 0 0 10px;
  font-size: 12px;
  color: #606266;
  line-height: 1.65;
}

.guide-tool-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
}

.guide-tool-label {
  font-size: 13px;
  color: #303133;
}

.guide-tool-input {
  width: 148px;
}
</style>
