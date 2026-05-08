/**
 * 前端入口：挂载 Vue、Element UI、路由与 Vuex，从 localStorage 恢复登录态。
 */

import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './styles/theme.css' // 自定义医生端风格主题
import request from './utils/request'

Vue.config.productionTip = false

Vue.use(ElementUI)
Vue.prototype.$http = request

// 初始化用户信息（从localStorage恢复）
store.dispatch('initUser')

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')

