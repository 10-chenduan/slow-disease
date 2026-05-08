# 数据库 SQL（已整合）

单一 MySQL 库 **`slow_disease`**。原 `01`～`07` 多文件已合并为 **`schema.sql`** + **`seed.sql`**，减少维护与入口混淆。

## 执行入口

| 文件 | 说明 |
|------|------|
| **`init.sql`** | **推荐**：`schema.sql` → `seed.sql`（完整演示库） |
| **`init_core.sql`** | 仅 `schema.sql`：建库建表 + **01 内嵌基础种子** + **02 迁移**，不含扩展演示与维护脚本 |
| `schema.sql` | 结构 + 基础种子 + v2 幂等迁移（勿单独手工改顺序） |
| `seed.sql` | 演示数据（03+04）、**可选扩容**（05）、登录补丁（06）、维护（07） |

```sql
-- 项目根目录下（相对路径以客户端当前工作目录为准）
SOURCE database/init.sql;
```

```sql
SOURCE database/init_core.sql;
```

MySQL 命令行示例（路径按本机修改）：

```bash
mysql -uroot -p -e "SOURCE F:/ideaProjects/springboot/slow-disease/database/init.sql"
```

## 不需要「扩容」大数据量时

打开 **`seed.sql`**，删除标记为 **`— 开始 05 扩容`** 与 **`— 结束 05 扩容`** 之间的整段（原 `05_seed_expand.sql`），再执行 `init.sql` 或单独 `SOURCE seed.sql`。

## 业务表与模块（阅读用）

| 模块 | 主要表 |
|------|--------|
| 用户与权限 | `sys_user`、`sys_role`、`sys_permission`、关联表 |
| 临床主数据 | `disease_type`、`doctor` |
| 患者与档案 | `patient`、`patient_record`、`patient_group*` |
| 随访 | `follow_up_plan`、`follow_up_record`、`follow_up_task` |
| 健康监测 | `health_data`、`health_indicator`、`health_risk_assessment` |
| 用药 | `medication_record`、`medication_reminder_*` |
| 系统配置 | `sys_config`、`sys_dict` |

## 历史说明

旧版分散的 `01`～`07`、`一键初始化.sql`、`完整数据库*.sql` 已移除；逻辑已全部归入 **`schema.sql`** / **`seed.sql`**，避免重复副本。
