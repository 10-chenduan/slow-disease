<template>
  <div class="login-container" :class="loginThemeClass">
    <div class="login-wrapper">
      <!-- 系统标题 -->
      <div class="system-title">
        <i class="el-icon-first-aid-kit"></i>
        <h1>居家康复与远程随访管理平台</h1>
      </div>

      <!-- 登录方式选择卡片 -->
      <div class="login-type-selector" v-if="!loginType">
        <div class="selector-title">请选择登录方式</div>
        <div class="selector-cards">
          <div class="type-card admin-card" @click="selectLoginType('admin')">
            <div class="card-icon">
              <i class="el-icon-user-solid"></i>
            </div>
            <div class="card-title">医生</div>
            <div class="card-arrow">
              <i class="el-icon-arrow-right"></i>
            </div>
          </div>
          
          <div class="type-card patient-card" @click="selectLoginType('patient')">
            <div class="card-icon">
              <i class="el-icon-first-aid-kit"></i>
            </div>
            <div class="card-title">患者</div>
            <div class="card-arrow">
              <i class="el-icon-arrow-right"></i>
            </div>
          </div>
        </div>
      </div>

      <!-- 医生 / 主任医生账号登录 -->
      <div class="login-box admin-box" v-if="loginType === 'admin'">
        <div class="login-header">
          <div class="back-btn" @click="backToSelector">
            <i class="el-icon-arrow-left"></i>
            <span>返回</span>
          </div>
          <div class="header-icon admin-icon">
            <i class="el-icon-user-solid"></i>
          </div>
          <h2>医生登录</h2>
        </div>
        
        <el-form :model="adminForm" :rules="adminRules" ref="adminForm" label-width="80px" class="login-form">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="adminForm.username" placeholder="请输入用户名" prefix-icon="el-icon-user"></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="adminForm.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" @keyup.enter.native="handleAdminLogin"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" style="width: 100%;" @click="handleAdminLogin" :loading="loading" size="medium">登录</el-button>
          </el-form-item>
          <el-form-item>
            <div style="text-align: center;">
              <span style="color: #999;">还没有账号？</span>
              <el-link type="primary" @click="$router.push('/register/doctor')" style="margin-left: 5px;">立即注册</el-link>
            </div>
          </el-form-item>
        </el-form>
        
        <div class="login-tip admin-tip">
          <p><strong>测试账号：</strong></p>
          <p>• 科室主任：admin / 123456（医生管理、全院数据统计）</p>
          <p>• 医生：doctor1 / 123456（日常随访与患者管理）</p>
          <p class="tip-warning" v-if="showDataTip">提示：如登录失败，请先执行测试数据脚本创建账号</p>
        </div>
      </div>
      
      <!-- 患者登录表单 -->
      <div class="login-box patient-box" v-if="loginType === 'patient'">
        <div class="login-header">
          <div class="back-btn" @click="backToSelector">
            <i class="el-icon-arrow-left"></i>
            <span>返回</span>
          </div>
          <div class="header-icon patient-icon">
            <i class="el-icon-first-aid-kit"></i>
          </div>
          <h2>患者登录</h2>
        </div>
        
        <el-form :model="patientForm" :rules="patientRules" ref="patientForm" label-width="100px" class="login-form">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="patientForm.username" placeholder="请输入患者编号（如：P2024001）" prefix-icon="el-icon-user"></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="patientForm.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" @keyup.enter.native="handlePatientLogin"></el-input>
          </el-form-item>
          <el-form-item>
            <el-link type="primary" :underline="false" @click="handlePatientTestLogin">
              一键登录测试账号
            </el-link>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" style="width: 100%;" @click="handlePatientLogin" :loading="loading" size="medium">登录</el-button>
          </el-form-item>
          <el-form-item>
            <div style="text-align: center;">
              <span style="color: #999;">还没有账号？</span>
              <el-link type="primary" @click="$router.push('/register/patient')" style="margin-left: 5px;">立即注册</el-link>
            </div>
          </el-form-item>
        </el-form>
        
        <div class="login-tip patient-tip">
          <p><strong>提示：</strong></p>
          <p>• 用户名请输入患者编号（如：P2024001）</p>
          <p>• 密码为身份证号后 6 位（演示库以 <code>patient.id_card</code> 末 6 位为准）</p>
          <p>• 如未注册，可先注册账号；若登录失败请执行 <code>database/init.sql</code>（必要时查看 <code>database/seed.sql</code> 中患者登录补丁段）</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 登录页：Login。
 */

