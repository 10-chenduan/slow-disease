/**
 * Prepend short file headers to frontend/src *.js and *.vue.
 */
const fs = require('fs')
const path = require('path')

const root = path.join(__dirname, '..', 'frontend', 'src')

function walk (dir, out = []) {
  for (const name of fs.readdirSync(dir)) {
    const p = path.join(dir, name)
    const st = fs.statSync(p)
    if (st.isDirectory()) walk(p, out)
    else if (/\.(js|vue)$/.test(name)) out.push(p)
  }
  return out
}

function hintForRel (relPosix) {
  const base = path.basename(relPosix, path.extname(relPosix))
  if (relPosix === 'main.js') {
    return '前端入口：挂载 Vue、Element UI、路由与 Vuex，从 localStorage 恢复登录态。'
  }
  if (relPosix === 'router/index.js') {
    return '路由定义：管理端 / 患者端 / 公共页，含角色校验与按需加载。'
  }
  if (relPosix === 'store/index.js') {
    return '全局状态：用户信息、Token、字典类列表缓存等。'
  }
  if (relPosix === 'utils/request.js') {
    return 'Axios 封装：统一 baseURL、JWT 请求头与业务 code 错误提示。'
  }
  if (relPosix === 'App.vue') {
    return '根组件：公共页直接展示路由视图，其余页面外包 Layout（侧栏+顶栏）。'
  }
  if (relPosix === 'components/Layout.vue') {
    return '布局壳：侧栏菜单（医护/患者）、顶栏标题与退出登录。'
  }
  if (relPosix.includes('/admin/')) {
    return '医护端页面：' + base + '。'
  }
  if (relPosix.includes('/patient/')) {
    return '患者端页面：' + base + '。'
  }
  if (relPosix.includes('/login/')) {
    return '登录页：' + base + '。'
  }
  if (relPosix.includes('/register/')) {
    return '注册页：' + base + '。'
  }
  if (relPosix.includes('/follow-up/')) {
    return '随访相关页面：' + base + '。'
  }
  if (relPosix.includes('/patient-record/')) {
    return '患者档案页面：' + base + '。'
  }
  if (relPosix.includes('/statistics/')) {
    return '统计页面：' + base + '。'
  }
  return '页面或模块：' + base + '。'
}

function patchJs (full, relPosix, text) {
  const t = text.trimStart()
  if (t.startsWith('/**')) return false
  const hint = hintForRel(relPosix)
  const block = '/**\n * ' + hint + '\n */\n\n'
  fs.writeFileSync(full, block + text, 'utf8')
  return true
}

function patchVue (full, relPosix, text) {
  const m = text.match(/<script(\s[^>]*)?>/i)
  if (!m) return false
  const idx = m.index + m[0].length
  const rest = text.slice(idx)
  const trimmed = rest.replace(/^\s*/, '')
  if (trimmed.startsWith('/**')) return false
  const hint = hintForRel(relPosix)
  const block = '\n/**\n * ' + hint + '\n */\n'
  const before = text.slice(0, idx)
  const after = text.slice(idx)
  fs.writeFileSync(full, before + block + after, 'utf8')
  return true
}

const files = walk(root)
let n = 0
for (const full of files) {
  const rel = path.relative(root, full)
  const relPosix = rel.split(path.sep).join('/')
  const text = fs.readFileSync(full, 'utf8')
  const ok = rel.endsWith('.vue')
    ? patchVue(full, relPosix, text)
    : patchJs(full, relPosix, text)
  if (ok) n++
}
console.log('Patched', n, 'frontend files.')
