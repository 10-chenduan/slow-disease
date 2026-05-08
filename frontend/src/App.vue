<template>
  <div id="app" :class="{ 'app--main-shell': !isPublicPage }">
    <!-- 登录和注册页面不显示Layout -->
    <template v-if="isPublicPage">
      <router-view />
    </template>
    <!-- 其他页面显示Layout -->
    <Layout v-else>
      <router-view />
    </Layout>
  </div>
</template>

<script>
/**
 * 根组件：公共页直接展示路由视图，其余页面外包 Layout（侧栏+顶栏）。
 */

import Layout from '@/components/Layout.vue'

export default {
  name: 'App',
  components: {
    Layout
  },
  computed: {
    // 判断是否为公共页面（登录、注册页面）
    isPublicPage() {
      const path = this.$route.path
      return path === '/login' || 
             path === '/register/patient' || 
             path === '/register/doctor'
    }
  }
}
</script>

<style>
#app {
  width: 100%;
  min-height: 100vh;
}

/* 管理端/患者端壳层：固定视口高度，仅内容区滚动，避免与浏览器双滚动条 */
#app.app--main-shell {
  height: 100vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}
</style>

