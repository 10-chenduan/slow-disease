<template>
  <div class="login-container theme-login-admin">
    <div class="login-wrapper">
      <!-- 系统标题 -->
      <div class="system-title">
        <i class="el-icon-first-aid-kit"></i>
        <h1>居家康复与远程随访管理平台</h1>
      </div>

      <!-- 医生注册表单 -->
      <div class="login-box admin-box">
        <div class="login-header">
          <div class="back-btn" @click="goToLogin">
            <i class="el-icon-arrow-left"></i>
            <span>返回登录</span>
          </div>
          <div class="header-icon admin-icon">
            <i class="el-icon-user-solid"></i>
          </div>
          <h2>医生注册</h2>
        </div>
        
        <el-form :model="registerForm" :rules="rules" ref="registerForm" label-width="100px" class="login-form">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码（至少6位）"></el-input>
          </el-form-item>
          <el-form-item label="确认密码" prop="confirmPassword">
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码"></el-input>
          </el-form-item>
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="registerForm.realName" placeholder="请输入真实姓名"></el-input>
          </el-form-item>
          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="registerForm.gender">
              <el-radio :label="1">男</el-radio>
              <el-radio :label="2">女</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="科室" prop="department">
            <el-input v-model="registerForm.department" placeholder="请输入科室"></el-input>
          </el-form-item>
          <el-form-item label="职称" prop="title">
            <el-input v-model="registerForm.title" placeholder="请输入职称（可选）"></el-input>
          </el-form-item>
          <el-form-item label="联系电话" prop="phone">
            <el-input v-model="registerForm.phone" placeholder="请输入联系电话"></el-input>
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input v-model="registerForm.email" placeholder="请输入邮箱（可选）"></el-input>
          </el-form-item>
          <el-form-item label="专业方向" prop="specialty">
            <el-input v-model="registerForm.specialty" placeholder="请输入专业方向（可选）"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" style="width: 100%;" @click="handleRegister" :loading="loading" size="medium">注册</el-button>
          </el-form-item>
          <el-form-item>
            <div style="text-align: center;">
              <span style="color: #999;">已有账号？</span>
              <el-link type="primary" @click="goToLogin" style="margin-left: 5px;">立即登录</el-link>
            </div>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
/**
 * 注册页：DoctorRegister。
 */

import request from '@/utils/request'

export default {
  name: 'DoctorRegister',
  data() {
    // 验证确认密码
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.registerForm.password) {
        callback(new Error('两次输入的密码不一致'))
      } else {
        callback()
      }
    }
    
    return {
      loading: false,
      registerForm: {
        username: '',
        password: '',
        confirmPassword: '',
        realName: '',
        gender: 1,
        department: '',
        title: '',
        phone: '',
        email: '',
        specialty: ''
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ],
        realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
        gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
        department: [{ required: true, message: '请输入科室', trigger: 'blur' }]
      }
    }
  },
  methods: {
    goToLogin() {
      this.$router.push('/login')
    },
    async handleRegister() {
      this.$refs.registerForm.validate(async (valid) => {
        if (valid) {
          this.loading = true
          try {
            const response = await request.post('/auth/doctor/register', {
              username: this.registerForm.username,
              password: this.registerForm.password,
              realName: this.registerForm.realName,
              gender: this.registerForm.gender,
              department: this.registerForm.department,
              title: this.registerForm.title,
              phone: this.registerForm.phone,
              email: this.registerForm.email,
              specialty: this.registerForm.specialty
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
              
              this.$message.success('注册成功，已自动登录')
              this.$router.push('/admin/dashboard')
            } else {
              this.$message.error(response.message || '注册失败')
            }
          } catch (error) {
            console.error('注册失败', error)
            this.$message.error(error.response?.data?.message || error.message || '注册失败')
          } finally {
            this.loading = false
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.login-container {
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, var(--primary-color) 0%, #66b1ff 50%, rgba(103, 194, 58, 0.25) 100%);
  background-size: 200% 200%;
  animation: gradientShift 15s ease infinite;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
}

@keyframes gradientShift {
  0% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
  100% { background-position: 0% 50%; }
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
  border-top: 4px solid var(--success-color);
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
  box-shadow: 0 4px 14px rgba(27, 95, 143, 0.4);
}

.header-icon.patient-icon {
  background: var(--success-color);
  box-shadow: 0 4px 12px rgba(103, 194, 58, 0.3);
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
  background: #f0f9ff;
  border-left: 3px solid var(--success-color);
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
  .login-box {
    width: 100%;
    padding: 30px 20px;
  }
  
  .system-title h1 {
    font-size: 24px;
  }
}
</style>

