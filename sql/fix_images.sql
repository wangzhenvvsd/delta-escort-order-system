-- =============================================
-- 修复服务图片URL（不删除现有数据的安全脚本）
-- 仅将 icon 和 detail_images 中无效的 alicdn URL 替换为空
-- =============================================

USE rygl_escort;

-- 将所有 alicdn.com 占位图链接清空
UPDATE t_service SET icon = '' WHERE icon LIKE '%alicdn.com%';
UPDATE t_service SET detail_images = '[]' WHERE detail_images LIKE '%alicdn.com%';

SELECT '图片URL修复完成' AS result;