import request from '@/utils/request'

export default {
  name: 'Login',
  computed: {
    /** 登录步与双端色调：医生深蓝 / 患者亮蓝 / 入口未选 */
    loginThemeClass() {
      if (this.loginType === 'patient') return 'theme-login-patient'
      if (this.loginType === 'admin') return 'theme-login-admin'
      return 'theme-login-select'
    }
  },
  data() {
    return {
      loginType: null, // null表示显示选择界面，'admin'或'patient'表示显示对应登录表单
      loading: false,
      showDataTip: false,
      adminForm: {
        username: 'admin',
        password: '123456'
      },
      adminRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      },
      patientForm: {
        // 测试账号：用户名=患者编号；密码=当前库 patient.id_card 末 6 位（执行 database/init.sql 含 07 维护脚本后，P2024001 对应 152412）
        username: 'P2024001',
        password: '152412'
      },
      patientRules: {
        username: [{ required: true, message: '请输入用户名（患者编号）', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  methods: {
    selectLoginType(type) {
      this.loginType = type
    },
    backToSelector() {
      this.loginType = null
      this.showDataTip = false
      if (this.$refs.adminForm) {
        this.$refs.adminForm.resetFields()
      }
      if (this.$refs.patientForm) {
        this.$refs.patientForm.resetFields()
      }
    },
    // 管理员登录
    async handleAdminLogin() {
      this.$refs.adminForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          this.showDataTip = false
          try {
            // 调用后端登录接口
            const response = await request.post('/auth/admin/login', {
              username: this.adminForm.username,
              password: this.adminForm.password
            })
            
            if (response.code === 200 && response.data) {
              // 保存用户信息到store（包含token）
              await this.$store.dispatch('login', {
                id: response.data.id,
                username: response.data.username,
                name: response.data.realName,
                role: response.data.role,
                userType: response.data.userType,
                doctorId: response.data.doctorId,
                token: response.data.token
              })
              
              this.$message.success('登录成功')
              const redirect = this.$route.query.redirect || '/admin/dashboard'
              this.$router.push(redirect)
            } else {
              this.$message.error(response.message || '登录失败')
              this.showDataTip = true
            }
          } catch (error) {
            console.error('登录失败', error)
            const errorMsg = error.response?.data?.message || error.message || '登录失败，请检查用户名和密码'
            this.$message.error(errorMsg)
            this.showDataTip = true
          } finally {
            this.loading = false
          }
        }
      })
    },
    // 患者登录
    async handlePatientLogin() {
      this.$refs.patientForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          try {
            // 调用后端登录接口
            const response = await request.post('/auth/patient/login', {
              username: this.patientForm.username,
              password: this.patientForm.password
            })
            
            if (response.code === 200 && response.data) {
              // 保存用户信息到store（包含token）
              await this.$store.dispatch('login', {
                id: response.data.id,
                username: response.data.patientNo,
                name: response.data.name,
                role: response.data.role,
                userType: 3,
                patientId: response.data.patientId,
                token: response.data.token
              })
              
              // 设置当前患者信息
              this.$store.commit('SET_CURRENT_PATIENT', {
                patientNo: response.data.patientNo,
                id: response.data.patientId
              })
              
              this.$message.success('登录成功')
              const redirect = this.$route.query.redirect || '/patient/home'
              this.$router.push(redirect)
            } else {
              this.$message.error(response.message || '登录失败')
            }
          } catch (error) {
            console.error('登录失败', error)
            this.$message.error(error.response?.data?.message || error.message || '登录失败，请检查用户名和密码')
          } finally {
            this.loading = false
          }
        }
      })
    },
    // 患者端：一键使用测试账号直接登录
    async handlePatientTestLogin() {
      this.patientForm.username = 'P2024001'
      this.patientForm.password = '152412'
      this.handlePatientLogin()
    }
  }
}
</script>

