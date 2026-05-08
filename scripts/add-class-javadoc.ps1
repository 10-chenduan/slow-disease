# Insert short Chinese class-level JavaDoc for com.hospital Java files that lack /** */ before the type.
# Encoding: UTF-8 with BOM recommended when running on Windows PowerShell 5.x.
$ErrorActionPreference = 'Stop'
$root = Join-Path $PSScriptRoot "..\src\main\java\com\hospital"
if (-not (Test-Path $root)) { Write-Error "Path not found: $root"; exit 1 }

function Get-Summary {
    param([string]$RelativePath, [string]$ClassName)

    # Leading slash so patterns like '/controller/' match relative paths 'controller/...'.
    $p = ('/' + $RelativePath.Replace('\', '/')).ToLowerInvariant()
    if ($p -match '/controller/') {
        if ($ClassName -eq 'AuthController') {
            return '认证：医护/患者登录与注册（无需 JWT）。'
        }
        if ($ClassName -eq 'HomeRedirectController') {
            return $null
        }
        return "管理端或患者端 REST 接口：$ClassName。详情见 Swagger 与路径注解。"
    }
    if ($p -match '/service/impl/') { return "服务实现：$ClassName，封装领域逻辑与编排。" }
    if ($p -match '/service/') { return "业务服务：$ClassName，供 Controller 调用。" }
    if ($p -match '/mapper/') { return "数据访问：$ClassName（MyBatis-Plus Mapper，复杂 SQL 见同名 XML）。" }
    if ($p -match '/config/') { return "Spring / MyBatis-Plus 等框架配置：$ClassName。" }
    if ($p -match '/common/') { return "通用模块：$ClassName（响应封装、异常处理等）。" }
    if ($p -match '/interceptor/') { return "Web 拦截器：$ClassName。" }
    if ($p -match '/util/') { return "工具类：$ClassName。" }
    if ($p -match '/domain/entity/') {
        $tableHint = $ClassName -replace 'DO$', ''
        return "持久化实体，与表 $tableHint 对应（字段见 Mapper / 表结构）。"
    }
    if ($p -match '/domain/dto/') { return '数据传输对象（DTO）：层间传递用。' }
    if ($p -match '/domain/vo/') { return '视图/接口出参对象（VO）。' }
    if ($p -match '/domain/query/') { return '请求入参或查询条件封装。' }
    return "组件：$ClassName。"
}

function Add-Doc {
    param([string]$FullPath)

    $relative = $FullPath.Substring($root.Length).TrimStart('\')
    $text = [IO.File]::ReadAllText($FullPath)
    if ($text -notmatch 'public\s+(class|interface|enum)\s+(\w+)') { return $false }
    $className = $Matches[2]

    $summary = Get-Summary -RelativePath $relative -ClassName $className
    if ([string]::IsNullOrWhiteSpace($summary)) { return $false }

    $lines = [IO.File]::ReadAllLines($FullPath)
    $lastImport = -1
    for ($i = 0; $i -lt $lines.Length; $i++) {
        if ($lines[$i] -match '^\s*import\s') { $lastImport = $i }
    }
    if ($lastImport -lt 0) { return $false }

    $endScan = [Math]::Min($lastImport + 20, $lines.Length - 1)
    $afterImports = ($lines[($lastImport + 1)..$endScan] -join "`n")
    if ($afterImports -match '/\*\*') { return $false }

    $docBlock = @('', '/**', " * $summary", ' */')
    $newLines = $lines[0..$lastImport] + $docBlock + $lines[($lastImport + 1)..($lines.Length - 1)]
    [IO.File]::WriteAllLines($FullPath, $newLines)
    return $true
}

$n = 0
Get-ChildItem $root -Recurse -Filter *.java | ForEach-Object {
    if ($_.Name -eq 'package-info.java') { return }
    if (Add-Doc -FullPath $_.FullName) { $script:n++ }
}
Write-Host "Inserted class JavaDoc in $n files."
