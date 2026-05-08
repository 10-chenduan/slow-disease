// 与后端固定端口一致（可用 .env.development 覆盖 VUE_APP_API_BASE）
const apiBase = process.env.VUE_APP_API_BASE || 'http://localhost:8090'
// 前端开发端口：默认 5173，避免与后端常见 8080/8090 冲突
const frontendPort = Number(process.env.FRONTEND_PORT || process.env.PORT || 5173)

module.exports = {
  devServer: {
    port: frontendPort,
    proxy: {
      // 训练照片等静态资源：开发环境走前端代理到后端
      '/images': { target: apiBase, changeOrigin: true, ws: true },
      // 注意：前端路由也使用 /admin、/patient 前缀（history 模式）。
      // 刷新/直达页面时，请求 Accept: text/html，应返回 index.html 由前端路由接管；
      // 只有接口调用（Accept: application/json 等）才需要代理到后端。
      '/admin': {
        target: apiBase,
        changeOrigin: true,
        ws: true,
        bypass: function (req) {
          const accept = req.headers && req.headers.accept ? String(req.headers.accept) : ''
          if (accept.includes('text/html')) {
            return '/index.html'
          }
        }
      },
      '/patient': {
        target: apiBase,
        changeOrigin: true,
        ws: true,
        bypass: function (req) {
          const accept = req.headers && req.headers.accept ? String(req.headers.accept) : ''
          if (accept.includes('text/html')) {
            return '/index.html'
          }
        }
      },
      '/auth': { target: apiBase, changeOrigin: true, ws: true },
      '/doc.html': { target: apiBase, changeOrigin: true },
      '/swagger-ui': { target: apiBase, changeOrigin: true },
      '/v3/api-docs': { target: apiBase, changeOrigin: true }
    }
  },
  publicPath: process.env.NODE_ENV === 'production' ? './' : '/'
}