<style scoped>
.login-container {
  width: 100%;
  height: 100vh;
  background-image: url('~@/assets/login-background.jpg');
  background-size: cover;
  background-position: center center;
  background-repeat: no-repeat;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

.login-wrapper {
  width: 100%;
  max-width: 1200px;
  padding: 20px;
}

/* 系统标题 */
.system-title {
  text-align: center;
  margin-bottom: 50px;
  color: #fff;
}

.system-title i {
  font-size: 48px;
  margin-bottom: 15px;
  display: block;
}

.system-title h1 {
  font-size: 32px;
  font-weight: 600;
  margin: 0;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

/* 登录方式选择器 */
.login-type-selector {
  max-width: 900px;
  margin: 0 auto;
}

.selector-title {
  text-align: center;
  color: #fff;
  font-size: 24px;
  font-weight: 500;
  margin-bottom: 40px;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
}

.selector-cards {
  display: flex;
  gap: 30px;
  justify-content: center;
  flex-wrap: wrap;
}

.type-card {
  flex: 1;
  min-width: 350px;
  max-width: 400px;
  background: #fff;
  border-radius: 16px;
  padding: 40px 30px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  position: relative;
  overflow: hidden;
}

.type-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 5px;
  transition: all 0.3s ease;
}

.type-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 40px rgba(0, 0, 0, 0.3);
}

.type-card:hover::before {
  height: 5px;
}

.admin-card::before {
  background: var(--login-admin-accent);
}

.patient-card::before {
  background: var(--login-patient-accent);
}

.card-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.admin-card .card-icon {
  background: var(--login-admin-accent);
  box-shadow: 0 4px 14px rgba(27, 95, 143, 0.38);
}

.patient-card .card-icon {
  background: var(--login-patient-accent);
  box-shadow: 0 4px 14px rgba(24, 144, 255, 0.38);
}

.card-icon i {
  font-size: 40px;
  color: #fff;
}

.card-title {
  text-align: center;
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 15px;
}

.card-desc {
  text-align: center;
  font-size: 14px;
  color: #909399;
  line-height: 1.6;
  margin-bottom: 20px;
}

.card-arrow {
  text-align: center;
  color: #c0c4cc;
  font-size: 24px;
  transition: all 0.3s ease;
}

.admin-card:hover .card-arrow {
  color: var(--login-admin-accent);
  transform: translateX(5px);
}

.patient-card:hover .card-arrow {
  color: var(--login-patient-accent);
  transform: translateX(5px);
}

/* 登录表单样式 */
.login-box {
  width: 480px;
  margin: 0 auto;
  background: #fff;
  border-radius: 16px;
  padding: 50px 40px;
  box-shadow: 0 15px 50px rgba(0, 0, 0, 0.2);
}

.login-box.admin-box {
  border-top: 4px solid var(--login-admin-accent);
}

.login-box.patient-box {
  border-top: 4px solid var(--login-patient-accent);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
  position: relative;
}

.back-btn {
  position: absolute;
  left: 0;
  top: 0;
  display: flex;
  align-items: center;
  color: #909399;
  cursor: pointer;
  font-size: 14px;
  transition: color 0.3s;
}

.back-btn:hover {
  color: var(--primary-color);
}

.back-btn i {
  margin-right: 5px;
}

.header-icon {
  width: 80px;
  height: 80px;
  margin: 20px auto;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.2);
}

.header-icon.admin-icon {
  background: var(--login-admin-accent);
  box-shadow: 0 4px 14px rgba(27, 95, 143, 0.38);
}

.header-icon.patient-icon {
  background: var(--login-patient-accent);
  box-shadow: 0 4px 14px rgba(24, 144, 255, 0.38);
}

.header-icon i {
  font-size: 40px;
  color: #fff;
}

.login-header h2 {
  margin: 10px 0;
  color: #303133;
  font-size: 26px;
  font-weight: 600;
}

.login-header p {
  color: #909399;
  font-size: 14px;
  margin-top: 5px;
}

.login-form {
  margin-top: 30px;
}

.login-tip {
  margin-top: 25px;
  padding: 15px;
  border-radius: 8px;
  font-size: 12px;
  color: #606266;
}

.login-tip.admin-tip {
  background: #ecf5ff;
  border-left: 3px solid var(--primary-color);
}

.login-tip.patient-tip {
  background: var(--login-patient-tip-bg);
  border-left: 3px solid var(--login-patient-tip-border);
}

.login-tip p {
  margin: 5px 0;
  line-height: 1.6;
}

.login-tip p strong {
  color: #303133;
}

.tip-warning {
  color: #E6A23C !important;
  font-weight: 500;
  margin-top: 10px !important;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .selector-cards {
    flex-direction: column;
  }
  
  .type-card {
    min-width: 100%;
  }
  
  .login-box {
    width: 100%;
    padding: 30px 20px;
  }
  
  .system-title h1 {
    font-size: 24px;
  }
}
</style>
