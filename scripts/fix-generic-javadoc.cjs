/**
 * Replace mistaken class JavaDoc line "* 组件：ClassName。" with path-based summary
 * (path matching was broken when summaries were generated without a leading '/').
 */
const fs = require('fs')
const path = require('path')

const root = path.join(__dirname, '..', 'src', 'main', 'java', 'com', 'hospital')

function walk (dir, out = []) {
  if (!fs.existsSync(dir)) return out
  for (const name of fs.readdirSync(dir)) {
    if (name === 'package-info.java') continue
    const p = path.join(dir, name)
    const st = fs.statSync(p)
    if (st.isDirectory()) walk(p, out)
    else if (name.endsWith('.java')) out.push(p)
  }
  return out
}

function getSummary (relFromHospital, className) {
  const p = '/' + relFromHospital.split(path.sep).join('/').toLowerCase()
  if (p.includes('/controller/')) {
    if (className === 'AuthController') return '认证：医护/患者登录与注册（无需 JWT）。'
    if (className === 'HomeRedirectController') return null
    return `管理端或患者端 REST 接口：${className}。详情见 Swagger 与路径注解。`
  }
  if (p.includes('/service/impl/')) return `服务实现：${className}，封装领域逻辑与编排。`
  if (p.includes('/service/')) return `业务服务：${className}，供 Controller 调用。`
  if (p.includes('/mapper/')) return `数据访问：${className}（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。`
  if (p.includes('/config/')) return `Spring / MyBatis-Plus 等框架配置：${className}。`
  if (p.includes('/common/')) return `通用模块：${className}（响应封装、异常处理等）。`
  if (p.includes('/interceptor/')) return `Web 拦截器：${className}。`
  if (p.includes('/util/')) return `工具类：${className}。`
  if (p.includes('/domain/entity/')) {
    const tableHint = className.replace(/DO$/, '')
    return `持久化实体，与表 ${tableHint} 对应（字段见 Mapper / 表结构）。`
  }
  if (p.includes('/domain/dto/')) return '数据传输对象（DTO）：层间传递用。'
  if (p.includes('/domain/vo/')) return '视图/接口出参对象（VO）。'
  if (p.includes('/domain/query/')) return '请求入参或查询条件封装。'
  return null
}

let n = 0
for (const full of walk(root)) {
  let text = fs.readFileSync(full, 'utf8')
  if (!text.includes('* 组件：')) continue
  const cm = text.match(/public\s+(?:class|interface|enum)\s+(\w+)/)
  if (!cm) continue
  const className = cm[1]
  const rel = path.relative(root, full)
  const summary = getSummary(rel, className)
  if (!summary) continue
  const next = text.replace(
    /(\/\*\*\r?\n) \* 组件：\w+。\r?\n( \*\/)/,
    `$1 * ${summary}\n$2`
  )
  if (next !== text) {
    fs.writeFileSync(full, next, 'utf8')
    n++
  }
}
console.log('Fixed', n, 'Java files with generic 组件 JavaDoc.')
