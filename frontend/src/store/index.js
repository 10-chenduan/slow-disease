/**
 * 全局状态：用户信息、Token、字典类列表缓存等。
 */

import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    // 当前登录用户信息
    user: null,
    // 医生列表（缓存）
    doctorList: [],
    // 疾病类型列表（缓存）
    diseaseTypeList: [],
    // 当前患者信息（患者端使用）
    currentPatient: null
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user
      // 保存到localStorage
      if (user) {
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        localStorage.removeItem('user')
        localStorage.removeItem('token')
      }
    },
    SET_TOKEN(state, token) {
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    SET_DOCTOR_LIST(state, list) {
      state.doctorList = list
    },
    SET_DISEASE_TYPE_LIST(state, list) {
      state.diseaseTypeList = list
    },
    SET_CURRENT_PATIENT(state, patient) {
      state.currentPatient = patient
    },
    LOGOUT(state) {
      state.user = null
      state.currentPatient = null
      localStorage.removeItem('user')
      localStorage.removeItem('token')
    }
  },
  actions: {
    // 登录
    login({ commit }, userData) {
      // userData 应该包含从后端返回的用户信息
      // { id, username, name, role, userType, doctorId, patientId, token }
      const user = {
        id: userData.id,
        username: userData.username || userData.patientNo,
        name: userData.name || userData.realName,
        role: userData.role || (userData.userType === 1 ? 'admin' : userData.userType === 2 ? 'doctor' : 'patient'),
        userType: userData.userType,
        doctorId: userData.doctorId,
        patientId: userData.patientId || userData.id
      }
      commit('SET_USER', user)
      // 保存token
      if (userData.token) {
        commit('SET_TOKEN', userData.token)
      }
      return Promise.resolve(user)
    },
    // 退出登录
    logout({ commit }) {
      commit('LOGOUT')
    },
    // 初始化用户信息（从localStorage恢复）
    initUser({ commit }) {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        try {
          const user = JSON.parse(userStr)
          commit('SET_USER', user)
        } catch (e) {
          console.error('恢复用户信息失败', e)
        }
      }
    },
    // 加载医生列表
    async loadDoctorList({ commit, state }, request) {
      if (state.doctorList.length === 0) {
        try {
          const res = await request.get('/admin/doctor/list')
          commit('SET_DOCTOR_LIST', res.data)
        } catch (error) {
          console.error('加载医生列表失败', error)
        }
      }
    },
    // 加载疾病类型列表
    async loadDiseaseTypeList({ commit, state }, request) {
      if (state.diseaseTypeList.length === 0) {
        try {
          const res = await request.get('/admin/disease-type/list')
          commit('SET_DISEASE_TYPE_LIST', res.data)
        } catch (error) {
          console.error('加载疾病类型列表失败', error)
        }
      }
    }
  },
  modules: {}
})

