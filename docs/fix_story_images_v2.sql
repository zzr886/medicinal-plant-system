-- =============================================
-- 修复文化故事封面图片 - 直接使用植物图片作为封面
-- =============================================

USE medicinal_plant_db;

-- 将所有文化故事的封面图更新为对应植物的图片
-- 这样每个植物详情页显示的文化故事卡片就会有植物的图片

UPDATE culture_story cs
INNER JOIN medicinal_plant mp ON cs.plant_id = mp.id
SET cs.cover_image = mp.image
WHERE mp.image IS NOT NULL AND mp.image != '';

-- 为没有植物图片的故事设置默认图片
UPDATE culture_story
SET cover_image = 'https://cube.elemecdn.com/6/94/4d3ea53c084bad6931a56d5158a48jpeg.jpeg'
WHERE cover_image IS NULL OR cover_image = '';

-- 为特定故事补充植物图片（如果植物图片为空）
UPDATE culture_story SET cover_image = 'https://picsum.photos/seed/medicinal/800/600'
WHERE (cover_image IS NULL OR cover_image = '') AND id > 0;
