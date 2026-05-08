/**
 * 将后端返回的上传文件相对路径转为可直接用于 img/el-image 的 URL。
 * 开发环境下依赖 vue.config.js 将 /images 代理到后端。
 */
export function resolveUploadedAssetUrl(path) {
  if (!path || typeof path !== 'string') return ''
  const p = path.trim()
  if (/^https?:\/\//i.test(p)) return p
  return p.startsWith('/') ? p : `/${p}`
}
