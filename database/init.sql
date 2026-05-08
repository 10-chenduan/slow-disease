-- ============================================
-- 居家康复与远程随访 — 数据库完整初始化（推荐入口）
-- ============================================
-- 在项目根目录执行，例如：
--   mysql -uroot -p -e "SOURCE f:/ideaProjects/springboot/slow-disease/database/init.sql"
-- 或使用客户端：SOURCE database/init.sql;
-- ============================================
-- 合并说明：仅需 schema.sql（结构+基础种子）与 seed.sql（演示+维护，内含可选扩容段）
-- ============================================

SET NAMES utf8mb4;

SOURCE database/schema.sql;
SOURCE database/seed.sql;
